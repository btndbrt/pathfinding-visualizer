package btndbrt.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import btndbrt.model.Grid;
import btndbrt.model.HexGrid;
import btndbrt.model.SquareGrid;

/** The dialog of UC1: the user chooses the grid type and the size of the new grid. */
public class NewGridDialog extends JDialog {
    /** Selects the square grid type (default). */
    private final JRadioButton squareButton = new JRadioButton("Négyzetrács", true);
    /** Selects the hexagonal grid type. */
    private final JRadioButton hexButton = new JRadioButton("Hatszögrács");
    /** The width of the new grid, limited to the allowed range. */
    private final JSpinner widthSpinner = new JSpinner(
            new SpinnerNumberModel(30, Grid.MIN_WIDTH, Grid.MAX_WIDTH, 1));
    /** The height of the new grid, limited to the allowed range. */
    private final JSpinner heightSpinner = new JSpinner(
            new SpinnerNumberModel(20, Grid.MIN_HEIGHT, Grid.MAX_HEIGHT, 1));
    /** The created grid, or null if the user pressed Mégse. */
    private Grid result = null;

    /** Builds the dialog. */
    public NewGridDialog(JFrame owner) {
        super(owner, "Új pálya", true); // modal: the main window waits until it is closed

        ButtonGroup group = new ButtonGroup();
        group.add(squareButton);
        group.add(hexButton);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(squareButton);
        form.add(hexButton);
        form.add(new JLabel("Szélesség (" + Grid.MIN_WIDTH + "-" + Grid.MAX_WIDTH + "):"));
        form.add(widthSpinner);
        form.add(new JLabel("Magasság (" + Grid.MIN_HEIGHT + "-" + Grid.MAX_HEIGHT + "):"));
        form.add(heightSpinner);

        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Mégse");
        okButton.addActionListener(e -> {
            int width = (Integer) widthSpinner.getValue();
            int height = (Integer) heightSpinner.getValue();
            if (squareButton.isSelected()) {
                result = new SquareGrid(width, height);
            } else {
                result = new HexGrid(width, height);
            }
            dispose();
        });
        cancelButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(okButton);
        buttons.add(cancelButton);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    /** Shows the dialog and waits until it is closed. */
    public Grid showDialog() {
        setVisible(true);
        return result;
    }
}
