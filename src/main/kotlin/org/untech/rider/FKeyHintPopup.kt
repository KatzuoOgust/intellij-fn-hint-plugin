package org.untech.rider

import com.intellij.openapi.ui.popup.JBPopup
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.ui.awt.RelativePoint
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBPanel
import com.intellij.util.ui.JBUI
import java.awt.*
import javax.swing.BorderFactory
import javax.swing.Box
import javax.swing.BoxLayout
import javax.swing.JComponent

/**
 * A popup window that displays F-key action hints.
 * Shows which actions are mapped to F1-F12 keys with the current modifier combination.
 */
class FKeyHintPopup(private val actions: Map<String, String>) {
    private var popup: JBPopup? = null

    /**
     * Shows the hint popup at a fixed position on the screen.
     * The popup appears in the bottom-right corner of the screen.
     */
    fun show() {
        val content = createContent()

        popup = JBPopupFactory.getInstance()
            .createComponentPopupBuilder(content, null)
            .setRequestFocus(false)
            .setFocusable(false)
            .setMovable(false)
            .setResizable(false)
            .setCancelOnClickOutside(false)
            .setCancelOnOtherWindowOpen(false)
            .setCancelKeyEnabled(false)
            .setTitle("F-Key Shortcuts")
            .createPopup()

        // Position the popup in the bottom-right area of the screen
        val screenSize = Toolkit.getDefaultToolkit().screenSize
        val popupSize = content.preferredSize
        val x = screenSize.width - popupSize.width - 50
        val y = screenSize.height - popupSize.height - 100

        popup?.show(RelativePoint(Point(x, y)))
    }

    /**
     * Creates the visual content of the popup.
     * Displays F-key names and their corresponding actions in a grid layout.
     *
     * @return The JComponent containing the formatted hint content
     */
    private fun createContent(): JComponent {
        val mainPanel = JBPanel<JBPanel<*>>()
        mainPanel.layout = BoxLayout(mainPanel, BoxLayout.Y_AXIS)
        mainPanel.border = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(JBUI.CurrentTheme.Popup.borderColor(), 1),
            JBUI.Borders.empty(12)
        )
        mainPanel.background = JBUI.CurrentTheme.Popup.BACKGROUND

        // Sort actions by F-key number for consistent display
        val sortedActions = actions.entries.sortedBy { entry ->
            entry.key.substring(1).toIntOrNull() ?: 0
        }

        // Create a row for each F-key action
        for ((key, actionName) in sortedActions) {
            val rowPanel = JBPanel<JBPanel<*>>()
            rowPanel.layout = BoxLayout(rowPanel, BoxLayout.X_AXIS)
            rowPanel.background = JBUI.CurrentTheme.Popup.BACKGROUND
            rowPanel.alignmentX = Component.LEFT_ALIGNMENT

            // F-key label (e.g., "F1:")
            val keyLabel = JBLabel("<html><b>$key:</b></html>")
            keyLabel.foreground = JBUI.CurrentTheme.Label.foreground()

            // Action name label
            val actionLabel = JBLabel(actionName)
            actionLabel.foreground = JBUI.CurrentTheme.Label.foreground()

            rowPanel.add(keyLabel)
            rowPanel.add(Box.createHorizontalStrut(10))
            rowPanel.add(actionLabel)
            rowPanel.add(Box.createHorizontalGlue())

            mainPanel.add(rowPanel)

            // Add spacing between rows
            if (sortedActions.indexOf(key to actionName) < sortedActions.size - 1) {
                mainPanel.add(Box.createVerticalStrut(5))
            }
        }

        return mainPanel
    }

    /**
     * Disposes the popup and releases resources.
     */
    fun dispose() {
        popup?.cancel()
        popup = null
    }
}

