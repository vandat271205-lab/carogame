package Caro;

import java.awt.*;
import java.awt.geom.*;

/**
 * Class chứa các phương thức vẽ icon đẹp cho game Caro
 */
public class IconDrawer {
    
    /**
     * Vẽ icon "Chơi lại" (mũi tên vòng tròn)
     */
    public static void drawRefreshIcon(Graphics2D g2, int x, int y, int size) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Vẽ shadow
        g2.setColor(new Color(0, 0, 0, 60));
        g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(x + 2, y + 2 + size / 8, size - 4, size * 3 / 4, 45, 270);
        
        // Vẽ vòng tròn chính
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(x, y + size / 8, size - 4, size * 3 / 4, 45, 270);
        
        // Vẽ mũi tên
        int arrowX = x + size * 3 / 4;
        int arrowY = y + size / 4;
        int[] xPoints = {arrowX, arrowX - 8, arrowX - 8};
        int[] yPoints = {arrowY, arrowY - 8, arrowY + 8};
        g2.fillPolygon(xPoints, yPoints, 3);
    }
    
    /**
     * Vẽ icon "Lịch sử" (cuốn sổ)
     */
    public static void drawHistoryIcon(Graphics2D g2, int x, int y, int size) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int padding = size / 6;
        
        // Vẽ shadow
        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillRoundRect(x + 2 + padding, y + 2, size - padding * 2, size, 4, 4);
        
        // Vẽ trang sổ
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(x + padding, y, size - padding * 2, size, 4, 4);
        
        // Vẽ viền sổ
        g2.setColor(new Color(255, 255, 255, 200));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(x + padding, y, size - padding * 2, size, 4, 4);
        
        // Vẽ các dòng text trong sổ
        g2.setColor(new Color(52, 152, 219));
        g2.setStroke(new BasicStroke(2));
        int lineY = y + size / 4;
        for (int i = 0; i < 3; i++) {
            g2.drawLine(x + padding + 6, lineY, x + size - padding - 6, lineY);
            lineY += size / 5;
        }
    }
    
    /**
     * Vẽ icon "Quay lại" (mũi tên trái)
     */
    public static void drawBackIcon(Graphics2D g2, int x, int y, int size) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int centerY = y + size / 2;
        int arrowSize = size * 2 / 3;
        
        // Vẽ shadow
        g2.setColor(new Color(0, 0, 0, 60));
        g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(x + 2 + size - arrowSize / 2, centerY + 2, x + 2 + size, centerY + 2);
        
        int[] xShadow = {x + 2, x + 2 + arrowSize / 2, x + 2 + arrowSize / 2};
        int[] yShadow = {centerY + 2, centerY + 2 - arrowSize / 2, centerY + 2 + arrowSize / 2};
        g2.fillPolygon(xShadow, yShadow, 3);
        
        // Vẽ mũi tên chính
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(x + size - arrowSize / 2, centerY, x + size, centerY);
        
        int[] xPoints = {x, x + arrowSize / 2, x + arrowSize / 2};
        int[] yPoints = {centerY, centerY - arrowSize / 2, centerY + arrowSize / 2};
        g2.fillPolygon(xPoints, yPoints, 3);
    }
    
    /**
     * Vẽ icon "Chưa chọn" (dấu hỏi chấm)
     */
    public static void drawWaitingIcon(Graphics2D g2, int x, int y, int size) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Vẽ vòng tròn nền với shadow
        g2.setColor(new Color(0, 0, 0, 40));
        g2.fillOval(x + 2, y + 2, size, size);
        
        g2.setColor(new Color(255, 193, 7, 200));
        g2.fillOval(x, y, size, size);
        
        // Vẽ viền
        g2.setColor(new Color(255, 235, 59));
        g2.setStroke(new BasicStroke(2));
        g2.drawOval(x + 1, y + 1, size - 2, size - 2);
        
        // Vẽ dấu hỏi chấm
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, size * 3 / 4));
        FontMetrics fm = g2.getFontMetrics();
        String question = "?";
        int textX = x + (size - fm.stringWidth(question)) / 2;
        int textY = y + (size - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(question, textX, textY);
    }
    
    /**
     * Vẽ icon "Người chơi" (icon người)
     */
    public static void drawPlayerIcon(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int headSize = size / 3;
        
        // Shadow
        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillOval(x + 2 + size / 3, y + 2, headSize, headSize);
        g2.fillRoundRect(x + 2, y + 2 + size / 2, size, size / 2, 8, 8);
        
        // Head
        g2.setColor(color);
        g2.fillOval(x + size / 3, y, headSize, headSize);
        
        // Body
        g2.fillRoundRect(x, y + size / 2, size, size / 2, 8, 8);
        
        // Highlight
        g2.setColor(new Color(255, 255, 255, 100));
        g2.fillOval(x + size / 3 + 2, y + 2, headSize / 3, headSize / 3);
    }
    
    /**
     * Vẽ icon "Bot/Máy"
     */
    public static void drawBotIcon(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int centerX = x + size / 2;
        
        // Shadow
        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillRoundRect(x + 2 + size / 6, y + 2, size * 2 / 3, size / 3, 5, 5);
        g2.fillRoundRect(x + 2 + size / 6, y + 2 + size / 2, size * 2 / 3, size / 2, 5, 5);
        
        // Head
        g2.setColor(color);
        g2.fillRoundRect(x + size / 6, y, size * 2 / 3, size / 3, 5, 5);
        
        // Antenna
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(centerX, y, centerX, y - size / 4);
        g2.fillOval(centerX - 3, y - size / 4 - 5, 6, 6);
        
        // Eyes
        g2.setColor(new Color(52, 152, 219));
        g2.fillOval(x + size / 3, y + size / 8, 5, 5);
        g2.fillOval(x + size * 2 / 3 - 5, y + size / 8, 5, 5);
        
        // Body
        g2.setColor(color);
        g2.fillRoundRect(x + size / 6, y + size / 2, size * 2 / 3, size / 2, 5, 5);
        
        // Body light
        g2.setColor(new Color(255, 255, 255, 150));
        g2.fillOval(centerX - 3, y + size * 2 / 3, 6, 6);
    }
    
    /**
     * Vẽ icon "Settings/Độ khó"
     */
    public static void drawSettingsIcon(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int centerX = x + size / 2;
        int centerY = y + size / 2;
        int outerRadius = size / 2;
        int innerRadius = size / 4;
        
        // Shadow
        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillOval(centerX + 2 - innerRadius, centerY + 2 - innerRadius, innerRadius * 2, innerRadius * 2);
        
        // Vẽ các răng cưa (gear)
        g2.setColor(color);
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(i * 45);
            int x1 = centerX + (int) (innerRadius * 1.2 * Math.cos(angle));
            int y1 = centerY + (int) (innerRadius * 1.2 * Math.sin(angle));
            int x2 = centerX + (int) (outerRadius * Math.cos(angle));
            int y2 = centerY + (int) (outerRadius * Math.sin(angle));
            
            g2.setStroke(new BasicStroke(size / 6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x1, y1, x2, y2);
        }
        
        // Vẽ vòng tròn giữa
        g2.fillOval(centerX - innerRadius, centerY - innerRadius, innerRadius * 2, innerRadius * 2);
        
        // Highlight
        g2.setColor(new Color(255, 255, 255, 150));
        g2.fillOval(centerX - innerRadius / 2, centerY - innerRadius / 2, innerRadius, innerRadius);
    }
    
    /**
     * Vẽ icon "Bắt đầu" (nút play)
     */
    public static void drawPlayIcon(Graphics2D g2, int x, int y, int size) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Shadow
        g2.setColor(new Color(0, 0, 0, 60));
        int[] xShadow = {x + 2, x + 2 + size, x + 2};
        int[] yShadow = {y + 2, y + 2 + size / 2, y + 2 + size};
        g2.fillPolygon(xShadow, yShadow, 3);
        
        // Play button
        g2.setColor(Color.WHITE);
        int[] xPoints = {x, x + size, x};
        int[] yPoints = {y, y + size / 2, y + size};
        g2.fillPolygon(xPoints, yPoints, 3);
        
        // Highlight
        g2.setColor(new Color(255, 255, 255, 200));
        int[] xHighlight = {x + 3, x + size - 3, x + 3};
        int[] yHighlight = {y + 3, y + size / 2, y + size - 3};
        g2.fillPolygon(xHighlight, yHighlight, 3);
    }
}
