package com.example.hapolydash

import android.app.Activity
import android.appwidget.AppWidgetManager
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
    val activity = context as? ComponentActivity
    val appWidgetId = activity?.intent?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID) ?: AppWidgetManager.INVALID_APPWIDGET_ID

    val prefs = remember { HaPreferences(context, appWidgetId) }
    val scope = rememberCoroutineScope()

    var serverUrl by remember { mutableStateOf(prefs.serverUrl) }
    var token by remember { mutableStateOf(prefs.token) }
    var layoutMode by remember { mutableStateOf(prefs.layoutMode) }

    var cameraEntity by remember { mutableStateOf(prefs.cameraEntity) }

    // Sensors 1-6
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

    var s4Entity by remember { mutableStateOf(prefs.sensor4Entity) }
    var s4Name by remember { mutableStateOf(prefs.sensor4Name) }
    var s4Unit by remember { mutableStateOf(prefs.sensor4Unit) }
    var s4Icon by remember { mutableStateOf(prefs.sensor4Icon) }
    var s4Min by remember { mutableStateOf(prefs.sensor4Min.toString()) }
    var s4Max by remember { mutableStateOf(prefs.sensor4Max.toString()) }

    var s5Entity by remember { mutableStateOf(prefs.sensor5Entity) }
    var s5Name by remember { mutableStateOf(prefs.sensor5Name) }
    var s5Unit by remember { mutableStateOf(prefs.sensor5Unit) }
    var s5Icon by remember { mutableStateOf(prefs.sensor5Icon) }
    var s5Min by remember { mutableStateOf(prefs.sensor5Min.toString()) }
    var s5Max by remember { mutableStateOf(prefs.sensor5Max.toString()) }

    var s6Entity by remember { mutableStateOf(prefs.sensor6Entity) }
    var s6Name by remember { mutableStateOf(prefs.sensor6Name) }
    var s6Unit by remember { mutableStateOf(prefs.sensor6Unit) }
    var s6Icon by remember { mutableStateOf(prefs.sensor6Icon) }
    var s6Min by remember { mutableStateOf(prefs.sensor6Min.toString()) }
    var s6Max by remember { mutableStateOf(prefs.sensor6Max.toString()) }

    // Buttons 1-8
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

    var b5Entity by remember { mutableStateOf(prefs.button5Entity) }
    var b5Name by remember { mutableStateOf(prefs.button5Name) }
    var b5Icon by remember { mutableStateOf(prefs.button5Icon) }
    var b5Hold by remember { mutableStateOf(prefs.button5Hold) }

    var b6Entity by remember { mutableStateOf(prefs.button6Entity) }
    var b6Name by remember { mutableStateOf(prefs.button6Name) }
    var b6Icon by remember { mutableStateOf(prefs.button6Icon) }
    var b6Hold by remember { mutableStateOf(prefs.button6Hold) }

    var b7Entity by remember { mutableStateOf(prefs.button7Entity) }
    var b7Name by remember { mutableStateOf(prefs.button7Name) }
    var b7Icon by remember { mutableStateOf(prefs.button7Icon) }
    var b7Hold by remember { mutableStateOf(prefs.button7Hold) }

    var b8Entity by remember { mutableStateOf(prefs.button8Entity) }
    var b8Name by remember { mutableStateOf(prefs.button8Name) }
    var b8Icon by remember { mutableStateOf(prefs.button8Icon) }
    var b8Hold by remember { mutableStateOf(prefs.button8Hold) }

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
                    layoutMode = prefs.layoutMode
                    cameraEntity = prefs.cameraEntity

                    s1Entity = prefs.sensor1Entity; s1Name = prefs.sensor1Name; s1Unit = prefs.sensor1Unit; s1Icon = prefs.sensor1Icon; s1Min = prefs.sensor1Min.toString(); s1Max = prefs.sensor1Max.toString()
                    s2Entity = prefs.sensor2Entity; s2Name = prefs.sensor2Name; s2Unit = prefs.sensor2Unit; s2Icon = prefs.sensor2Icon; s2Min = prefs.sensor2Min.toString(); s2Max = prefs.sensor2Max.toString()
                    s3Entity = prefs.sensor3Entity; s3Name = prefs.sensor3Name; s3Unit = prefs.sensor3Unit; s3Icon = prefs.sensor3Icon; s3Min = prefs.sensor3Min.toString(); s3Max = prefs.sensor3Max.toString()
                    s4Entity = prefs.sensor4Entity; s4Name = prefs.sensor4Name; s4Unit = prefs.sensor4Unit; s4Icon = prefs.sensor4Icon; s4Min = prefs.sensor4Min.toString(); s4Max = prefs.sensor4Max.toString()
                    s5Entity = prefs.sensor5Entity; s5Name = prefs.sensor5Name; s5Unit = prefs.sensor5Unit; s5Icon = prefs.sensor5Icon; s5Min = prefs.sensor5Min.toString(); s5Max = prefs.sensor5Max.toString()
                    s6Entity = prefs.sensor6Entity; s6Name = prefs.sensor6Name; s6Unit = prefs.sensor6Unit; s6Icon = prefs.sensor6Icon; s6Min = prefs.sensor6Min.toString(); s6Max = prefs.sensor6Max.toString()

                    b1Entity = prefs.button1Entity; b1Name = prefs.button1Name; b1Icon = prefs.button1Icon; b1Hold = prefs.button1Hold
                    b2Entity = prefs.button2Entity; b2Name = prefs.button2Name; b2Icon = prefs.button2Icon; b2Hold = prefs.button2Hold
                    b3Entity = prefs.button3Entity; b3Name = prefs.button3Name; b3Icon = prefs.button3Icon; b3Hold = prefs.button3Hold
                    b4Entity = prefs.button4Entity; b4Name = prefs.button4Name; b4Icon = prefs.button4Icon; b4Hold = prefs.button4Hold
                    b5Entity = prefs.button5Entity; b5Name = prefs.button5Name; b5Icon = prefs.button5Icon; b5Hold = prefs.button5Hold
                    b6Entity = prefs.button6Entity; b6Name = prefs.button6Name; b6Icon = prefs.button6Icon; b6Hold = prefs.button6Hold
                    b7Entity = prefs.button7Entity; b7Name = prefs.button7Name; b7Icon = prefs.button7Icon; b7Hold = prefs.button7Hold
                    b8Entity = prefs.button8Entity; b8Name = prefs.button8Name; b8Icon = prefs.button8Icon; b8Hold = prefs.button8Hold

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

        // 2. LAYOUT PRESET SELECTOR
        SectionCard(title = "📐 Preset di Layout") {
            Column {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { layoutMode = "classic" },
                        modifier = Modifier.weight(1f),
                        enabled = layoutMode != "classic"
                    ) {
                        Text("Classic", fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Button(
                        onClick = { layoutMode = "controls_only" },
                        modifier = Modifier.weight(1f),
                        enabled = layoutMode != "controls_only"
                    ) {
                        Text("8-Buttons", fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Button(
                        onClick = { layoutMode = "sensors_controls" },
                        modifier = Modifier.weight(1f),
                        enabled = layoutMode != "sensors_controls"
                    ) {
                        Text("6-Sensors", fontSize = 11.sp)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when (layoutMode) {
                        "controls_only" -> "💡 Modalità Controls Only: Griglia 8 pulsanti (senza fotocamera e sensori)."
                        "sensors_controls" -> "💡 Modalità Sensors & Controls: 6 sensori in alto e 4 pulsanti in basso."
                        else -> "💡 Modalità Classic: Fotocamera, 3 sensori e 4 pulsanti."
                    },
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. CAMERA SECTION (Only for classic)
        if (layoutMode == "classic") {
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
        }

        // 4. SENSORS SECTION (Classic = 3 sensors, Sensors & Controls = 6 sensors)
        if (layoutMode == "classic" || layoutMode == "sensors_controls") {
            SectionCard(title = if (layoutMode == "sensors_controls") "⚡ 6 Sensori" else "⚡ 3 Sensori") {
                SensorInputRowWithUnit("Sensore 1", s1Name, { s1Name = it }, s1Entity, { s1Entity = it }, s1Unit, { s1Unit = it }, s1Icon, { s1Icon = it }, s1Min, { s1Min = it }, s1Max, { s1Max = it })
                Spacer(modifier = Modifier.height(12.dp))
                SensorInputRowWithUnit("Sensore 2", s2Name, { s2Name = it }, s2Entity, { s2Entity = it }, s2Unit, { s2Unit = it }, s2Icon, { s2Icon = it }, s2Min, { s2Min = it }, s2Max, { s2Max = it })
                Spacer(modifier = Modifier.height(12.dp))
                SensorInputRowWithUnit("Sensore 3", s3Name, { s3Name = it }, s3Entity, { s3Entity = it }, s3Unit, { s3Unit = it }, s3Icon, { s3Icon = it }, s3Min, { s3Min = it }, s3Max, { s3Max = it })

                if (layoutMode == "sensors_controls") {
                    Spacer(modifier = Modifier.height(12.dp))
                    SensorInputRowWithUnit("Sensore 4", s4Name, { s4Name = it }, s4Entity, { s4Entity = it }, s4Unit, { s4Unit = it }, s4Icon, { s4Icon = it }, s4Min, { s4Min = it }, s4Max, { s4Max = it })
                    Spacer(modifier = Modifier.height(12.dp))
                    SensorInputRowWithUnit("Sensore 5", s5Name, { s5Name = it }, s5Entity, { s5Entity = it }, s5Unit, { s5Unit = it }, s5Icon, { s5Icon = it }, s5Min, { s5Min = it }, s5Max, { s5Max = it })
                    Spacer(modifier = Modifier.height(12.dp))
                    SensorInputRowWithUnit("Sensore 6", s6Name, { s6Name = it }, s6Entity, { s6Entity = it }, s6Unit, { s6Unit = it }, s6Icon, { s6Icon = it }, s6Min, { s6Min = it }, s6Max, { s6Max = it })
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // 5. BUTTONS SECTION (Classic/Sensors & Controls = 4 buttons, Controls Only = 8 buttons)
        SectionCard(title = if (layoutMode == "controls_only") "🔘 8 Pulsanti di Comando" else "🔘 4 Pulsanti di Comando") {
            SensorInputRow("Pulsante 1", b1Name, { b1Name = it }, b1Entity, { b1Entity = it }, b1Icon, { b1Icon = it }, b1Hold) { b1Hold = it }
            Spacer(modifier = Modifier.height(12.dp))
            SensorInputRow("Pulsante 2", b2Name, { b2Name = it }, b2Entity, { b2Entity = it }, b2Icon, { b2Icon = it }, b2Hold) { b2Hold = it }
            Spacer(modifier = Modifier.height(12.dp))
            SensorInputRow("Pulsante 3", b3Name, { b3Name = it }, b3Entity, { b3Entity = it }, b3Icon, { b3Icon = it }, b3Hold) { b3Hold = it }
            Spacer(modifier = Modifier.height(12.dp))
            SensorInputRow("Pulsante 4", b4Name, { b4Name = it }, b4Entity, { b4Entity = it }, b4Icon, { b4Icon = it }, b4Hold) { b4Hold = it }

            if (layoutMode == "controls_only") {
                Spacer(modifier = Modifier.height(12.dp))
                SensorInputRow("Pulsante 5", b5Name, { b5Name = it }, b5Entity, { b5Entity = it }, b5Icon, { b5Icon = it }, b5Hold) { b5Hold = it }
                Spacer(modifier = Modifier.height(12.dp))
                SensorInputRow("Pulsante 6", b6Name, { b6Name = it }, b6Entity, { b6Entity = it }, b6Icon, { b6Icon = it }, b6Hold) { b6Hold = it }
                Spacer(modifier = Modifier.height(12.dp))
                SensorInputRow("Pulsante 7", b7Name, { b7Name = it }, b7Entity, { b7Entity = it }, b7Icon, { b7Icon = it }, b7Hold) { b7Hold = it }
                Spacer(modifier = Modifier.height(12.dp))
                SensorInputRow("Pulsante 8", b8Name, { b8Name = it }, b8Entity, { b8Entity = it }, b8Icon, { b8Icon = it }, b8Hold) { b8Hold = it }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 6. BACKUP & RESTORE SECTION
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

                    // Save preferences for this widget instance
                    val widgetPrefs = HaPreferences(context, appWidgetId)
                    widgetPrefs.serverUrl = serverUrl
                    widgetPrefs.token = token
                    widgetPrefs.layoutMode = layoutMode
                    widgetPrefs.cameraEntity = cameraEntity

                    widgetPrefs.sensor1Entity = s1Entity; widgetPrefs.sensor1Name = s1Name; widgetPrefs.sensor1Unit = s1Unit; widgetPrefs.sensor1Icon = s1Icon; widgetPrefs.sensor1Min = s1Min.toFloatOrNull() ?: 0f; widgetPrefs.sensor1Max = s1Max.toFloatOrNull() ?: 3000f
                    widgetPrefs.sensor2Entity = s2Entity; widgetPrefs.sensor2Name = s2Name; widgetPrefs.sensor2Unit = s2Unit; widgetPrefs.sensor2Icon = s2Icon; widgetPrefs.sensor2Min = s2Min.toFloatOrNull() ?: 0f; widgetPrefs.sensor2Max = s2Max.toFloatOrNull() ?: 3000f
                    widgetPrefs.sensor3Entity = s3Entity; widgetPrefs.sensor3Name = s3Name; widgetPrefs.sensor3Unit = s3Unit; widgetPrefs.sensor3Icon = s3Icon; widgetPrefs.sensor3Min = s3Min.toFloatOrNull() ?: 48f; widgetPrefs.sensor3Max = s3Max.toFloatOrNull() ?: 56f
                    widgetPrefs.sensor4Entity = s4Entity; widgetPrefs.sensor4Name = s4Name; widgetPrefs.sensor4Unit = s4Unit; widgetPrefs.sensor4Icon = s4Icon; widgetPrefs.sensor4Min = s4Min.toFloatOrNull() ?: 0f; widgetPrefs.sensor4Max = s4Max.toFloatOrNull() ?: 50f
                    widgetPrefs.sensor5Entity = s5Entity; widgetPrefs.sensor5Name = s5Name; widgetPrefs.sensor5Unit = s5Unit; widgetPrefs.sensor5Icon = s5Icon; widgetPrefs.sensor5Min = s5Min.toFloatOrNull() ?: 0f; widgetPrefs.sensor5Max = s5Max.toFloatOrNull() ?: 100f
                    widgetPrefs.sensor6Entity = s6Entity; widgetPrefs.sensor6Name = s6Name; widgetPrefs.sensor6Unit = s6Unit; widgetPrefs.sensor6Icon = s6Icon; widgetPrefs.sensor6Min = s6Min.toFloatOrNull() ?: 0f; widgetPrefs.sensor6Max = s6Max.toFloatOrNull() ?: 3000f

                    widgetPrefs.button1Entity = b1Entity; widgetPrefs.button1Name = b1Name; widgetPrefs.button1Icon = b1Icon; widgetPrefs.button1Hold = b1Hold
                    widgetPrefs.button2Entity = b2Entity; widgetPrefs.button2Name = b2Name; widgetPrefs.button2Icon = b2Icon; widgetPrefs.button2Hold = b2Hold
                    widgetPrefs.button3Entity = b3Entity; widgetPrefs.button3Name = b3Name; widgetPrefs.button3Icon = b3Icon; widgetPrefs.button3Hold = b3Hold
                    widgetPrefs.button4Entity = b4Entity; widgetPrefs.button4Name = b4Name; widgetPrefs.button4Icon = b4Icon; widgetPrefs.button4Hold = b4Hold
                    widgetPrefs.button5Entity = b5Entity; widgetPrefs.button5Name = b5Name; widgetPrefs.button5Icon = b5Icon; widgetPrefs.button5Hold = b5Hold
                    widgetPrefs.button6Entity = b6Entity; widgetPrefs.button6Name = b6Name; widgetPrefs.button6Icon = b6Icon; widgetPrefs.button6Hold = b6Hold
                    widgetPrefs.button7Entity = b7Entity; widgetPrefs.button7Name = b7Name; widgetPrefs.button7Icon = b7Icon; widgetPrefs.button7Hold = b7Hold
                    widgetPrefs.button8Entity = b8Entity; widgetPrefs.button8Name = b8Name; widgetPrefs.button8Icon = b8Icon; widgetPrefs.button8Hold = b8Hold

                    val api = HomeAssistantApi(widgetPrefs, context)
                    val result = api.testConnectionDetails()
                    isTesting = false

                    when (result) {
                        is ConnectionResult.Success -> {
                            Toast.makeText(context, "Connessione riuscita! Impostazioni salvate.", Toast.LENGTH_LONG).show()
                            if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                                val resultValue = Intent().apply {
                                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                                }
                                activity?.setResult(Activity.RESULT_OK, resultValue)
                            }
                            HaCompositeWidget().updateAll(context)
                            activity?.finish()
                        }
                        is ConnectionResult.Timeout -> {
                            if (result.suggestedUrl != null) {
                                serverUrl = result.suggestedUrl
                                widgetPrefs.serverUrl = result.suggestedUrl
                                Toast.makeText(context, "Trovato Home Assistant su ${result.suggestedUrl}! URL aggiornato.", Toast.LENGTH_LONG).show()
                                HaCompositeWidget().updateAll(context)
                            } else {
                                Toast.makeText(context, "Timeout di connessione a ${result.url}.", Toast.LENGTH_LONG).show()
                            }
                        }
                        is ConnectionResult.Unauthorized -> {
                            Toast.makeText(context, "Errore 401: Token non autorizzato.", Toast.LENGTH_LONG).show()
                        }
                        is ConnectionResult.Error -> {
                            if (result.suggestedUrl != null) {
                                serverUrl = result.suggestedUrl
                                widgetPrefs.serverUrl = result.suggestedUrl
                                Toast.makeText(context, "Trovato Home Assistant su ${result.suggestedUrl}! URL aggiornato.", Toast.LENGTH_LONG).show()
                                HaCompositeWidget().updateAll(context)
                            } else {
                                Toast.makeText(context, "Errore connessione: ${result.message}", Toast.LENGTH_LONG).show()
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
            Text(text = "Conferma di sicurezza (Doppio tocco)", fontSize = 11.sp)
        }
    }
}
