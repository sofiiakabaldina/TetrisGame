package edu.uw.tcss.view;


import edu.uw.tcss.model.HighScore;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;


/**
 * A sliding panel that appears when the game ends.
 * Slides up from the bottom of the screen with game over information.
 *
 * @author Sofiia Kabaldina
 * @version Fall 2025
 */
public final class GameOverPanel extends JPanel {

    /** Large spacing*/
    private static final int LARGE_SPACING = 50;

    /** Medium spacing*/
    private static final int MEDIUM_SPACING = 40;

    /** Gap between the regular labels */
    private static final int REG_LABEL_GAP = 10;

    /** The background color of the panel. */
    private static final Color BACKGROUND_COLOR = new Color(0, 0, 0, 200); // Semi-transparent black

    /** The font family used for all text labels. */
    private static final String DIALOG_FONT = "Dialog";

    /** Font for the title. */
    private static final Font TITLE_FONT = new Font(DIALOG_FONT, Font.BOLD, 48);

    /** Font for the message. */
    private static final Font MESSAGE_FONT = new Font(DIALOG_FONT, Font.PLAIN, 20);

    /** Font for the instructions. */
    private static final Font INSTRUCTIONS_FONT = new Font(DIALOG_FONT, Font.ITALIC, 16);

    /** Font for high score label. */
    private static final Font HIGHSCORE_LABEL_FONT = new Font(DIALOG_FONT, Font.BOLD, 18);

    /** Font for high score initials. */
    private static final Font HIGHSCORE_INITIALS_FONT = new Font(DIALOG_FONT, Font.BOLD, 24);

    /** Font for high score value. */
    private static final Font HIGHSCORE_VALUE_FONT = new Font(DIALOG_FONT, Font.BOLD, 36);

    /** The final score. */
    private int myScore;

    /** The final lines cleared. */
    private int myLines;

    /** The final level reached. */
    private int myLevel;

    /** High score manager. */
    private final HighScore myHighScoreManager;

    /**
     * Constructs a new GameOverPanel.
     *
     * @param theScore the final score
     * @param theLines the final lines cleared
     * @param theLevel the final level reached
     */
    public GameOverPanel(final int theScore, final int theLines, final int theLevel,
                         final HighScore theHighScoreManager) {
        super();
        myScore = theScore;
        myLines = theLines;
        myLevel = theLevel;
        myHighScoreManager = theHighScoreManager;

        setOpaque(false); // Make transparent initially
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        setupComponents();
    }

    /**
     * Sets up the panel components.
     */
    private void setupComponents() {
        // Add spacing
        add(Box.createVerticalStrut(LARGE_SPACING));

        // Game Over title
        final JLabel titleLabel = new JLabel("GAME OVER");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(Color.RED);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(titleLabel);

        add(Box.createVerticalStrut(MEDIUM_SPACING));

        // Final stats
        setupFinalStats();

        // Instructions
        setupInstructions();

        // Top Score
        add(Box.createVerticalStrut(MEDIUM_SPACING));
        addHighScoreDisplay();

        add(Box.createVerticalGlue());
    }

    private void setupFinalStats() {
        final JLabel scoreLabel = new JLabel("Final Score: " + myScore);
        scoreLabel.setFont(MESSAGE_FONT);
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(scoreLabel);

        add(Box.createVerticalStrut(REG_LABEL_GAP));

        final JLabel linesLabel = new JLabel("Lines Cleared: " + myLines);
        linesLabel.setFont(MESSAGE_FONT);
        linesLabel.setForeground(Color.WHITE);
        linesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(linesLabel);

        add(Box.createVerticalStrut(REG_LABEL_GAP));

        final JLabel levelLabel = new JLabel("Level Reached: " + myLevel);
        levelLabel.setFont(MESSAGE_FONT);
        levelLabel.setForeground(Color.WHITE);
        levelLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(levelLabel);

        add(Box.createVerticalStrut(MEDIUM_SPACING));
    }

    private void setupInstructions() {
        final JLabel instructionLabel1 = new JLabel("Press 'N'");
        instructionLabel1.setFont(INSTRUCTIONS_FONT);
        instructionLabel1.setForeground(Color.LIGHT_GRAY);
        instructionLabel1.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(instructionLabel1);

        add(Box.createVerticalStrut(REG_LABEL_GAP));

        final JLabel instructionLabel2 = new JLabel("or 'File > New Game'");
        instructionLabel2.setFont(INSTRUCTIONS_FONT);
        instructionLabel2.setForeground(Color.LIGHT_GRAY);
        instructionLabel2.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(instructionLabel2);

        add(Box.createVerticalStrut(REG_LABEL_GAP));

        final JLabel instructionLabel3 = new JLabel("to play again");
        instructionLabel3.setFont(INSTRUCTIONS_FONT);
        instructionLabel3.setForeground(Color.LIGHT_GRAY);
        instructionLabel3.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(instructionLabel3);
    }

    @Override
    protected void paintComponent(final Graphics theG) {
        super.paintComponent(theG);
        final Graphics2D g2d = (Graphics2D) theG;

        // Draw semi-transparent background
        g2d.setColor(BACKGROUND_COLOR);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }

    /**
     * Updates the displayed statistics.
     *
     * @param theScore the final score
     * @param theLines the final lines cleared
     * @param theLevel the final level reached
     */
    public void updateStats(final int theScore, final int theLines, final int theLevel) {
        myScore = theScore;
        myLines = theLines;
        myLevel = theLevel;

        // Recreate components with new values
        removeAll();
        setupComponents();
        revalidate();
        repaint();
    }
    private void addHighScoreDisplay() {
        // Get the top score from the high score manager
        final List<HighScore> topScores = myHighScoreManager.getMaxScores();

        if (!topScores.isEmpty()) {
            displayHighScore(topScores);
        } else {
            // No high scores yet
            final JLabel noScoreLabel = new JLabel("No high scores yet!");
            noScoreLabel.setFont(HIGHSCORE_LABEL_FONT);
            noScoreLabel.setForeground(Color.GRAY);
            noScoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            add(noScoreLabel);
        }
    }

    private void displayHighScore(final List<HighScore> theTopScores) {
        final HighScore topScore = theTopScores.getFirst();  // Get #1 score
        final String initials = topScore.getInitials();
        final int score = topScore.getScore();

        // "TOP SCORE:"
        final JLabel topScoreLabel = new JLabel("TOP SCORE:");
        topScoreLabel.setFont(HIGHSCORE_LABEL_FONT);
        topScoreLabel.setForeground(Color.YELLOW);
        topScoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(topScoreLabel);

        add(Box.createVerticalStrut(REG_LABEL_GAP));

        // Initials
        final JLabel initialsLabel = new JLabel(initials);
        initialsLabel.setFont(HIGHSCORE_INITIALS_FONT);
        initialsLabel.setForeground(Color.WHITE);
        initialsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(initialsLabel);

        add(Box.createVerticalStrut(REG_LABEL_GAP));

        // Score
        final JLabel scoreValueLabel = new JLabel(String.format("%,d", score));
        scoreValueLabel.setFont(HIGHSCORE_VALUE_FONT);
        scoreValueLabel.setForeground(Color.WHITE);
        scoreValueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(scoreValueLabel);
    }
}