package edu.uw.tcss.model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * The main implementation of a Tetris game. This is the primary class you will interact
 * with to control game logic and receive game state updates.
 *
 * <p>This class implements {@link PropertyChangeEnabledGameControls}, providing access to
 * all game controls (movement, rotation, pause, etc.) and firing {@link edu.uw.tcss.model.GameEvent} notifications
 * when the game state changes. Register {@link java.beans.PropertyChangeListener}s to receive
 * these events and update your user interface accordingly.</p>
 *
 * <h2>Singleton Pattern</h2>
 * <p><strong>Important:</strong> This class enforces a singleton pattern - only one instance
 * of {@code TetrisGame} can exist at a time. Attempting to create a second instance will throw
 * an {@link IllegalStateException}. This design ensures a single source of truth for the game
 * state and simplifies event management.</p>
 *
 * <h2>Basic Usage</h2>
 * <pre>{@code
 * // Create the game (only once in your application)
 * TetrisGame game = new TetrisGame();
 *
 * // Register listeners to receive game events
 * game.addPropertyChangeListener(evt -> {
 *     // Handle game events here
 * });
 *
 * // Start the game
 * game.newGame();
 *
 * // Control the game
 * game.step();  // Advance one step (typically called by a timer)
 * game.left();  // Move piece left
 * game.rotateCW();  // Rotate clockwise
 * }</pre>
 *
 * <h2>Important Implementation Details</h2>
 * <ul>
 *   <li><strong>Default board size:</strong> 10 columns × 20 rows</li>
 *   <li><strong>Frozen blocks:</strong> This implementation uses {@code null} to represent
 *       empty spaces in the frozen blocks collection</li>
 *   <li><strong>Coordinate system:</strong> (0, 0) is bottom-left; positive x moves right,
 *       positive y moves up</li>
 *   <li><strong>Initial state:</strong> Game starts in {@code GameState.OVER}. Call
 *       {@link #newGame()} before playing</li>
 * </ul>
 *
 * <p>See the package documentation for a complete getting started guide with more examples.</p>
 *
 * @author Christopher Pihlman
 * @author Charles Bryan
 * @author Alan Fowler
 * @version Autumn 2025
 * @see PropertyChangeEnabledGameControls
 * @see edu.uw.tcss.model.GameEvent
 * @see GameControls
 */
public class TetrisGame implements PropertyChangeEnabledGameControls {

    private static int instance_count;

    // Class constants
    
    /**
     * Default width of a Tetris game board.
     */
    private static final int DEFAULT_WIDTH = 10;

    /**
     * Default height of a Tetris game board.
     */
    private static final int DEFAULT_HEIGHT = 20;

    
    // Instance fields

    // Width of the game board.
    private final int myWidth;

    // Height of the game board.
    private final int myHeight;

    // The frozen blocks on the board.
    private final List<Block[]> myFrozenBlocks;

     // Piece that is next to play.
    private TetrisPiece myNextPiece;

    // Piece that is currently movable.
    private MovableTetrisPiece myCurrentPiece;

    // Piece that is held.
    private TetrisPiece myHeldPiece;

    // The current GameState
    private GameState myState;

    /**
     * A flag to indicate when moving a piece down is part of a drop operation.
     * This is used to prevent the Board from notifying observers for each incremental
     * down movement in the drop.
     */
    private boolean myDrop;

    // In support of the PCL Framework
    private final PropertyChangeSupport myPcs;
    
    // Constructors

    /**
     * Creates a standard size Tetris game board (10 columns × 20 rows).
     *
     * <p><strong>Singleton Restriction:</strong> Only one {@code TetrisGame} instance may exist
     * at a time. If you attempt to create a second instance before the first is garbage collected,
     * this constructor will throw an {@link IllegalStateException}. This restriction exists to
     * maintain a single source of truth for game state.</p>
     *
     * <p>After construction, the game is in {@code GameState.OVER}. Call {@link #newGame()}
     * to initialize and start playing.</p>
     *
     * @throws IllegalStateException if a TetrisGame instance has already been created
     */
    public TetrisGame() {
        this(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    /**
     * Creates a custom size Tetris game board.
     *
     * <p><strong>Singleton Restriction:</strong> Only one {@code TetrisGame} instance may exist
     * at a time. If you attempt to create a second instance before the first is garbage collected,
     * this constructor will throw an {@link IllegalStateException}. This restriction exists to
     * maintain a single source of truth for game state.</p>
     *
     * <p>After construction, the game is in {@code GameState.OVER}. Call {@link #newGame()}
     * to initialize and start playing.</p>
     *
     * @param theWidth width of the Tetris game board (number of columns)
     * @param theHeight height of the Tetris game board (number of rows)
     * @throws IllegalStateException if a TetrisGame instance has already been created
     */
    public TetrisGame(final int theWidth, final int theHeight) {
        super();

        checkAndIncrementInstanceCount();

        myWidth = theWidth;
        myHeight = theHeight;
        myFrozenBlocks = new LinkedList<>();

        myState = GameState.OVER;

        myPcs = new PropertyChangeSupport(this);

        /*  myNextPiece, myHeldPiece and myCurrentPiece
         *  are initialized by the newGame() method.
         */
    }

    /**
     * Checks and increments the instance count to enforce singleton pattern.
     * This method is synchronized to ensure thread safety.
     *
     * @throws IllegalStateException if an instance already exists
     */
    private static synchronized void checkAndIncrementInstanceCount() {
        if (instance_count > 0) {
            throw new IllegalStateException(
                    "Only one TetrisGame instance is allowed. "
                    + "An instance has already been created.");
        }
        instance_count++;
    }


    /**
     * {@inheritDoc}
     * <p>
     * When this action is performed, all interested parties will be notified
     * of the action via the following GameEvents in the following order:
     * <ul>
     *     <li><code>GameEvent.GameStateChanged</code>
     *     <ul><li><code>GameState.NEW</code></li></ul></li>
     *     <li><code>GameEvent.NextPieceChanged</code>
     *     <ul><li>A new "next" movable piece to display</li></ul></li>
     *     <li><code>GameEvent.CurrentPieceChanged</code>
     *     <ul><li>A new movable piece to display</li></ul></li>
     *     <li><code>GameEvent.FrozenBlocksChanged</code>
     *     <ul>
     *         <li>An empty collection of frozen blocks</li>
     *         <li>Note: This implementation uses <code>null</code> to represent empty blocks.</li>
     *     </ul></li>
     *     <li><code>GameEvent.GameStateChanged</code>
     *     <ul><li><code>GameState.RUNNING</code></li></ul></li>
     * </ul>
     */
    @Override
    public void newGame() {

        setGameState(GameState.NEW);

        myFrozenBlocks.clear();
        for (int h = 0; h < myHeight; h++) {
            myFrozenBlocks.add(new Block[myWidth]);
        }

        myCurrentPiece = nextMovablePiece(true);
        myHeldPiece = null;
        myDrop = false;

        setGameState(GameState.NEW);

        final GameEvent nextPieceEvent = new GameEvent.NextPieceChanged(
                new IndividualPiece(myNextPiece.getMyPoints(), myNextPiece.getBlock()),
                GameEvent.now());
        myPcs.firePropertyChange(nextPieceEvent.getPropertyName(), null, nextPieceEvent);

        final GameEvent heldPieceEvent = new GameEvent.HeldPieceChanged(
                null,
                GameEvent.now());
        myPcs.firePropertyChange(heldPieceEvent.getPropertyName(), null, heldPieceEvent);

        final IndividualPiece ip =
                new IndividualPiece(
                        myCurrentPiece.getBoardPoints(),
                        myCurrentPiece.getTetrisPiece().getBlock());
        final GameEvent currentPieceEvent = new GameEvent.CurrentPieceChanged(ip, GameEvent.now());
        myPcs.firePropertyChange(currentPieceEvent.getPropertyName(),
                null,
                currentPieceEvent);

        final GameEvent frozenBlocksEvent = new GameEvent.FrozenBlocksChanged(
                new FrozenBlocks(List.copyOf(myFrozenBlocks)),
                GameEvent.now());
        myPcs.firePropertyChange(frozenBlocksEvent.getPropertyName(),
                null,
                frozenBlocksEvent);

        setGameState(GameState.RUNNING);
    }

    /**
     * {@inheritDoc}
     * <p>
     * When this action is performed, all interested parties will be notified
     * of the action via the following GameEvents:
     * <ul>
     *     <li><code>GameEvent.GameStateChanged</code>
     *     <ul><li><code>GameState.OVER</code></li></ul></li>
     * </ul>
     */
    @Override
    public void endGame() {
        if (myState == GameState.RUNNING || myState == GameState.PAUSED) {
            setGameState(GameState.OVER);
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * <em><strong>If</strong></em> this action is performed, all interested parties will be
     * notified of the action via the following GameEvents:
     * <ul>
     *     <li><code>GameEvent.GameStateChanged</code>
     *     <ul><li><code>GameState.PAUSED</code></li></ul></li>
     * </ul>
     */
    @Override
    public void pause() {
        if (isRunning()) {
            setGameState(GameState.PAUSED);
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * <em><strong>If</strong></em> this action is performed, all interested parties will be
     * notified of the action via the following GameEvents:
     * <ul>
     *     <li><code>GameEvent.GameStateChanged</code>
     *     <ul><li><code>GameState.RUNNING</code></li></ul></li>
     * </ul>
     */
    @Override
    public void unPause() {
        if (myState == GameState.PAUSED) {
            setGameState(GameState.RUNNING);
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * <em><strong>If</strong></em> this action is performed, all interested parties will be
     * notified of the action via the following GameEvents:
     * <ul>
     *     <li><code>GameEvent.GameStateChanged</code>
     *     <ul><li><code>GameState.RUNNING</code> <em><strong>OR</strong></em>
     *     <code>GameState.PAUSED</code></li></ul></li>
     * </ul>
     */
    @Override
    public void togglePause() {
        if (myState == GameState.RUNNING) {
            setGameState(GameState.PAUSED);
        } else if (myState == GameState.PAUSED) {
            setGameState(GameState.RUNNING);
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * <em><strong>If</strong></em> this action is performed, all interested parties will be
     * notified of the action via the following GameEvents in the following order:
     * <ul>
     *     <li><code><strong>*</strong> GameEvent.RowsCleared</code>
     *     <ul><li>The number of rows cleared</li></ul></li>
     *     <li><code><strong>*</strong> GameEvent.NextPieceChanged</code>
     *     <ul><li>The new "next" movable piece</li></ul></li>
     *     <li><code>GameEvent.CurrentPieceChanged</code>
     *     <ul>
     *         <li>An update to the movable piece to display</li>
     *         <li>This may be a "new" piece</li>
     *     </ul></li>
     *     <li><code><strong>*</strong> GameEvent.FrozenBlocksChanged</code>
     *     <ul><li>An update to the frozen blocks</li></ul></li>
     * </ul>
     * <strong>*</strong> Only when needed
     */
    @Override
    public void step() {
        /*
         * Calling the down() method from here should be sufficient
         * to advance the board by one 'step'.
         * However, more code could be added to this method
         * to implement additional functionality
         */
        if (isRunning()) {
            down();
        }
    }


    /**
     * {@inheritDoc}
     * <p>
     * <em><strong>If</strong></em> this action is performed, all interested parties will be
     * notified of the action via the following GameEvents in the following order:
     * <ul>
     *     <li><code><strong>*</strong> GameEvent.RowsCleared</code>
     *     <ul><li>The number of rows cleared</li></ul></li>
     *     <li><code><strong>*</strong> GameEvent.NextPieceChanged</code>
     *     <ul><li>The new "next" movable piece</li></ul></li>
     *     <li><code>GameEvent.CurrentPieceChanged</code>
     *     <ul>
     *         <li>An update to the movable piece to display</li>
     *         <li>This may be a "new" piece</li>
     *     </ul></li>
     *     <li><code><strong>*</strong> GameEvent.FrozenBlocksChanged</code>
     *     <ul><li>An update to the frozen blocks</li></ul></li>
     * </ul>
     * <strong>*</strong> Only when needed
     */
    @Override
    public void down() {
        if (isRunning() && !move(myCurrentPiece.down())) {
            // the piece froze, so clear lines and update current piece
            addPieceToBoardData(myFrozenBlocks, myCurrentPiece);
            checkRows();
            if (isRunning()) {
                myCurrentPiece = nextMovablePiece(false);
                final GameEvent nextPieceEvent = new GameEvent.NextPieceChanged(
                        new IndividualPiece(myNextPiece.getMyPoints(),
                                myNextPiece.getBlock()),
                        GameEvent.now());
                myPcs.firePropertyChange(nextPieceEvent.getPropertyName(),
                        null,
                        nextPieceEvent);

                final IndividualPiece ip =
                        new IndividualPiece(
                                myCurrentPiece.getBoardPoints(),
                                myCurrentPiece.getTetrisPiece().getBlock());
                final GameEvent currentPieceEvent =
                        new GameEvent.CurrentPieceChanged(ip, GameEvent.now());
                myPcs.firePropertyChange(currentPieceEvent.getPropertyName(),
                        null,
                        currentPieceEvent);

                final GameEvent frozenBlocksEvent = new GameEvent.FrozenBlocksChanged(
                        new FrozenBlocks(List.copyOf(myFrozenBlocks)),
                        GameEvent.now());
                myPcs.firePropertyChange(frozenBlocksEvent.getPropertyName(),
                        null,
                        frozenBlocksEvent);
            }
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * <em><strong>If</strong></em> this action is performed, all interested parties will be
     * notified of the action via the following GameEvent:
     * <ul>
     *     <li><code>GameEvent.CurrentPieceChanged</code>
     *     <ul>
     *         <li>An update to the movable piece to display</li>
     *     </ul></li>
     * </ul>
     */
    @Override
    public void left() {
        if (isRunning() && myCurrentPiece != null) {
            move(myCurrentPiece.left());

            // Play moved sound
            final GameEvent soundEvent = new GameEvent.PlaySound("moved", GameEvent.now());
            myPcs.firePropertyChange(soundEvent.getPropertyName(), null, soundEvent);
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * <em><strong>If</strong></em> this action is performed, all interested parties will be
     * notified of the action via the following GameEvent:
     * <ul>
     *     <li><code>GameEvent.CurrentPieceChanged</code>
     *     <ul>
     *         <li>An update to the movable piece to display</li>
     *     </ul></li>
     * </ul>
     */
    @Override
    public void right() {
        if (isRunning() && myCurrentPiece != null) {
            move(myCurrentPiece.right());

            // Play moved sound
            final GameEvent soundEvent = new GameEvent.PlaySound("moved", GameEvent.now());
            myPcs.firePropertyChange(soundEvent.getPropertyName(), null, soundEvent);
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * <em><strong>If</strong></em> this action is performed, all interested parties will be
     * notified of the action via the following GameEvent:
     * <ul>
     *     <li><code>GameEvent.CurrentPieceChanged</code>
     *     <ul>
     *         <li>An update to the movable piece to display</li>
     *     </ul></li>
     * </ul>
     */
    @Override
    public void rotateCW() {
        if (isRunning() && myCurrentPiece != null) {
            if (myCurrentPiece.getTetrisPiece() == TetrisPiece.O) {
                move(myCurrentPiece.rotateCW());
            } else {
                final MovableTetrisPiece cwPiece = myCurrentPiece.rotateCW();
                final Point[] offsets = WallKick.getWallKicks(cwPiece.getTetrisPiece(),
                                                    myCurrentPiece.getRotation(),
                                                    cwPiece.getRotation());
                for (final Point p : offsets) {
                    final Point offsetLocation = cwPiece.getPosition().transform(p);
                    final MovableTetrisPiece temp = cwPiece.setPosition(offsetLocation);
                    if (move(temp)) {
                        // Play rotated sound
                        final GameEvent soundEvent =
                                new GameEvent.PlaySound("rotated", GameEvent.now());
                        myPcs.firePropertyChange(soundEvent.getPropertyName(), null, soundEvent);
                        break;
                    }
                }
            }
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * <em><strong>If</strong></em> this action is performed, all interested parties will be
     * notified of the action via the following GameEvent:
     * <ul>
     *     <li><code>GameEvent.CurrentPieceChanged</code>
     *     <ul>
     *         <li>An update to the movable piece to display</li>
     *     </ul></li>
     * </ul>
     */
    @Override
    public void rotateCCW() {
        if (isRunning() && myCurrentPiece != null) {
            if (myCurrentPiece.getTetrisPiece() == TetrisPiece.O) {
                move(myCurrentPiece.rotateCCW());
            } else {
                final MovableTetrisPiece ccwPiece = myCurrentPiece.rotateCCW();
                final Point[] offsets = WallKick.getWallKicks(ccwPiece.getTetrisPiece(),
                                                    myCurrentPiece.getRotation(),
                                                    ccwPiece.getRotation());
                for (final Point p : offsets) {
                    final Point offsetLocation = ccwPiece.getPosition().transform(p);
                    final MovableTetrisPiece temp = ccwPiece.setPosition(offsetLocation);
                    if (move(temp)) {
                        // Play rotated sound
                        final GameEvent soundEvent =
                                new GameEvent.PlaySound("rotated", GameEvent.now());
                        myPcs.firePropertyChange(soundEvent.getPropertyName(), null, soundEvent);
                        break;
                    }
                }
            }
        }
    }

    /**
     {@inheritDoc}
     * <p>
     * <em><strong>If</strong></em> this action is performed, all interested parties will be
     * notified of the action via the following GameEvent:
     * <ul>
     *     <li><code>GameEvent.HeldPieceChanged</code>
     *     <ul>
     *         <li>An update to the held piece to display</li>
     *     </ul></li>
     * </ul>
     */
    @Override
    public void holdPiece() {
        if (isRunning()) {
            if (myHeldPiece == null) { // Move current piece to held and next piece to current
                myHeldPiece = myCurrentPiece.getTetrisPiece();
                myCurrentPiece = nextMovablePiece(false);

                final GameEvent nextPieceEvent = new GameEvent.NextPieceChanged(
                        new IndividualPiece(myNextPiece.getMyPoints(), myNextPiece.getBlock()),
                        GameEvent.now());
                myPcs.firePropertyChange(nextPieceEvent.getPropertyName(), null, nextPieceEvent);

                updatePiecePanels(); // Helper method to shorted repeated code.
            } else { // Swap the current and held pieces
                final TetrisPiece temp = myHeldPiece;
                myHeldPiece = myCurrentPiece.getTetrisPiece();

                int startY = myHeight - 1;
                if (myNextPiece == TetrisPiece.I) {
                    startY--;
                }

                myCurrentPiece = new MovableTetrisPiece(temp,
                        new Point((myWidth - myNextPiece.getWidth()) / 2, startY));

                updatePiecePanels(); // Helper method to shorted repeated code.
            }
        }
    }

    private void updatePiecePanels() {
        final GameEvent heldPieceEvent = new GameEvent.HeldPieceChanged(
                new IndividualPiece(myHeldPiece.getMyPoints(), myHeldPiece.getBlock()),
                GameEvent.now());
        myPcs.firePropertyChange(heldPieceEvent.getPropertyName(), null, heldPieceEvent);

        final IndividualPiece ip = new IndividualPiece(
                myCurrentPiece.getBoardPoints(),
                myCurrentPiece.getTetrisPiece().getBlock());
        final GameEvent currentPieceEvent =
                new GameEvent.CurrentPieceChanged(ip, GameEvent.now());
        myPcs.firePropertyChange(currentPieceEvent.getPropertyName(),
                null, currentPieceEvent);
    }

    /**
     * {@inheritDoc}
     * <p>
     * <em><strong>If</strong></em> this action is performed, all interested parties will be
     * notified of the action via the following GameEvents in the following order:
     * <ul>
     *     <li><code><strong>*</strong> GameEvent.RowsCleared</code>
     *     <ul><li>The number of rows cleared</li></ul></li>
     *     <li><code>GameEvent.NextPieceChanged</code>
     *     <ul><li>The new "next" movable piece</li></ul></li>
     *     <li><code>GameEvent.CurrentPieceChanged</code>
     *     <ul>
     *         <li>A new movable piece to display</li>
     *         <li>This will be a "new" piece</li>
     *     </ul></li>
     *     <li><code>GameEvent.FrozenBlocksChanged</code>
     *     <ul><li>An update to the frozen blocks</li></ul></li>
     * </ul>
     * <strong>*</strong> Only when needed
     */
    @Override
    public void drop() {
        if (isRunning()) {
            myDrop = true;
            while (isPieceLegal(myCurrentPiece.down())) {
                down();  // move down as far as possible
            }
            myDrop = false;
            down();  // move down one more time to freeze in place

            // Play dropped sound
            final GameEvent soundEvent = new GameEvent.PlaySound("dropped", GameEvent.now());
            myPcs.firePropertyChange(soundEvent.getPropertyName(), null, soundEvent);
        }
    }

    @Override
    public void addPropertyChangeListener(final PropertyChangeListener theListener) {
        myPcs.addPropertyChangeListener(theListener);
    }

    @Override
    public void addPropertyChangeListener(final String thePropertyName,
                                          final PropertyChangeListener theListener) {
        myPcs.addPropertyChangeListener(thePropertyName, theListener);
    }

    @Override
    public void removePropertyChangeListener(final PropertyChangeListener theListener) {
        myPcs.removePropertyChangeListener(theListener);
    }

    @Override
    public void removePropertyChangeListener(final String thePropertyName,
                                             final PropertyChangeListener theListener) {
        myPcs.removePropertyChangeListener(thePropertyName, theListener);
    }

    /**
     * {@inheritDoc}
     * <p>
     *     Returns a textual representation of the Tetris board. Use this for sandboxing the Tetris
     *     API and logic.
     * @return a textual representation of the Tetris board.
     */
    @SuppressWarnings("OverlyLongMethod")
    @Override
    public String toString() {
        final List<Block[]> board = getBoard();
        board.add(new Block[myWidth]);
        board.add(new Block[myWidth]);
        board.add(new Block[myWidth]);
        board.add(new Block[myWidth]);
        final String line = "-".repeat(this.myWidth);
        if (myCurrentPiece != null) {
            addPieceToBoardData(board, myCurrentPiece);
        }
        final StringBuilder sb = new StringBuilder();
        for (int i = board.size() - 1; i >= 0; i--) {
            final Block[] row = board.get(i);
            sb.append('|');
            for (final Block c : row) {
                if (c == null) {
                    sb.append(' ');
                } else {
                    sb.append('*');
                }
            }
            sb.append("|\n");
            if (i == this.myHeight) {
                sb.append(' ');
                sb.append(line);
                sb.append('\n');
            }
        }
        sb.append('|');
        sb.append(line);
        sb.append('|');
        return sb.toString();
    }

    
    // private helper methods

    /**
     * Helper function to check if the current piece can be shifted to the
     * specified position.
     *
     * @param theMovedPiece the position to attempt to shift the current piece
     * @return True if the move succeeded
     */
    private boolean move(final MovableTetrisPiece theMovedPiece) {
        boolean result = false;
        if (isPieceLegal(theMovedPiece)) {
            myCurrentPiece = theMovedPiece;
            result = true;
            if (!myDrop) {
                final IndividualPiece ip =
                        new IndividualPiece(
                                myCurrentPiece.getBoardPoints(),
                                myCurrentPiece.getTetrisPiece().getBlock());
                final GameEvent currentPieceEvent =
                        new GameEvent.CurrentPieceChanged(ip, GameEvent.now());
                myPcs.firePropertyChange(currentPieceEvent.getPropertyName(),
                        null,
                        currentPieceEvent);
            }
        }
        return result;
    }

    /**
     * Helper function to test if the piece is in a legal state.
     * <p>
     * Illegal states:
     * - points of the piece exceed the bounds of the board
     * - points of the piece collide with frozen blocks on the board
     *
     * @param thePiece MovableTetrisPiece to test.
     * @return Returns true if the piece is in a legal state; false otherwise
     */
    private boolean isPieceLegal(final MovableTetrisPiece thePiece) {
        boolean result = true;

        for (final Point p : thePiece.getBoardPoints()) {
            if (p.x() < 0 || p.x() >= myWidth) {
                result = false;
            }
            if (p.y() < 0) {
                result = false;
            }
        }
        return result && !collision(thePiece);
    }

    /**
     * Adds a movable Tetris piece into a list of board data.
     * <p>
     * Allows a single data structure to represent the current piece
     * and the frozen blocks.
     *
     * @param theFrozenBlocks Board to set the piece on.
     * @param thePiece Piece to set on the board.
     */
    private void addPieceToBoardData(final List<Block[]> theFrozenBlocks,
                                     final MovableTetrisPiece thePiece) {
        for (final Point p : thePiece.getBoardPoints()) {
            setPoint(theFrozenBlocks, p, thePiece.getTetrisPiece().getBlock());
        }
    }

    /**
     * Checks the board for complete rows.
     */
    private void checkRows() {
        final List<Integer> completeRows = new ArrayList<>();
        for (final Block[] row : myFrozenBlocks) {
            boolean complete = true;
            for (final Block b : row) {
                if (b == null) {
                    complete = false;
                    break;
                }
            }
            if (complete) {
                completeRows.add(myFrozenBlocks.indexOf(row));
            }
        }
        // loop through list backwards removing items by index
        if (!completeRows.isEmpty()) {
            for (int i = completeRows.size() - 1; i >= 0; i--) {
                final Block[] row = myFrozenBlocks.get(completeRows.get(i));
                myFrozenBlocks.remove(row);
                myFrozenBlocks.add(new Block[myWidth]);
            }
            final GameEvent rowsClearedEvent = new GameEvent.RowsCleared(
                    completeRows.size(),
                    GameEvent.now());
            myPcs.firePropertyChange(rowsClearedEvent.getPropertyName(),
                    null,
                    rowsClearedEvent);

            // Play cleared sound
            final GameEvent soundEvent = new GameEvent.PlaySound("cleared", GameEvent.now());
            myPcs.firePropertyChange(soundEvent.getPropertyName(), null, soundEvent);
        }
    }

    /**
     * Helper function to copy the board.
     *
     * @return A new copy of the board.
     */
    private List<Block[]> getBoard() {
        final List<Block[]> board = new ArrayList<>();
        for (final Block[] row : myFrozenBlocks) {
            board.add(row.clone());
        }
        return board;
    }

    /**
     * Determines if a point is on the game board.
     *
     * @param theBoard Board to test.
     * @param thePoint Point to test.
     * @return True if the point is on the board otherwise false.
     */
    private boolean isPointOnBoard(final List<Block[]> theBoard, final Point thePoint) {
        return thePoint.x() >= 0 && thePoint.x() < myWidth && thePoint.y() >= 0
               && thePoint.y() < theBoard.size();
    }

    /**
     * Sets a block at a board point.
     *
     * @param theBoard Board to set the point on.
     * @param thePoint Board point.
     * @param theBlock Block to set at board point.
     */
    private void setPoint(final List<Block[]> theBoard,
                          final Point thePoint,
                          final Block theBlock) {

        if (isPointOnBoard(theBoard, thePoint)) {
            final Block[] row = theBoard.get(thePoint.y());
            row[thePoint.x()] = theBlock;
        } else if (isRunning()) {
            setGameState(GameState.OVER);
        }
    }

    /**
     * Returns the block at a specific board point.
     *
     * @param thePoint the specific Point to check
     * @return the Block type at point or null if no block exists.
     */
    private Block getPoint(final Point thePoint) {
        Block b = null;
        if (isPointOnBoard(myFrozenBlocks, thePoint)) {
            b = myFrozenBlocks.get(thePoint.y())[thePoint.x()];
        }
        return b;
    }

    /**
     * Helper function to determine of a movable block has collided with set
     * blocks.
     *
     * @param theTest movable TetrisPiece to test for collision.
     * @return Returns true if any of the blocks has collided with a set board
     *         block.
     */
    private boolean collision(final MovableTetrisPiece theTest) {
        boolean res = false;
        for (final Point p : theTest.getBoardPoints()) {
            if (getPoint(p) != null) {
                res = true;
            }
        }
        return res;
    }

    /**
     * Gets the next MovableTetrisPiece.
     *
     * @param theRestart Restart the non-random cycle.
     * @return A new MovableTetrisPiece.
     */
    private MovableTetrisPiece nextMovablePiece(final boolean theRestart) {

        if (myNextPiece == null || theRestart) {
            prepareNextMovablePiece();
        }

        final TetrisPiece next = myNextPiece;

        int startY = myHeight - 1;
        if (myNextPiece == TetrisPiece.I) {
            startY--;
        }

        prepareNextMovablePiece();
        return new MovableTetrisPiece(
                       next,
                       new Point((myWidth - myNextPiece.getWidth()) / 2, startY));
    }

    /**
     * Prepares the Next movable piece for preview.
     */
    private void prepareNextMovablePiece() {
        myNextPiece = TetrisPiece.getRandomPiece();
    }

    private void setGameState(final GameState theStatus) {
        final GameState oldStatus = myState;
        myState = theStatus;
        final GameEvent gameStateEvent = new GameEvent.GameStateChanged(
                oldStatus,
                myState,
                GameEvent.now());
        myPcs.firePropertyChange(gameStateEvent.getPropertyName(), null, gameStateEvent);
    }

    private boolean isRunning() {
        return myState == GameState.RUNNING;
    }

}
