package edu.uw.tcss.model;

/**
 * Sealed interface representing type-safe events for the Tetris game's
 * PropertyChangeListener framework. This provides a modern, type-safe alternative
 * to the string-based property constants defined in
 * {@link PropertyChangeEnabledGameControls}.
 *
 * <p>Each implementing record represents a specific event that can be observed,
 * carrying the actual event data for compile-time safety. This design enables
 * pattern matching and exhaustiveness checking in switch expressions when
 * handling game events.</p>
 *
 * <p><strong>Design Pattern:</strong> Sealed Classes + Records (Java 21)
 * <ul>
 *   <li>Sealed interface ensures all event types are known at compile time</li>
 *   <li>Record implementations provide immutability and reduced boilerplate</li>
 *   <li>Pattern matching enables type-safe event handling without casting</li>
 * </ul>
 *
 * <p>Usage example with PropertyChangeListener:</p>
 * <pre>{@code
 * game.addPropertyChangeListener(evt -> {
 *     if (evt.getNewValue() instanceof GameEvent event) {
 *         switch (event) {
 *             case GameEvent.GameStateChanged e ->
 *                 handleStateChange(e.oldState(), e.newState());
 *             case GameEvent.CurrentPieceChanged e ->
 *                 updateCurrentPiece(e.piece());
 *             case GameEvent.RowsCleared e ->
 *                 handleRowsCleared(e.count());
 *             // compiler ensures all cases are handled
 *         }
 *     }
 * });
 * }</pre>
 *
 * @author Christopher Pihlman
 * @author Charles Bryan
 * @version Autumn 2025
 * @see <a href="https://openjdk.org/jeps/409">JEP 409: Sealed Classes</a>
 * @see <a href="https://openjdk.org/jeps/395">JEP 395: Records</a>
 */
public sealed interface GameEvent permits
        GameEvent.GameStateChanged,
        GameEvent.NextPieceChanged,
        GameEvent.CurrentPieceChanged,
        GameEvent.HeldPieceChanged,
        GameEvent.FrozenBlocksChanged,
        GameEvent.RowsCleared,
        GameEvent.PlaySound {

    /**
     * Returns the timestamp when this event was created.
     *
     * @return timestamp in milliseconds since epoch
     */
    long timestamp();

    /**
     * Returns the property name for this event type, used when registering property-specific
     * listeners via {@link PropertyChangeEnabledGameControls#addPropertyChangeListener(String, java.beans.PropertyChangeListener)}.
     *
     * <p>This method provides a self-describing property name for each event type, enabling
     * type-safe listener registration without hardcoded strings.</p>
     *
     * <p><strong>Default Implementation:</strong> Returns the simple class name of the event
     * (e.g., "GameStateChanged", "CurrentPieceChanged"). This ensures consistency between
     * the event type and its property name.</p>
     *
     * <p><b>Usage Example:</b>
     * <pre>{@code
     * // Create an event
     * GameEvent event = new GameEvent.GameStateChanged(oldState, newState, GameEvent.now());
     *
     * // Get its property name programmatically
     * String propertyName = event.getPropertyName();  // Returns "GameStateChanged"
     *
     * // Use it to register a specific listener
     * game.addPropertyChangeListener(
     *     new GameEvent.GameStateChanged(null, null, 0).getPropertyName(),
     *     evt -> handleStateChange(evt)
     * );
     *
     * // Or more simply, use the string directly:
     * game.addPropertyChangeListener("GameStateChanged", evt -> ...);
     * }</pre>
     *
     * <p><strong>Property Names by Event Type:</strong></p>
     * <ul>
     *   <li>{@link GameStateChanged} → "GameStateChanged"</li>
     *   <li>{@link NextPieceChanged} → "NextPieceChanged"</li>
     *   <li>{@link CurrentPieceChanged} → "CurrentPieceChanged"</li>
     *   <li>{@link FrozenBlocksChanged} → "FrozenBlocksChanged"</li>
     *   <li>{@link RowsCleared} → "RowsCleared"</li>
     * </ul>
     *
     * @return the property name string for this event type
     * @see PropertyChangeEnabledGameControls#addPropertyChangeListener(String, java.beans.PropertyChangeListener)
     */
    default String getPropertyName() {
        return this.getClass().getSimpleName();
    }

    /**
     * Helper method to get the current time.
     *
     * @return current time in milliseconds since epoch
     */
    static long now() {
        return System.currentTimeMillis();
    }

    /**
     * Event fired when the game state changes.
     * This occurs when the game transitions between NEW, RUNNING, PAUSED, and OVER states.
     *
     * <p>This event provides type-safe access to both the old and new game states.
     * When fired, this event is associated with property name "GameStateChanged".</p>
     *
     * <p><b>Usage Example:</b>
     * <pre>{@code
     * game.addPropertyChangeListener(evt -> {
     *     if (evt.getNewValue() instanceof GameEvent.GameStateChanged e) {
     *         System.out.println("Game state: " + e.oldState() + " -> " + e.newState());
     *         if (e.newState() == GameControls.GameState.OVER) {
     *             showGameOverDialog();
     *         }
     *     }
     * });
     * }</pre>
     *
     * @param oldState the previous game state
     * @param newState the new game state
     * @param timestamp when the event was created (milliseconds since epoch)
     * @author Charles Bryan
     * @version Winter 2025
     */
    record GameStateChanged(
            GameControls.GameState oldState,
            GameControls.GameState newState,
            long timestamp
    ) implements GameEvent { }

    /**
     * Event fired when the next movable piece changes.
     * This occurs when the current movable piece freezes into place and
     * a new next piece is selected.
     *
     * <p>This event provides type-safe access to the next piece that will become active.
     * When fired, this event is associated with property name "NextPieceChanged".</p>
     *
     * <p><b>Usage Example:</b>
     * <pre>{@code
     * game.addPropertyChangeListener(evt -> {
     *     if (evt.getNewValue() instanceof GameEvent.NextPieceChanged e) {
     *         updateNextPiecePreview(e.piece());
     *     }
     * });
     * }</pre>
     *
     * @param piece the next movable piece
     * @param timestamp when the event was created (milliseconds since epoch)
     * @author Charles Bryan
     * @version Winter 2025
     */
    record NextPieceChanged(
            GameControls.IndividualPiece piece,
            long timestamp
    ) implements GameEvent { }

    /**
     * Event fired when the current movable piece changes state.
     * This occurs when the current piece moves, rotates, or changes
     * after a freeze event.
     *
     * <p>This event provides type-safe access to the current piece's state including
     * its position and block type. When fired, this event is associated with
     * property name "CurrentPieceChanged".</p>
     *
     * <p><b>Usage Example:</b>
     * <pre>{@code
     * game.addPropertyChangeListener(evt -> {
     *     if (evt.getNewValue() instanceof GameEvent.CurrentPieceChanged e) {
     *         redrawBoard(e.piece());
     *     }
     * });
     * }</pre>
     *
     * @param piece the current movable piece with updated state
     * @param timestamp when the event was created (milliseconds since epoch)
     * @author Charles Bryan
     * @version Winter 2025
     */
    record CurrentPieceChanged(
            GameControls.IndividualPiece piece,
            long timestamp
    ) implements GameEvent { }

    /**
     * Event fired when the held piece changes state.
     * This occurs when the user swaps the current piece with the held piece.
     *
     * <p>This event provides type-safe access to the current piece's state including
     * its position and block type. When fired, this event is associated with
     * property name "HeldPieceChanged".</p>
     *
     * @param piece the current held piece with updated state
     * @param timestamp when the event was created (milliseconds since epoch)
     * @author Christopher Pihlmane
     * @version Autumn 2025
     */
    record HeldPieceChanged(
            GameControls.IndividualPiece piece,
            long timestamp
    ) implements GameEvent { }

    /**
     * Event fired when the game's frozen blocks change state.
     * This occurs when the current movable piece freezes into place on the board.
     *
     * <p>This event provides type-safe access to the complete frozen blocks state.
     * When fired, this event is associated with property name "FrozenBlocksChanged".</p>
     *
     * <p>Note: Implementing classes may use {@link GameControls.Block#EMPTY} or {@code null}
     * for empty spaces in the collection. Please refer to implementation-specific
     * documentation for details.</p>
     *
     * <p><b>Usage Example:</b>
     * <pre>{@code
     * game.addPropertyChangeListener(evt -> {
     *     if (evt.getNewValue() instanceof GameEvent.FrozenBlocksChanged e) {
     *         redrawFrozenBlocks(e.blocks());
     *     }
     * });
     * }</pre>
     *
     * @param blocks the frozen blocks state
     * @param timestamp when the event was created (milliseconds since epoch)
     * @author Charles Bryan
     * @version Winter 2025
     */
    record FrozenBlocksChanged(
            GameControls.FrozenBlocks blocks,
            long timestamp
    ) implements GameEvent { }

    /**
     * Event fired when one or more lines clear from the frozen blocks.
     * This occurs when the current movable piece freezes into place and
     * completes one or more full rows.
     *
     * <p>This event provides type-safe access to the number of rows that were cleared
     * in a single action. When fired, this event is associated with
     * property name "RowsCleared".</p>
     *
     * <p><b>Usage Example:</b>
     * <pre>{@code
     * game.addPropertyChangeListener(evt -> {
     *     if (evt.getNewValue() instanceof GameEvent.RowsCleared e) {
     *         System.out.println(e.count() + " rows cleared!");
     *         updateScore(e.count());
     *         playAnimation(e.count());
     *     }
     * });
     * }</pre>
     *
     * @param count the number of rows that were cleared (1-4 typically)
     * @param timestamp when the event was created (milliseconds since epoch)
     * @author Charles Bryan
     * @version Winter 2025
     */
    record RowsCleared(
            int count,
            long timestamp
    ) implements GameEvent { }

    /**
     * Event fired when the game changes in a way that produces a sound.
     * <p><b>Events</b>
     * <ul>
     *     <li>Fires a "moved" event when a piece is moved left, right, or down.</li>
     *     <li>Fires a "dropped" event when a piece is dropped.</li>
     *     <li>Fires a "rotated" event when a piece is rotated.</li>
     *     <li>Fires a "cleared" event when a row is cleared.</li>
     * </ul>
     *
     * @param sound the specific sound for the event.
     * @param timestamp when the event was created (milliseconds since epoch)
     * @author Christopher Pihlman
     * @version Autumn 2025
     */
    record PlaySound(
            String sound,
            long timestamp
    ) implements GameEvent { }
}