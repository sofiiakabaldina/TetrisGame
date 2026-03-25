package edu.uw.tcss.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.JPanel;

/**
 * Container panel for side panels (left and right sides of the game).
 *
 * @author Sofiia Kabaldina and Makani Malawo
 * @version Fall 2025
 */
public final class SideContainerPanel extends JPanel {

    /**Peach color for the container*/
    private static final Color SALMON = new Color(255, 160, 122);

    /** The width of a side container panel */
    private static final int PANEL_WIDTH = 300;

    /** The height of a side container panel */
    private static final int PANEL_HEIGHT = 600;

    /** The horizontal gap between components */
    private static final int H_GAP = 10;

    /** The vertical gap between components */
    private static final int V_GAP = 20;

    /**
     * Constructs a new SideContainerPanel with predefined dimensions,
     * light gray background, and centered FlowLayout with specified gaps.
     */
    public SideContainerPanel() {
        super();
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(SALMON);

        setLayout(new FlowLayout(FlowLayout.CENTER, H_GAP, V_GAP));
    }
    /**
     * Adds a component panel to this container.
     * @param thePanel the JPanel that will be added to this container
     */
    public void addPanel(final JPanel thePanel) {

        add(thePanel);
    }
}