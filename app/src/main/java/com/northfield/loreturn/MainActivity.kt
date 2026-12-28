package com.northfield.loreturn

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.loreturn.ui.LoreTurnApp
import com.northfield.loreturn.ui.LoreTurnViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LoreTurnViewModel by viewModels()
    private var handledAction: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            dispatchLaunchAction(intent)
        }
        setContent {
            LoreTurnApp(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handledAction = null
        dispatchLaunchAction(intent)
    }

    override fun onResume() {
        super.onResume()
        (application as LoreTurnApplication).billingManager.refreshOnResume()
    }

    private fun dispatchLaunchAction(intent: Intent?) {
        val action = intent?.action ?: return
        if (action == handledAction) return
        if (action == ACTION_QUICK_ROLL || action == ACTION_NEW_ENCOUNTER) {
            handledAction = action
            viewModel.handleShortcutAction(action)
        }
    }

    companion object {
        const val ACTION_QUICK_ROLL = "com.northfield.loreturn.ACTION_QUICK_ROLL"
        const val ACTION_NEW_ENCOUNTER = "com.northfield.loreturn.ACTION_NEW_ENCOUNTER"
    }
}
