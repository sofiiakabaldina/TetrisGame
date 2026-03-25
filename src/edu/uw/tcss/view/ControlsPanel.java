package edu.uw.tcss.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;


/**
 * Panel to display game controls information.
 * This panel shows all keyboard controls available to the player,
 * including movement, rotation, and game state controls.
 *
 * @author Sofiia Kabaldina and Makani Malawo
 * @version Fall 2025
 */
public final class ControlsPanel extends JPanel {
    /** The width of the controls panel in pixels. */
    private static final int PANEL_WIDTH = 270;

    /** The preferred height of the controls panel in pixels. */
    private static final int PANEL_HEIGHT = 270;

    /** The font family used for all text labels. */
    private static final String DIALOG_FONT = "Dialog";

    /** The font used for the panel title (bold, 18pt). */
    private static final Font TITLE_FONT = new Font(DIALOG_FONT, Font.BOLD, 18);

    /** The font used for control descriptions (plain, 14pt). */
    private static final Font CONTROL_FONT = new Font(DIALOG_FONT, Font.PLAIN, 14);

    /** The padding space before the Title in pixels. */
    private static final int TITLE_PADDING = 17;

    /** The padding space between title and separator elements in pixels. */
    private static final int PADDING = 5;

    /** The padding space between separator and controls instructions in pixels. */
    private static final int S_CONTROLS_PADDING = 5;

    /** The horizontal gap between action labels and key labels. */
    private static final int H_GAP = 10;

    /** The vertical gap between action labels and key labels. */
    private static final int V_GAP = 0;

    /** The font size for key binding labels. */
    private static final int KEY_LABEL_FONT_SIZE = 14;

    /** The vertical spacing between control rows in pixels. */
    private static final int ROW_SPACING = 3;

    /** Background image */
    private final Image myBackgroundImage = new ImageIcon(
            "src/edu/uw/tcss/images/ControlsChristmasLights.jpg").getImage();

    /**
     * Constructs a new ControlsPanel with game control information.
     * Sets up the panel's appearance and layout.
     */
    public ControlsPanel() {
        super();
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setOpaque(false);
        setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        layoutControls();
    }

    /** Draw the background image */
    @Override
    protected void paintComponent(final Graphics theGraphics) {
        super.paintComponent(theGraphics);
        theGraphics.drawImage(myBackgroundImage, 0, 0, getWidth(), getHeight(), this);
    }


    /**
     * Creates and arranges all control labels in the panel.
     * Adds a title, separator line, and rows for each game control,
     * with spacing between elements.
     */
    private void layoutControls() {
        // Add title
        add(Box.createVerticalStrut(TITLE_PADDING));
        final JLabel titleLabel = new JLabel("Game Controls");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(titleLabel);

        add(Box.createVerticalStrut(PADDING));

        // Add separator line
        final JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
        final int sideMargin = 40;
        separator.setMaximumSize(new Dimension(PANEL_WIDTH - sideMargin, 2));
        add(separator);

        add(Box.createVerticalStrut(S_CONTROLS_PADDING));

        controlPanelInstructions();

        add(Box.createVerticalGlue());
    }

    /**
     * Controls instructions
     */
    private void controlPanelInstructions() {
        // Add control instructions
        addControlRow("Move Left:", "← or A");
        addControlRow("Move Right:", "→ or D");
        addControlRow("Move Down:", "↓ or S");
        addControlRow("Rotate Right:", "↑ or W");
        addControlRow("Rotate Left:", "Z");
        addControlRow("Hold Piece:", "C");
        addControlRow("Drop Piece:", "Space");
        addControlRow("Pause:", "P");
        addControlRow("Mute:", "M");
    }

    /**
     * Creates a single row displaying a control action and its key binding.
     * The action description is left-aligned and the key binding is right-aligned
     * within the row, creating a two-column layout.
     *
     * @param theAction the description of the game action
     * @param theKey the keyboard key(s) that perform this action
     */
    private void addControlRow(final String theAction, final String theKey) {
        final JPanel rowPanel = new JPanel();

        rowPanel.setLayout(new BorderLayout(H_GAP, V_GAP));
        rowPanel.setBackground(Color.WHITE);

        final int sideMargin = 100;
        final int rowPanelHeight = 30;
        rowPanel.setMaximumSize(new Dimension(PANEL_WIDTH - sideMargin, rowPanelHeight));

        // Action label (left-aligned)
        final JLabel actionLabel = new JLabel(theAction);
        actionLabel.setFont(CONTROL_FONT);
        actionLabel.setHorizontalAlignment(SwingConstants.LEFT);

        // Key label (right-aligned)
        final JLabel keyLabel = new JLabel(theKey);
        keyLabel.setFont(new Font(DIALOG_FONT, Font.BOLD, KEY_LABEL_FONT_SIZE));
        keyLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        rowPanel.add(actionLabel, BorderLayout.WEST);
        rowPanel.add(keyLabel, BorderLayout.EAST);

        add(rowPanel);
        add(Box.createVerticalStrut(ROW_SPACING));
    }
}
