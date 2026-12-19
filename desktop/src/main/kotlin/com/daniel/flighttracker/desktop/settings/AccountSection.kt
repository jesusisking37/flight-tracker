package com.daniel.flighttracker.desktop.settings

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.daniel.flighttracker.data.OpenSkyClient
import com.daniel.flighttracker.data.Settings
import kotlinx.coroutines.launch

@Composable
internal fun AccountSection(settings: Settings, onChange: (Settings) -> Unit) {
    SettingsGroup("OpenSky account") {
        SectionHeader("Free OpenSky account (optional)")
        HelperText(
            "Paste the Client ID and Secret from your credentials.json " +
                "(Account → API clients on opensky-network.org) to get 10x more daily updates. " +
                "Leave empty to stay anonymous.",
            Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = settings.clientId,
            onValueChange = { onChange(settings.copy(clientId = it.trim())) },
            label = { Text("Client ID") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Gap(8.dp)
        OutlinedTextField(
            value = settings.clientSecret,
            onValueChange = { onChange(settings.copy(clientSecret = it.trim())) },
            label = { Text("Client Secret") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        Gap(12.dp)
        TestConnectionButton(settings.clientId, settings.clientSecret)
    }
}

@Composable
private fun TestConnectionButton(clientId: String, clientSecret: String) {
    val scope = rememberCoroutineScope()
    var testing by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }

    OutlinedButton(
        onClick = {
            testing = true
            result = null
            scope.launch {
                result = OpenSkyClient(clientId, clientSecret).testConnection()
                testing = false
            }
        },
        enabled = !testing,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (testing) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
            Text("Testing…")
        } else {
            Text("Test connection")
        }
    }

    result?.let {
        Text(
            text = it,
            style = MaterialTheme.typography.bodySmall,
            color = if (it.startsWith("Connected")) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
