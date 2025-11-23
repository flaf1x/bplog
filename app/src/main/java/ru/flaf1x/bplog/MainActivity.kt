package ru.flaf1x.bplog

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ru.flaf1x.bplog.data.BPDatabase
import ru.flaf1x.bplog.ui.BPLogApp
import ru.flaf1x.bplog.ui.BPViewModel
import ru.flaf1x.bplog.ui.theme.BPLogTheme
import ru.flaf1x.bplog.util.NotificationHelper

import android.content.Intent
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.core.util.Consumer
import androidx.navigation.compose.rememberNavController

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = BPDatabase.getDatabase(this)
        val settingsRepository = ru.flaf1x.bplog.data.SettingsRepository(this)
        val notificationHelper = NotificationHelper(this)
        val viewModel = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(BPViewModel::class.java)) {
                        @Suppress("UNCHECKED_CAST")
                        return BPViewModel(database.bpDao(), settingsRepository, notificationHelper) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
        )[BPViewModel::class.java]

        setContent {
            BPLogTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    LaunchedEffect(Unit) {
                        if (intent?.action == "ADD_ENTRY") {
                            val notificationId = intent.getIntExtra("notification_id", -1)
                            if (notificationId != -1) {
                                val notificationManager = getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
                                notificationManager.cancel(notificationId)
                            }
                            navController.navigate("add_entry/-1")
                            intent.action = null
                        }
                    }

                    DisposableEffect(Unit) {
                        val listener = Consumer<Intent> { newIntent ->
                            if (newIntent.action == "ADD_ENTRY") {
                                val notificationId = newIntent.getIntExtra("notification_id", -1)
                                if (notificationId != -1) {
                                    val notificationManager = getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
                                    notificationManager.cancel(notificationId)
                                }
                                navController.navigate("add_entry/-1")
                                newIntent.action = null
                            }
                        }
                        addOnNewIntentListener(listener)
                        onDispose { removeOnNewIntentListener(listener) }
                    }

                    BPLogApp(viewModel = viewModel, navController = navController)
                }
            }
        }
    }
}