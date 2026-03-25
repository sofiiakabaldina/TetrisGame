package edu.uw.tcss.model;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * This Manages the High scores for the Game and making sure
 * its persistence and that it works well with the Interface.
 * <p>
 * Stores up to 5 Max high scores and should carry different scores across local/remote machines.
 * <p>
 * Note: this class has a natural ordering that is inconsistent with equals.
 *
 * @author Alejandro Zamora
 * @version Autumn 2025
 */
public class HighScore implements Serializable, Comparable<HighScore> {

    /** The file name where high scores are kept */
    private static final String MAX_SCORE_FILE = "tetris_HighScores.dat";

    /** Maximum number of high scores to be kept */
    private static final int MAX_SCORE = 5;

    /** For the use of Logger in this Class*/
    private static final Logger LOGGER = Logger.getLogger(HighScore.class.getName());

    /** Listing all the high scores from highest to lowest */
    private List<HighScore> myScores;

    /** Initials for the high scores */
    private String myInitials;

    /** The score value for a high score entry */
    private int myScore;

    /**
     * Constructs a high score for entry for both initials and high score.
     *
     * @param theInitials 3 letter initials
     * @param theScore the score they achieved
     */
    public HighScore(final String theInitials, final int theScore) {
        super();
        myInitials = theInitials;
        myScore = theScore;
    }

    /**
     * A manager to keep track of existing high
     * scores and allows for multiple if new ones are created.
     */
    public HighScore() {
        super();
        myScores = new ArrayList<>();
        loadScores();
    }

    /**
     * Gets the 3 letter initial.
     * @return 3 letter initial
     */
    public String getInitials() {
        return myInitials;
    }

    /**
     * Gets the high score entry.
     * @return the score
     */
    public int getScore() {
        return myScore;
    }

    @Override
    public int compareTo(final HighScore theOther) {

        return Integer.compare(theOther.myScore, this.myScore);

    }

    @Override
    public String toString() {
        return String.format("%s = %d", myInitials, myScore);
    }

    /**
     * Loads high scores from persistent storage.
     * Suppressing RedundantModifier warning because while try-with-resources variables
     * are implicitly final in Java, we explicitly mark them as final for code consistency
     * and to satisfy FinalLocalVariable checkstyle rule. The 'final' keyword is technically
     * redundant but improves code readability and enforces immutability explicitly.
     * Suppressing unchecked warning because Java's serialization API requires casting
     * from Object to the specific generic type. This is a known limitation of Java
     * serialization with generics - the type information is erased at runtime, making
     * the cast necessary and inherently unchecked. The cast is safe because we control
     * what is written to the file.
     */
    @SuppressWarnings("checkstyle:RedundantModifier")
    private void loadScores() {
        final File file = new File(MAX_SCORE_FILE);

        if (!file.exists()) {
            myScores = new ArrayList<>();
        } else {
            try (final ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(MAX_SCORE_FILE))) {
                myScores = (List<HighScore>) ois.readObject();
            } catch (final IOException | ClassNotFoundException e) {
                myScores = new ArrayList<>();
            }
        }
    }

    /**
     * Saves high scores to persistent storage.
     * Suppressing RedundantModifier warning because while try-with-resources variables
     * are implicitly final in Java, we explicitly mark them as final for code consistency
     * and to satisfy FinalLocalVariable checkstyle rule. The 'final' keyword is technically
     * redundant but improves code readability and enforces immutability explicitly.
     */
    @SuppressWarnings("checkstyle:RedundantModifier")
    private void saveScores() {
        try (final ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(MAX_SCORE_FILE))) {
            oos.writeObject(myScores);
        } catch (final IOException e) {
            LOGGER.info("Error saving high scores!");
        }
    }

    /**
     * Determines if the score qualifies past the previous high scores.
     * If it does then it creates a new high score or
     * continues to a new game.
     *
     * @param theScore the score it checks
     * @return true if the score is higher than previous high scores
     */
    public boolean isMaxScore(final int theScore) {
        return myScores == null || myScores.isEmpty() || myScores.size() < MAX_SCORE
                ||
                theScore > myScores.getLast().getScore();

    }

    /**
     * Adds the new high score to the list.
     * List is sorted and made to fit just 5 max high scores.
     *
     *
     * @param theInitials players 3 letter initials
     * @param theScore the score they achieved
     */
    public void addMaxScore(final String theInitials, final int theScore) {
        if (isMaxScore(theScore)) {
            final HighScore entry = new HighScore(theInitials, theScore);
            myScores.add(entry);
            Collections.sort(myScores);

            if (myScores.size() > MAX_SCORE) {
                myScores = new ArrayList<>(myScores.subList(0, MAX_SCORE));
            }

            saveScores();
        }
    }

    /**
     * Gets a copy of the current high scores list.
     * @return a new list with all the high scores sorted, highest to lowest
     */
    public List<HighScore> getMaxScores() {
        return new ArrayList<>(myScores);
    }

    /**
     * Resets all the max scores when clicked causing
     * the player/players to play more games and see highs cores.
     */
    public void resetMaxScores() {
        myScores.clear();
        final File file = new File(MAX_SCORE_FILE);
        if (file.exists()) {
            final boolean deleted = file.delete();
        }
        saveScores();
    }

    /**
     * Displays the Dialog box to enter your initials for the new high score.
     *
     * @param theParent the parent frame for the dialog
     * @param theScore the score achieved
     * @return the players 3 lettered Initials
     */
    public String maxGameUI(final JFrame theParent, final int theScore) {
        final InitialsDialog dialog = new InitialsDialog(theParent, theScore);
        dialog.setVisible(true);

        final String output;
        if (dialog.isConfirmed()) {
            output = dialog.getInitials();
        } else {
            output = "";
        }
        return output;
    }

    /**
     * Creates a panel that displays the high scores.
     *
     * @param theParentFrame the parent frame for dialogs
     * @return a JPanel containing the high score display
     */
    public JPanel createHighScorePanel(final JFrame theParentFrame) {
        return new HighScoreDisplayPanel(this, theParentFrame);
    }

    private static class InitialsDialog extends JDialog {

        /** Text field for entering the Initials */
        private JTextField myInitialsField;

        /** The Initials entered */
        private String myInitials;

        /** Whether the user clicked their entry (the okay box) */
        private boolean myConfirmed;

        InitialsDialog(final JFrame theParent, final int theScore) {
            super(theParent, "New High Score! 🥳", true);
            myConfirmed = false;
            setupDialog(theScore);
        }

        private void setupDialog(final int theScore) {
            final int padding = 10;
            setLayout(new BorderLayout(padding, padding));

            add(createMessagePanel(theScore, padding), BorderLayout.NORTH);
            add(createInputPanel(), BorderLayout.CENTER);
            add(createButtonPanel(), BorderLayout.SOUTH);

            pack();
            setLocationRelativeTo(getParent());
            setResizable(false);
        }

        private JPanel createMessagePanel(final int theScore, final int thePadding) {
            final JPanel messagePanel = new JPanel(new GridLayout(2, 1, 5, 5));
            messagePanel.setBorder(BorderFactory.createEmptyBorder(
                    thePadding, thePadding, thePadding, thePadding));
            messagePanel.add(new JLabel("Good Job on getting a New High Score!",
                    SwingConstants.CENTER));
            messagePanel.add(new JLabel("Score: " + theScore, SwingConstants.CENTER));
            return messagePanel;
        }

        private JPanel createInputPanel() {
            final int columns = 3;
            final JPanel inputPanel = new JPanel(new FlowLayout());
            inputPanel.add(new JLabel("Enter your initials (3 Letters):"));
            myInitialsField = new JTextField(columns);
            myInitialsField.setDocument(new InitialsDocument());
            inputPanel.add(myInitialsField);
            return inputPanel;
        }

        private JPanel createButtonPanel() {
            final JPanel buttonPanel = new JPanel(new FlowLayout());
            final JButton okButton = new JButton("OK");
            okButton.addActionListener(e -> handleOk());
            final JButton cancelButton = new JButton("Cancel");
            cancelButton.addActionListener(e -> handleCancel());
            buttonPanel.add(okButton);
            buttonPanel.add(cancelButton);
            return buttonPanel;
        }

        private void handleOk() {
            final int a = 3;
            final String initials = myInitialsField.getText().trim().toUpperCase();
            if (initials.length() != a) {
                JOptionPane.showMessageDialog(this,
                        "Please enter exactly 3 Letters.",
                        "Invalid Input",
                        JOptionPane.ERROR_MESSAGE);
            }
            myInitials = initials;
            myConfirmed = true;
            dispose();
        }

        private void handleCancel() {
            myConfirmed = false;
            dispose();
        }

        public String getInitials() {
            return myInitials;

        }

        public boolean isConfirmed() {
            return myConfirmed;

        }

    }

    private static final class InitialsDocument extends javax.swing.text.PlainDocument {
        @Override
        public void insertString(final int theOffset, final String theStr,
                                 final javax.swing.text.AttributeSet theAttr)
                throws javax.swing.text.BadLocationException {
            final int a = 3;
            if (theStr != null) {
                final String filtered = theStr.replaceAll("[^A-Za-z]", "");
                if (getLength() + filtered.length() <= a) {
                    super.insertString(theOffset, filtered.toUpperCase(), theAttr);
                }
            }

        }
    }

    /**
     * Constructs the high score display panel.
     */
    private static class HighScoreDisplayPanel extends JPanel {

        /** High score manager instance */
        private final HighScore mySystem;

        /** The table model for displaying scores */
        private DefaultTableModel myTableModel;

        HighScoreDisplayPanel(final HighScore theSystem, final JFrame theParentFrame) {
            super();
            mySystem = theSystem;
            setupPanel();
        }

        private void setupPanel() {
            final int a = 10;
            setLayout(new BorderLayout(a, a));
            setBorder(BorderFactory.createEmptyBorder(a, a, a, a));

            add(createTitleLabel(), BorderLayout.NORTH);
            add(createScoreTable(), BorderLayout.CENTER);
            add(createResetButtonPanel(), BorderLayout.SOUTH);
        }

        private JLabel createTitleLabel() {
            final int fontSize = 18;
            final JLabel titleLabel = new JLabel("High Scores", SwingConstants.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, fontSize));
            return titleLabel;
        }

        private JScrollPane createScoreTable() {
            final int width = 300;
            final int height = 250;
            final String[] columnNames = {"Rank", "Initials", "Score"};
            myTableModel = new ReadOnlyTableModel(columnNames, 0);

            final JTable table = new JTable(myTableModel);
            table.setFillsViewportHeight(true);
            refreshHighScores();

            final JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setPreferredSize(new Dimension(width, height));
            return scrollPane;
        }

        private JPanel createResetButtonPanel() {
            final JPanel buttonPanel = new JPanel(new FlowLayout());
            final JButton resetButton = new JButton("Reset High Scores");
            resetButton.addActionListener(e -> handleReset());
            buttonPanel.add(resetButton);
            return buttonPanel;
        }

        private void refreshHighScores() {
            myTableModel.setRowCount(0);
            final List<HighScore> scores = mySystem.getMaxScores();

            for (int i = 0; i < scores.size(); i++) {
                final HighScore entry = scores.get(i);
                myTableModel.addRow(new Object[]{
                    i + 1, entry.getInitials(), entry.getScore()
                });
            }
        }

        private void handleReset() {
            final int result = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to reset all high scores?",
                    "Confirm Reset",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (result == JOptionPane.YES_OPTION) {
                mySystem.resetMaxScores();
                refreshHighScores();
                JOptionPane.showMessageDialog(this,
                        "High scores have been reset.",
                        "Reset Complete",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    /**
     * Custom table model that makes all cells non-editable.
     * Used for displaying read-only high score data.
     */
    private static class ReadOnlyTableModel extends DefaultTableModel {

        /**
         * Constructs a read-only table model.
         *
         * @param theColumnNames the column names
         * @param theRowCount the initial row count
         */
        ReadOnlyTableModel(final String[] theColumnNames, final int theRowCount) {
            super(theColumnNames, theRowCount);
        }

        @Override
        public boolean isCellEditable(final int theRow, final int theColumn) {
            return false;
        }
    }
}

