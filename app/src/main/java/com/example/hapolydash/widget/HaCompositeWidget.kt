package com.example.hapolydash.widget

import android.content.Context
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
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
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
import com.example.hapolydash.data.EntityStateResult
import com.example.hapolydash.data.HaPreferences
import com.example.hapolydash.data.HomeAssistantApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

private val ON_STATES = setOf("on", "open", "unlocked", "playing", "true", "home")

class HaCompositeWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = HaPreferences(context)
        val api = HomeAssistantApi(prefs, context)

        var cameraBitmap: Bitmap? = null
        var s1Val = prefs.cachedSensor1Val
        var s2Val = prefs.cachedSensor2Val
        var s3Val = prefs.cachedSensor3Val

        var b1On = prefs.cachedBtn1On
        var b2On = prefs.cachedBtn2On
        var b3On = prefs.cachedBtn3On
        var b4On = prefs.cachedBtn4On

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

                    getState(prefs.sensor1Entity)?.let {
                        s1Val = formatSensorVal(it.state, prefs.sensor1Unit)
                        prefs.cachedSensor1Val = s1Val
                    }
                    getState(prefs.sensor2Entity)?.let {
                        s2Val = formatSensorVal(it.state, prefs.sensor2Unit)
                        prefs.cachedSensor2Val = s2Val
                    }
                    getState(prefs.sensor3Entity)?.let {
                        s3Val = formatSensorVal(it.state, prefs.sensor3Unit)
                        prefs.cachedSensor3Val = s3Val
                    }

                    getState(prefs.button1Entity)?.let {
                        if (!prefs.wasRecentlyToggled(prefs.button1Entity)) {
                            b1On = isEntityOn(it.state)
                            prefs.cachedBtn1On = b1On
                        } else {
                            b1On = prefs.cachedBtn1On
                        }
                    }
                    getState(prefs.button2Entity)?.let {
                        if (!prefs.wasRecentlyToggled(prefs.button2Entity)) {
                            b2On = isEntityOn(it.state)
                            prefs.cachedBtn2On = b2On
                        } else {
                            b2On = prefs.cachedBtn2On
                        }
                    }
                    getState(prefs.button3Entity)?.let {
                        if (!prefs.wasRecentlyToggled(prefs.button3Entity)) {
                            b3On = isEntityOn(it.state)
                            prefs.cachedBtn3On = b3On
                        } else {
                            b3On = prefs.cachedBtn3On
                        }
                    }
                    getState(prefs.button4Entity)?.let {
                        if (!prefs.wasRecentlyToggled(prefs.button4Entity)) {
                            b4On = isEntityOn(it.state)
                            prefs.cachedBtn4On = b4On
                        } else {
                            b4On = prefs.cachedBtn4On
                        }
                    }
                }

                cameraBitmap = try { api.fetchCameraSnapshot(prefs.cameraEntity) } catch (_: Exception) { null }
                cameraBitmap?.let { saveCameraCache(context, it) }
            } catch (_: Exception) {
                // Restricted background network -> fallback to cached values
            }

            if (cameraBitmap == null) {
                cameraBitmap = loadCameraCache(context)
            }
        }

        provideContent {
            WidgetContent(
                isConfigured = prefs.isConfigured,
                cameraBitmap = cameraBitmap,
                s1Name = prefs.sensor1Name, s1Val = s1Val, s1Icon = prefs.sensor1Icon, s1Min = prefs.sensor1Min, s1Max = prefs.sensor1Max,
                s2Name = prefs.sensor2Name, s2Val = s2Val, s2Icon = prefs.sensor2Icon, s2Min = prefs.sensor2Min, s2Max = prefs.sensor2Max,
                s3Name = prefs.sensor3Name, s3Val = s3Val, s3Icon = prefs.sensor3Icon, s3Min = prefs.sensor3Min, s3Max = prefs.sensor3Max,
                b1Entity = prefs.button1Entity, b1Name = prefs.button1Name, b1Icon = prefs.button1Icon, b1On = b1On,
                b2Entity = prefs.button2Entity, b2Name = prefs.button2Name, b2Icon = prefs.button2Icon, b2On = b2On,
                b3Entity = prefs.button3Entity, b3Name = prefs.button3Name, b3Icon = prefs.button3Icon, b3On = b3On,
                b4Entity = prefs.button4Entity, b4Name = prefs.button4Name, b4Icon = prefs.button4Icon, b4On = b4On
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
        cameraBitmap: Bitmap?,
        s1Name: String, s1Val: String, s1Icon: String, s1Min: Float, s1Max: Float,
        s2Name: String, s2Val: String, s2Icon: String, s2Min: Float, s2Max: Float,
        s3Name: String, s3Val: String, s3Icon: String, s3Min: Float, s3Max: Float,
        b1Entity: String, b1Name: String, b1Icon: String, b1On: Boolean,
        b2Entity: String, b2Name: String, b2Icon: String, b2On: Boolean,
        b3Entity: String, b3Name: String, b3Icon: String, b3On: Boolean,
        b4Entity: String, b4Name: String, b4Icon: String, b4On: Boolean
    ) {
        val size = LocalSize.current
        val cameraWidth = (size.width * 0.65f) - 6.dp

        val bgColor = Color(0xFF16181E)
        val cardColor = Color(0xFF222530)
        val accentColor = Color(0xFF00ADB5)
        val textColor = Color(0xFFF1F5F9)
        val mutedTextColor = Color(0xFF94A3B8)
        val activeBtnBg = Color(0xFF1A1C23)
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

            // 1. TOP SECTION: CAMERA + 3 SENSORS
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight()
            ) {
                // CAMERA SNAPSHOT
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

                // 3 SENSORS COLUMN
                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SensorTile(
                        name = s1Name,
                        value = s1Val,
                        icon = s1Icon,
                        cardColor = cardColor,
                        accentColor = accentColor,
                        mutedTextColor = mutedTextColor,
                        minVal = s1Min,
                        maxVal = s1Max,
                        barColor = Color(0xFF4CAF50), // Green for Solar
                        modifier = GlanceModifier.defaultWeight().fillMaxWidth()
                    )
                    Spacer(modifier = GlanceModifier.height(3.dp))
                    SensorTile(
                        name = s2Name,
                        value = s2Val,
                        icon = s2Icon,
                        cardColor = cardColor,
                        accentColor = accentColor,
                        mutedTextColor = mutedTextColor,
                        minVal = s2Min,
                        maxVal = s2Max,
                        barColor = Color(0xFFF44336), // Red for Grid
                        modifier = GlanceModifier.defaultWeight().fillMaxWidth()
                    )
                    Spacer(modifier = GlanceModifier.height(3.dp))
                    SensorTile(
                        name = s3Name,
                        value = s3Val,
                        icon = s3Icon,
                        cardColor = cardColor,
                        accentColor = accentColor,
                        mutedTextColor = mutedTextColor,
                        minVal = s3Min,
                        maxVal = s3Max,
                        barColor = Color(0xFFFF9800), // Orange for Battery
                        modifier = GlanceModifier.defaultWeight().fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(5.dp))

            // 2. BOTTOM SECTION: 4 BUTTONS ROW
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(84.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ActionButton(
                    entityId = b1Entity,
                    name = b1Name,
                    icon = b1Icon,
                    isOn = b1On,
                    inactiveBg = inactiveBtnBg,
                    textColor = textColor,
                    modifier = GlanceModifier.defaultWeight().fillMaxHeight()
                )
                Spacer(modifier = GlanceModifier.width(2.dp))
                ActionButton(
                    entityId = b2Entity,
                    name = b2Name,
                    icon = b2Icon,
                    isOn = b2On,
                    inactiveBg = inactiveBtnBg,
                    textColor = textColor,
                    modifier = GlanceModifier.defaultWeight().fillMaxHeight()
                )
                Spacer(modifier = GlanceModifier.width(2.dp))
                ActionButton(
                    entityId = b3Entity,
                    name = b3Name,
                    icon = b3Icon,
                    isOn = b3On,
                    inactiveBg = inactiveBtnBg,
                    textColor = textColor,
                    modifier = GlanceModifier.defaultWeight().fillMaxHeight()
                )
                Spacer(modifier = GlanceModifier.width(2.dp))
                ActionButton(
                    entityId = b4Entity,
                    name = b4Name,
                    icon = b4Icon,
                    isOn = b4On,
                    inactiveBg = inactiveBtnBg,
                    textColor = textColor,
                    modifier = GlanceModifier.defaultWeight().fillMaxHeight()
                )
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

        // Triple-layer 3D metallic bevel structure
        Box(
            modifier = modifier
                .background(ColorProvider(day = Color(0x77FFFFFF), night = Color(0x77FFFFFF))) // Outer bright highlight
                .cornerRadius(10.dp)
                .padding(1.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(day = Color(0xFF111318), night = Color(0xFF111318))) // Inner shadow bevel
                    .cornerRadius(9.dp)
                    .padding(1.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(ColorProvider(day = cardColor, night = cardColor)) // Metallic card surface
                        .cornerRadius(8.dp)
                        .padding(vertical = 3.dp, horizontal = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left: Large Icon
                        Box(
                            modifier = GlanceModifier.width(24.dp).fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = iconSymbol,
                                style = TextStyle(fontSize = 16.sp)
                            )
                        }

                        Spacer(modifier = GlanceModifier.width(4.dp))

                        // Right: Two lines (Line 1: Name & Value, Line 2: Horizontal Bar)
                        Column(
                            modifier = GlanceModifier.defaultWeight().fillMaxHeight(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Line 1: Name and Value side by side
                            Row(
                                modifier = GlanceModifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = name,
                                    style = TextStyle(
                                        color = ColorProvider(day = mutedTextColor, night = mutedTextColor),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                                Spacer(modifier = GlanceModifier.defaultWeight())
                                Text(
                                    text = value,
                                    style = TextStyle(
                                        color = ColorProvider(day = accentColor, night = accentColor),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            Spacer(modifier = GlanceModifier.height(3.dp))

                            // Line 2: Horizontal Segmented Progress Bar (10 segments with gradient shading)
                            Row(
                                modifier = GlanceModifier.fillMaxWidth().height(4.dp),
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
        modifier: GlanceModifier
    ) {
        val context = LocalContext.current
        val prefs = HaPreferences(context)
        val isArmed = prefs.isCurrentlyArmed(entityId)

        val bg = inactiveBg
        val highlightColor = if (isArmed) Color(0xFFFF9800) else Color(0x66FFFFFF)
        val shadowColor = if (isArmed) Color(0xFFFF5722) else Color(0xFF111318)
        val iconTint = if (isArmed) Color(0xFFFF9800) else Color(0xFFF1F5F9)
        val textCol = textColor
        val iconSymbol = mdiToEmoji(icon, entityId, name, isOn)

        // Triple-layer 3D raised metallic bevel structure
        Box(
            modifier = modifier
                .background(ColorProvider(day = highlightColor, night = highlightColor))
                .cornerRadius(15.dp)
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
                    .cornerRadius(14.dp)
                    .padding(1.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(ColorProvider(day = bg, night = bg))
                        .cornerRadius(13.dp)
                        .padding(6.dp),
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
                                fontSize = 22.sp
                            )
                        )
                        Spacer(modifier = GlanceModifier.height(2.dp))
                        Text(
                            text = name.ifBlank { entityId },
                            style = TextStyle(
                                color = ColorProvider(day = textCol, night = textCol),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        val status = prefs.getButtonStatus(entityId)
                        val statusBarColor = when {
                            status != null && status.first -> Color(0xFF4CAF50) // Green for success
                            status != null && !status.first -> Color(0xFFF44336) // Red for failure
                            else -> null
                        }
                        if (statusBarColor != null) {
                            Spacer(modifier = GlanceModifier.height(2.dp))
                            Box(
                                modifier = GlanceModifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .background(ColorProvider(day = statusBarColor, night = statusBarColor))
                                    .cornerRadius(1.5.dp)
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
                clean.contains("flash") || clean.contains("power") || clean.contains("transmission-tower") -> "⚡"
                clean.contains("lightbulb-on") || clean.contains("light-on") -> "💡"
                clean.contains("lightbulb-outline") || clean.contains("light-outline") -> "💡⚪"
                clean.contains("light") || clean.contains("lamp") || clean.contains("bulb") -> "💡"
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
