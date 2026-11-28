package view;

import javax.swing.*;
import java.awt.*;

public class Toolbar extends JPanel {

    private final JToggleButton lineButton;
    private final JToggleButton polygonButton;
    private final JToggleButton borderFillButton;
    private final JToggleButton backgroundFillButton;
    private final JToggleButton scanlineButton;
    private final JToggleButton clippingButton;
    private final JToggleButton polygonClippingButton;

    public Toolbar() {
        setLayout(new FlowLayout(FlowLayout.LEFT));

        ButtonGroup buttonGroup = new ButtonGroup();

        lineButton = new JToggleButton("Line");
        polygonButton = new JToggleButton("Polygon");
        borderFillButton = new JToggleButton("BorderFill");
        backgroundFillButton = new JToggleButton("BackgroundFill");
        scanlineButton = new JToggleButton("ScanlineFill");
        clippingButton = new JToggleButton("Clipping");
        polygonClippingButton = new JToggleButton("Polygon Clipping");

        buttonGroup.add(lineButton);
        buttonGroup.add(polygonButton);
        buttonGroup.add(borderFillButton);
        buttonGroup.add(backgroundFillButton);
        buttonGroup.add(scanlineButton);
        buttonGroup.add(clippingButton);
        buttonGroup.add(polygonClippingButton);

        lineButton.setSelected(true);

        add(lineButton);
        add(polygonButton);
        add(borderFillButton);
        add(backgroundFillButton);
        add(scanlineButton);
        add(clippingButton);
        add(polygonClippingButton);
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

    public JToggleButton getScanlineButton() {
        return scanlineButton;
    }

    public JToggleButton getClippingButton() {
        return clippingButton;
    }

    public JToggleButton getPolygonClippingButton() {
        return polygonClippingButton;
    }
}
