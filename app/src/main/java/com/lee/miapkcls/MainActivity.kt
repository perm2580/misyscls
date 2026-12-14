package com.lee.miapkcls

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.lee.miapkcls.ui.screen.MainScreen
import com.lee.miapkcls.ui.theme.MiapkTheme
import com.lee.miapkcls.ui.viewmodel.MainViewModel
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuProvider

/**
 * 主 Activity。
 *
 * @author AI-Generated
 */
class MainActivity : ComponentActivity() {

    private lateinit var mVm: MainViewModel

    private val mPermissionListener = Shizuku.OnRequestPermissionResultListener { _, grantResult ->
        if (grantResult == PackageManager.PERMISSION_GRANTED) {
            mVm.onPrivilegeReady()
        }
    }

    private val mBinderListener = Shizuku.OnBinderReceivedListener {
        runCatching {
            if (!Shizuku.isPreV11()) {
                when (Shizuku.checkSelfPermission()) {
                    PackageManager.PERMISSION_GRANTED -> mVm.onPrivilegeReady()
                    else -> Shizuku.requestPermission(PERMISSION_CODE)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        ShizukuProvider.enableMultiProcessSupport(true)
        super.onCreate(savedInstanceState)
        mVm = ViewModelProvider(this)[MainViewModel::class.java]
        Shizuku.addRequestPermissionResultListener(mPermissionListener)
        Shizuku.addBinderReceivedListenerSticky(mBinderListener)

        setContent {
            MiapkTheme(themeMode = mVm.themeMode.collectAsState().value) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(mVm)
                }
            }
        }
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(mPermissionListener)
        Shizuku.removeBinderReceivedListener(mBinderListener)
        super.onDestroy()
    }

    private companion object {
        const val PERMISSION_CODE = 1001
    }
}
