package Caro;

import java.awt.*;
import java.awt.image.BufferedImage;

public class GameIcon {
    
    /**
     * Tạo icon cho game Caro với hình X và O
     * @param size Kích thước icon (16, 32, 64, 128, etc.)
     * @return BufferedImage chứa icon
     */
    public static BufferedImage createCaroIcon(int size) {
        BufferedImage icon = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = icon.createGraphics();
        
        // Enable anti-aliasing for smooth edges
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        
        // Draw background with gradient
        GradientPaint bgGradient = new GradientPaint(
            0, 0, new Color(52, 152, 219),
            size, size, new Color(41, 128, 185)
        );
        g2d.setPaint(bgGradient);
        g2d.fillRoundRect(0, 0, size, size, size/4, size/4);
        
        // Draw border
        g2d.setColor(new Color(255, 255, 255, 200));
        g2d.setStroke(new BasicStroke(size/16f));
        g2d.drawRoundRect(size/16, size/16, size - size/8, size - size/8, size/4, size/4);
        
        // Calculate positions and sizes
        int padding = size / 6;
        int leftX = padding;
        int rightX = size / 2 + padding / 2;
        int topY = padding;
        int symbolSize = size / 3;
        int lineWidth = Math.max(2, size / 16);
        
        // Draw X symbol (left side)
        g2d.setColor(new Color(231, 76, 60)); // Red
        g2d.setStroke(new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        // X - First diagonal
        g2d.drawLine(leftX, topY, leftX + symbolSize, topY + symbolSize);
        // X - Second diagonal
        g2d.drawLine(leftX + symbolSize, topY, leftX, topY + symbolSize);
        
        // Draw O symbol (right side)
        g2d.setColor(new Color(46, 204, 113)); // Green
        g2d.setStroke(new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        // O - Circle
        g2d.drawOval(rightX, topY, symbolSize, symbolSize);
        
        // Draw small grid pattern at bottom
        int gridY = size * 2 / 3;
        int gridSize = size / 4;
        g2d.setColor(new Color(255, 255, 255, 150));
        g2d.setStroke(new BasicStroke(1));
        
        // Draw mini grid
        for (int i = 0; i <= 2; i++) {
            int x = (size - gridSize) / 2 + i * gridSize / 2;
            int y1 = gridY;
            int y2 = gridY + gridSize;
            g2d.drawLine(x, y1, x, y2);
            
            int y = gridY + i * gridSize / 2;
            int x1 = (size - gridSize) / 2;
            int x2 = (size + gridSize) / 2;
            g2d.drawLine(x1, y, x2, y);
        }
        
        g2d.dispose();
        return icon;
    }
    
    /**
     * Tạo icon nhỏ cho taskbar (16x16)
     */
    public static Image createSmallIcon() {
        return createCaroIcon(16);
    }
    
    /**
     * Tạo icon trung bình (32x32)
     */
    public static Image createMediumIcon() {
        return createCaroIcon(32);
    }
    
    /**
     * Tạo icon lớn (64x64)
     */
    public static Image createLargeIcon() {
        return createCaroIcon(64);
    }
    
    /**
     * Tạo icon rất lớn cho Windows (128x128)
     */
    public static Image createExtraLargeIcon() {
        return createCaroIcon(128);
    }
}
