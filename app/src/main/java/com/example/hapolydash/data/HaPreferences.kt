package com.example.hapolydash.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject

class HaPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("ha_widget_prefs", Context.MODE_PRIVATE)

    private fun getString(key: String, default: String): String =
        prefs.getString(key, default) ?: default

    private fun setString(key: String, value: String) {
        prefs.edit().putString(key, value.trim()).apply()
    }

    private fun getBoolean(key: String): Boolean =
        prefs.getBoolean(key, false)

    private fun setBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    private fun getFloat(key: String, default: Float): Float =
        prefs.getFloat(key, default)

    private fun setFloat(key: String, value: Float) {
        prefs.edit().putFloat(key, value).apply()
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

    // Camera
    var cameraEntity: String
        get() = getString("camera_entity", "camera.ingresso")
        set(value) = setString("camera_entity", value)

    // Sensors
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

    var sensor1Min: Float
        get() = getFloat("sensor_1_min", 0f)
        set(value) = setFloat("sensor_1_min", value)

    var sensor1Max: Float
        get() = getFloat("sensor_1_max", 3000f)
        set(value) = setFloat("sensor_1_max", value)

    var sensor2Min: Float
        get() = getFloat("sensor_2_min", 0f)
        set(value) = setFloat("sensor_2_min", value)

    var sensor2Max: Float
        get() = getFloat("sensor_2_max", 3000f)
        set(value) = setFloat("sensor_2_max", value)

    var sensor3Min: Float
        get() = getFloat("sensor_3_min", 48f)
        set(value) = setFloat("sensor_3_min", value)

    var sensor3Max: Float
        get() = getFloat("sensor_3_max", 56f)
        set(value) = setFloat("sensor_3_max", value)

    // Buttons
    var button1Entity: String
        get() = getString("btn_1_entity", "switch.relay_1")
        set(value) = setString("btn_1_entity", value)

    var button1Name: String
        get() = getString("btn_1_name", "Cancello")
        set(value) = setString("btn_1_name", value)

    var button1Icon: String
        get() = getString("btn_1_icon", "mdi:gate")
        set(value) = setString("btn_1_icon", value)

    var button2Entity: String
        get() = getString("btn_2_entity", "switch.relay_2")
        set(value) = setString("btn_2_entity", value)

    var button2Name: String
        get() = getString("btn_2_name", "Luce Est.")
        set(value) = setString("btn_2_name", value)

    var button2Icon: String
        get() = getString("btn_2_icon", "mdi:lightbulb")
        set(value) = setString("btn_2_icon", value)

    var button3Entity: String
        get() = getString("btn_3_entity", "switch.relay_3")
        set(value) = setString("btn_3_entity", value)

    var button3Name: String
        get() = getString("btn_3_name", "Relè 3")
        set(value) = setString("btn_3_name", value)

    var button3Icon: String
        get() = getString("btn_3_icon", "mdi:power")
        set(value) = setString("btn_3_icon", value)

    var button4Entity: String
        get() = getString("btn_4_entity", "switch.relay_4")
        set(value) = setString("btn_4_entity", value)

    var button4Name: String
        get() = getString("btn_4_name", "Allarme")
        set(value) = setString("btn_4_name", value)

    var button4Icon: String
        get() = getString("btn_4_icon", "mdi:shield")
        set(value) = setString("btn_4_icon", value)

    var button1Hold: Boolean
        get() = getBoolean("btn_1_hold")
        set(value) = setBoolean("btn_1_hold", value)

    var button2Hold: Boolean
        get() = getBoolean("btn_2_hold")
        set(value) = setBoolean("btn_2_hold", value)

    var button3Hold: Boolean
        get() = getBoolean("btn_3_hold")
        set(value) = setBoolean("btn_3_hold", value)

    var button4Hold: Boolean
        get() = getBoolean("btn_4_hold")
        set(value) = setBoolean("btn_4_hold", value)

    fun isCurrentlyArmed(entityId: String): Boolean {
        val timestamp = prefs.getLong("armed_$entityId", 0L)
        if (timestamp == 0L) return false
        return (System.currentTimeMillis() - timestamp) < 3500
    }

    fun setArmed(entityId: String, armed: Boolean) {
        if (armed) {
            prefs.edit().putLong("armed_$entityId", System.currentTimeMillis()).commit()
        } else {
            prefs.edit().remove("armed_$entityId").commit()
        }
    }

    // Cached values for offline/background resilience
    var cachedSensor1Val: String
        get() = getString("cached_s1_val", "---")
        set(value) = setString("cached_s1_val", value)

    var cachedSensor2Val: String
        get() = getString("cached_s2_val", "---")
        set(value) = setString("cached_s2_val", value)

    var cachedSensor3Val: String
        get() = getString("cached_s3_val", "---")
        set(value) = setString("cached_s3_val", value)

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
            "cameraEntity" to cameraEntity,
            "sensor1Entity" to sensor1Entity, "sensor1Name" to sensor1Name, "sensor1Unit" to sensor1Unit, "sensor1Icon" to sensor1Icon, "sensor1Min" to sensor1Min, "sensor1Max" to sensor1Max,
            "sensor2Entity" to sensor2Entity, "sensor2Name" to sensor2Name, "sensor2Unit" to sensor2Unit, "sensor2Icon" to sensor2Icon, "sensor2Min" to sensor2Min, "sensor2Max" to sensor2Max,
            "sensor3Entity" to sensor3Entity, "sensor3Name" to sensor3Name, "sensor3Unit" to sensor3Unit, "sensor3Icon" to sensor3Icon, "sensor3Min" to sensor3Min, "sensor3Max" to sensor3Max,
            "button1Entity" to button1Entity, "button1Name" to button1Name, "button1Icon" to button1Icon, "button1Hold" to button1Hold,
            "button2Entity" to button2Entity, "button2Name" to button2Name, "button2Icon" to button2Icon, "button2Hold" to button2Hold,
            "button3Entity" to button3Entity, "button3Name" to button3Name, "button3Icon" to button3Icon, "button3Hold" to button3Hold,
            "button4Entity" to button4Entity, "button4Name" to button4Name, "button4Icon" to button4Icon, "button4Hold" to button4Hold
        )
        val json = JSONObject(map)
        return json.toString(4)
    }

    fun importFromJson(jsonStr: String) {
        try {
            val json = JSONObject(jsonStr)
            if (json.has("serverUrl")) serverUrl = json.getString("serverUrl")
            if (json.has("token")) token = json.getString("token")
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
        } catch (e: Exception) {
            e.printStackTrace()
            throw IllegalArgumentException("File JSON non valido o corrotto: ${e.message}")
        }
    }
}
