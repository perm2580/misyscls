package com.lee.miapkcls.data.repo

import com.lee.miapkcls.data.model.OperationLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 操作日志仓储。以内存队列保存，按最大条数裁剪。
 *
 * @author AI-Generated
 */
class LogRepository {

    private val mLogs = MutableStateFlow<List<OperationLog>>(emptyList())

    /** 日志列表。 */
    val logs: StateFlow<List<OperationLog>> = mLogs.asStateFlow()

    private var mMaxCount: Int = 500

    /** 设置最大保留条数。 */
    fun setMaxCount(count: Int) {
        mMaxCount = count.coerceAtLeast(1)
        trim()
    }

    /** 追加一条日志。 */
    fun add(log: OperationLog) {
        val next = mLogs.value.toMutableList()
        next.add(0, log.copy(id = nextNextId()))
        mLogs.value = next
        trim()
    }

    /** 清空全部日志。 */
    fun clear() {
        mLogs.value = emptyList()
    }

    /** 导出为文本。 */
    fun exportText(): String {
        return mLogs.value.joinToString("\n") { log ->
            val flag = if (log.isSuccess) "成功" else "失败"
            "${log.timeMillis} | ${log.displayName}(${log.packageName}) | " +
                "${log.type.label} | ${log.channel} | $flag | ${log.detail}"
        }
    }

    private fun nextNextId(): Long =
        (mLogs.value.firstOrNull()?.id ?: 0) + 1

    private fun trim() {
        val current = mLogs.value
        if (current.size > mMaxCount) {
            mLogs.value = current.take(mMaxCount)
        }
    }
}
