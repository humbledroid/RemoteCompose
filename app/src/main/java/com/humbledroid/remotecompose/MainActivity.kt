package com.humbledroid.remotecompose

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.remote.player.view.RemoteComposePlayer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.humbledroid.remotecompose.ui.theme.RemoteComposeTheme
import java.lang.reflect.Field

private const val TAG = "RemoteCompose"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RemoteComposeTheme {
                RemoteComposeApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("RestrictedApi")
@Composable
fun RemoteComposeApp(vm: RemoteComposeViewModel = viewModel()) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Remote Compose") },
                actions = {
                    IconButton(
                        onClick = { vm.refresh() },
                        enabled = !uiState.isLoading
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator()
                uiState.error != null -> Text("Error: ${uiState.error}")
                uiState.bytes != null -> {
                    val data = uiState.bytes!!
                    key(data) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { context ->
                                RemoteComposePlayer(context).also { player ->
                                    setDocumentUnlimited(player, data)
                                    player.addIdActionListener { id, metadata ->
                                        Log.d(TAG, "Action id=$id metadata=$metadata")
                                        if (id == 12345) {
                                            Toast.makeText(context, "Button Clicked", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Some reflection hacks for avoiding 'Too many instructions executed'
 */
@SuppressLint("RestrictedApi")
private fun setDocumentUnlimited(player: RemoteComposePlayer, data: ByteArray) {
    var opCountField: Field? = null
    var ctx: Any? = null

    try {
        val innerField = player.javaClass.getDeclaredField("mInner")
        innerField.isAccessible = true
        val inner = innerField.get(player)

        val ctxField = inner!!.javaClass.getDeclaredField("mARContext")
        ctxField.isAccessible = true
        ctx = ctxField.get(inner)

        var clazz: Class<*>? = ctx!!.javaClass
        while (clazz != null) {
            try {
                opCountField = clazz.getDeclaredField("mOpCount")
                opCountField!!.isAccessible = true
                break
            } catch (_: NoSuchFieldException) {
                clazz = clazz.superclass
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Reflection failed: ${e.message}")
    }

    if (opCountField == null || ctx == null) {
        player.setDocument(data)
        return
    }

    val field = opCountField
    val context = ctx

    val monitor = Thread {
        while (!Thread.currentThread().isInterrupted) {
            try {
                field.setInt(context, Int.MIN_VALUE / 2)
            } catch (_: Exception) {
                break
            }
        }
    }
    monitor.isDaemon = true
    monitor.priority = Thread.MAX_PRIORITY
    monitor.start()

    try {
        player.setDocument(data)
        Log.d(TAG, "setDocument succeeded")
    } catch (e: Exception) {
        Log.e(TAG, "setDocument failed: ${e.message}")
    } finally {
        monitor.interrupt()
    }
}
