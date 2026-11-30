package ru.matule.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.FragmentActivity
import ru.matule.app.presentation.navigation.MatuleNavHost
import ru.matule.uikit.theme.MatuleTheme

/** Единственная Activity. FragmentActivity нужна для BiometricPrompt. */
class MainActivity : FragmentActivity() {

    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Разрешение на уведомления запрашивается только с Android 13; раньше оно выдаётся автоматически.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent { MatuleTheme { MatuleNavHost() } }
    }
}
