package Caro;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * Panel wrapper tạo hiệu ứng làm mờ hai bên để làm nổi bật bàn cờ
 */
public class FocusedGamePanel extends JPanel {
    private JComponent gameBoardPanel;
    
    public FocusedGamePanel(JComponent gameBoardPanel) {
        this.gameBoardPanel = gameBoardPanel;
        setLayout(null); // Sử dụng null layout để kiểm soát hoàn toàn
        setOpaque(false);
        add(gameBoardPanel);
    }
    
    @Override
    public void doLayout() {
        super.doLayout();
        if (gameBoardPanel != null) {
            // Tính toán kích thước bàn cờ - để ở giữa với padding
            int padding = 40;
            int availableWidth = getWidth() - (padding * 2);
            int availableHeight = getHeight() - (padding * 2);
            
            // Giữ tỷ lệ vuông cho bàn cờ
            int boardSize = Math.min(availableWidth, availableHeight);
            
            // Căn giữa bàn cờ
            int x = (getWidth() - boardSize) / 2;
            int y = (getHeight() - boardSize) / 2;
            
            gameBoardPanel.setBounds(x, y, boardSize, boardSize);
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        
        // Bật khả năng vẽ mịn cao nhất
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        
        // Lấy vị trí và kích thước của bàn cờ
        if (gameBoardPanel == null || !gameBoardPanel.isVisible()) {
            g2d.dispose();
            return;
        }
        
        Rectangle boardBounds = gameBoardPanel.getBounds();
        int boardX = boardBounds.x;
        int boardY = boardBounds.y;
        int boardWidth = boardBounds.width;
        int boardHeight = boardBounds.height;
        
        // ===== VẼ GRADIENT MỜ HAI BÊN - HIỆU ỨNG VIGNETTE =====
        
        // Phía TRÁI - Gradient mạnh từ đen đậm sang mờ dần
        if (boardX > 0) {
            int gradientWidth = boardX + 50; // Extend gradient into board area
            GradientPaint leftGradient = new GradientPaint(
                0, getHeight() / 2, new Color(0, 0, 0, 240),
                gradientWidth, getHeight() / 2, new Color(0, 0, 0, 0)
            );
            g2d.setPaint(leftGradient);
            g2d.fillRect(0, 0, gradientWidth, getHeight());
        }
        
        // Phía PHẢI - Gradient mạnh từ mờ dần sang đen đậm
        int rightX = boardX + boardWidth;
        if (rightX < getWidth()) {
            int gradientStartX = rightX - 50; // Start gradient before board edge
            GradientPaint rightGradient = new GradientPaint(
                gradientStartX, getHeight() / 2, new Color(0, 0, 0, 0),
                getWidth(), getHeight() / 2, new Color(0, 0, 0, 240)
            );
            g2d.setPaint(rightGradient);
            g2d.fillRect(gradientStartX, 0, getWidth() - gradientStartX, getHeight());
        }
        
        // Phía TRÊN - Gradient nhẹ hơn
        if (boardY > 0) {
            int gradientHeight = boardY + 40;
            GradientPaint topGradient = new GradientPaint(
                getWidth() / 2, 0, new Color(0, 0, 0, 200),
                getWidth() / 2, gradientHeight, new Color(0, 0, 0, 0)
            );
            g2d.setPaint(topGradient);
            g2d.fillRect(0, 0, getWidth(), gradientHeight);
        }
        
        // Phía DƯỚI - Gradient nhẹ hơn
        int bottomY = boardY + boardHeight;
        if (bottomY < getHeight()) {
            int gradientStartY = bottomY - 40;
            GradientPaint bottomGradient = new GradientPaint(
                getWidth() / 2, gradientStartY, new Color(0, 0, 0, 0),
                getWidth() / 2, getHeight(), new Color(0, 0, 0, 200)
            );
            g2d.setPaint(bottomGradient);
            g2d.fillRect(0, gradientStartY, getWidth(), getHeight() - gradientStartY);
        }
        
        // ===== VẼ VIỀN PHÁT SÁNG XUNG QUANH BÀN CỜ =====
        
        // Viền ngoài - Vàng gold
        g2d.setColor(new Color(255, 215, 0, 220));
        g2d.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.drawRoundRect(boardX - 5, boardY - 5, 
                         boardWidth + 10, boardHeight + 10, 12, 12);
        
        // Viền giữa - Trắng sáng
        g2d.setColor(new Color(255, 255, 255, 180));
        g2d.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.drawRoundRect(boardX - 3, boardY - 3, 
                         boardWidth + 6, boardHeight + 6, 10, 10);
        
        // Viền trong - Vàng nhạt
        g2d.setColor(new Color(255, 235, 150, 100));
        g2d.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.drawRoundRect(boardX - 1, boardY - 1, 
                         boardWidth + 2, boardHeight + 2, 8, 8);
        
        g2d.dispose();
    }
}
