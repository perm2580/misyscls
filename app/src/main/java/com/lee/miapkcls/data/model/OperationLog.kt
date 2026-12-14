package com.lee.miapkcls.data.model

/**
 * 一次操作日志记录。
 *
 * @property id 自增主键
 * @property timeMillis 操作时间戳
 * @property packageName 目标包名
 * @property displayName 显示名
 * @property type 操作类型
 * @property channel 使用的提权通道
 * @property isSuccess 是否成功
 * @property detail 结果或失败原因
 * @author AI-Generated
 */
data class OperationLog(
    val id: Long = 0,
    val timeMillis: Long,
    val packageName: String,
    val displayName: String,
    val type: OperationType,
    val channel: String,
    val isSuccess: Boolean,
    val detail: String = ""
)
