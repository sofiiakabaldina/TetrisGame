/**
 * Provides the core game logic and data model for a Tetris game.
 *
 * <h2>Overview</h2>
 *
 * <p>This package contains all the classes necessary to run a Tetris game,
 * including game state management, piece movement, collision detection, and
 * event notifications. You are responsible for creating the graphical user
 * interface that interacts with this API.</p>
 *
 * <h2>Getting Started</h2>
 *
 * <p>The main entry point is {@link edu.uw.tcss.model.TetrisGame}, which
 * implements the {@link edu.uw.tcss.model.PropertyChangeEnabledGameControls}
 * interface. Create an instance, register listeners to receive game events,
 * and call methods to control the game.</p>
 *
 * <p><strong>Minimal Example (Console):</strong></p>
 * <pre>{@code
 * TetrisGame game = new TetrisGame();
 *
 * // Listen for game events
 * game.addPropertyChangeListener(evt -> {
 *     if (evt.getNewValue() instanceof GameEvent event) {
 *         System.out.println("Event: " + event.getClass().getSimpleName());
 *     }
 * });
 *
 * // Start the game
 * game.newGame();  // Fires: GameStateChanged, NextPieceChanged,
 *                  //        CurrentPieceChanged, FrozenBlocksChanged
 *
 * // Move and rotate pieces
 * game.left();
 * game.rotateCW();
 * game.down();
 *
 * // Advance the game by one step (typically called by a timer)
 * game.step();
 * }</pre>
 *
 * <h2>Key Classes</h2>
 *
 * <dl>
 *   <dt>{@link edu.uw.tcss.model.TetrisGame}</dt>
 *   <dd>The main game implementation. Create an instance of this class to run a game.</dd>
 *
 *   <dt>{@link edu.uw.tcss.model.GameControls}</dt>
 *   <dd>Defines the core game operations (newGame, step, move, rotate, etc.) and
 *       data structures (Block, Point, IndividualPiece, FrozenBlocks, GameState).</dd>
 *
 *   <dt>{@link edu.uw.tcss.model.PropertyChangeEnabledGameControls}</dt>
 *   <dd>Extends GameControls with PropertyChangeListener support. Contains comprehensive
 *       documentation on the event system and usage patterns.</dd>
 *
 *   <dt>{@link edu.uw.tcss.model.GameEvent}</dt>
 *   <dd>Sealed interface defining all game events. Each event is a record containing
 *       specific game data (state changes, piece updates, score information, etc.).</dd>
 * </dl>
 *
 * <h2>Event System</h2>
 *
 * <p>The game uses Java's PropertyChangeListener framework with type-safe
 * {@link edu.uw.tcss.model.GameEvent} records. When game state changes, listeners
 * receive events containing the updated data.</p>
 *
 * <h3>Available Events</h3>
 *
 * <ul>
 *   <li><strong>{@link edu.uw.tcss.model.GameEvent.GameStateChanged}</strong> -
 *       Game transitions between NEW, RUNNING, PAUSED, or OVER</li>
 *   <li><strong>{@link edu.uw.tcss.model.GameEvent.CurrentPieceChanged}</strong> -
 *       Current piece moves, rotates, or spawns</li>
 *   <li><strong>{@link edu.uw.tcss.model.GameEvent.NextPieceChanged}</strong> -
 *       Next piece is selected (after current piece freezes)</li>
 *   <li><strong>{@link edu.uw.tcss.model.GameEvent.FrozenBlocksChanged}</strong> -
 *       A piece freezes into place on the board</li>
 *   <li><strong>{@link edu.uw.tcss.model.GameEvent.RowsCleared}</strong> -
 *       One or more complete rows are cleared</li>
 * </ul>
 *
 * <h3>Listening to Events</h3>
 *
 * <p><strong>Example: Handle Game State and Score Updates</strong></p>
 * <pre>{@code
 * game.addPropertyChangeListener(evt -> {
 *     if (evt.getNewValue() instanceof GameEvent event) {
 *         switch (event) {
 *             case GameEvent.GameStateChanged e ->
 *                 System.out.println("State: " + e.newState());
 *
 *             case GameEvent.CurrentPieceChanged e ->
 *                 System.out.println("Piece at: " +
 *                     Arrays.toString(e.piece().location()));
 *
 *             case GameEvent.RowsCleared e ->
 *                 System.out.println("Cleared " + e.count() + " rows!");
 *
 *             default -> { }
 *         }
 *     }
 * });
 * }</pre>
 *
 * <p><strong>Example: Listen to Specific Events Only</strong></p>
 * <pre>{@code
 * // Only receive RowsCleared events
 * game.addPropertyChangeListener("RowsCleared", evt -> {
 *     if (evt.getNewValue() instanceof GameEvent.RowsCleared e) {
 *         int score = calculateScore(e.count());
 *         System.out.println("Score: " + score);
 *     }
 * });
 * }</pre>
 *
 * <h2>Common Usage Patterns</h2>
 *
 * <h3>Starting a Game</h3>
 * <pre>{@code
 * game.newGame();  // Required before the game can be played
 * }</pre>
 *
 * <h3>Game Loop (with Timer)</h3>
 * <pre>{@code
 * Timer timer = new Timer(DELAY_MS, e -> game.step());
 * timer.start();
 * }</pre>
 *
 * <h3>Handling User Input</h3>
 * <pre>{@code
 * // Map keyboard to game controls
 * addKeyListener(new KeyAdapter() {
 *     public void keyPressed(KeyEvent e) {
 *         switch (e.getKeyCode()) {
 *             case KeyEvent.VK_LEFT -> game.left();
 *             case KeyEvent.VK_RIGHT -> game.right();
 *             case KeyEvent.VK_DOWN -> game.down();
 *             case KeyEvent.VK_UP -> game.rotateCW();
 *             case KeyEvent.VK_SPACE -> game.drop();
 *             case KeyEvent.VK_P -> game.togglePause();
 *         }
 *     }
 * });
 * }</pre>
 *
 * <h3>Pausing and Resuming</h3>
 * <pre>{@code
 * game.pause();       // Pause the game
 * game.unPause();     // Resume the game
 * game.togglePause(); // Toggle between paused and running
 * }</pre>
 *
 * <h2>Important Notes</h2>
 *
 * <ul>
 *   <li><strong>Call newGame() first:</strong> The game will not respond to controls
 *       until {@code newGame()} is called.</li>
 *
 *   <li><strong>Multiple events per action:</strong> Some operations fire multiple events.
 *       For example, {@code newGame()} fires GameStateChanged, NextPieceChanged,
 *       CurrentPieceChanged, FrozenBlocksChanged, and GameStateChanged again (NEW → RUNNING).
 *       See individual method documentation for details.</li>
 *
 *   <li><strong>Property names are case-sensitive:</strong> When registering listeners for
 *       specific events, use exact class names: "GameStateChanged", "CurrentPieceChanged", etc.
 *       Or call {@code event.getPropertyName()} for type safety.</li>
 *
 *   <li><strong>Frozen blocks representation:</strong> The {@code FrozenBlocks} data uses
 *       {@code null} to represent empty spaces on the board. Check for null when iterating
 *       through blocks.</li>
 *
 *   <li><strong>Game state restrictions:</strong> Most game controls only work when the
 *       game is in the RUNNING state. Check {@code GameState} before enabling UI controls.</li>
 * </ul>
 *
 * <h2>Data Structures</h2>
 *
 * <p>All data structures are defined as nested types in {@link edu.uw.tcss.model.GameControls}:</p>
 *
 * <ul>
 *   <li>{@link edu.uw.tcss.model.GameControls.Point} - A coordinate on the game board</li>
 *   <li>{@link edu.uw.tcss.model.GameControls.Block} - Enum of Tetris block types (I, J, L, O, S, T, Z, EMPTY)</li>
 *   <li>{@link edu.uw.tcss.model.GameControls.IndividualPiece} - A tetromino at a specific board location</li>
 *   <li>{@link edu.uw.tcss.model.GameControls.FrozenBlocks} - All blocks that have frozen in place</li>
 *   <li>{@link edu.uw.tcss.model.GameControls.GameState} - Enum of game states (NEW, RUNNING, PAUSED, OVER)</li>
 * </ul>
 *
 * @author Charles Bryan
 * @version Autumn 2025
 * @see edu.uw.tcss.model.TetrisGame
 * @see edu.uw.tcss.model.GameControls
 * @see edu.uw.tcss.model.PropertyChangeEnabledGameControls
 * @see edu.uw.tcss.model.GameEvent
 */
package edu.uw.tcss.model;
