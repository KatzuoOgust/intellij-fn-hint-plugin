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

        // Calculate cell width based on screen size
        val ideFrame = com.intellij.openapi.wm.WindowManager.getInstance().mostRecentFocusedWindow
        val screenWidth = if (ideFrame != null) {
            ideFrame.graphicsConfiguration.bounds.width
        } else {
            Toolkit.getDefaultToolkit().screenSize.width
        }
        
        val cellWidth = screenWidth / 6

        // Create table with 12 columns (one per F-key)
        val tablePanel = JBPanel<JBPanel<*>>()
        tablePanel.layout = GridLayout(2, 12, 5, 5)
        tablePanel.background = JBUI.CurrentTheme.Popup.BACKGROUND
        tablePanel.alignmentX = Component.LEFT_ALIGNMENT

        for (i in 1..12) {
            val fKey = "F$i"
            val actionName = actions[fKey] ?: ""
            tablePanel.add(createCell(fKey, actionName, cellWidth, 80))
        }

        mainPanel.add(tablePanel)
        return mainPanel
    }

    /**
     * Creates a single cell for the table layout
     */
    private fun createCell(fKey: String, actionName: String, width: Int, height: Int): JComponent {
        val cellPanel = JBPanel<JBPanel<*>>()
        cellPanel.layout = BorderLayout()
        cellPanel.background = JBUI.CurrentTheme.Popup.BACKGROUND
        cellPanel.border = JBUI.Borders.empty(6, 4, 6, 4)
        cellPanel.preferredSize = Dimension(width, height)
        
        val keyLabel = JBLabel(fKey)
        keyLabel.font = keyLabel.font.deriveFont(java.awt.Font.BOLD, 11f)
        keyLabel.foreground = JBUI.CurrentTheme.Label.foreground()
        keyLabel.horizontalAlignment = javax.swing.SwingConstants.CENTER
        
        val actionTextArea = JTextArea(actionName)
        actionTextArea.isEditable = false
        actionTextArea.isFocusable = false
        actionTextArea.background = JBUI.CurrentTheme.Popup.BACKGROUND
        actionTextArea.foreground = if (actionName.isEmpty()) {
            JBUI.CurrentTheme.Label.disabledForeground()
        } else {
            JBUI.CurrentTheme.Label.foreground()
        }
        actionTextArea.font = keyLabel.font.deriveFont(9.5f)
        actionTextArea.lineWrap = true
        actionTextArea.wrapStyleWord = true
        actionTextArea.border = null
        
        val textPanel = JBPanel<JBPanel<*>>()
        textPanel.layout = BoxLayout(textPanel, BoxLayout.Y_AXIS)
        textPanel.background = JBUI.CurrentTheme.Popup.BACKGROUND
        textPanel.border = null
        actionTextArea.alignmentX = Component.CENTER_ALIGNMENT
        textPanel.add(actionTextArea)
        
        cellPanel.add(keyLabel, BorderLayout.NORTH)
        cellPanel.add(textPanel, BorderLayout.CENTER)
        
        return cellPanel
    }

    /**
     * Disposes the popup and releases resources.
     */
    fun dispose() {
        popup?.cancel()
        popup = null
    }
}

