package com.example.hapolydash

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.updateAll
import com.example.hapolydash.data.ConnectionResult
import com.example.hapolydash.data.HaPreferences
import com.example.hapolydash.data.HomeAssistantApi
import com.example.hapolydash.ui.theme.HaPolydashTheme
import com.example.hapolydash.widget.HaCompositeWidget
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HaPolydashTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ConfigurationScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun ConfigurationScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember { HaPreferences(context) }
    val scope = rememberCoroutineScope()

    var serverUrl by remember { mutableStateOf(prefs.serverUrl) }
    var token by remember { mutableStateOf(prefs.token) }

    var cameraEntity by remember { mutableStateOf(prefs.cameraEntity) }

    var s1Entity by remember { mutableStateOf(prefs.sensor1Entity) }
    var s1Name by remember { mutableStateOf(prefs.sensor1Name) }
    var s1Unit by remember { mutableStateOf(prefs.sensor1Unit) }
    var s1Icon by remember { mutableStateOf(prefs.sensor1Icon) }
    var s1Min by remember { mutableStateOf(prefs.sensor1Min.toString()) }
    var s1Max by remember { mutableStateOf(prefs.sensor1Max.toString()) }

    var s2Entity by remember { mutableStateOf(prefs.sensor2Entity) }
    var s2Name by remember { mutableStateOf(prefs.sensor2Name) }
    var s2Unit by remember { mutableStateOf(prefs.sensor2Unit) }
    var s2Icon by remember { mutableStateOf(prefs.sensor2Icon) }
    var s2Min by remember { mutableStateOf(prefs.sensor2Min.toString()) }
    var s2Max by remember { mutableStateOf(prefs.sensor2Max.toString()) }

    var s3Entity by remember { mutableStateOf(prefs.sensor3Entity) }
    var s3Name by remember { mutableStateOf(prefs.sensor3Name) }
    var s3Unit by remember { mutableStateOf(prefs.sensor3Unit) }
    var s3Icon by remember { mutableStateOf(prefs.sensor3Icon) }
    var s3Min by remember { mutableStateOf(prefs.sensor3Min.toString()) }
    var s3Max by remember { mutableStateOf(prefs.sensor3Max.toString()) }

    var b1Entity by remember { mutableStateOf(prefs.button1Entity) }
    var b1Name by remember { mutableStateOf(prefs.button1Name) }
    var b1Icon by remember { mutableStateOf(prefs.button1Icon) }
    var b1Hold by remember { mutableStateOf(prefs.button1Hold) }

    var b2Entity by remember { mutableStateOf(prefs.button2Entity) }
    var b2Name by remember { mutableStateOf(prefs.button2Name) }
    var b2Icon by remember { mutableStateOf(prefs.button2Icon) }
    var b2Hold by remember { mutableStateOf(prefs.button2Hold) }

    var b3Entity by remember { mutableStateOf(prefs.button3Entity) }
    var b3Name by remember { mutableStateOf(prefs.button3Name) }
    var b3Icon by remember { mutableStateOf(prefs.button3Icon) }
    var b3Hold by remember { mutableStateOf(prefs.button3Hold) }

    var b4Entity by remember { mutableStateOf(prefs.button4Entity) }
    var b4Name by remember { mutableStateOf(prefs.button4Name) }
    var b4Icon by remember { mutableStateOf(prefs.button4Icon) }
    var b4Hold by remember { mutableStateOf(prefs.button4Hold) }

    var isTesting by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        uri?.let {
            try {
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    val jsonStr = prefs.exportToJson()
                    outputStream.write(jsonStr.toByteArray())
                }
                Toast.makeText(context, "Configurazione esportata con successo!", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Errore esportazione: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val jsonStr = context.contentResolver.openInputStream(uri)?.bufferedReader().use { it?.readText() }
                if (jsonStr != null) {
                    prefs.importFromJson(jsonStr)
                    serverUrl = prefs.serverUrl
                    token = prefs.token
                    cameraEntity = prefs.cameraEntity
                    s1Entity = prefs.sensor1Entity; s1Name = prefs.sensor1Name; s1Unit = prefs.sensor1Unit; s1Icon = prefs.sensor1Icon; s1Min = prefs.sensor1Min.toString(); s1Max = prefs.sensor1Max.toString()
                    s2Entity = prefs.sensor2Entity; s2Name = prefs.sensor2Name; s2Unit = prefs.sensor2Unit; s2Icon = prefs.sensor2Icon; s2Min = prefs.sensor2Min.toString(); s2Max = prefs.sensor2Max.toString()
                    s3Entity = prefs.sensor3Entity; s3Name = prefs.sensor3Name; s3Unit = prefs.sensor3Unit; s3Icon = prefs.sensor3Icon; s3Min = prefs.sensor3Min.toString(); s3Max = prefs.sensor3Max.toString()
                    b1Entity = prefs.button1Entity; b1Name = prefs.button1Name; b1Icon = prefs.button1Icon; b1Hold = prefs.button1Hold
                    b2Entity = prefs.button2Entity; b2Name = prefs.button2Name; b2Icon = prefs.button2Icon; b2Hold = prefs.button2Hold
                    b3Entity = prefs.button3Entity; b3Name = prefs.button3Name; b3Icon = prefs.button3Icon; b3Hold = prefs.button3Hold
                    b4Entity = prefs.button4Entity; b4Name = prefs.button4Name; b4Icon = prefs.button4Icon; b4Hold = prefs.button4Hold

                    Toast.makeText(context, "Configurazione importata con successo!", Toast.LENGTH_LONG).show()
                    scope.launch {
                        HaCompositeWidget().updateAll(context)
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Errore importazione: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "🏠 Home Assistant Widget Config",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 1. CREDENTIALS CARD
        SectionCard(title = "Connessione Home Assistant") {
            OutlinedTextField(
                value = serverUrl,
                onValueChange = { serverUrl = it },
                label = { Text("URL Server (es. http://192.168.1.100:8123)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "💡 Per WireGuard / LAN: Inserisci l'IP e la porta del server.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.outline
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = token,
                onValueChange = { token = it },
                label = { Text("Long-Lived Access Token") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    try {
                        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                            data = Uri.parse("package:${context.packageName}")
                        }
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("⚡ Disattiva Risparmio Energetico (Consigliato per Samsung)", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 2. CAMERA SECTION
        SectionCard(title = "📷 Fotocamera Live / Snapshot") {
            OutlinedTextField(
                value = cameraEntity,
                onValueChange = { cameraEntity = it },
                label = { Text("Entity ID Fotocamera (es. camera.ingresso)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. SENSORS SECTION
        SectionCard(title = "⚡ 3 Sensori (Volt, Watt, Temp, ecc.)") {
            SensorInputRowWithUnit(
                label = "Sensore 1",
                name = s1Name,
                onNameChange = { s1Name = it },
                entity = s1Entity,
                onEntityChange = { s1Entity = it },
                unit = s1Unit,
                onUnitChange = { s1Unit = it },
                icon = s1Icon,
                onIconChange = { s1Icon = it },
                minVal = s1Min,
                onMinChange = { s1Min = it },
                maxVal = s1Max,
                onMaxChange = { s1Max = it }
            )
            Spacer(modifier = Modifier.height(12.dp))
            SensorInputRowWithUnit(
                label = "Sensore 2",
                name = s2Name,
                onNameChange = { s2Name = it },
                entity = s2Entity,
                onEntityChange = { s2Entity = it },
                unit = s2Unit,
                onUnitChange = { s2Unit = it },
                icon = s2Icon,
                onIconChange = { s2Icon = it },
                minVal = s2Min,
                onMinChange = { s2Min = it },
                maxVal = s2Max,
                onMaxChange = { s2Max = it }
            )
            Spacer(modifier = Modifier.height(12.dp))
            SensorInputRowWithUnit(
                label = "Sensore 3",
                name = s3Name,
                onNameChange = { s3Name = it },
                entity = s3Entity,
                onEntityChange = { s3Entity = it },
                unit = s3Unit,
                onUnitChange = { s3Unit = it },
                icon = s3Icon,
                onIconChange = { s3Icon = it },
                minVal = s3Min,
                onMinChange = { s3Min = it },
                maxVal = s3Max,
                onMaxChange = { s3Max = it }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 4. BUTTONS SECTION
        SectionCard(title = "🔘 4 Pulsanti di Comando") {
            SensorInputRow(
                label = "Pulsante 1",
                name = b1Name,
                onNameChange = { b1Name = it },
                entity = b1Entity,
                onEntityChange = { b1Entity = it },
                icon = b1Icon,
                onIconChange = { b1Icon = it },
                isHold = b1Hold,
                onHoldChange = { b1Hold = it }
            )
            Spacer(modifier = Modifier.height(12.dp))
            SensorInputRow(
                label = "Pulsante 2",
                name = b2Name,
                onNameChange = { b2Name = it },
                entity = b2Entity,
                onEntityChange = { b2Entity = it },
                icon = b2Icon,
                onIconChange = { b2Icon = it },
                isHold = b2Hold,
                onHoldChange = { b2Hold = it }
            )
            Spacer(modifier = Modifier.height(12.dp))
            SensorInputRow(
                label = "Pulsante 3",
                name = b3Name,
                onNameChange = { b3Name = it },
                entity = b3Entity,
                onEntityChange = { b3Entity = it },
                icon = b3Icon,
                onIconChange = { b3Icon = it },
                isHold = b3Hold,
                onHoldChange = { b3Hold = it }
            )
            Spacer(modifier = Modifier.height(12.dp))
            SensorInputRow(
                label = "Pulsante 4",
                name = b4Name,
                onNameChange = { b4Name = it },
                entity = b4Entity,
                onEntityChange = { b4Entity = it },
                icon = b4Icon,
                onIconChange = { b4Icon = it },
                isHold = b4Hold,
                onHoldChange = { b4Hold = it }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 5. BACKUP & RESTORE SECTION
        SectionCard(title = "📂 Backup & Ripristino Configurazione") {
            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        exportLauncher.launch("hapolydash_config.json")
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("📤 Esporta JSON", fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        importLauncher.launch(arrayOf("application/json", "*/*"))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("📥 Importa JSON", fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ACTIONS
        Button(
            onClick = {
                scope.launch {
                    isTesting = true

                    // Save preferences
                    prefs.serverUrl = serverUrl
                    prefs.token = token
                    prefs.cameraEntity = cameraEntity

                    prefs.sensor1Entity = s1Entity
                    prefs.sensor1Name = s1Name
                    prefs.sensor1Unit = s1Unit
                    prefs.sensor1Icon = s1Icon
                    prefs.sensor1Min = s1Min.toFloatOrNull() ?: 0f
                    prefs.sensor1Max = s1Max.toFloatOrNull() ?: 3000f

                    prefs.sensor2Entity = s2Entity
                    prefs.sensor2Name = s2Name
                    prefs.sensor2Unit = s2Unit
                    prefs.sensor2Icon = s2Icon
                    prefs.sensor2Min = s2Min.toFloatOrNull() ?: 0f
                    prefs.sensor2Max = s2Max.toFloatOrNull() ?: 3000f

                    prefs.sensor3Entity = s3Entity
                    prefs.sensor3Name = s3Name
                    prefs.sensor3Unit = s3Unit
                    prefs.sensor3Icon = s3Icon
                    prefs.sensor3Min = s3Min.toFloatOrNull() ?: 48f
                    prefs.sensor3Max = s3Max.toFloatOrNull() ?: 56f

                    prefs.button1Entity = b1Entity
                    prefs.button1Name = b1Name
                    prefs.button1Icon = b1Icon
                    prefs.button1Hold = b1Hold

                    prefs.button2Entity = b2Entity
                    prefs.button2Name = b2Name
                    prefs.button2Icon = b2Icon
                    prefs.button2Hold = b2Hold

                    prefs.button3Entity = b3Entity
                    prefs.button3Name = b3Name
                    prefs.button3Icon = b3Icon
                    prefs.button3Hold = b3Hold

                    prefs.button4Entity = b4Entity
                    prefs.button4Name = b4Name
                    prefs.button4Icon = b4Icon
                    prefs.button4Hold = b4Hold

                    val api = HomeAssistantApi(prefs, context)
                    val result = api.testConnectionDetails()
                    isTesting = false

                    when (result) {
                        is ConnectionResult.Success -> {
                            Toast.makeText(context, "Connessione riuscita! Impostazioni salvate.", Toast.LENGTH_LONG).show()
                            HaCompositeWidget().updateAll(context)
                        }
                        is ConnectionResult.Timeout -> {
                            if (result.suggestedUrl != null) {
                                serverUrl = result.suggestedUrl
                                prefs.serverUrl = result.suggestedUrl
                                Toast.makeText(
                                    context,
                                    "Trovato Home Assistant su ${result.suggestedUrl}! URL aggiornato.",
                                    Toast.LENGTH_LONG
                                ).show()
                                HaCompositeWidget().updateAll(context)
                            } else {
                                Toast.makeText(
                                    context,
                                    "Timeout di connessione a ${result.url}. Nessuna porta aperta trovata sull'host.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                        is ConnectionResult.Unauthorized -> {
                            Toast.makeText(
                                context,
                                "Errore 401: Token non autorizzato o non valido.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        is ConnectionResult.Error -> {
                            if (result.suggestedUrl != null) {
                                serverUrl = result.suggestedUrl
                                prefs.serverUrl = result.suggestedUrl
                                Toast.makeText(
                                    context,
                                    "Trovato Home Assistant su ${result.suggestedUrl}! URL aggiornato.",
                                    Toast.LENGTH_LONG
                                ).show()
                                HaCompositeWidget().updateAll(context)
                            } else {
                                Toast.makeText(
                                    context,
                                    "Errore connessione: ${result.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isTesting
        ) {
            Text(if (isTesting) "Verifica in corso..." else "💾 Salva e Verifica Connessione")
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
fun SensorInputRowWithUnit(
    label: String,
    name: String,
    onNameChange: (String) -> Unit,
    entity: String,
    onEntityChange: (String) -> Unit,
    unit: String,
    onUnitChange: (String) -> Unit,
    icon: String,
    onIconChange: (String) -> Unit,
    minVal: String,
    onMinChange: (String) -> Unit,
    maxVal: String,
    onMaxChange: (String) -> Unit
) {
    Column {
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Nome") },
                modifier = Modifier.weight(0.25f),
                singleLine = true
            )
            Spacer(modifier = Modifier.width(4.dp))
            OutlinedTextField(
                value = entity,
                onValueChange = onEntityChange,
                label = { Text("Entity ID") },
                modifier = Modifier.weight(0.35f),
                singleLine = true
            )
            Spacer(modifier = Modifier.width(4.dp))
            OutlinedTextField(
                value = icon,
                onValueChange = onIconChange,
                label = { Text("MDI Icon") },
                modifier = Modifier.weight(0.25f),
                singleLine = true
            )
            Spacer(modifier = Modifier.width(4.dp))
            OutlinedTextField(
                value = unit,
                onValueChange = onUnitChange,
                label = { Text("Unità") },
                modifier = Modifier.weight(0.15f),
                singleLine = true
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = minVal,
                onValueChange = onMinChange,
                label = { Text("Valore Min (barra)") },
                modifier = Modifier.weight(0.5f),
                singleLine = true
            )
            Spacer(modifier = Modifier.width(4.dp))
            OutlinedTextField(
                value = maxVal,
                onValueChange = onMaxChange,
                label = { Text("Valore Max (barra)") },
                modifier = Modifier.weight(0.5f),
                singleLine = true
            )
        }
    }
}

@Composable
fun SensorInputRow(
    label: String,
    name: String,
    onNameChange: (String) -> Unit,
    entity: String,
    onEntityChange: (String) -> Unit,
    icon: String,
    onIconChange: (String) -> Unit,
    isHold: Boolean,
    onHoldChange: (Boolean) -> Unit
) {
    Column {
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Nome") },
                modifier = Modifier.weight(0.3f),
                singleLine = true
            )
            Spacer(modifier = Modifier.width(4.dp))
            OutlinedTextField(
                value = entity,
                onValueChange = onEntityChange,
                label = { Text("Entity ID") },
                modifier = Modifier.weight(0.45f),
                singleLine = true
            )
            Spacer(modifier = Modifier.width(4.dp))
            OutlinedTextField(
                value = icon,
                onValueChange = onIconChange,
                label = { Text("MDI Icon") },
                modifier = Modifier.weight(0.25f),
                singleLine = true
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = isHold,
                onCheckedChange = onHoldChange
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "Conferma di sicurezza (Doppio tocco anti-tocchi involontari)", fontSize = 11.sp)
        }
    }
}
