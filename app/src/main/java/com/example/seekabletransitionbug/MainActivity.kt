package com.example.seekabletransitionbug

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import androidx.navigationevent.setViewTreeNavigationEventDispatcherOwner
import com.tunjid.demo.common.ui.App
import com.tunjid.demo.common.ui.AppState
import com.tunjid.demo.common.ui.AppTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LocalView.current.setViewTreeNavigationEventDispatcherOwner(this)
            AppTheme {
                val appState = remember { AppState() }
                App(appState)
            }
        }
    }
}
