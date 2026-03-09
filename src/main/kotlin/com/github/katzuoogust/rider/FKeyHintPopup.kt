package com.github.katzuoogust.rider

import com.intellij.openapi.ui.popup.JBPopup
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.ui.awt.RelativePoint
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBPanel
import com.intellij.util.ui.JBUI
import java.awt.*
import javax.swing.BorderFactory
import javax.swing.BoxLayout
import javax.swing.JComponent
import javax.swing.JTextArea

/**
 * A popup window that displays F-key action hints.
 * Shows which actions are mapped to F1-F12 keys with the current modifier combination.
 */
class FKeyHintPopup(private val actions: Map<String, String>, private val modifiers: Int) {
    private var popup: JBPopup? = null

    /**
     * Shows the hint popup at a fixed position on the screen.
     * The popup appears at the bottom-center of the screen where the IDE is located.
     */
    fun show() {
        val content = createContent()
        val title = buildTitle()

        popup = JBPopupFactory.getInstance()
            .createComponentPopupBuilder(content, null)
            .setRequestFocus(false)
            .setFocusable(false)
            .setMovable(false)
            .setResizable(false)
            .setCancelOnClickOutside(false)
            .setCancelOnOtherWindowOpen(false)
            .setCancelKeyEnabled(false)
            .setTitle(title)
            .createPopup()

        // Get the active IDE frame to position on the correct screen
        val ideFrame = com.intellij.openapi.wm.WindowManager.getInstance().mostRecentFocusedWindow
        val screenBounds = if (ideFrame != null) {
            ideFrame.graphicsConfiguration.bounds
        } else {
            // Fallback to default screen
            val screenSize = Toolkit.getDefaultToolkit().screenSize
            Rectangle(0, 0, screenSize.width, screenSize.height)
        }
        
        // Calculate position at bottom-center of the IDE's screen
        content.size = content.preferredSize
        val popupSize = content.preferredSize
        val x = screenBounds.x + (screenBounds.width - popupSize.width) / 2
        val y = screenBounds.y + screenBounds.height - popupSize.height - 80

        popup?.showInScreenCoordinates(content, Point(x, y))
    }

    /**
     * Builds the title showing pressed modifiers
     */
    private fun buildTitle(): String {
        val parts = mutableListOf<String>()
        
        if ((modifiers and java.awt.event.KeyEvent.CTRL_DOWN_MASK) != 0) {
            parts.add("Ctrl")
        }
        if ((modifiers and java.awt.event.KeyEvent.ALT_DOWN_MASK) != 0) {
            parts.add("Alt")
        }
        if ((modifiers and java.awt.event.KeyEvent.SHIFT_DOWN_MASK) != 0) {
            parts.add("Shift")
        }
        
        return if (parts.isEmpty()) {
            "F-Key Shortcuts"
        } else {
            "${parts.joinToString("+")} + F-Keys"
        }
    }

    /**
     * Creates the visual content of the popup.
     * Displays F-key names and their corresponding actions in a table layout with 2 columns and 12 rows.
     *
     * @return The JComponent containing the formatted hint content
     */
    private fun createContent(): JComponent {
        val mainPanel = JBPanel<JBPanel<*>>()
        mainPanel.layout = BoxLayout(mainPanel, BoxLayout.Y_AXIS)
        mainPanel.border = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(JBUI.CurrentTheme.Popup.borderColor(true), 1),
            JBUI.Borders.empty(12)
        )
        mainPanel.background = JBUI.CurrentTheme.Popup.BACKGROUND

        // Get screen dimensions for responsive sizing
        val ideFrame = com.intellij.openapi.wm.WindowManager.getInstance().mostRecentFocusedWindow
        val screenBounds = if (ideFrame != null) {
            ideFrame.graphicsConfiguration.bounds
        } else {
            val screenSize = Toolkit.getDefaultToolkit().screenSize
            Rectangle(0, 0, screenSize.width, screenSize.height)
        }
        
        // Calculate popup width: 80% of screen width, max 800px
        val popupWidth = minOf((screenBounds.width * 0.8).toInt(), 800)
        val fKeyColumnWidth = 50 // Fixed width for F-key column
        
        // Create container for all rows
        val tablePanel = JBPanel<JBPanel<*>>()
        tablePanel.layout = BoxLayout(tablePanel, BoxLayout.Y_AXIS)
        tablePanel.background = JBUI.CurrentTheme.Popup.BACKGROUND
        tablePanel.alignmentX = Component.LEFT_ALIGNMENT

        // Fill table with F1-F12 data
        for (i in 1..12) {
            val fKey = "F$i"
            val actionName = actions[fKey] ?: ""
            
            // Create row panel
            val rowPanel = JBPanel<JBPanel<*>>()
            rowPanel.layout = BorderLayout(5, 0)
            rowPanel.background = JBUI.CurrentTheme.Popup.BACKGROUND
            rowPanel.preferredSize = Dimension(popupWidth, 30)
            rowPanel.maximumSize = Dimension(Int.MAX_VALUE, 30)
            
            // First column: F-key label with fixed width
            val keyLabel = JBLabel(fKey)
            keyLabel.font = keyLabel.font.deriveFont(java.awt.Font.BOLD)
            keyLabel.foreground = JBUI.CurrentTheme.Label.foreground()
            keyLabel.horizontalAlignment = javax.swing.SwingConstants.CENTER
            keyLabel.verticalAlignment = javax.swing.SwingConstants.TOP
            keyLabel.border = JBUI.Borders.empty(6, 4, 6, 4)
            keyLabel.preferredSize = Dimension(fKeyColumnWidth, 30)
            
            // Second column: Action name using JLabel for single line
            val displayName = splitPascalCase(actionName)
            val actionLabel = JBLabel(displayName)
            actionLabel.foreground = if (actionName.isEmpty()) {
                JBUI.CurrentTheme.Label.disabledForeground()
            } else {
                JBUI.CurrentTheme.Label.foreground()
            }
            actionLabel.verticalAlignment = javax.swing.SwingConstants.TOP
            actionLabel.border = JBUI.Borders.empty(6, 4, 6, 4)
            
            rowPanel.add(keyLabel, BorderLayout.WEST)
            rowPanel.add(actionLabel, BorderLayout.CENTER)
            
            tablePanel.add(rowPanel)
        }

        mainPanel.add(tablePanel)
        return mainPanel
    }

    private fun splitPascalCase(text: String): String {
        if (text.isEmpty()) return text
        return text.replace(Regex("([a-z])([A-Z])"), "$1 $2")
                   .replace(Regex("([A-Z]+)([A-Z][a-z])"), "$1 $2")
    }

    /**
     * Disposes the popup and releases resources.
     */
    fun dispose() {
        popup?.cancel()
        popup = null
    }
}

