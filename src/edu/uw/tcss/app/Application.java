package edu.uw.tcss.app;


import static edu.uw.tcss.view.GUIWindow.createAndShowGui;

import edu.uw.tcss.model.TetrisGame;


/**
 * Application to run the Tetris game.
 *
 * @author Sofiia Kabaldina
 * @author Alejandro Zamora
 * @author Chris Pihlman
 * @author Makani Malawo
 * @version Fall 2024
 */
public final class Application {

    private Application() {
        super();
    }

    /**
     * Main method to run the Tetris application.
     *
     * @param theArgs command line arguments
     */
    static void main(final String[] theArgs) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            final TetrisGame game = new TetrisGame();
            createAndShowGui(game);
        });
    }
}
