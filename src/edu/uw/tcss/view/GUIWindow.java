package edu.uw.tcss.view;

import edu.uw.tcss.model.GameEvent;
import edu.uw.tcss.model.HighScore;
import edu.uw.tcss.model.TetrisGame;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.IOException;
import java.io.Serial;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;


/**
 * Main GUI Window for Tetris game.
 * This class creates and manages the main game window, including the
 * game board, side panels for controls and statistics, and the menu bar.
 * It uses a BorderLayout to organize the left panel (controls/score),
 * center panel (game board), and right panel (next piece preview).
 *
 * @author Sofiia Kabaldina
 * @author Alejandro Zamora
 * @author Chris Pihlman
 * @author Makani Malawo
 * @version Fall 2025
 */
public final class GUIWindow extends JPanel implements PropertyChangeListener {
    /** Serial version UID for serialization compatibility. */
    @Serial
    private static final long serialVersionUID = 8557044779441785204L;

    /** End menu bar button*/
    private static JMenuItem myEndMenuItem;

    /** Panel displaying game statistics (score, lines cleared, level). */
    private ScorePanel myScorePanel;

    /** The Game object this class controls. */
    private final TetrisGame myGame;

    /** The Timer that controlling the Piece moving */
    private final Timer myTimer;

    /** Current lines cleared. */
    private int myLines;

    /** Current level. */
    private int myLevel;

    /** High score manager for tracking and displaying high scores. */
    private final HighScore myHighScoreManager;

    /** The layered container that holds the game board and game over panel. */
    private LayeredBoardContainer myBoardContainer;

    /** The audio clip containing the music file. */
    private Clip myMusicClip;

    /** The game board panel the game is run on. */
    private GameBoardPanel myTetrisGameBoardPanel;

    /**
     * Constructs a new GUIWindow.
     * Initializes the main game window and arranges all components
     * using the layoutComponents method.
     */
    public GUIWindow(final TetrisGame theGame) {
        super();
        myGame = theGame;
        myGame.addPropertyChangeListener(this);
        resetGameStats();

        myHighScoreManager = new HighScore();

        myTimer = new Timer(calculateTimerDelay(myLevel), e -> myGame.step());

        startMusic();
        layoutComponents();

        setFocusable(true);
        addKeyListener(new MyControlsKeyAdapter());
    }

    private void resetGameStats() {
        /* Current score. */
        myLevel = 1;
        myLines = 0;
    }

    /**
     * Handles property change events from the game.
     * Proof of Game state showing.
     *      * NEW = New game
     *      * RUNNING = Running Game
     *      * PAUSED = Paused
     *      * OVER = Game Over
     *
     * @param theEvent A PropertyChangeEvent object describing the event source
     *      *          and the property that has changed.
     */
    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {
        if (theEvent.getNewValue() instanceof final GameEvent.GameStateChanged gameState) {
            handleGameStateChange(gameState);
        } else if (theEvent.getNewValue() instanceof final GameEvent.RowsCleared rowsCleared) {
            handleRowsCleared(rowsCleared);
        }
    }

    /**
     * Handles game state changes.
     *
     * @param theGameState the game state change event
     */
    private void handleGameStateChange(final GameEvent.GameStateChanged theGameState) {
        switch (theGameState.newState()) {
            case NEW:
                // Reset game statistics
                resetGameStats();
                hideGameOverPanel();
                break;
            case RUNNING:
                myTimer.start();
                toggleMusic(true);
                break;
            case PAUSED:
                myTimer.stop();
                break;
            case OVER:
                myTimer.stop();
                toggleMusic(false);
                showGameOverPanel();

                // Check for high score BEFORE showing game over panel
                checkForHighScore();

                // Show game over panel AFTER high score check
                showGameOverPanel();
                break;
            default:
        }
    }

    private void checkForHighScore() {
        final int currentScore = myScorePanel.getScore();

        if (myHighScoreManager.isMaxScore(currentScore)) {
            final String initials = myHighScoreManager.maxGameUI(
                    (JFrame) javax.swing.SwingUtilities.getWindowAncestor(this),
                    currentScore);
            if (initials != null && !initials.isEmpty()) {
                myHighScoreManager.addMaxScore(initials, currentScore);
            }
        }
    }

    /**
     * Hide game over panel if showing
     */
    private void hideGameOverPanel() {
        if (myBoardContainer != null) {
            myBoardContainer.hideGameOver();
        }
    }

    /**
     * Show game over panel with sliding animation
     */
    private void showGameOverPanel() {
        if (myBoardContainer != null && myScorePanel != null) {
            // Get the current stats from the ScorePanel
            myBoardContainer.showGameOver(
                    myScorePanel.getScore(),
                    myScorePanel.getLines(),
                    myScorePanel.getLevel(),
                    myHighScoreManager
            );
        }
    }

    /**
     * Handles raw clearing.
     *
     * @param theRowsCleared the rows cleared event
     */
    private void handleRowsCleared(final GameEvent.RowsCleared theRowsCleared) {
        final int totalLines = myLines + theRowsCleared.count();
        final int currentLevel = calculateLevel(totalLines);
        if (currentLevel > myLevel) {
            myLevel = currentLevel;
            final int newDelay = calculateTimerDelay(myLevel);
            myTimer.setDelay(newDelay);
        }
        myLines = totalLines;
    }

    /**
     * calculates the timer delay based on the current game level.
     * @param theLevel the current game level
     * @return the delay in ms for the timer
     */
    private int calculateTimerDelay(final int theLevel) {
        //level 1 delay:
        final int baseDelay = 600;

        final int speedIncrease = 25;

        final int minimumDelay = 10;

        int newDelay = baseDelay - (theLevel - 1)  * speedIncrease;

        if (newDelay <= minimumDelay) {
            newDelay = minimumDelay;
        }

        return newDelay;
    }

    /**
     * Calculates the current level based on the total lines cleared.
     * Levels 1-5: you need clear n amount of lines (1,2,3,4,5)
     * Levels 6+: 10 lines per level
     *
     * @param theTotalLines total lines cleared so far
     * @return the current level
     */
    private int calculateLevel(final int theTotalLines) {
        final int linesPerLevel = 10;
        return (theTotalLines / linesPerLevel) + 1;
    }

    private void startMusic() {
        final String fileName = "sounds/Tetris_Bells_16_bit.wav";

        try {
            final AudioInputStream audioInputStream =
                    AudioSystem.getAudioInputStream(new File(fileName));
            myMusicClip = AudioSystem.getClip();

            myMusicClip.open(audioInputStream);
        } catch (final UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            throw new RuntimeException(e);
        }


    }

    private void toggleMusic() {
        if (myTimer.isRunning()) {
            myTetrisGameBoardPanel.toggleMute();
            if (myMusicClip.isActive()) {
                myMusicClip.stop();
            } else {
                myMusicClip.loop(Clip.LOOP_CONTINUOUSLY);
            }
        }
    }

    private void toggleMusic(final boolean theToggle) {
        myTetrisGameBoardPanel.toggleMute(!theToggle);
        if (theToggle) {
            myMusicClip.loop(Clip.LOOP_CONTINUOUSLY);
        } else {
            myMusicClip.setFramePosition(0);
            myMusicClip.stop();
        }
    }

    /**
     * Layouts and arranges all GUI components in the window.
     * Creates the game board in the center, controls and score panel on the left,
     * and next piece panel on the right. Uses BorderLayout for overall structure.
     */
    private void layoutComponents() {
        final Dimension panelSize = new Dimension(300, 600);

        setLayout(new BorderLayout());

        // Create the Tetris game board panel (RED background for Sprint 1)
        myTetrisGameBoardPanel = new GameBoardPanel(myGame);
        myTetrisGameBoardPanel.setPreferredSize(panelSize);
        myGame.addPropertyChangeListener(myTetrisGameBoardPanel);

        myBoardContainer = new LayeredBoardContainer(myTetrisGameBoardPanel);

        // Create left container with controls and score panels
        final SideContainerPanel leftContainer = new SideContainerPanel();
        myScorePanel = new ScorePanel(myGame);
        leftContainer.addPanel(new HeldPiecePanel(myGame));
        leftContainer.addPanel(myScorePanel);

        // Create right container with next piece panel
        final SideContainerPanel rightContainer = new SideContainerPanel();
        final ControlsPanel controlsPanel = new ControlsPanel();
        rightContainer.addPanel(new NextPiecePanel(myGame));
        rightContainer.addPanel(controlsPanel);

        // Add containers to main panel
        add(leftContainer, BorderLayout.WEST);
        add(myBoardContainer, BorderLayout.CENTER);
        add(rightContainer, BorderLayout.EAST);

        setVisible(true);
    }

    /**
     * Creates and displays the main game GUI window.
     * This static method initializes the JFrame, sets up the menu bar,
     * configures window properties, and makes the window visible.
     * Should be called from the main method to start the application.
     */
    public static void createAndShowGui(final TetrisGame theGame) {
        final GUIWindow mainPanel = new GUIWindow(theGame);

        // JFrame is the "window"
        final JFrame window = new JFrame("Demo Tetris BorderLayout");

        // Needed to Close the window with the OS controls.
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        final Dimension frameSize = new Dimension(912, 655);
        window.setPreferredSize(frameSize);
        window.setResizable(false);


        // Attach the menu bar on top of the Game
        window.setJMenuBar(getJMenuBar(window, theGame));

        // Add the panel to the window
        window.setContentPane(mainPanel);

        // Resize the window down to the size of its contents
        window.pack();
        window.setLocationRelativeTo(null);

        // Display the window
        window.setVisible(true);
    }

    /**
     * Creates and returns the menu bar for the game window.
     * The menu bar includes File menu with options for New Game, About, and Exit.
     *
     * @param theWindow the parent JFrame window for dialog positioning
     * @return a JMenuBar configured with game menu options
     */
    private static JMenuBar getJMenuBar(final JFrame theWindow, final TetrisGame theGame) {
        // Menu added on top of the game
        final JMenuBar menuBar = new JMenuBar();
        final JMenu fileMenu = new JMenu("File");

        // Menu Dropdown for End Game
        addEndGameMenuItem(theGame, fileMenu);

        // Menu Dropdown for New Game
        final JMenuItem newGameMenuItem = addNewGameMenuItem(theGame, fileMenu);

        // Menu that shows us who worked on the project
        final JMenuItem aboutMenuItem = new JMenuItem("About Group");
        aboutMenuItem.addActionListener(e ->
                JOptionPane.showMessageDialog(theWindow,
                        """
                        Group Members:
                        Sofiia Kabaldina,
                        Alejandro Zamora,
                        Makani Malawo,
                        Chris Pihlman
                         Version 1.2"""));

        // Menu-Button to Exit game
        final JMenuItem exitMenuItem = new JMenuItem("Exit");
        exitMenuItem.addActionListener(e ->
                theWindow.dispose());

        final JMenuItem viewScoresItem = new JMenuItem("View High Scores");
        viewScoresItem.addActionListener(e -> {
            if (theWindow.getContentPane() instanceof final GUIWindow panel) {
                final JPanel scorePanel = panel.getHighScoreManager()
                        .createHighScorePanel(theWindow);
                JOptionPane.showMessageDialog(theWindow, scorePanel,
                        "High Scores", JOptionPane.PLAIN_MESSAGE);
            }
        });

        fileMenu.add(newGameMenuItem);
        fileMenu.add(myEndMenuItem);
        fileMenu.add(viewScoresItem);
        fileMenu.add(aboutMenuItem);
        fileMenu.add(exitMenuItem);

        menuBar.add(fileMenu);
        return menuBar;
    }

    private static void addEndGameMenuItem(final TetrisGame theGame, final JMenu theFileMenu) {
        myEndMenuItem = new JMenuItem(
                "<html>End Game <span style='font-size:9px; color:#808080;'>'E'</span></html>");
        myEndMenuItem.setEnabled(false);
        myEndMenuItem.addActionListener(e -> endGame(theGame));
    }

    private static JMenuItem addNewGameMenuItem(final TetrisGame theGame, final JMenu theFileMenu) {
        final JMenuItem newGameMenuItem = new JMenuItem(
                "<html>New Game <span style='font-size:9px; color:#808080;'>'N'</span></html>");
        newGameMenuItem.addActionListener(e -> newGame(theGame));

        return newGameMenuItem;
    }

    private HighScore getHighScoreManager() {
        return myHighScoreManager;
    }

    private static void newGame(final TetrisGame theGame) {
        theGame.newGame();
        myEndMenuItem.setEnabled(true);
    }

    private static void endGame(final TetrisGame theGame) {
        theGame.endGame();
        myEndMenuItem.setEnabled(false); // lock again after ending
    }

    /**
     * Key adapter to handle WASD keys for directional movement.
     */
    private final class MyControlsKeyAdapter extends KeyAdapter {

        @Override
        public void keyPressed(final KeyEvent theEvent) {
            mapKeys(theEvent.getKeyCode()).run();
        }

        /**
         * Maps key codes to game movement actions.
         *
         * @param theKeyCode the key code to map
         * @return the corresponding movement action or no-op
         */
        private Runnable mapKeys(final int theKeyCode) {
            return switch (theKeyCode) {
                case KeyEvent.VK_A, KeyEvent.VK_LEFT -> myGame::left;
                case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> myGame::right;
                case KeyEvent.VK_S, KeyEvent.VK_DOWN -> myGame::down;
                case KeyEvent.VK_SPACE -> myGame::drop;
                case KeyEvent.VK_W, KeyEvent.VK_UP -> myGame::rotateCW;
                case KeyEvent.VK_Z -> myGame::rotateCCW;
                default -> mapAuxKeys(theKeyCode);
            };
        }

        private Runnable mapAuxKeys(final int theKeyCode) {
            return switch (theKeyCode) {
                case KeyEvent.VK_C -> myGame::holdPiece;
                case KeyEvent.VK_P -> myGame::togglePause;
                case KeyEvent.VK_M -> GUIWindow.this::toggleMusic;
                case KeyEvent.VK_N -> () -> newGame(myGame);
                case KeyEvent.VK_E -> () -> endGame(myGame);
                default -> () -> { };
            };
        }
    }
}

