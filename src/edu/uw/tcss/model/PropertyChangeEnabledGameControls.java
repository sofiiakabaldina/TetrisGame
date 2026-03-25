package edu.uw.tcss.model;

import edu.uw.tcss.model.GameControls;
import edu.uw.tcss.model.GameEvent;
import edu.uw.tcss.model.TetrisGame;

import java.beans.PropertyChangeListener;

/**
 * Allows implementing classes to leverage the <code>PropertyChange</code>
 * framework of the Observer Design Pattern to inform interested parties
 * of updates to the Tetris game state.
 *
 * <p>Defines behaviors allowing PropertyChangeListeners to be added or removed from a
 * <code>GameControls</code> object. Objects from implementing classes should inform added
 * <code>PropertyChangeListeners</code> when methods defined in <code>GameControls</code> mutate
 * the state of the object.</p>
 *
 * <h2>Event System Overview</h2>
 *
 * <p>This interface uses Java's PropertyChangeListener framework combined with modern
 * type-safe {@link edu.uw.tcss.model.GameEvent} objects. When game state changes, listeners receive
 * PropertyChangeEvents where the <code>newValue</code> contains a {@link edu.uw.tcss.model.GameEvent} record
 * with the actual event data.</p>
 *
 * <h3>Available Game Events</h3>
 * <p>The following events can be observed, each as a sealed {@link edu.uw.tcss.model.GameEvent} subtype:</p>
 * <ul>
 *   <li><strong>{@link edu.uw.tcss.model.GameEvent.GameStateChanged}</strong> (property name: "GameStateChanged")
 *       - Fired when game transitions between NEW, RUNNING, PAUSED, or OVER states</li>
 *   <li><strong>{@link edu.uw.tcss.model.GameEvent.NextPieceChanged}</strong> (property name: "NextPieceChanged")
 *       - Fired when a new next piece is selected (typically after current piece freezes)</li>
 *   <li><strong>{@link edu.uw.tcss.model.GameEvent.CurrentPieceChanged}</strong> (property name: "CurrentPieceChanged")
 *       - Fired when the current piece moves, rotates, or a new piece spawns</li>
 *   <li><strong>{@link edu.uw.tcss.model.GameEvent.FrozenBlocksChanged}</strong> (property name: "FrozenBlocksChanged")
 *       - Fired when a piece freezes into place on the board</li>
 *   <li><strong>{@link edu.uw.tcss.model.GameEvent.RowsCleared}</strong> (property name: "RowsCleared")
 *       - Fired when one or more complete rows are cleared from the board</li>
 * </ul>
 *
 * <h3>Usage Patterns</h3>
 *
 * <h4>Pattern 1: Listen to All Events</h4>
 * <p>Register a listener without specifying a property name to receive all events.
 * Use pattern matching to handle different event types:</p>
 * <pre>{@code
 * TetrisGame game = new TetrisGame();
 * game.addPropertyChangeListener(evt -> {
 *     if (evt.getNewValue() instanceof GameEvent event) {
 *         switch (event) {
 *             case GameEvent.GameStateChanged e ->
 *                 System.out.println("State: " + e.oldState() + " -> " + e.newState());
 *             case GameEvent.CurrentPieceChanged e ->
 *                 updateDisplay(e.piece());
 *             case GameEvent.RowsCleared e ->
 *                 updateScore(e.count());
 *             case GameEvent.NextPieceChanged e ->
 *                 updateNextPiecePreview(e.piece());
 *             case GameEvent.FrozenBlocksChanged e ->
 *                 redrawBoard(e.blocks());
 *         }
 *     }
 * });
 * }</pre>
 *
 * <h4>Pattern 2: Listen to Specific Events</h4>
 * <p>Register a listener with a specific property name to receive only that event type.
 * The property name is the simple class name of the {@link edu.uw.tcss.model.GameEvent} subtype:</p>
 * <pre>{@code
 * // Listen only for game state changes
 * game.addPropertyChangeListener("GameStateChanged", evt -> {
 *     if (evt.getNewValue() instanceof GameEvent.GameStateChanged e) {
 *         if (e.newState() == GameControls.GameState.OVER) {
 *             showGameOverDialog();
 *         }
 *     }
 * });
 *
 * // Listen only for rows cleared
 * game.addPropertyChangeListener("RowsCleared", evt -> {
 *     if (evt.getNewValue() instanceof GameEvent.RowsCleared e) {
 *         playSound("row_clear.wav");
 *         addScore(e.count() * 100);
 *     }
 * });
 * }</pre>
 *
 * <h4>Pattern 3: Combined Approach</h4>
 * <p>Use multiple specific listeners for better organization and performance:</p>
 * <pre>{@code
 * // Separate concerns into different listeners
 * game.addPropertyChangeListener("CurrentPieceChanged", this::handlePieceMovement);
 * game.addPropertyChangeListener("GameStateChanged", this::handleStateChange);
 * game.addPropertyChangeListener("RowsCleared", this::handleScoring);
 * }</pre>
 *
 * <h3>Event Timing and Order</h3>
 * <p>When multiple events are fired from a single action (e.g., drop()), they are fired
 * in a specific order. See individual method documentation in {@link edu.uw.tcss.model.TetrisGame} for
 * details on which events are fired and in what order.</p>
 *
 * <h3>Type Safety Benefits</h3>
 * <p>Unlike traditional string-based property changes, this system provides:</p>
 * <ul>
 *   <li>Compile-time type checking with pattern matching</li>
 *   <li>IDE autocomplete for event types and their data fields</li>
 *   <li>Exhaustiveness checking in switch expressions</li>
 *   <li>Immutable event data via records</li>
 *   <li>No casting required when using pattern matching</li>
 * </ul>
 *
 * @author Charles Bryan
 * @version Autumn 2025
 * @see GameEvent
 * @see edu.uw.tcss.model.GameControls
 * @see TetrisGame
 */
public interface PropertyChangeEnabledGameControls extends GameControls {

    /**
     * Add a PropertyChangeListener to the listener list. The listener is registered for
     * all properties. The same listener object may be added more than once, and will be
     * called as many times as it is added. If listener is null, no exception is thrown and
     * no action is taken.
     *
     * @param theListener The PropertyChangeListener to be added
     */
    void addPropertyChangeListener(PropertyChangeListener theListener);


    /**
     * Add a PropertyChangeListener for a specific property. The listener will be invoked only
     * when a call on firePropertyChange names that specific property. The same listener object
     * may be added more than once. For each property, the listener will be invoked the number
     * of times it was added for that property. If propertyName or listener is null, no
     * exception is thrown and no action is taken.
     *
     * @param thePropertyName The name of the property to listen on.
     * @param theListener The PropertyChangeListener to be added
     */
    void addPropertyChangeListener(String thePropertyName, PropertyChangeListener theListener);

    /**
     * Remove a PropertyChangeListener from the listener list. This removes a
     * PropertyChangeListener that was registered for all properties. If listener was added
     * more than once to the same event source, it will be notified one less time after being
     * removed. If listener is null, or was never added, no exception is thrown and no action
     * is taken.
     *
     * @param theListener The PropertyChangeListener to be removed
     */
    void removePropertyChangeListener(PropertyChangeListener theListener);

    /**
     * Remove a PropertyChangeListener for a specific property. If listener was added more than
     * once to the same event source for the specified property, it will be notified one less
     * time after being removed. If propertyName is null, no exception is thrown and no action
     * is taken. If listener is null, or was never added for the specified property, no
     * exception is thrown and take no action.
     *
     * @param thePropertyName The name of the property that was listened on.
     * @param theListener The PropertyChangeListener to be removed
     */
    void removePropertyChangeListener(String thePropertyName,
                                      PropertyChangeListener theListener);


}
