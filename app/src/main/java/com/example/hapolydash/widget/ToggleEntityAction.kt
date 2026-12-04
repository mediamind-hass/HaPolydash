package com.example.hapolydash.widget

import android.content.Context
import android.widget.Toast
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.action.ActionParameters.Key
import androidx.glance.appwidget.action.ActionCallback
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
        val prefs = HaPreferences(context)

        val isHold = when {
            entityId.equals(prefs.button1Entity, ignoreCase = true) -> prefs.button1Hold
            entityId.equals(prefs.button2Entity, ignoreCase = true) -> prefs.button2Hold
            entityId.equals(prefs.button3Entity, ignoreCase = true) -> prefs.button3Hold
            entityId.equals(prefs.button4Entity, ignoreCase = true) -> prefs.button4Hold
            else -> false
        }

        if (isHold) {
            if (!prefs.isCurrentlyArmed(entityId)) {
                // First tap: Arm the button (do not toggle yet!)
                prefs.setArmed(entityId, true)
                Toast.makeText(context, "⚠️ Tocca di nuovo entro 3s per confermare!", Toast.LENGTH_SHORT).show()
                try {
                    HaCompositeWidget().update(context, glanceId)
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
        }
        prefs.setToggleTimestamp(entityId)

        // Update widget immediately with optimistic state
        try {
            HaCompositeWidget().update(context, glanceId)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Call Home Assistant API in background
        val api = HomeAssistantApi(prefs, context)
        val success = api.callEntityService(entityId, "toggle")
        prefs.setButtonStatus(entityId, success)

        // Update widget with result status bar
        try {
            HaCompositeWidget().update(context, glanceId)
        } catch (_: Exception) {}

        // Clear status bar after 5 seconds and refresh widget
        CoroutineScope(Dispatchers.IO).launch {
            delay(5000)
            try {
                HaCompositeWidget().update(context, glanceId)
            } catch (_: Exception) {}
        }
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
            HaCompositeWidget().update(context, glanceId)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
