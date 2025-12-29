package Caro;

import javax.swing.*;
import java.awt.*;

/**
 * Custom JLabel với icon đồ họa đẹp
 */
public class StyledLabel extends JLabel {
    private String iconType = "";
    
    public StyledLabel(String text, String iconType) {
        super(text);
        this.iconType = iconType;
        setOpaque(false);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // Draw icon if specified
        if (!iconType.isEmpty()) {
            int iconSize = 20;
            int iconX = 10;
            int iconY = (getHeight() - iconSize) / 2;
            
            switch (iconType) {
                case "waiting":
                    IconDrawer.drawWaitingIcon(g2, iconX, iconY, iconSize);
                    break;
                case "success":
                    drawSuccessIcon(g2, iconX, iconY, iconSize);
                    break;
            }
        }
        
        // Draw text
        super.paintComponent(g);
    }
    
    private void drawSuccessIcon(Graphics2D g2, int x, int y, int size) {
        // Draw circle background
        g2.setColor(new Color(0, 0, 0, 40));
        g2.fillOval(x + 2, y + 2, size, size);
        
        g2.setColor(new Color(46, 204, 113));
        g2.fillOval(x, y, size, size);
        
        // Draw checkmark
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int[] xPoints = {x + size / 4, x + size * 2 / 5, x + size * 3 / 4};
        int[] yPoints = {y + size / 2, y + size * 2 / 3, y + size / 3};
        g2.drawPolyline(xPoints, yPoints, 3);
    }
    
    public void updateIcon(String newIconType) {
        this.iconType = newIconType;
        repaint();
    }
}
