package com.lee.miapkcls.executor.impl

import com.lee.miapkcls.executor.IExecutorService
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

/**
 * 运行在 Shizuku shell 进程中的命令执行服务。
 *
 * @author AI-Generated
 */
class ExecutorUserService : IExecutorService.Stub() {

    override fun exec(command: String): String {
        var process: Process? = null
        return try {
            val builder = ProcessBuilder("sh", "-c", command)
            builder.redirectErrorStream(true)
            process = builder.start()
            val output = readStream(process.inputStream)
            val finished = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                return "EXIT:-1\nSTDERR:命令执行超时"
            }
            "EXIT:${process.exitValue()}\nSTDOUT:$output\nSTDERR:"
        } catch (e: IOException) {
            "EXIT:-1\nSTDERR:${e.message}"
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
            "EXIT:-1\nSTDERR:执行被中断"
        } finally {
            process?.destroy()
        }
    }

    private fun readStream(stream: InputStream): String {
        val reader = BufferedReader(InputStreamReader(stream))
        val builder = StringBuilder()
        var line: String?
        while (reader.readLine().also { line = it } != null) {
            builder.append(line).append('\n')
        }
        return builder.toString().trim()
    }

    private companion object {
        const val TIMEOUT_SECONDS = 20L
    }
}
