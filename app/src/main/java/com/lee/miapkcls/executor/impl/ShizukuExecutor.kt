package com.lee.miapkcls.executor.impl

import android.content.ComponentName
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import com.lee.miapkcls.executor.ExecResult
import com.lee.miapkcls.executor.IExecutorService
import com.lee.miapkcls.executor.PackageExecutor
import rikka.shizuku.Shizuku
import rikka.shizuku.Shizuku.UserServiceArgs
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/**
 * Shizuku 执行器，通过 UserService 在 shell 身份下执行命令。
 *
 * @author AI-Generated
 */
class ShizukuExecutor : PackageExecutor {

    override val channelName: String = "Shizuku"

    private var mService: IExecutorService? = null

    override fun isReady(): Boolean {
        return runCatching {
            !Shizuku.isPreV11() &&
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED &&
                Shizuku.getBinder() != null
        }.getOrDefault(false)
    }

    /** 请求 Shizuku 权限，返回是否已授权。 */
    fun requestPermission(requestCode: Int): Boolean {
        return runCatching {
            if (Shizuku.isPreV11()) {
                return false
            }
            when {
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED -> true
                Shizuku.shouldShowRequestPermissionRationale() -> false
                else -> {
                    Shizuku.requestPermission(requestCode)
                    false
                }
            }
        }.getOrDefault(false)
    }

    override fun execute(command: String): ExecResult {
        if (!isReady()) {
            return ExecResult.failure("Shizuku 未就绪，请先授权并启动 Shizuku")
        }
        return runCatching {
            val service = ensureService()
            if (service == null) {
                ExecResult.failure("无法连接 Shizuku 执行服务")
            } else {
                parseResult(service.exec(command))
            }
        }.getOrElse { e ->
            ExecResult.failure("执行失败：${e.message}")
        }
    }

    private fun ensureService(): IExecutorService? {
        mService?.let { return it }
        if (!isReady()) return null

        val args = UserServiceArgs(
            ComponentName(PACKAGE_NAME, ExecutorUserService::class.java.name)
        ).daemon(false).processNameSuffix("executor").debuggable(false).version(1)

        val future = CompletableFuture<IExecutorService>()
        Shizuku.bindUserService(args, object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                val svc = IExecutorService.Stub.asInterface(binder)
                mService = svc
                future.complete(svc)
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                mService = null
            }
        })
        return try {
            future.get(10, TimeUnit.SECONDS)
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
            null
        } catch (e: ExecutionException) {
            null
        } catch (e: TimeoutException) {
            null
        }
    }

    private fun parseResult(raw: String): ExecResult {
        val lines = raw.lineSequence().toList()
        val exitCode = lines.firstOrNull { it.startsWith(EXIT_PREFIX) }
            ?.removePrefix(EXIT_PREFIX)?.toIntOrNull() ?: -1

        // 合并流后所有输出都在 STDOUT: 之后，直到 STDERR: 标记或末尾。
        // 必须收集全部行，不能只取第一行（否则多行 pm list 只剩首行）。
        val stdout = StringBuilder()
        val stderr = StringBuilder()
        var target = stdout
        for (line in lines) {
            when {
                line.startsWith(EXIT_PREFIX) -> Unit
                line.startsWith(STDOUT_PREFIX) -> {
                    target = stdout
                    val rest = line.removePrefix(STDOUT_PREFIX)
                    if (rest.isNotEmpty()) stdout.append(rest).append('\n')
                }
                line.startsWith(STDERR_PREFIX) -> {
                    target = stderr
                    val rest = line.removePrefix(STDERR_PREFIX)
                    if (rest.isNotEmpty()) stderr.append(rest).append('\n')
                }
                else -> target.append(line).append('\n')
            }
        }
        return ExecResult(
            isSuccess = exitCode == 0,
            stdout = stdout.toString().trim(),
            stderr = stderr.toString().trim(),
            exitCode = exitCode
        )
    }

    private companion object {
        const val PACKAGE_NAME = "com.lee.miapkcls"
        const val EXIT_PREFIX = "EXIT:"
        const val STDOUT_PREFIX = "STDOUT:"
        const val STDERR_PREFIX = "STDERR:"
    }
}
