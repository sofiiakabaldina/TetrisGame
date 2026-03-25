package edu.uw.tcss.view;

import edu.uw.tcss.model.GameControls;
import edu.uw.tcss.model.GameControls.Block;
import edu.uw.tcss.model.GameControls.FrozenBlocks;
import edu.uw.tcss.model.GameControls.IndividualPiece;
import edu.uw.tcss.model.GameControls.Point;
import edu.uw.tcss.model.GameEvent;
import edu.uw.tcss.model.TetrisGame;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.IOException;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Panel that displays the game board in its initial state.
 * @author Christopher Pihlman
 * @version Fall 2025
 */
public class GameBoardPanel extends JPanel implements PropertyChangeListener {

    //Christmas themed colors for block pieces
    /**RED*/
    private static final Color CHRISTMAS_RED = new Color(220, 20, 60);
    /**GREEN*/
    private static final Color HOLLY_GREEN = new Color(60, 179, 113);
    /**MINT*/
    private static final Color MINT_GREEN = new Color(152, 255, 152);
    /**GOLD*/
    private static final Color GOLD = new Color(255, 215, 0);
    /**WHITE*/
    private static final Color SNOW = new Color(240, 248, 255);
    /**PURPLE*/
    private static final Color CHRISTMAS_PURPLE = new Color(186, 85, 211);
    /**PINK*/
    private static final Color CANDY_PINK = new Color(255, 105, 180);

    /** The width and height of the squares in pixels. */
    private final int myUnitSize = 30;

    /** The height of the board. */
    private final int myHeight = myUnitSize * 20;

    /** The possible shapes that can be drawn. */ //Double check this one.
    private final Block[] myShapes = GameControls.Block.values();

    /** The current piece being moved on the board. */
    private IndividualPiece myPiece;

    /** The frozen pieces at the bottom of the board. */
    private FrozenBlocks myFrozenBlocks;

    /** Background image */
    private final Image myBackgroundImage = new ImageIcon(
            "src/edu/uw/tcss/images/MainPanelGif.gif").getImage();

    /** Stores whether the game is muted. */
    private boolean myIsMuted;

    /**
     * Constructs a new GameBoardPanel object.
     */
    public GameBoardPanel(final GameControls theGame) {
        super();
        layoutComponents();
        playSound("");
    }

    private void layoutComponents() {
        final int row = 10;
        final int col = 20;

        setLayout(new GridLayout(row, col));

        final int width = myUnitSize * 10;

        setPreferredSize(new Dimension(width, myHeight));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(final Graphics theGraphics) {
        super.paintComponent(theGraphics);
        final Graphics2D g2d = (Graphics2D) theGraphics;

        theGraphics.drawImage(myBackgroundImage, 0, 0, getWidth(), getHeight(), this);

        if (myPiece != null) {
            drawPiece(g2d, myPiece);
        }

        if (myFrozenBlocks != null) {
            paintFrozenPieces(g2d, myFrozenBlocks);
        }

    }

    private void drawPiece(final Graphics2D theG2d, final IndividualPiece thePiece) {
        final Point[] points = thePiece.location();
        // Draw each block
        for (final Point p : points) {
            final int x = (p.x()) * myUnitSize;
            final int y = myHeight - ((1 + p.y()) * myUnitSize);

            drawBlock(theG2d, x, y, thePiece.block());
        }
    }

    private void drawBlock(final Graphics2D theG2d, final int theX, final int theY,
                           final GameControls.Block theBlock) {
        // Set color based on block type
        theG2d.setColor(getBlockColor(theBlock));
        theG2d.fillRect(theX, theY, myUnitSize, myUnitSize);

        // Draw border
        theG2d.setColor(Color.BLACK);
        theG2d.drawRect(theX, theY, myUnitSize, myUnitSize);
    }

    private void paintFrozenPieces(final Graphics2D theGraphics,
                                   final GameControls.FrozenBlocks theFrozenBlocks) {
        int currY = myHeight / myUnitSize - 1;
        for (final Block[] rowBlock: theFrozenBlocks.blocks()) {
            int currX = 0;
            for (final Block block : rowBlock) {
                if (block != null) {
                    drawBlock(theGraphics, currX * myUnitSize, currY * myUnitSize, block);
                }
                currX++;
            }
            currY--;
        }
    }

    private Color getBlockColor(final GameControls.Block theBlock) {
        return switch (theBlock) {
            case I -> CHRISTMAS_RED;
            case J -> HOLLY_GREEN;
            case L -> MINT_GREEN;
            case O -> GOLD;
            case S -> SNOW;
            case T -> CHRISTMAS_PURPLE;
            case Z -> CANDY_PINK;
            default -> Color.GRAY;
        };
    }

    private static void createAndShowGui() {
        final JFrame window = new JFrame("Tetris Game Board");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        final TetrisGame game = new TetrisGame();
        final GameBoardPanel mainPanel = new GameBoardPanel(game);
        game.addPropertyChangeListener(mainPanel);
        game.newGame();

        window.setContentPane(mainPanel);
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    private void changeCurrentPiece(final IndividualPiece thePiece) {
        myPiece = thePiece;
        repaint();
    }

    private void changeFrozenBlocks(final GameControls.FrozenBlocks theBlocks) {
        myFrozenBlocks = theBlocks;
        repaint();
    }

    private void playSound(final String theSound) {
        if (!myIsMuted) {
            // Defines the sound files played for each sound event.
            // If you want to change the sound file, do so here.
            final String fileName = switch (theSound) {
                case "moved" -> "sounds/TetrisPieceMoved.wav";
                case "rotated" -> "sounds/TetrisPieceRotated.wav";
                case "dropped" -> "sounds/TetrisPieceDropped2.wav";
                case "cleared" -> "sounds/TetrisRowCleared.wav";
                default -> "sounds/InitialSound.wav";
            };

            try {
                final AudioInputStream audioInputStream =
                        AudioSystem.getAudioInputStream(new File(fileName));

                final Clip clip = AudioSystem.getClip();
                clip.open(audioInputStream);
                clip.start();

            } catch (final UnsupportedAudioFileException | IOException
                           | LineUnavailableException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Toggles whether the game sounds are audible.
     */
    public void toggleMute() {
        myIsMuted = !myIsMuted;
    }

    /**
     * Sets whether the game sounds are audible to a certain value.
     *
     * @param theToggle A boolean for whether the game is muted.
     */
    public void toggleMute(final boolean theToggle) {
        myIsMuted = theToggle;
    }

    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {
        if (theEvent.getNewValue() instanceof final GameEvent event) {
            switch (event) {
                case final GameEvent.CurrentPieceChanged currentPieceChangeEvent ->
                    changeCurrentPiece(currentPieceChangeEvent.piece());
                case final GameEvent.FrozenBlocksChanged frozenBlocksChangedEvent ->
                    changeFrozenBlocks(frozenBlocksChangedEvent.blocks());
                case final GameEvent.PlaySound e ->
                    playSound(e.sound());
                case final GameEvent.RowsCleared e -> { } // Explicitly ignored

                case final GameEvent.GameStateChanged e -> { }  // Explicitly ignored

                case final GameEvent.NextPieceChanged e -> { }  // Explicitly ignored

                case final GameEvent.HeldPieceChanged e -> { } // Explicitly ignored
            }
        }
    }

    static void main(final String[] theArgs) {
        javax.swing.SwingUtilities.invokeLater(GameBoardPanel::createAndShowGui);
    }
}
