package Utilities;

import javax.swing.*;
import java.awt.*;

class RoundedPanel extends JPanel {
    private int cornerRadius;

    public RoundedPanel(int radius, Color bgColor) {
        this.cornerRadius = radius;
        setOpaque(false); // Make background transparent
        setBackground(bgColor);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
    }
}
