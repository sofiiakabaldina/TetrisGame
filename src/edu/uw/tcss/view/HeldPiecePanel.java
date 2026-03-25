package edu.uw.tcss.view;

import edu.uw.tcss.model.GameControls;
import edu.uw.tcss.model.GameEvent;
import edu.uw.tcss.model.TetrisGame;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

/**
 * Panel to display the next Tetris piece.
 * This panel renders a preview of the upcoming piece in a centered
 * 4x4 grid.
 *
 * @author Christopher Pihlman
 * @author Sofiia Kabaldina
 * @author Makani Malawo
 * @version Fall 2025
 */
public final class HeldPiecePanel extends JPanel implements PropertyChangeListener {

    //Christmas themed colors
    /**RED*/
    private static final Color CHRISTMAS_RED = new Color(190, 0, 0);
    /**GREEN*/
    private static final Color HOLLY_GREEN = new Color(0, 100, 0);
    /**MINT*/
    private static final Color MINT_GREEN = new Color(152, 255, 152);
    /**GOLD*/
    private static final Color GOLD = new Color(255, 215, 0);
    /**WHITE*/
    private static final Color SNOW = new Color(240, 248, 255);
    /**PURPLE*/
    private static final Color CHRISTMAS_PURPLE = new Color(128, 0, 128);
    /**PINK*/
    private static final Color CANDY_PINK = new Color(255, 105, 180);

    /** Logger for debugging. */
    private static final Logger LOGGER = Logger.getLogger(HeldPiecePanel.class.getName());

    /** The font family used for all text labels. */
    private static final String DIALOG_FONT = "Dialog";

    /** The font used for the panel title (bold, 18pt). */
    private static final Font TITLE_FONT = new Font(DIALOG_FONT, Font.BOLD, 32);

    /** The width and height of the panel in pixels (square panel). */
    private static final int PANEL_SIZE = 270;

    /** The size of the grid used for piece display (4x4). */
    private static final int GRID_SIZE = 4; // 4x4 grid for piece display

    /** The size of each block in pixels,
     * calculated by dividing panel size by grid size plus padding. */
    private static final int BLOCK_SIZE = PANEL_SIZE / (GRID_SIZE + 2);

    /** The next piece to be displayed in this panel. */
    private GameControls.IndividualPiece myHeldPiece;

    /** Background image */
    private final Image myBackgroundImage = new ImageIcon(
            "src/edu/uw/tcss/images/HoldGif1.gif").getImage();

    /**
     * Constructs a new HeldPiecePanel.
     * Initializes the panel with a blue background, black border,
     * and sets the initial piece to a T-piece.
     */
    public HeldPiecePanel(final TetrisGame theGame) {
        super();
        // Register as listener
        theGame.addPropertyChangeListener(this);

        setPreferredSize(new Dimension(PANEL_SIZE, PANEL_SIZE));
        setOpaque(false);
        setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        // Initialize with the null
        //myHeldPiece = heldPiece();
    }

    /**
     * Responds to property change events from the TetrisGame.
     * Updates the displayed tetris piece when a HeldPieceChanged event
     * is received.
     *
     * @param theEvent the property change event
     */
    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {
        if (theEvent.getNewValue() instanceof final GameEvent.HeldPieceChanged e) {
            // Extract the piece from the event
            if (e.piece() != null) {
                myHeldPiece = e.piece();

                // Trigger a repaint to show the new piece
                repaint();

                // Debug output
                LOGGER.info("Next piece updated: " + myHeldPiece.block());
            } else {
                myHeldPiece = null;
                repaint();
            }
        }
    }
    /**
     * Sets the next piece to display and triggers a repaint.
     *
     * @param thePiece the new piece to display in this panel
     */
    public void setHeldPiece(final GameControls.IndividualPiece thePiece) {
        myHeldPiece = thePiece;
        repaint();
    }

    /**
     * Draw the next piece and background image.
     * @param theGraphics the <code>Graphics</code> object to protect
     */
    @Override
    protected void paintComponent(final Graphics theGraphics) {
        super.paintComponent(theGraphics);
        final Graphics2D g2d = (Graphics2D) theGraphics;
        theGraphics.drawImage(myBackgroundImage, 0, 0, getWidth(), getHeight(), this);

        if (myHeldPiece != null) {
            drawPiece(g2d, myHeldPiece);
        } else {
            repaint();
        }
    }

    /**
     * Draws the Tetris piece centered in the panel.
     * Calculates the piece's dimensions, centers it within the panel,
     * and draws each block of the piece.
     *
     * @param theG2d the Graphics2D context for drawing
     * @param thePiece the piece to draw
     */
    private void drawPiece(final Graphics2D theG2d, final GameControls.IndividualPiece thePiece) {
        // Find bounds of the piece to center it
        final GameControls.Point[] points = thePiece.location();
        int minX = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;

        for (final GameControls.Point p : points) {
            minX = Math.min(minX, p.x());
            maxX = Math.max(maxX, p.x());
            minY = Math.min(minY, p.y());
            maxY = Math.max(maxY, p.y());
        }

        final int pieceWidth = maxX - minX + 1;
        final int pieceHeight = maxY - minY + 1;

        // Calculate offset to center the piece
        final int offsetX = (PANEL_SIZE - pieceWidth * BLOCK_SIZE) / 2;
        final int offsetY = (PANEL_SIZE - pieceHeight * BLOCK_SIZE) / 2;

        // Draw each block
        for (final GameControls.Point p : points) {
            final int x = offsetX + (p.x() - minX) * BLOCK_SIZE;
            final int y = offsetY + (pieceHeight - 1 - (p.y() - minY)) * BLOCK_SIZE;

            drawBlock(theG2d, x, y, thePiece.block());
        }
    }

    /**
     * Draws a single block with appropriate color and border.
     * Each block is filled with a color based on its type and
     * outlined with a black border.
     *
     * @param theG2d the Graphics2D context for drawing
     * @param theX the x-coordinate of the block's top-left corner
     * @param theY the y-coordinate of the block's top-left corner
     * @param theBlock the block type (determines color)
     */
    private void drawBlock(final Graphics2D theG2d, final int theX, final int theY,
                           final GameControls.Block theBlock) {
        // Set color based on block type
        theG2d.setColor(getBlockColor(theBlock));
        theG2d.fillRect(theX, theY, BLOCK_SIZE, BLOCK_SIZE);

        // Draw border
        theG2d.setColor(Color.BLACK);
        theG2d.drawRect(theX, theY, BLOCK_SIZE, BLOCK_SIZE);
    }

    /**
     * Returns the color associated with a specific block type.
     * Each Tetris piece type has an assigned color.
     *
     * @param theBlock the block type
     * @return the Color corresponding to the block type
     */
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
}


