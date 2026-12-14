package com.lee.miapkcls.domain

import com.lee.miapkcls.data.model.PackageEntry
import com.lee.miapkcls.data.model.PackageState

/**
 * 操作前快照，用于一键回滚。
 *
 * @author AI-Generated
 */
class SnapshotManager {

    private var mSnapshot: List<Pair<PackageEntry, PackageState>> = emptyList()

    /** 保存当前状态快照。 */
    fun save(items: List<Pair<PackageEntry, PackageState>>) {
        mSnapshot = items.toList()
    }

    /** 读取需要回滚的条目（被禁用或已卸载的）。 */
    fun rollbackTargets(): List<Pair<PackageEntry, PackageState>> {
        return mSnapshot.filter { (_, state) ->
            state == PackageState.INSTALLED || state == PackageState.DISABLED
        }
    }

    /** 是否存在快照。 */
    fun hasSnapshot(): Boolean = mSnapshot.isNotEmpty()

    /** 清除快照。 */
    fun clear() {
        mSnapshot = emptyList()
    }
}
