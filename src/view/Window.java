package view;

import javax.swing.*;
import java.awt.*;

public class Window extends JFrame {

    private final Panel panel;
    private final Toolbar toolbar;

    public Window(int width, int height) {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setTitle("Rasterization 101");
        setLayout(new BorderLayout());

        panel = new Panel(width, height);
        toolbar = new Toolbar();

        add(toolbar, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);

        pack();

        setLocationRelativeTo(null);
        setVisible(true);

        panel.setFocusable(true);
        panel.grabFocus();
    }

    public Panel getPanel() {
        return panel;
    }

    public Toolbar getToolbar() {
        return toolbar;
    }
}
