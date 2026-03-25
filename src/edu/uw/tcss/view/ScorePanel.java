package edu.uw.tcss.view;
import edu.uw.tcss.model.GameEvent;
import edu.uw.tcss.model.TetrisGame;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Image;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Panel to display game information: score, lines, and level.
 * This panel uses a vertical grid layout to show three statistics,
 * each with a label and value that can be updated during gameplay.
 *
 * @author Sofiia Kabaldina and Makani Malawo
 * @version Fall 2025
 */
public final class ScorePanel extends JPanel implements PropertyChangeListener {

    /** The width of the score panel in pixels. */
    private static final int PANEL_WIDTH = 270;

    /** The  height of the score panel in pixels. */
    private static final int PANEL_HEIGHT = 270;

    /** The font family used for all text labels. */
    private static final String DIALOG_FONT = "Dialog";

    /** The label text for the score. */
    private static final String SCORE_LABEL = "Score:";

    /** The label text for lines cleared. */
    private static final String LINES_LABEL = "Lines:";

    /** The label text for current level. */
    private static final String LEVEL_LABEL = "Level:";

    /** lines needed to clear to progress to the next level. */
    private static final String NEXT_LEVEL_LABEL = "Lines Needed to Level Up:";

    /** The font used for stat title labels (bold, 16pt). */
    private static final Font TITLE_FONT = new Font(DIALOG_FONT, Font.BOLD, 16);

    /** The font used for stat value labels (plain, 24pt). */
    private static final Font VALUE_FONT = new Font(DIALOG_FONT, Font.PLAIN, 24);

    /** The number of rows in the main grid layout. */
    private static final int ROW_COUNT = 4;

    /** The number of columns in the main grid layout. */
    private static final int COLUMN_COUNT = 1;

    /** The horizontal gap between grid cells. */
    private static final int H_GAP = 10;

    /** The vertical gap between grid cells. */
    private static final int V_GAP = 10;

    /** The horizontal spacing between title and value in each stat panel. */
    private static final int STAT_HORIZONTAL_SPACING = 0;

    /** The vertical spacing between title and value in each stat panel. */
    private static final int STAT_VERTICAL_SPACING = 5;

    /** The current player sore. */
    private int myScore;

    /** The current number of  lines cleared. */
    private int myLines;

    /** The current game level. */
    private int myLevel;

    /** Tracks if the game is currently running. */
    private boolean myIsGameRunning;

    /** Background image */
    private final Image myBackgroundImage = new ImageIcon(
            "src/edu/uw/tcss/images/ScoreChristmasLights.jpg").getImage();


    /**
     * Constructs a new ScorePanel with initial game statistics.
     * Sets up the panel layout, resets stats to starting values,
     * and adds the initial stat display labels.
     */
    public ScorePanel(final TetrisGame theGame) {
        super();
        // Register as listener
        theGame.addPropertyChangeListener(this);

        setupPanel();
        resetStats();
        addStatLabels();
    }

    /** Draw the background image */
    @Override
    protected void paintComponent(final Graphics theGraphics) {
        super.paintComponent(theGraphics);
        theGraphics.drawImage(myBackgroundImage, 0, 0, getWidth(), getHeight(), this);
    }

    /**
     * Responds to property change events from the TetrisGame.
     * Updates score, lines, and level when relevant events are received.
     *
     * @param theEvent the property change event
     */
    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {

        // Listen for GameStateChanged
        if (theEvent.getNewValue() instanceof final GameEvent.GameStateChanged e) {
            if (e.newState() == edu.uw.tcss.model.GameControls.GameState.NEW) {
                resetStats();
                myIsGameRunning = false;  // Game not running yet
                updateDisplay();
            } else if (e.newState() == edu.uw.tcss.model.GameControls.GameState.RUNNING) {
                myIsGameRunning = true;  // Game is now running
            }
        }

        // Listen for RowsCleared events
        if (theEvent.getNewValue() instanceof final GameEvent.RowsCleared e) {
            final int rowsCleared = e.count();
            myLines += rowsCleared;
            calculateScore(rowsCleared);
            updateLevel();
            updateDisplay();
        }

        // Listen for FrozenBlocksChanged ONLY when game is running
        if (theEvent.getNewValue() instanceof GameEvent.FrozenBlocksChanged && myIsGameRunning) {
            final int frozenPieceDropped = 4;
            myScore += frozenPieceDropped;
            updateDisplay();
        }
    }
    /**
     * Calculates and adds points based on lines cleared and current level.
     *
     * @param theRowsCleared number of rows just cleared (1-4)
     */

    private void calculateScore(final int theRowsCleared) {
        final int[] lineClearPoints = {40, 100, 300, 1200};

        // Check how many rows were cleared and calculate points
        final int points = lineClearPoints[theRowsCleared - 1] * myLevel;

        // Add the calculated points to total score
        myScore += points;
    }

    /**
     * Updates the level based on total lines cleared.
     * Every 10 lines cleared = level up.
     */
    private void updateLevel() {
        final int requiredLines = 10;
        myLevel = (myLines / requiredLines) + 1;
    }

    /**
     * Calculates how many lines are needed to reach the next level.
     *
     * @return the number of lines needed for next level
     */
    private int getLinesNeededForNextLevel() {
        final int nextLevelThreshold = myLevel * 10;
        return nextLevelThreshold - myLines;
    }

    /**
     * Sets up the panel's appearance and layout.
     * Sets the preferred size, background color, border,
     * and establishes a 3x1 grid layout for the game stats.
     */
    private void setupPanel() {
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setOpaque(false);
        setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        setLayout(new GridLayout(ROW_COUNT, COLUMN_COUNT, H_GAP, V_GAP));
    }

    /**
     * Resets all game stats to their initial values.
     * Score and lines are set to 0, and level is set to 1.
     */
    private void resetStats() {
        myScore = 0;
        myLines = 0;
        myLevel = 1;
        myIsGameRunning = false;
    }

    /**
     * Adds the three stat display panels (score, lines, level) to this container.
     * Each stat is created with its corresponding label and initial value.
     */
    private void addStatLabels() {
        add(createStatPanel(SCORE_LABEL, myScore));
        add(createStatPanel(LINES_LABEL, myLines));
        add(createStatPanel(LEVEL_LABEL, myLevel));

        // Calculate lines needed for next level
        final int linesNeeded = getLinesNeededForNextLevel();
        add(createStatPanel(NEXT_LEVEL_LABEL, linesNeeded));
    }

    /**
     * Creates a panel to display a single game stat with a title and value.
     * The panel will center-align the label above the value.
     * @param theLabel the title text for this statistic
     * @param theValue the numeric value to display
     *  @return a JPanel containing the formatted statistic display
     */
    private JPanel createStatPanel(final String theLabel, final int theValue) {
        final JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setOpaque(false);

        final JLabel titleLabel = new JLabel(theLabel);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JLabel valueLabel = new JLabel(String.valueOf(theValue));
        valueLabel.setFont(VALUE_FONT);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalGlue());

        panel.add(titleLabel);
        panel.add(Box.createRigidArea(new Dimension(STAT_HORIZONTAL_SPACING,
                STAT_VERTICAL_SPACING)));
        panel.add(valueLabel);

        panel.add(Box.createVerticalGlue());

        return panel;
    }

    /**
     * Gets the current score.
     *
     * @return the current score value
     */
    public int getScore() {
        return myScore;
    }

    /**
     * Gets the current lines cleared count.
     *
     * @return the current lines cleared
     */
    public int getLines() {
        return myLines;
    }

    /**
     * Gets the current level.
     *
     * @return the current level
     */
    public int getLevel() {
        return myLevel;
    }

    /**
     * Updates the panel display with current game stats.
     * Removes all existing components, recreates the stat panels
     * with updated values, and repaints the panel.
     */
    private void updateDisplay() {
        removeAll();
        add(createStatPanel(SCORE_LABEL, myScore));
        add(createStatPanel(LINES_LABEL, myLines));
        add(createStatPanel(LEVEL_LABEL, myLevel));

        // Calculate and display lines needed for next level
        final int linesNeeded = getLinesNeededForNextLevel();
        add(createStatPanel(NEXT_LEVEL_LABEL, linesNeeded));  // ← ADD THIS

        revalidate();
        repaint();
    }
}