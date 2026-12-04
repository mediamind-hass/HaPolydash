package com.example.hapolydash.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import org.json.JSONObject

class HaPreferences(context: Context, val appWidgetId: Int = -1) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("ha_widget_prefs", Context.MODE_PRIVATE)

    private fun getString(key: String, default: String): String {
        val target = if (appWidgetId != -1) "w_${appWidgetId}_$key" else ""
        if (appWidgetId != -1 && prefs.contains(target)) {
            return prefs.getString(target, default) ?: default
        }
        return prefs.getString(key, default) ?: default
    }

    private fun setString(key: String, value: String) {
        val trimmed = value.trim()
        val editor = prefs.edit()
        editor.putString(key, trimmed)
        if (appWidgetId != -1) {
            editor.putString("w_${appWidgetId}_$key", trimmed)
        }
        editor.commit()
    }

    private fun getBoolean(key: String): Boolean {
        val target = if (appWidgetId != -1) "w_${appWidgetId}_$key" else ""
        if (appWidgetId != -1 && prefs.contains(target)) {
            return prefs.getBoolean(target, false)
        }
        return prefs.getBoolean(key, false)
    }

    private fun setBoolean(key: String, value: Boolean) {
        val editor = prefs.edit()
        editor.putBoolean(key, value)
        if (appWidgetId != -1) {
            editor.putBoolean("w_${appWidgetId}_$key", value)
        }
        editor.commit()
    }

    private fun getFloat(key: String, default: Float): Float {
        val target = if (appWidgetId != -1) "w_${appWidgetId}_$key" else ""
        if (appWidgetId != -1 && prefs.contains(target)) {
            return prefs.getFloat(target, default)
        }
        return prefs.getFloat(key, default)
    }

    private fun setFloat(key: String, value: Float) {
        val editor = prefs.edit()
        editor.putFloat(key, value)
        if (appWidgetId != -1) {
            editor.putFloat("w_${appWidgetId}_$key", value)
        }
        editor.commit()
    }

    private fun formatUrl(raw: String): String {
        val trimmed = raw.trim().trimEnd('/')
        if (trimmed.isBlank()) return ""
        return if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            "http://$trimmed"
        } else {
            trimmed
        }
    }

    var serverUrl: String
        get() = formatUrl(getString("server_url", "http://192.168.1.100:8123"))
        set(value) = setString("server_url", formatUrl(value))

    var token: String
        get() = getString("token", "")
        set(value) = setString("token", value)

    var layoutMode: String
        get() = getString("layout_mode", "classic") // classic, controls_only, sensors_controls
        set(value) = setString("layout_mode", value)

    // Camera
    var cameraEntity: String
        get() = getString("camera_entity", "camera.ingresso")
        set(value) = setString("camera_entity", value)

    // Sensors 1-6
    var sensor1Entity: String
        get() = getString("sensor_1_entity", "sensor.voltage_1")
        set(value) = setString("sensor_1_entity", value)
    var sensor1Name: String
        get() = getString("sensor_1_name", "Fase 1")
        set(value) = setString("sensor_1_name", value)
    var sensor1Unit: String
        get() = getString("sensor_1_unit", "V")
        set(value) = setString("sensor_1_unit", value)
    var sensor1Icon: String
        get() = getString("sensor_1_icon", "mdi:solar-power")
        set(value) = setString("sensor_1_icon", value)
    var sensor1Min: Float
        get() = getFloat("sensor_1_min", 0f)
        set(value) = setFloat("sensor_1_min", value)
    var sensor1Max: Float
        get() = getFloat("sensor_1_max", 3000f)
        set(value) = setFloat("sensor_1_max", value)

    var sensor2Entity: String
        get() = getString("sensor_2_entity", "sensor.voltage_2")
        set(value) = setString("sensor_2_entity", value)
    var sensor2Name: String
        get() = getString("sensor_2_name", "Fase 2")
        set(value) = setString("sensor_2_name", value)
    var sensor2Unit: String
        get() = getString("sensor_2_unit", "V")
        set(value) = setString("sensor_2_unit", value)
    var sensor2Icon: String
        get() = getString("sensor_2_icon", "mdi:transmission-tower")
        set(value) = setString("sensor_2_icon", value)
    var sensor2Min: Float
        get() = getFloat("sensor_2_min", 0f)
        set(value) = setFloat("sensor_2_min", value)
    var sensor2Max: Float
        get() = getFloat("sensor_2_max", 3000f)
        set(value) = setFloat("sensor_2_max", value)

    var sensor3Entity: String
        get() = getString("sensor_3_entity", "sensor.voltage_3")
        set(value) = setString("sensor_3_entity", value)
    var sensor3Name: String
        get() = getString("sensor_3_name", "Fase 3")
        set(value) = setString("sensor_3_name", value)
    var sensor3Unit: String
        get() = getString("sensor_3_unit", "V")
        set(value) = setString("sensor_3_unit", value)
    var sensor3Icon: String
        get() = getString("sensor_3_icon", "mdi:battery")
        set(value) = setString("sensor_3_icon", value)
    var sensor3Min: Float
        get() = getFloat("sensor_3_min", 48f)
        set(value) = setFloat("sensor_3_min", value)
    var sensor3Max: Float
        get() = getFloat("sensor_3_max", 56f)
        set(value) = setFloat("sensor_3_max", value)

    var sensor4Entity: String
        get() = getString("sensor_4_entity", "")
        set(value) = setString("sensor_4_entity", value)
    var sensor4Name: String
        get() = getString("sensor_4_name", "Sensore 4")
        set(value) = setString("sensor_4_name", value)
    var sensor4Unit: String
        get() = getString("sensor_4_unit", "°C")
        set(value) = setString("sensor_4_unit", value)
    var sensor4Icon: String
        get() = getString("sensor_4_icon", "mdi:thermometer")
        set(value) = setString("sensor_4_icon", value)
    var sensor4Min: Float
        get() = getFloat("sensor_4_min", 0f)
        set(value) = setFloat("sensor_4_min", value)
    var sensor4Max: Float
        get() = getFloat("sensor_4_max", 50f)
        set(value) = setFloat("sensor_4_max", value)

    var sensor5Entity: String
        get() = getString("sensor_5_entity", "")
        set(value) = setString("sensor_5_entity", value)
    var sensor5Name: String
        get() = getString("sensor_5_name", "Sensore 5")
        set(value) = setString("sensor_5_name", value)
    var sensor5Unit: String
        get() = getString("sensor_5_unit", "%")
        set(value) = setString("sensor_5_unit", value)
    var sensor5Icon: String
        get() = getString("sensor_5_icon", "mdi:water-percent")
        set(value) = setString("sensor_5_icon", value)
    var sensor5Min: Float
        get() = getFloat("sensor_5_min", 0f)
        set(value) = setFloat("sensor_5_min", value)
    var sensor5Max: Float
        get() = getFloat("sensor_5_max", 100f)
        set(value) = setFloat("sensor_5_max", value)

    var sensor6Entity: String
        get() = getString("sensor_6_entity", "")
        set(value) = setString("sensor_6_entity", value)
    var sensor6Name: String
        get() = getString("sensor_6_name", "Sensore 6")
        set(value) = setString("sensor_6_name", value)
    var sensor6Unit: String
        get() = getString("sensor_6_unit", "W")
        set(value) = setString("sensor_6_unit", value)
    var sensor6Icon: String
        get() = getString("sensor_6_icon", "mdi:flash")
        set(value) = setString("sensor_6_icon", value)
    var sensor6Min: Float
        get() = getFloat("sensor_6_min", 0f)
        set(value) = setFloat("sensor_6_min", value)
    var sensor6Max: Float
        get() = getFloat("sensor_6_max", 3000f)
        set(value) = setFloat("sensor_6_max", value)

    // Buttons 1-8
    var button1Entity: String
        get() = getString("btn_1_entity", "switch.relay_1")
        set(value) = setString("btn_1_entity", value)
    var button1Name: String
        get() = getString("btn_1_name", "Cancello")
        set(value) = setString("btn_1_name", value)
    var button1Icon: String
        get() = getString("btn_1_icon", "mdi:gate")
        set(value) = setString("btn_1_icon", value)
    var button1Hold: Boolean
        get() = getBoolean("btn_1_hold")
        set(value) = setBoolean("btn_1_hold", value)

    var button2Entity: String
        get() = getString("btn_2_entity", "switch.relay_2")
        set(value) = setString("btn_2_entity", value)
    var button2Name: String
        get() = getString("btn_2_name", "Porta")
        set(value) = setString("btn_2_name", value)
    var button2Icon: String
        get() = getString("btn_2_icon", "mdi:door")
        set(value) = setString("btn_2_icon", value)
    var button2Hold: Boolean
        get() = getBoolean("btn_2_hold")
        set(value) = setBoolean("btn_2_hold", value)

    var button3Entity: String
        get() = getString("btn_3_entity", "switch.relay_3")
        set(value) = setString("btn_3_entity", value)
    var button3Name: String
        get() = getString("btn_3_name", "Luce 1")
        set(value) = setString("btn_3_name", value)
    var button3Icon: String
        get() = getString("btn_3_icon", "mdi:lightbulb")
        set(value) = setString("btn_3_icon", value)
    var button3Hold: Boolean
        get() = getBoolean("btn_3_hold")
        set(value) = setBoolean("btn_3_hold", value)

    var button4Entity: String
        get() = getString("btn_4_entity", "switch.relay_4")
        set(value) = setString("btn_4_entity", value)
    var button4Name: String
        get() = getString("btn_4_name", "Allarme")
        set(value) = setString("btn_4_name", value)
    var button4Icon: String
        get() = getString("btn_4_icon", "mdi:shield-check")
        set(value) = setString("btn_4_icon", value)
    var button4Hold: Boolean
        get() = getBoolean("btn_4_hold")
        set(value) = setBoolean("btn_4_hold", value)

    var button5Entity: String
        get() = getString("btn_5_entity", "")
        set(value) = setString("btn_5_entity", value)
    var button5Name: String
        get() = getString("btn_5_name", "Pulsante 5")
        set(value) = setString("btn_5_name", value)
    var button5Icon: String
        get() = getString("btn_5_icon", "mdi:power")
        set(value) = setString("btn_5_icon", value)
    var button5Hold: Boolean
        get() = getBoolean("btn_5_hold")
        set(value) = setBoolean("btn_5_hold", value)

    var button6Entity: String
        get() = getString("btn_6_entity", "")
        set(value) = setString("btn_6_entity", value)
    var button6Name: String
        get() = getString("btn_6_name", "Pulsante 6")
        set(value) = setString("btn_6_name", value)
    var button6Icon: String
        get() = getString("btn_6_icon", "mdi:power")
        set(value) = setString("btn_6_icon", value)
    var button6Hold: Boolean
        get() = getBoolean("btn_6_hold")
        set(value) = setBoolean("btn_6_hold", value)

    var button7Entity: String
        get() = getString("btn_7_entity", "")
        set(value) = setString("btn_7_entity", value)
    var button7Name: String
        get() = getString("btn_7_name", "Pulsante 7")
        set(value) = setString("btn_7_name", value)
    var button7Icon: String
        get() = getString("btn_7_icon", "mdi:power")
        set(value) = setString("btn_7_icon", value)
    var button7Hold: Boolean
        get() = getBoolean("btn_7_hold")
        set(value) = setBoolean("btn_7_hold", value)

    var button8Entity: String
        get() = getString("btn_8_entity", "")
        set(value) = setString("btn_8_entity", value)
    var button8Name: String
        get() = getString("btn_8_name", "Pulsante 8")
        set(value) = setString("btn_8_name", value)
    var button8Icon: String
        get() = getString("btn_8_icon", "mdi:power")
        set(value) = setString("btn_8_icon", value)
    var button8Hold: Boolean
        get() = getBoolean("btn_8_hold")
        set(value) = setBoolean("btn_8_hold", value)

    fun isCurrentlyArmed(entityId: String): Boolean {
        val globalKey = "armed_$entityId"
        val instanceKey = if (appWidgetId != -1) "armed_${appWidgetId}_$entityId" else ""
        val timestamp = if (instanceKey.isNotBlank() && prefs.contains(instanceKey)) {
            prefs.getLong(instanceKey, 0L)
        } else {
            prefs.getLong(globalKey, 0L)
        }
        val armed = timestamp != 0L && (System.currentTimeMillis() - timestamp) < 3500
        Log.d("HaPolydash", "isCurrentlyArmed appWidgetId=$appWidgetId, entityId=$entityId, timestamp=$timestamp, armed=$armed")
        return armed
    }

    fun setArmed(entityId: String, armed: Boolean) {
        val editor = prefs.edit()
        val globalKey = "armed_$entityId"
        val instanceKey = if (appWidgetId != -1) "armed_${appWidgetId}_$entityId" else globalKey
        if (armed) {
            val now = System.currentTimeMillis()
            editor.putLong(globalKey, now)
            if (appWidgetId != -1) editor.putLong(instanceKey, now)
        } else {
            editor.remove(globalKey)
            if (appWidgetId != -1) editor.remove(instanceKey)
        }
        editor.commit()
        Log.d("HaPolydash", "setArmed appWidgetId=$appWidgetId, entityId=$entityId, armed=$armed")
    }

    // Cached values
    var cachedSensor1Val: String
        get() = getString("cached_s1_val", "---")
        set(value) = setString("cached_s1_val", value)
    var cachedSensor2Val: String
        get() = getString("cached_s2_val", "---")
        set(value) = setString("cached_s2_val", value)
    var cachedSensor3Val: String
        get() = getString("cached_s3_val", "---")
        set(value) = setString("cached_s3_val", value)
    var cachedSensor4Val: String
        get() = getString("cached_s4_val", "---")
        set(value) = setString("cached_s4_val", value)
    var cachedSensor5Val: String
        get() = getString("cached_s5_val", "---")
        set(value) = setString("cached_s5_val", value)
    var cachedSensor6Val: String
        get() = getString("cached_s6_val", "---")
        set(value) = setString("cached_s6_val", value)

    var cachedBtn1On: Boolean
        get() = getBoolean("cached_b1_on")
        set(value) = setBoolean("cached_b1_on", value)
    var cachedBtn2On: Boolean
        get() = getBoolean("cached_b2_on")
        set(value) = setBoolean("cached_b2_on", value)
    var cachedBtn3On: Boolean
        get() = getBoolean("cached_b3_on")
        set(value) = setBoolean("cached_b3_on", value)
    var cachedBtn4On: Boolean
        get() = getBoolean("cached_b4_on")
        set(value) = setBoolean("cached_b4_on", value)
    var cachedBtn5On: Boolean
        get() = getBoolean("cached_b5_on")
        set(value) = setBoolean("cached_b5_on", value)
    var cachedBtn6On: Boolean
        get() = getBoolean("cached_b6_on")
        set(value) = setBoolean("cached_b6_on", value)
    var cachedBtn7On: Boolean
        get() = getBoolean("cached_b7_on")
        set(value) = setBoolean("cached_b7_on", value)
    var cachedBtn8On: Boolean
        get() = getBoolean("cached_b8_on")
        set(value) = setBoolean("cached_b8_on", value)

    fun setToggleTimestamp(entityId: String) {
        prefs.edit().putLong("toggle_ts_$entityId", System.currentTimeMillis()).commit()
    }

    fun wasRecentlyToggled(entityId: String): Boolean {
        val ts = prefs.getLong("toggle_ts_$entityId", 0L)
        return System.currentTimeMillis() - ts < 3500
    }

    val isConfigured: Boolean
        get() = serverUrl.isNotBlank() && token.isNotBlank()

    fun setButtonStatus(entityId: String, success: Boolean) {
        prefs.edit()
            .putBoolean("status_success_$entityId", success)
            .putLong("status_ts_$entityId", System.currentTimeMillis())
            .commit()
    }

    fun getButtonStatus(entityId: String): Pair<Boolean, Long>? {
        val ts = prefs.getLong("status_ts_$entityId", 0L)
        if (ts == 0L) return null
        if ((System.currentTimeMillis() - ts) > 5000) return null
        val success = prefs.getBoolean("status_success_$entityId", false)
        return Pair(success, ts)
    }

    fun exportToJson(): String {
        val map = mapOf(
            "serverUrl" to serverUrl,
            "token" to token,
            "layoutMode" to layoutMode,
            "cameraEntity" to cameraEntity,
            "sensor1Entity" to sensor1Entity, "sensor1Name" to sensor1Name, "sensor1Unit" to sensor1Unit, "sensor1Icon" to sensor1Icon, "sensor1Min" to sensor1Min, "sensor1Max" to sensor1Max,
            "sensor2Entity" to sensor2Entity, "sensor2Name" to sensor2Name, "sensor2Unit" to sensor2Unit, "sensor2Icon" to sensor2Icon, "sensor2Min" to sensor2Min, "sensor2Max" to sensor2Max,
            "sensor3Entity" to sensor3Entity, "sensor3Name" to sensor3Name, "sensor3Unit" to sensor3Unit, "sensor3Icon" to sensor3Icon, "sensor3Min" to sensor3Min, "sensor3Max" to sensor3Max,
            "sensor4Entity" to sensor4Entity, "sensor4Name" to sensor4Name, "sensor4Unit" to sensor4Unit, "sensor4Icon" to sensor4Icon, "sensor4Min" to sensor4Min, "sensor4Max" to sensor4Max,
            "sensor5Entity" to sensor5Entity, "sensor5Name" to sensor5Name, "sensor5Unit" to sensor5Unit, "sensor5Icon" to sensor5Icon, "sensor5Min" to sensor5Min, "sensor5Max" to sensor5Max,
            "sensor6Entity" to sensor6Entity, "sensor6Name" to sensor6Name, "sensor6Unit" to sensor6Unit, "sensor6Icon" to sensor6Icon, "sensor6Min" to sensor6Min, "sensor6Max" to sensor6Max,
            "button1Entity" to button1Entity, "button1Name" to button1Name, "button1Icon" to button1Icon, "button1Hold" to button1Hold,
            "button2Entity" to button2Entity, "button2Name" to button2Name, "button2Icon" to button2Icon, "button2Hold" to button2Hold,
            "button3Entity" to button3Entity, "button3Name" to button3Name, "button3Icon" to button3Icon, "button3Hold" to button3Hold,
            "button4Entity" to button4Entity, "button4Name" to button4Name, "button4Icon" to button4Icon, "button4Hold" to button4Hold,
            "button5Entity" to button5Entity, "button5Name" to button5Name, "button5Icon" to button5Icon, "button5Hold" to button5Hold,
            "button6Entity" to button6Entity, "button6Name" to button6Name, "button6Icon" to button6Icon, "button6Hold" to button6Hold,
            "button7Entity" to button7Entity, "button7Name" to button7Name, "button7Icon" to button7Icon, "button7Hold" to button7Hold,
            "button8Entity" to button8Entity, "button8Name" to button8Name, "button8Icon" to button8Icon, "button8Hold" to button8Hold
        )
        val json = JSONObject(map)
        return json.toString(4)
    }

    fun importFromJson(jsonStr: String) {
        try {
            val json = JSONObject(jsonStr)
            if (json.has("serverUrl")) serverUrl = json.getString("serverUrl")
            if (json.has("token")) token = json.getString("token")
            if (json.has("layoutMode")) layoutMode = json.getString("layoutMode")
            if (json.has("cameraEntity")) cameraEntity = json.getString("cameraEntity")

            if (json.has("sensor1Entity")) sensor1Entity = json.getString("sensor1Entity")
            if (json.has("sensor1Name")) sensor1Name = json.getString("sensor1Name")
            if (json.has("sensor1Unit")) sensor1Unit = json.getString("sensor1Unit")
            if (json.has("sensor1Icon")) sensor1Icon = json.getString("sensor1Icon")
            if (json.has("sensor1Min")) sensor1Min = json.getDouble("sensor1Min").toFloat()
            if (json.has("sensor1Max")) sensor1Max = json.getDouble("sensor1Max").toFloat()

            if (json.has("sensor2Entity")) sensor2Entity = json.getString("sensor2Entity")
            if (json.has("sensor2Name")) sensor2Name = json.getString("sensor2Name")
            if (json.has("sensor2Unit")) sensor2Unit = json.getString("sensor2Unit")
            if (json.has("sensor2Icon")) sensor2Icon = json.getString("sensor2Icon")
            if (json.has("sensor2Min")) sensor2Min = json.getDouble("sensor2Min").toFloat()
            if (json.has("sensor2Max")) sensor2Max = json.getDouble("sensor2Max").toFloat()

            if (json.has("sensor3Entity")) sensor3Entity = json.getString("sensor3Entity")
            if (json.has("sensor3Name")) sensor3Name = json.getString("sensor3Name")
            if (json.has("sensor3Unit")) sensor3Unit = json.getString("sensor3Unit")
            if (json.has("sensor3Icon")) sensor3Icon = json.getString("sensor3Icon")
            if (json.has("sensor3Min")) sensor3Min = json.getDouble("sensor3Min").toFloat()
            if (json.has("sensor3Max")) sensor3Max = json.getDouble("sensor3Max").toFloat()

            if (json.has("sensor4Entity")) sensor4Entity = json.getString("sensor4Entity")
            if (json.has("sensor4Name")) sensor4Name = json.getString("sensor4Name")
            if (json.has("sensor4Unit")) sensor4Unit = json.getString("sensor4Unit")
            if (json.has("sensor4Icon")) sensor4Icon = json.getString("sensor4Icon")
            if (json.has("sensor4Min")) sensor4Min = json.getDouble("sensor4Min").toFloat()
            if (json.has("sensor4Max")) sensor4Max = json.getDouble("sensor4Max").toFloat()

            if (json.has("sensor5Entity")) sensor5Entity = json.getString("sensor5Entity")
            if (json.has("sensor5Name")) sensor5Name = json.getString("sensor5Name")
            if (json.has("sensor5Unit")) sensor5Unit = json.getString("sensor5Unit")
            if (json.has("sensor5Icon")) sensor5Icon = json.getString("sensor5Icon")
            if (json.has("sensor5Min")) sensor5Min = json.getDouble("sensor5Min").toFloat()
            if (json.has("sensor5Max")) sensor5Max = json.getDouble("sensor5Max").toFloat()

            if (json.has("sensor6Entity")) sensor6Entity = json.getString("sensor6Entity")
            if (json.has("sensor6Name")) sensor6Name = json.getString("sensor6Name")
            if (json.has("sensor6Unit")) sensor6Unit = json.getString("sensor6Unit")
            if (json.has("sensor6Icon")) sensor6Icon = json.getString("sensor6Icon")
            if (json.has("sensor6Min")) sensor6Min = json.getDouble("sensor6Min").toFloat()
            if (json.has("sensor6Max")) sensor6Max = json.getDouble("sensor6Max").toFloat()

            if (json.has("button1Entity")) button1Entity = json.getString("button1Entity")
            if (json.has("button1Name")) button1Name = json.getString("button1Name")
            if (json.has("button1Icon")) button1Icon = json.getString("button1Icon")
            if (json.has("button1Hold")) button1Hold = json.getBoolean("button1Hold")

            if (json.has("button2Entity")) button2Entity = json.getString("button2Entity")
            if (json.has("button2Name")) button2Name = json.getString("button2Name")
            if (json.has("button2Icon")) button2Icon = json.getString("button2Icon")
            if (json.has("button2Hold")) button2Hold = json.getBoolean("button2Hold")

            if (json.has("button3Entity")) button3Entity = json.getString("button3Entity")
            if (json.has("button3Name")) button3Name = json.getString("button3Name")
            if (json.has("button3Icon")) button3Icon = json.getString("button3Icon")
            if (json.has("button3Hold")) button3Hold = json.getBoolean("button3Hold")

            if (json.has("button4Entity")) button4Entity = json.getString("button4Entity")
            if (json.has("button4Name")) button4Name = json.getString("button4Name")
            if (json.has("button4Icon")) button4Icon = json.getString("button4Icon")
            if (json.has("button4Hold")) button4Hold = json.getBoolean("button4Hold")

            if (json.has("button5Entity")) button5Entity = json.getString("button5Entity")
            if (json.has("button5Name")) button5Name = json.getString("button5Name")
            if (json.has("button5Icon")) button5Icon = json.getString("button5Icon")
            if (json.has("button5Hold")) button5Hold = json.getBoolean("button5Hold")

            if (json.has("button6Entity")) button6Entity = json.getString("button6Entity")
            if (json.has("button6Name")) button6Name = json.getString("button6Name")
            if (json.has("button6Icon")) button6Icon = json.getString("button6Icon")
            if (json.has("button6Hold")) button6Hold = json.getBoolean("button6Hold")

            if (json.has("button7Entity")) button7Entity = json.getString("button7Entity")
            if (json.has("button7Name")) button7Name = json.getString("button7Name")
            if (json.has("button7Icon")) button7Icon = json.getString("button7Icon")
            if (json.has("button7Hold")) button7Hold = json.getBoolean("button7Hold")

            if (json.has("button8Entity")) button8Entity = json.getString("button8Entity")
            if (json.has("button8Name")) button8Name = json.getString("button8Name")
            if (json.has("button8Icon")) button8Icon = json.getString("button8Icon")
            if (json.has("button8Hold")) button8Hold = json.getBoolean("button8Hold")
        } catch (e: Exception) {
            e.printStackTrace()
            throw IllegalArgumentException("File JSON non valido o corrotto: ${e.message}")
        }
    }
}
