package org.untech.rider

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

/**
 * A popup window that displays F-key action hints.
 * Shows which actions are mapped to F1-F12 keys with the current modifier combination.
 */
class FKeyHintPopup(private val actions: Map<String, String>, private val modifiers: Int) {
    private var popup: JBPopup? = null

    /**
     * Shows the hint popup at a fixed position on the screen.
     * The popup appears at the bottom-center of the screen.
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

        // Calculate position at bottom-center of the screen
        val screenSize = Toolkit.getDefaultToolkit().screenSize
        content.size = content.preferredSize
        val popupSize = content.preferredSize
        val x = (screenSize.width - popupSize.width) / 2
        val y = screenSize.height - popupSize.height - 80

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
     * Displays F-key names and their corresponding actions in a table layout with 12 columns.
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

        // Create table with 12 columns (one per F-key)
        val tablePanel = JBPanel<JBPanel<*>>()
        tablePanel.layout = GridLayout(2, 12, 5, 5) // 2 rows, 12 columns, 5px gaps
        tablePanel.background = JBUI.CurrentTheme.Popup.BACKGROUND
        tablePanel.alignmentX = Component.LEFT_ALIGNMENT

        // Fill table with F1-F12 data
        for (i in 1..12) {
            val fKey = "F$i"
            val actionName = actions[fKey] ?: ""
            
            // Create cell panel
            val cellPanel = JBPanel<JBPanel<*>>()
            cellPanel.layout = BorderLayout()
            cellPanel.background = JBUI.CurrentTheme.Popup.BACKGROUND
            cellPanel.border = JBUI.Borders.empty(4)
            cellPanel.preferredSize = Dimension(120, 40) // Limited width per cell
            
            // F-key label at top
            val keyLabel = JBLabel(fKey)
            keyLabel.font = keyLabel.font.deriveFont(java.awt.Font.BOLD)
            keyLabel.foreground = JBUI.CurrentTheme.Label.foreground()
            keyLabel.horizontalAlignment = javax.swing.SwingConstants.CENTER
            
            // Action label at bottom (wrapped)
            val actionLabel = JBLabel("<html><div style='text-align: center; width: 110px;'>$actionName</div></html>")
            actionLabel.foreground = if (actionName.isEmpty()) {
                JBUI.CurrentTheme.Label.disabledForeground()
            } else {
                JBUI.CurrentTheme.Label.foreground()
            }
            actionLabel.horizontalAlignment = javax.swing.SwingConstants.CENTER
            actionLabel.font = actionLabel.font.deriveFont(actionLabel.font.size - 1.0f)
            
            cellPanel.add(keyLabel, BorderLayout.NORTH)
            cellPanel.add(actionLabel, BorderLayout.CENTER)
            
            tablePanel.add(cellPanel)
        }

        mainPanel.add(tablePanel)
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

