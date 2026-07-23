package xyz.ssfdre38.haven.cardstudio

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import xyz.ssfdre38.haven.cardstudio.theme.*
import xyz.ssfdre38.haven.cardstudio.ui.CardStudioViewModel
import xyz.ssfdre38.haven.cardstudio.ui.screens.CardEditorScreen
import xyz.ssfdre38.haven.cardstudio.ui.screens.ExportDeployScreen
import xyz.ssfdre38.haven.cardstudio.ui.screens.SettingsScreen

class MainActivity : ComponentActivity() {

    private val viewModel: CardStudioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPrefs = getSharedPreferences("card_studio_prefs", Context.MODE_PRIVATE)

        setContent {
            var serverUrl by remember { mutableStateOf(sharedPrefs.getString("server_url", "http://100.115.68.106:18799") ?: "http://100.115.68.106:18799") }
            var token by remember { mutableStateOf(sharedPrefs.getString("auth_token", "") ?: "") }

            var selectedNavIndex by remember { mutableIntStateOf(0) }
            val snackbarHostState = remember { SnackbarHostState() }
            val statusMessage by viewModel.statusMessage.collectAsState()

            LaunchedEffect(statusMessage) {
                statusMessage?.let {
                    snackbarHostState.showSnackbar(it)
                    viewModel.clearStatus()
                }
            }

            HavenCardStudioTheme {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        NavigationBar(
                            containerColor = HavenSurfaceDark,
                            contentColor = HavenPurplePrimary
                        ) {
                            val items = listOf(
                                Triple(0, "Card Studio", Icons.Default.Edit),
                                Triple(1, "Export & Deploy", Icons.Default.Publish),
                                Triple(2, "Settings", Icons.Default.Settings)
                            )
                            items.forEach { (index, label, icon) ->
                                NavigationBarItem(
                                    selected = selectedNavIndex == index,
                                    onClick = { selectedNavIndex = index },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = HavenPurplePrimary,
                                        selectedTextColor = HavenPurplePrimary,
                                        indicatorColor = HavenSurfaceVariantDark,
                                        unselectedIconColor = HavenTextSecondary,
                                        unselectedTextColor = HavenTextSecondary
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(HavenDarkBackground)
                    ) {
                        when (selectedNavIndex) {
                            0 -> CardEditorScreen(viewModel, serverUrl, token)
                            1 -> ExportDeployScreen(viewModel, serverUrl, token)
                            2 -> SettingsScreen(
                                serverUrl = serverUrl,
                                onServerUrlChange = { newUrl ->
                                    serverUrl = newUrl
                                    sharedPrefs.edit().putString("server_url", newUrl).apply()
                                },
                                token = token,
                                onTokenChange = { newToken ->
                                    token = newToken
                                    sharedPrefs.edit().putString("auth_token", newToken).apply()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
