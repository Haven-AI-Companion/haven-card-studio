package xyz.ssfdre38.haven.cardstudio.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import xyz.ssfdre38.haven.cardstudio.data.network.HavenApiClient
import xyz.ssfdre38.haven.cardstudio.theme.*

@Composable
fun SettingsScreen(
    serverUrl: String,
    onServerUrlChange: (String) -> Unit,
    token: String,
    onTokenChange: (String) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var connectionStatus by remember { mutableStateOf<Boolean?>(null) }
    var isTesting by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HavenDarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Settings, contentDescription = null, tint = HavenPurplePrimary)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Studio Settings & Server Connection", color = HavenTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = HavenSurfaceDark.copy(alpha = 0.85f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, HavenBorderDark),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Haven Server Connection", color = HavenTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(12.dp))

                HavenTextField(
                    value = serverUrl,
                    onValueChange = onServerUrlChange,
                    label = "Server URL / NetBird IP",
                    placeholder = "http://100.x.y.z:18799",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                HavenTextField(
                    value = token,
                    onValueChange = onTokenChange,
                    label = "Authentication Token (JWT)",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        coroutineScope.launch {
                            isTesting = true
                            connectionStatus = HavenApiClient.checkHealth(serverUrl)
                            isTesting = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HavenPurpleDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isTesting) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White)
                    } else {
                        Text("Test Connection")
                    }
                }

                connectionStatus?.let { isOk ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isOk) Icons.Default.CheckCircle else Icons.Default.Error,
                            contentDescription = null,
                            tint = if (isOk) Color(0xFF22C55E) else Color(0xFFEF4444)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isOk) "Connected to Haven Server successfully!" else "Connection failed. Check IP & port.",
                            color = if (isOk) Color(0xFF22C55E) else Color(0xFFEF4444),
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
