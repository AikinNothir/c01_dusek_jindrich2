package view;

import javax.swing.*;
import java.awt.*;

public class Toolbar extends JPanel {

    private final JToggleButton lineButton;
    private final JToggleButton polygonButton;
    private final JToggleButton borderFillButton;
    private final JToggleButton backgroundFillButton;

    public Toolbar() {
        setLayout(new FlowLayout(FlowLayout.LEFT));

        ButtonGroup buttonGroup = new ButtonGroup();

        lineButton = new JToggleButton("Line");
        polygonButton = new JToggleButton("Polygon");
        borderFillButton = new JToggleButton("BorderFill");
        backgroundFillButton = new JToggleButton("BackgroundFill");

        buttonGroup.add(lineButton);
        buttonGroup.add(polygonButton);
        buttonGroup.add(borderFillButton);
        buttonGroup.add(backgroundFillButton);

        lineButton.setSelected(true);

        add(lineButton);
        add(polygonButton);
        add(borderFillButton);
        add(backgroundFillButton);
    }

    public JToggleButton getLineButton() {
        return lineButton;
    }

    public JToggleButton getPolygonButton() {
        return polygonButton;
    }

    public JToggleButton getBorderFillButton() {
        return borderFillButton;
    }

    public JToggleButton getBackgroundFillButton() {
        return backgroundFillButton;
    }
}
