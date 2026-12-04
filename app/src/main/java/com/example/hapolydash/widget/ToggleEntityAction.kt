package com.example.hapolydash.widget

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.widget.Toast
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.action.ActionParameters.Key
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.example.hapolydash.data.HaPreferences
import com.example.hapolydash.data.HomeAssistantApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ToggleEntityAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val entityId = parameters[KEY_ENTITY_ID] ?: return
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(glanceId)
        val prefs = HaPreferences(context, appWidgetId)

        val isHold = when {
            entityId.equals(prefs.button1Entity, ignoreCase = true) -> prefs.button1Hold
            entityId.equals(prefs.button2Entity, ignoreCase = true) -> prefs.button2Hold
            entityId.equals(prefs.button3Entity, ignoreCase = true) -> prefs.button3Hold
            entityId.equals(prefs.button4Entity, ignoreCase = true) -> prefs.button4Hold
            entityId.equals(prefs.button5Entity, ignoreCase = true) -> prefs.button5Hold
            entityId.equals(prefs.button6Entity, ignoreCase = true) -> prefs.button6Hold
            entityId.equals(prefs.button7Entity, ignoreCase = true) -> prefs.button7Hold
            entityId.equals(prefs.button8Entity, ignoreCase = true) -> prefs.button8Hold
            else -> false
        }

        if (isHold) {
            if (!prefs.isCurrentlyArmed(entityId)) {
                // First tap: Arm the button & play crisp DTMF tone
                prefs.setArmed(entityId, true)
                playArmingSound()
                Toast.makeText(context, "⚠️ Tocca di nuovo entro 3s per confermare!", Toast.LENGTH_SHORT).show()
                try {
                    HaCompositeWidget().updateAll(context)
                } catch (_: Exception) {}
                return
            } else {
                // Second tap within window: Disarm and execute toggle!
                prefs.setArmed(entityId, false)
            }
        }

        // Optimistic toggle with case-insensitive matching
        when {
            entityId.equals(prefs.button1Entity, ignoreCase = true) -> prefs.cachedBtn1On = !prefs.cachedBtn1On
            entityId.equals(prefs.button2Entity, ignoreCase = true) -> prefs.cachedBtn2On = !prefs.cachedBtn2On
            entityId.equals(prefs.button3Entity, ignoreCase = true) -> prefs.cachedBtn3On = !prefs.cachedBtn3On
            entityId.equals(prefs.button4Entity, ignoreCase = true) -> prefs.cachedBtn4On = !prefs.cachedBtn4On
            entityId.equals(prefs.button5Entity, ignoreCase = true) -> prefs.cachedBtn5On = !prefs.cachedBtn5On
            entityId.equals(prefs.button6Entity, ignoreCase = true) -> prefs.cachedBtn6On = !prefs.cachedBtn6On
            entityId.equals(prefs.button7Entity, ignoreCase = true) -> prefs.cachedBtn7On = !prefs.cachedBtn7On
            entityId.equals(prefs.button8Entity, ignoreCase = true) -> prefs.cachedBtn8On = !prefs.cachedBtn8On
        }
        prefs.setToggleTimestamp(entityId)

        // Update widget immediately with optimistic state
        try {
            HaCompositeWidget().updateAll(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Call Home Assistant API in background
        val api = HomeAssistantApi(prefs, context)
        val success = api.callEntityService(entityId, "toggle")
        prefs.setButtonStatus(entityId, success)

        if (success) {
            playSuccessSound() // Official system confirmation chime for success!
        } else {
            playErrorSound() // Error tone for failure
        }

        // Update widget with result status bar
        try {
            HaCompositeWidget().updateAll(context)
        } catch (_: Exception) {}

        // Clear status bar after 5 seconds and refresh widget
        CoroutineScope(Dispatchers.IO).launch {
            delay(5000)
            try {
                HaCompositeWidget().updateAll(context)
            } catch (_: Exception) {}
        }
    }

    private fun playArmingSound() {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
            toneGen.startTone(ToneGenerator.TONE_DTMF_1, 100)
        } catch (_: Exception) {}
    }

    private fun playSuccessSound() {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 95)
            toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 250)
        } catch (_: Exception) {}
    }

    private fun playErrorSound() {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90)
            toneGen.startTone(ToneGenerator.TONE_SUP_ERROR, 250)
        } catch (_: Exception) {}
    }

    companion object {
        val KEY_ENTITY_ID = Key<String>("entity_id")
    }
}

class RefreshWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        try {
            HaCompositeWidget().updateAll(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
