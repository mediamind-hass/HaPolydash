package com.example.hapolydash.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.ButtonDefaults
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.hapolydash.MainActivity
import com.example.hapolydash.data.EntityStateResult
import com.example.hapolydash.data.HaPreferences
import com.example.hapolydash.data.HomeAssistantApi
import java.io.File

private val ON_STATES = setOf("on", "open", "unlocked", "playing", "true", "home")

class HaCompositeWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val prefs = HaPreferences(context, appWidgetId)
        val api = HomeAssistantApi(prefs, context)

        var cameraBitmap = loadCameraCache(context)

        // Sensors
        var s1Val = prefs.cachedSensor1Val
        var s2Val = prefs.cachedSensor2Val
        var s3Val = prefs.cachedSensor3Val
        var s4Val = prefs.cachedSensor4Val
        var s5Val = prefs.cachedSensor5Val
        var s6Val = prefs.cachedSensor6Val

        // Buttons
        var b1On = prefs.cachedBtn1On
        var b2On = prefs.cachedBtn2On
        var b3On = prefs.cachedBtn3On
        var b4On = prefs.cachedBtn4On
        var b5On = prefs.cachedBtn5On
        var b6On = prefs.cachedBtn6On
        var b7On = prefs.cachedBtn7On
        var b8On = prefs.cachedBtn8On

        if (prefs.isConfigured) {
            try {
                val allStatesMap = api.fetchAllStatesMap()

                if (allStatesMap.isNotEmpty()) {
                    fun getState(rawEntityId: String): EntityStateResult? {
                        if (rawEntityId.isBlank()) return null
                        val trimmed = rawEntityId.trim()
                        allStatesMap[trimmed]?.let { return it }
                        allStatesMap.entries.firstOrNull { it.key.equals(trimmed, ignoreCase = true) }?.value?.let { return it }
                        if (!trimmed.contains(".")) {
                            allStatesMap.entries.firstOrNull { it.key.endsWith(".$trimmed", ignoreCase = true) }?.value?.let { return it }
                        } else {
                            val localPart = trimmed.substringAfter(".")
                            allStatesMap.entries.firstOrNull { it.key.endsWith(".$localPart", ignoreCase = true) }?.value?.let { return it }
                        }
                        return null
                    }

                    // Sensors state
                    getState(prefs.sensor1Entity)?.let { s1Val = formatSensorVal(it.state, prefs.sensor1Unit); prefs.cachedSensor1Val = s1Val }
                    getState(prefs.sensor2Entity)?.let { s2Val = formatSensorVal(it.state, prefs.sensor2Unit); prefs.cachedSensor2Val = s2Val }
                    getState(prefs.sensor3Entity)?.let { s3Val = formatSensorVal(it.state, prefs.sensor3Unit); prefs.cachedSensor3Val = s3Val }
                    getState(prefs.sensor4Entity)?.let { s4Val = formatSensorVal(it.state, prefs.sensor4Unit); prefs.cachedSensor4Val = s4Val }
                    getState(prefs.sensor5Entity)?.let { s5Val = formatSensorVal(it.state, prefs.sensor5Unit); prefs.cachedSensor5Val = s5Val }
                    getState(prefs.sensor6Entity)?.let { s6Val = formatSensorVal(it.state, prefs.sensor6Unit); prefs.cachedSensor6Val = s6Val }

                    // Buttons state
                    fun updateBtnState(entityId: String, currentOn: Boolean, updateCache: (Boolean) -> Unit): Boolean {
                        val stateResult = getState(entityId) ?: return currentOn
                        if (!prefs.wasRecentlyToggled(entityId)) {
                            val isOn = isEntityOn(stateResult.state)
                            updateCache(isOn)
                            return isOn
                        }
                        return currentOn
                    }

                    b1On = updateBtnState(prefs.button1Entity, b1On) { prefs.cachedBtn1On = it }
                    b2On = updateBtnState(prefs.button2Entity, b2On) { prefs.cachedBtn2On = it }
                    b3On = updateBtnState(prefs.button3Entity, b3On) { prefs.cachedBtn3On = it }
                    b4On = updateBtnState(prefs.button4Entity, b4On) { prefs.cachedBtn4On = it }
                    b5On = updateBtnState(prefs.button5Entity, b5On) { prefs.cachedBtn5On = it }
                    b6On = updateBtnState(prefs.button6Entity, b6On) { prefs.cachedBtn6On = it }
                    b7On = updateBtnState(prefs.button7Entity, b7On) { prefs.cachedBtn7On = it }
                    b8On = updateBtnState(prefs.button8Entity, b8On) { prefs.cachedBtn8On = it }
                }

                if (prefs.layoutMode == "classic") {
                    cameraBitmap = try { api.fetchCameraSnapshot(prefs.cameraEntity) } catch (_: Exception) { null }
                    cameraBitmap?.let { saveCameraCache(context, it) }
                }
            } catch (_: Exception) {}

            if (cameraBitmap == null && prefs.layoutMode == "classic") {
                cameraBitmap = loadCameraCache(context)
            }
        }

        provideContent {
            WidgetContent(
                isConfigured = prefs.isConfigured,
                appWidgetId = appWidgetId,
                layoutMode = prefs.layoutMode,
                cameraBitmap = cameraBitmap,
                s1Name = prefs.sensor1Name, s1Val = s1Val, s1Icon = prefs.sensor1Icon, s1Min = prefs.sensor1Min, s1Max = prefs.sensor1Max,
                s2Name = prefs.sensor2Name, s2Val = s2Val, s2Icon = prefs.sensor2Icon, s2Min = prefs.sensor2Min, s2Max = prefs.sensor2Max,
                s3Name = prefs.sensor3Name, s3Val = s3Val, s3Icon = prefs.sensor3Icon, s3Min = prefs.sensor3Min, s3Max = prefs.sensor3Max,
                s4Name = prefs.sensor4Name, s4Val = s4Val, s4Icon = prefs.sensor4Icon, s4Min = prefs.sensor4Min, s4Max = prefs.sensor4Max,
                s5Name = prefs.sensor5Name, s5Val = s5Val, s5Icon = prefs.sensor5Icon, s5Min = prefs.sensor5Min, s5Max = prefs.sensor5Max,
                s6Name = prefs.sensor6Name, s6Val = s6Val, s6Icon = prefs.sensor6Icon, s6Min = prefs.sensor6Min, s6Max = prefs.sensor6Max,
                b1Entity = prefs.button1Entity, b1Name = prefs.button1Name, b1Icon = prefs.button1Icon, b1On = b1On,
                b2Entity = prefs.button2Entity, b2Name = prefs.button2Name, b2Icon = prefs.button2Icon, b2On = b2On,
                b3Entity = prefs.button3Entity, b3Name = prefs.button3Name, b3Icon = prefs.button3Icon, b3On = b3On,
                b4Entity = prefs.button4Entity, b4Name = prefs.button4Name, b4Icon = prefs.button4Icon, b4On = b4On,
                b5Entity = prefs.button5Entity, b5Name = prefs.button5Name, b5Icon = prefs.button5Icon, b5On = b5On,
                b6Entity = prefs.button6Entity, b6Name = prefs.button6Name, b6Icon = prefs.button6Icon, b6On = b6On,
                b7Entity = prefs.button7Entity, b7Name = prefs.button7Name, b7Icon = prefs.button7Icon, b7On = b7On,
                b8Entity = prefs.button8Entity, b8Name = prefs.button8Name, b8Icon = prefs.button8Icon, b8On = b8On
            )
        }
    }

    private fun isEntityOn(state: String?): Boolean {
        if (state == null) return false
        return ON_STATES.contains(state.trim().lowercase())
    }

    private fun formatSensorVal(raw: String?, unit: String): String {
        if (raw == null || raw == "N/A" || raw == "unavailable") return "---"
        val trimmedRaw = raw.trim()
        val trimmedUnit = unit.trim()
        if (trimmedUnit.isEmpty() || trimmedRaw.endsWith(trimmedUnit, ignoreCase = true)) return trimmedRaw
        return "$trimmedRaw $trimmedUnit"
    }

    private fun saveCameraCache(context: Context, bitmap: Bitmap) {
        try {
            val cacheFile = File(context.cacheDir, "camera_cache.jpg")
            cacheFile.outputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
        } catch (_: Exception) {}
    }

    private fun loadCameraCache(context: Context): Bitmap? {
        return try {
            val cacheFile = File(context.cacheDir, "camera_cache.jpg")
            if (cacheFile.exists()) BitmapFactory.decodeFile(cacheFile.absolutePath) else null
        } catch (_: Exception) { null }
    }

    @Composable
    private fun WidgetContent(
        isConfigured: Boolean,
        appWidgetId: Int,
        layoutMode: String,
        cameraBitmap: Bitmap?,
        s1Name: String, s1Val: String, s1Icon: String, s1Min: Float, s1Max: Float,
        s2Name: String, s2Val: String, s2Icon: String, s2Min: Float, s2Max: Float,
        s3Name: String, s3Val: String, s3Icon: String, s3Min: Float, s3Max: Float,
        s4Name: String, s4Val: String, s4Icon: String, s4Min: Float, s4Max: Float,
        s5Name: String, s5Val: String, s5Icon: String, s5Min: Float, s5Max: Float,
        s6Name: String, s6Val: String, s6Icon: String, s6Min: Float, s6Max: Float,
        b1Entity: String, b1Name: String, b1Icon: String, b1On: Boolean,
        b2Entity: String, b2Name: String, b2Icon: String, b2On: Boolean,
        b3Entity: String, b3Name: String, b3Icon: String, b3On: Boolean,
        b4Entity: String, b4Name: String, b4Icon: String, b4On: Boolean,
        b5Entity: String, b5Name: String, b5Icon: String, b5On: Boolean,
        b6Entity: String, b6Name: String, b6Icon: String, b6On: Boolean,
        b7Entity: String, b7Name: String, b7Icon: String, b7On: Boolean,
        b8Entity: String, b8Name: String, b8Icon: String, b8On: Boolean
    ) {
        val bgColor = Color(0xFF16181E)
        val cardColor = Color(0xFF222530)
        val accentColor = Color(0xFF00ADB5)
        val textColor = Color(0xFFF1F5F9)
        val mutedTextColor = Color(0xFF94A3B8)
        val inactiveBtnBg = Color(0xFF1A1C23)

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(bgColor)
                .padding(6.dp)
                .cornerRadius(12.dp)
        ) {
            if (!isConfigured) {
                Box(
                    modifier = GlanceModifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Apri l'app per configurare Home Assistant",
                        style = TextStyle(color = ColorProvider(day = textColor, night = textColor), fontSize = 12.sp)
                    )
                }
                return@Column
            }

            // Top Header overlay with Settings Gear
            Row(
                modifier = GlanceModifier.fillMaxWidth().height(20.dp),
                horizontalAlignment = Alignment.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = GlanceModifier
                        .width(24.dp)
                        .height(20.dp)
                        .clickable(
                            actionRunCallback<OpenConfigAction>(
                                actionParametersOf(OpenConfigAction.KEY_WIDGET_ID to appWidgetId)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "⚙️", style = TextStyle(fontSize = 11.sp))
                }
            }

            Spacer(modifier = GlanceModifier.height(2.dp))

            when (layoutMode) {
                "controls_only" -> {
                    // 8-Button Grid (2 rows x 4 buttons)
                    Column(
                        modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                            ActionButton(b1Entity, b1Name, b1Icon, b1On, inactiveBtnBg, textColor, appWidgetId, GlanceModifier.defaultWeight().fillMaxHeight())
                            Spacer(modifier = GlanceModifier.width(2.dp))
                            ActionButton(b2Entity, b2Name, b2Icon, b2On, inactiveBtnBg, textColor, appWidgetId, GlanceModifier.defaultWeight().fillMaxHeight())
                            Spacer(modifier = GlanceModifier.width(2.dp))
                            ActionButton(b3Entity, b3Name, b3Icon, b3On, inactiveBtnBg, textColor, appWidgetId, GlanceModifier.defaultWeight().fillMaxHeight())
                            Spacer(modifier = GlanceModifier.width(2.dp))
                            ActionButton(b4Entity, b4Name, b4Icon, b4On, inactiveBtnBg, textColor, appWidgetId, GlanceModifier.defaultWeight().fillMaxHeight())
                        }
                        Spacer(modifier = GlanceModifier.height(3.dp))
                        Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                            ActionButton(b5Entity, b5Name, b5Icon, b5On, inactiveBtnBg, textColor, appWidgetId, GlanceModifier.defaultWeight().fillMaxHeight())
                            Spacer(modifier = GlanceModifier.width(2.dp))
                            ActionButton(b6Entity, b6Name, b6Icon, b6On, inactiveBtnBg, textColor, appWidgetId, GlanceModifier.defaultWeight().fillMaxHeight())
                            Spacer(modifier = GlanceModifier.width(2.dp))
                            ActionButton(b7Entity, b7Name, b7Icon, b7On, inactiveBtnBg, textColor, appWidgetId, GlanceModifier.defaultWeight().fillMaxHeight())
                            Spacer(modifier = GlanceModifier.width(2.dp))
                            ActionButton(b8Entity, b8Name, b8Icon, b8On, inactiveBtnBg, textColor, appWidgetId, GlanceModifier.defaultWeight().fillMaxHeight())
                        }
                    }
                }
                "sensors_controls" -> {
                    // Top: 6 Sensors (2 columns of 3)
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = GlanceModifier.defaultWeight().fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
                            SensorTile(s1Name, s1Val, s1Icon, cardColor, accentColor, mutedTextColor, s1Min, s1Max, Color(0xFF4CAF50), GlanceModifier.defaultWeight().fillMaxWidth())
                            Spacer(modifier = GlanceModifier.height(2.dp))
                            SensorTile(s2Name, s2Val, s2Icon, cardColor, accentColor, mutedTextColor, s2Min, s2Max, Color(0xFFF44336), GlanceModifier.defaultWeight().fillMaxWidth())
                            Spacer(modifier = GlanceModifier.height(2.dp))
                            SensorTile(s3Name, s3Val, s3Icon, cardColor, accentColor, mutedTextColor, s3Min, s3Max, Color(0xFFFF9800), GlanceModifier.defaultWeight().fillMaxWidth())
                        }
                        Spacer(modifier = GlanceModifier.width(3.dp))
                        Column(modifier = GlanceModifier.defaultWeight().fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
                            SensorTile(s4Name, s4Val, s4Icon, cardColor, accentColor, mutedTextColor, s4Min, s4Max, Color(0xFF00ADB5), GlanceModifier.defaultWeight().fillMaxWidth())
                            Spacer(modifier = GlanceModifier.height(2.dp))
                            SensorTile(s5Name, s5Val, s5Icon, cardColor, accentColor, mutedTextColor, s5Min, s5Max, Color(0xFF9C27B0), GlanceModifier.defaultWeight().fillMaxWidth())
                            Spacer(modifier = GlanceModifier.height(2.dp))
                            SensorTile(s6Name, s6Val, s6Icon, cardColor, accentColor, mutedTextColor, s6Min, s6Max, Color(0xFFE91E63), GlanceModifier.defaultWeight().fillMaxWidth())
                        }
                    }

                    Spacer(modifier = GlanceModifier.height(4.dp))

                    // Bottom: 4 Buttons
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().height(40.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ActionButton(b1Entity, b1Name, b1Icon, b1On, inactiveBtnBg, textColor, appWidgetId, GlanceModifier.defaultWeight().fillMaxHeight())
                        Spacer(modifier = GlanceModifier.width(2.dp))
                        ActionButton(b2Entity, b2Name, b2Icon, b2On, inactiveBtnBg, textColor, appWidgetId, GlanceModifier.defaultWeight().fillMaxHeight())
                        Spacer(modifier = GlanceModifier.width(2.dp))
                        ActionButton(b3Entity, b3Name, b3Icon, b3On, inactiveBtnBg, textColor, appWidgetId, GlanceModifier.defaultWeight().fillMaxHeight())
                        Spacer(modifier = GlanceModifier.width(2.dp))
                        ActionButton(b4Entity, b4Name, b4Icon, b4On, inactiveBtnBg, textColor, appWidgetId, GlanceModifier.defaultWeight().fillMaxHeight())
                    }
                }
                else -> {
                    // Classic Layout (Camera + 3 Sensors + 4 Buttons)
                    val size = LocalSize.current
                    val cameraWidth = (size.width * 0.65f) - 6.dp

                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .defaultWeight()
                    ) {
                        // Camera snapshot
                        Box(
                            modifier = GlanceModifier
                                .width(cameraWidth.coerceAtLeast(150.dp))
                                .fillMaxHeight()
                                .background(cardColor)
                                .cornerRadius(10.dp)
                        ) {
                            if (cameraBitmap != null) {
                                Image(
                                    provider = ImageProvider(cameraBitmap),
                                    contentDescription = "Camera Live",
                                    contentScale = ContentScale.Crop,
                                    modifier = GlanceModifier.fillMaxSize().cornerRadius(10.dp)
                                )
                            } else {
                                Box(
                                    modifier = GlanceModifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "📷\nNo Cam",
                                        style = TextStyle(color = ColorProvider(day = mutedTextColor, night = mutedTextColor), fontSize = 11.sp)
                                    )
                                }
                            }

                            // Refresh Button Overlay
                            Row(
                                modifier = GlanceModifier.fillMaxWidth().padding(4.dp),
                                horizontalAlignment = Alignment.End,
                                verticalAlignment = Alignment.Top
                            ) {
                                Button(
                                    text = "🔄",
                                    onClick = actionRunCallback<RefreshWidgetAction>(),
                                    colors = ButtonDefaults.buttonColors(
                                        backgroundColor = ColorProvider(day = Color(0xAA000000), night = Color(0xAA000000)),
                                        contentColor = ColorProvider(day = textColor, night = textColor)
                                    )
                                )
                            }
                        }

                        Spacer(modifier = GlanceModifier.width(4.dp))

                        // 3 Sensors Column
                        Column(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .fillMaxHeight(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SensorTile(s1Name, s1Val, s1Icon, cardColor, accentColor, mutedTextColor, s1Min, s1Max, Color(0xFF4CAF50), GlanceModifier.defaultWeight().fillMaxWidth())
                            Spacer(modifier = GlanceModifier.height(3.dp))
                            SensorTile(s2Name, s2Val, s2Icon, cardColor, accentColor, mutedTextColor, s2Min, s2Max, Color(0xFFF44336), GlanceModifier.defaultWeight().fillMaxWidth())
                            Spacer(modifier = GlanceModifier.height(3.dp))
                            SensorTile(s3Name, s3Val, s3Icon, cardColor, accentColor, mutedTextColor, s3Min, s3Max, Color(0xFFFF9800), GlanceModifier.defaultWeight().fillMaxWidth())
                        }
                    }

                    Spacer(modifier = GlanceModifier.height(5.dp))

                    // 4 Buttons Row
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .height(84.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ActionButton(b1Entity, b1Name, b1Icon, b1On, inactiveBtnBg, textColor, appWidgetId, GlanceModifier.defaultWeight().fillMaxHeight())
                        Spacer(modifier = GlanceModifier.width(2.dp))
                        ActionButton(b2Entity, b2Name, b2Icon, b2On, inactiveBtnBg, textColor, appWidgetId, GlanceModifier.defaultWeight().fillMaxHeight())
                        Spacer(modifier = GlanceModifier.width(2.dp))
                        ActionButton(b3Entity, b3Name, b3Icon, b3On, inactiveBtnBg, textColor, appWidgetId, GlanceModifier.defaultWeight().fillMaxHeight())
                        Spacer(modifier = GlanceModifier.width(2.dp))
                        ActionButton(b4Entity, b4Name, b4Icon, b4On, inactiveBtnBg, textColor, appWidgetId, GlanceModifier.defaultWeight().fillMaxHeight())
                    }
                }
            }
        }
    }

    private fun extractNumericValue(valueStr: String): Float {
        val digits = valueStr.filter { it.isDigit() || it == '.' || it == '-' }
        return digits.toFloatOrNull() ?: 0f
    }

    @Composable
    private fun SensorTile(
        name: String,
        value: String,
        icon: String,
        cardColor: Color,
        accentColor: Color,
        mutedTextColor: Color,
        minVal: Float,
        maxVal: Float,
        barColor: Color,
        modifier: GlanceModifier
    ) {
        val numericVal = extractNumericValue(value)
        val fraction = ((numericVal - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
        val iconSymbol = mdiToEmoji(icon, "", name, true)

        Box(
            modifier = modifier
                .background(ColorProvider(day = Color(0x77FFFFFF), night = Color(0x77FFFFFF)))
                .cornerRadius(9.dp)
                .padding(1.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(day = Color(0xFF111318), night = Color(0xFF111318)))
                    .cornerRadius(8.dp)
                    .padding(1.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(ColorProvider(day = cardColor, night = cardColor))
                        .cornerRadius(7.dp)
                        .padding(vertical = 2.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = GlanceModifier.width(20.dp).fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = iconSymbol, style = TextStyle(fontSize = 14.sp))
                        }

                        Spacer(modifier = GlanceModifier.width(3.dp))

                        Column(
                            modifier = GlanceModifier.defaultWeight().fillMaxHeight(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = GlanceModifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = name,
                                    style = TextStyle(
                                        color = ColorProvider(day = mutedTextColor, night = mutedTextColor),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                                Spacer(modifier = GlanceModifier.defaultWeight())
                                Text(
                                    text = value,
                                    style = TextStyle(
                                        color = ColorProvider(day = accentColor, night = accentColor),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            Spacer(modifier = GlanceModifier.height(2.dp))

                            Row(
                                modifier = GlanceModifier.fillMaxWidth().height(3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val totalSegments = 10
                                val activeSegments = Math.round(fraction * totalSegments).coerceIn(0, totalSegments)
                                for (i in 1..totalSegments) {
                                    val isLit = i <= activeSegments
                                    val segColor = if (isLit) {
                                        val factor = 0.35f + (0.65f * (i.toFloat() / activeSegments.coerceAtLeast(1)))
                                        Color(
                                            red = (barColor.red * factor).coerceIn(0f, 1f),
                                            green = (barColor.green * factor).coerceIn(0f, 1f),
                                            blue = (barColor.blue * factor).coerceIn(0f, 1f),
                                            alpha = barColor.alpha
                                        )
                                    } else {
                                        Color(0x22FFFFFF)
                                    }
                                    Box(
                                        modifier = GlanceModifier
                                            .defaultWeight()
                                            .fillMaxHeight()
                                            .background(ColorProvider(day = segColor, night = segColor))
                                            .cornerRadius(0.5.dp)
                                    ) {}
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun ActionButton(
        entityId: String,
        name: String,
        icon: String,
        isOn: Boolean,
        inactiveBg: Color,
        textColor: Color,
        appWidgetId: Int,
        modifier: GlanceModifier
    ) {
        val context = LocalContext.current
        val prefs = HaPreferences(context, appWidgetId)
        val isArmed = prefs.isCurrentlyArmed(entityId)

        val bg = inactiveBg
        val highlightColor = if (isArmed) Color(0xFFFF9800) else Color(0x66FFFFFF)
        val shadowColor = if (isArmed) Color(0xFFFF5722) else Color(0xFF111318)
        val iconTint = if (isArmed) Color(0xFFFF9800) else Color(0xFFF1F5F9)
        val textCol = textColor
        val iconSymbol = mdiToEmoji(icon, entityId, name, isOn)

        Box(
            modifier = modifier
                .background(ColorProvider(day = highlightColor, night = highlightColor))
                .cornerRadius(13.dp)
                .clickable(
                    actionRunCallback<ToggleEntityAction>(
                        actionParametersOf(ToggleEntityAction.KEY_ENTITY_ID to entityId)
                    )
                )
                .padding(1.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(day = shadowColor, night = shadowColor))
                    .cornerRadius(12.dp)
                    .padding(1.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(ColorProvider(day = bg, night = bg))
                        .cornerRadius(11.dp)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = iconSymbol,
                            style = TextStyle(
                                color = ColorProvider(day = iconTint, night = iconTint),
                                fontSize = 18.sp
                            )
                        )
                        Spacer(modifier = GlanceModifier.height(1.dp))
                        Text(
                            text = name.ifBlank { entityId },
                            style = TextStyle(
                                color = ColorProvider(day = textCol, night = textCol),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        val status = prefs.getButtonStatus(entityId)
                        val statusBarColor = when {
                            status != null && status.first -> Color(0xFF4CAF50)
                            status != null && !status.first -> Color(0xFFF44336)
                            else -> null
                        }
                        if (statusBarColor != null) {
                            Spacer(modifier = GlanceModifier.height(1.dp))
                            Box(
                                modifier = GlanceModifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(ColorProvider(day = statusBarColor, night = statusBarColor))
                                    .cornerRadius(1.dp)
                            ) {}
                        }
                    }
                }
            }
        }
    }

    private fun mdiToEmoji(mdi: String, entityId: String, name: String, isOn: Boolean): String {
        val clean = mdi.lowercase().removePrefix("mdi:").trim()
        if (clean.isNotBlank()) {
            return when {
                clean.contains("lightbulb-group") || clean.contains("lightbulb-multiple") -> "💡💡"
                clean.contains("lightbulb-off") -> "💡🔌"
                clean.contains("ceiling-light") -> "🛸"
                clean.contains("desk-lamp") || clean.contains("floor-lamp") -> "🛋️"
                clean.contains("spotlight") -> "🔦"
                clean.contains("led") -> "🌈"
                clean.contains("string-lights") || clean.contains("outdoor-lighting") -> "🏮"
                clean.contains("lightbulb") || clean.contains("light") || clean.contains("lamp") || clean.contains("bulb") -> "💡"
                clean.contains("door-sliding") -> "🚪↔️"
                clean.contains("door-open") -> "🚪🔓"
                clean.contains("door") -> "🚪"
                clean.contains("gate") || clean.contains("cancello") -> "⛩️"
                clean.contains("shield-check-outline") -> "🛡️☑️"
                clean.contains("shield-check") -> "🛡️✅"
                clean.contains("shield") || clean.contains("security") || clean.contains("alarm") -> if (isOn) "🛡️" else "🛡"
                clean.contains("lock-open") || clean.contains("lock-unlocked") -> "🔓"
                clean.contains("lock") -> "🔒"
                clean.contains("battery-charging") -> "⚡🔋"
                clean.contains("battery") -> "🔋"
                clean.contains("solar") || clean.contains("sun") -> "☀️"
                clean.contains("home") || clean.contains("house") -> "🏠"
                clean.contains("switch") || clean.contains("toggle") -> "🎚️"
                clean.contains("flash") || clean.contains("power") || clean.contains("transmission-tower") -> "⚡"
                clean.contains("heater") || clean.contains("radiator") -> "🔥"
                clean.contains("tv") || clean.contains("television") -> "📺"
                clean.contains("sofa") || clean.contains("couch") -> "🛋️"
                clean.contains("bed") -> "🛏️"
                clean.contains("wifi") || clean.contains("router") -> "🛜"
                clean.contains("music") || clean.contains("speaker") || clean.contains("audio") -> "🎵"
                clean.contains("water") || clean.contains("drop") -> "💧"
                clean.contains("fire") || clean.contains("heat") -> "🔥"
                clean.contains("thermometer") || clean.contains("temp") -> "🌡️"
                clean.contains("fan") || clean.contains("vent") -> "🌀"
                clean.contains("camera") || clean.contains("cctv") -> "📷"
                clean.contains("plug") || clean.contains("outlet") || clean.contains("socket") -> "🔌"
                clean.contains("garage") -> "🚗"
                clean.contains("window") -> "🪟"
                else -> "⚡"
            }
        }
        val combined = "$entityId $name".lowercase()
        return when {
            combined.contains("cancello") || combined.contains("gate") -> "⛩️"
            combined.contains("porta") || combined.contains("door") -> "🚪"
            combined.contains("allarme") || combined.contains("security") || combined.contains("shield") || combined.contains("lock") -> {
                if (isOn) "🛡️" else "🛡"
            }
            combined.contains("luce") || combined.contains("light") || combined.contains("lamp") -> "💡"
            combined.contains("presa") || combined.contains("plug") || combined.contains("socket") -> "🔌"
            combined.contains("clima") || combined.contains("ac") || combined.contains("temperature") -> "🌡️"
            combined.contains("ventola") || combined.contains("fan") -> "🌀"
            else -> if (isOn) "⚡" else "⚡"
        }
    }
}

class OpenConfigAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val appWidgetId = parameters[KEY_WIDGET_ID] ?: try {
            GlanceAppWidgetManager(context).getAppWidgetId(glanceId)
        } catch (_: Exception) {
            AppWidgetManager.INVALID_APPWIDGET_ID
        }
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    companion object {
        val KEY_WIDGET_ID = ActionParameters.Key<Int>("widget_id")
    }
}
