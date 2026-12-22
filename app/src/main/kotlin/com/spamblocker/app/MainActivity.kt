package com.spamblocker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.spamblocker.app.telecom.CallScreeningRoleManager
import com.spamblocker.app.telecom.CallScreeningRoleStatus
import com.spamblocker.app.ui.MainScreen
import com.spamblocker.app.ui.theme.SpamBlockerTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var roleManager: CallScreeningRoleManager

    private var roleStatus by mutableStateOf(CallScreeningRoleStatus.MISSING)

    // The result is not needed: onResume reads the status again when the dialog closes.
    private val roleRequest = registerForActivityResult(StartActivityForResult()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SpamBlockerTheme {
                MainScreen(
                    roleStatus = roleStatus,
                    onRequestRole = { roleRequest.launch(roleManager.createRequestIntent()) },
                )
            }
        }
    }

    /** The user can also change the role in the system settings, so it is read every time. */
    override fun onResume() {
        super.onResume()
        roleStatus = roleManager.status()
    }
}
