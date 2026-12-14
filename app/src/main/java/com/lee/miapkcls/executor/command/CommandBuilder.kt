package com.lee.miapkcls.executor.command

/**
 * pm 命令构造器。所有命令在此集中生成。
 *
 * @author AI-Generated
 */
object CommandBuilder {

    private const val USER = "0"

    /** 卸载命令，不加 -k 以清空数据。 */
    fun uninstall(packageName: String): String =
        "pm uninstall --user $USER $packageName"

    /** 禁用命令。 */
    fun disable(packageName: String): String =
        "pm disable-user --user $USER $packageName"

    /** 清空数据命令。 */
    fun clear(packageName: String): String =
        "pm clear $packageName"

    /** 恢复已卸载的包。 */
    fun restoreUninstalled(packageName: String): String =
        "cmd package install-existing --user $USER $packageName"

    /** 恢复被禁用的包。 */
    fun restoreDisabled(packageName: String): String =
        "pm enable --user $USER $packageName"

    /** 查询包是否存在。 */
    fun checkInstalled(packageName: String): String =
        "pm list packages --user $USER $packageName"

    /** 查询包是否禁用。 */
    fun listDisabled(): String =
        "pm list packages -d --user $USER"

    /** 查询当前用户可见的系统包列表。 */
    fun listSystem(): String =
        "pm list packages -s --user $USER"

    /** 查询系统包全集（含已卸载，用于判定可恢复状态）。 */
    fun listSystemAll(): String =
        "pm list packages -s -u --user $USER"

    /** 拼接禁用并清空数据（两条命令顺序执行）。 */
    fun disableAndClear(packageName: String, clearData: Boolean): List<String> {
        val cmds = mutableListOf(disable(packageName))
        if (clearData) {
            cmds.add(clear(packageName))
        }
        return cmds
    }
}
