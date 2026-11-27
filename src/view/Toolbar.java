package view;

import javax.swing.*;
import java.awt.*;

public class Toolbar extends JPanel {

    private final JToggleButton lineButton;
    private final JToggleButton polygonButton;
    private final JToggleButton fillButton;

    public Toolbar() {
        setLayout(new FlowLayout(FlowLayout.LEFT));

        ButtonGroup buttonGroup = new ButtonGroup();

        lineButton = new JToggleButton("Line");
        polygonButton = new JToggleButton("Polygon");
        fillButton = new JToggleButton("Fill");

        buttonGroup.add(lineButton);
        buttonGroup.add(polygonButton);
        buttonGroup.add(fillButton);

        lineButton.setSelected(true);

        add(lineButton);
        add(polygonButton);
        add(fillButton);
    }

    public JToggleButton getLineButton() {
        return lineButton;
    }

    public JToggleButton getPolygonButton() {
        return polygonButton;
    }

    public JToggleButton getFillButton() {
        return fillButton;
    }
}
