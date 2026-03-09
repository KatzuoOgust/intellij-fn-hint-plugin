package com.github.katzuoogust.rider

import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationActivationListener
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.logger
import com.intellij.openapi.wm.IdeFrame
import java.awt.AWTEvent
import java.awt.KeyboardFocusManager
import java.awt.Toolkit
import java.awt.event.AWTEventListener
import java.awt.event.KeyEvent

/**
 * Service that monitors keyboard events and shows F-key hints when modifier keys are pressed.
 * This service is initialized when the application starts and remains active throughout the session.
 */
@Service
class FKeyHintService : Disposable {
    private val logger = logger<FKeyHintService>()
    private val eventListener: AWTEventListener
    private var currentModifiers = 0
    private var popup: FKeyHintPopup? = null

    init {
        logger.info("FKeyHintService initialized")

        // Create an AWT event listener to monitor all keyboard events
        eventListener = AWTEventListener { event ->
            if (event is KeyEvent) {
                handleKeyEvent(event)
            }
        }

        // Register the listener with the AWT toolkit to receive all key events
        Toolkit.getDefaultToolkit().addAWTEventListener(
            eventListener,
            AWTEvent.KEY_EVENT_MASK
        )
    }

    /**
     * Handles keyboard events to detect when modifier keys (Ctrl, Alt, Shift) are pressed or released.
     * Shows or hides the F-key hint popup accordingly.
     */
    private fun handleKeyEvent(event: KeyEvent) {
        when (event.id) {
            KeyEvent.KEY_PRESSED -> {
                // Calculate the current combination of modifier keys
                val modifiers = event.modifiersEx and (
                    KeyEvent.CTRL_DOWN_MASK or
                    KeyEvent.ALT_DOWN_MASK or
                    KeyEvent.SHIFT_DOWN_MASK
                )

                // Only show hints if modifiers changed and at least one is pressed
                if (modifiers != 0 && modifiers != currentModifiers) {
                    currentModifiers = modifiers
                    showHints(modifiers)
                }
            }

            KeyEvent.KEY_RELEASED -> {
                // Recalculate modifiers after key release
                val modifiers = event.modifiersEx and (
                    KeyEvent.CTRL_DOWN_MASK or
                    KeyEvent.ALT_DOWN_MASK or
                    KeyEvent.SHIFT_DOWN_MASK
                )

                // If all modifiers are released, hide the hints
                if (modifiers == 0) {
                    currentModifiers = 0
                    hideHints()
                }
            }
        }
    }

    /**
     * Shows a popup with F-key action hints for the given modifier combination.
     *
     * @param modifiers The bitmask of currently pressed modifier keys
     */
    private fun showHints(modifiers: Int) {
        val actions = getFKeyActions(modifiers)

        // Only show popup if there are any actions mapped to F-keys with these modifiers
        if (actions.isEmpty()) {
            hideHints()
            return
        }

        ApplicationManager.getApplication().invokeLater {
            popup?.dispose()
            popup = FKeyHintPopup(actions, modifiers)
            popup?.show()
        }
    }

    /**
     * Hides the current F-key hint popup if it's visible.
     */
    private fun hideHints() {
        ApplicationManager.getApplication().invokeLater {
            popup?.dispose()
            popup = null
        }
    }

    /**
     * Retrieves all actions mapped to F1-F12 keys with the given modifiers.
     *
     * @param modifiers The bitmask of modifier keys (Ctrl, Alt, Shift)
     * @return A map of F-key names (F1-F12) to their action descriptions
     */
    private fun getFKeyActions(modifiers: Int): Map<String, String> {
        val keymap = com.intellij.openapi.keymap.KeymapManager.getInstance()?.activeKeymap
        if (keymap == null) {
            logger.warn("No active keymap found")
            return emptyMap()
        }

        val actions = mutableMapOf<String, String>()
        val actionManager = com.intellij.openapi.actionSystem.ActionManager.getInstance()

        // Iterate through all F-keys (F1 to F12)
        for (fKey in KeyEvent.VK_F1..KeyEvent.VK_F12) {
            val keyStroke = javax.swing.KeyStroke.getKeyStroke(fKey, modifiers)
            val actionIds = keymap.getActionIds(keyStroke)

            if (actionIds.isNotEmpty()) {
                // Get the first action mapped to this keystroke
                val actionId = actionIds[0]
                val action = actionManager.getAction(actionId)

                // Get the action's display name, falling back to the action ID if not available
                val actionName = (action?.templatePresentation?.text ?: actionId).trim()
                val fKeyName = "F${fKey - KeyEvent.VK_F1 + 1}"
                actions[fKeyName] = actionName
            }
        }

        return actions
    }

    /**
     * Cleanup method called when the service is disposed.
     * Removes the event listener and closes any open popups.
     */
    override fun dispose() {
        logger.info("FKeyHintService disposed")
        Toolkit.getDefaultToolkit().removeAWTEventListener(eventListener)
        popup?.dispose()
    }
}

/**
 * Application activation listener that ensures the service is initialized.
 */
class FKeyHintApplicationListener : ApplicationActivationListener {
    override fun applicationActivated(ideFrame: IdeFrame) {
        // Ensure the service is initialized
        ApplicationManager.getApplication().getService(FKeyHintService::class.java)
    }
}

