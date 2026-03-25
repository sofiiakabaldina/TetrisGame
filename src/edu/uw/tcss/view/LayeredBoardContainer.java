package edu.uw.tcss.view;
import edu.uw.tcss.model.HighScore;
import java.awt.Dimension;
import java.util.EventObject;
import javax.swing.JLayeredPane;
import javax.swing.Timer;

/**
 * A container that holds the game board and manages the sliding game over panel.
 * Uses JLayeredPane to overlay the game over panel on top of the game board.
 *
 * @author Sofiia Kabaldina
 * @version Fall 2025
 */
public final class LayeredBoardContainer extends JLayeredPane {

    /** The speed of the slide animation in pixels per frame. */
    private static final int SLIDE_SPEED = 10;

    /** The height of the game over panel. */
    private static final int PANEL_HEIGHT = 600;

    /** The width of the container. */
    private static final int CONTAINER_WIDTH = 300;

    /** The height of the container. */
    private static final int CONTAINER_HEIGHT = 600;

    /** The sliding game over panel. */
    private GameOverPanel myGameOverPanel;

    /** Timer for the sliding animation. */
    private Timer mySlideTimer;

    /**
     * Constructs a new LayeredBoardContainer.
     *
     * @param theGameBoard the game board panel to display
     */
    public LayeredBoardContainer(final GameBoardPanel theGameBoard) {
        super();

        setPreferredSize(new Dimension(CONTAINER_WIDTH, CONTAINER_HEIGHT));
        setLayout(null);

        // Add game board at the bottom layer
        theGameBoard.setBounds(0, 0, CONTAINER_WIDTH, CONTAINER_HEIGHT);
        add(theGameBoard, JLayeredPane.DEFAULT_LAYER);
    }

    /**
     * Shows the game over panel with a sliding animation.
     *
     * @param theScore the final score
     * @param theLines the final lines cleared
     * @param theLevel the final level reached
     */
    public void showGameOver(final int theScore, final int theLines, final int theLevel,
                             final HighScore theHighScoreManager) {
        // Create or update the game over panel
        if (myGameOverPanel == null) {
            myGameOverPanel = new GameOverPanel(theScore, theLines, theLevel, theHighScoreManager);
            myGameOverPanel.setBounds(0, CONTAINER_HEIGHT, CONTAINER_WIDTH, PANEL_HEIGHT);
            add(myGameOverPanel, JLayeredPane.POPUP_LAYER);
        } else {
            myGameOverPanel.updateStats(theScore, theLines, theLevel);
            myGameOverPanel.setBounds(0, CONTAINER_HEIGHT, CONTAINER_WIDTH, PANEL_HEIGHT);
        }

        // Start the sliding animation
        startSlidingAnimation();
    }

    /**
     * Hides the game over panel (slides it down off-screen).
     */
    public void hideGameOver() {
        if (myGameOverPanel != null && mySlideTimer != null) {
            mySlideTimer.stop();

            // Animate sliding down
            final Timer hideTimer = new Timer(10, this::slideDownEvent);
            hideTimer.start();
        }
    }

    private void slideDownEvent(final EventObject theEvent) {
        final int currentY = myGameOverPanel.getY();
        final int targetY = CONTAINER_HEIGHT; // Off-screen at bottom

        if (currentY < targetY) {
            myGameOverPanel.setLocation(0, currentY + SLIDE_SPEED);
            repaint();
        } else {
            myGameOverPanel.setLocation(0, targetY);
            ((Timer) theEvent.getSource()).stop();
            remove(myGameOverPanel);
            myGameOverPanel = null;
            repaint();
        }
    }

    /**
     * Starts the sliding animation to bring the game over panel up from the bottom.
     */
    private void startSlidingAnimation() {
        // Stop any existing animation
        if (mySlideTimer != null && mySlideTimer.isRunning()) {
            mySlideTimer.stop();
        }

        final int slideTime = 10;

        // Create new timer for sliding animation
        mySlideTimer = new Timer(slideTime, theEvent -> slideUpEvent());
        mySlideTimer.start();
    }

    private void slideUpEvent() {
        final int currentY = myGameOverPanel.getY();
        final int targetY = 0;

        if (currentY > targetY) {
            myGameOverPanel.setLocation(0, currentY - SLIDE_SPEED);
            repaint();
        } else {
            myGameOverPanel.setLocation(0, targetY);
            mySlideTimer.stop();
            repaint();
        }
    }
}