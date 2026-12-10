package com.xinistar.gamebar.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.xinistar.gamebar.XinistarApp
import com.xinistar.gamebar.ui.navigation.Routes
import com.xinistar.gamebar.ui.navigation.XinistarNavHost
import com.xinistar.gamebar.ui.theme.XinistarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val checker = (application as XinistarApp).container.permissionChecker
        val start = if (checker.allRequiredGranted()) Routes.DASHBOARD else Routes.PERMISSIONS
        setContent { XinistarTheme { XinistarNavHost(start) } }
    }
}
