package Caro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

public class GameBoardPanel extends JPanel {

    private int size;
    private char[][] board;
    private Image backgroundImage;
    private GameController controller;
    private static final Color LINE_COLOR = new Color(255, 215, 0); // Vàng gold sáng hơn
    private static final Color X_COLOR = new Color(231, 76, 60); // Đỏ sáng
    private static final Color O_COLOR = new Color(52, 152, 219); // Xanh sáng
    private static final Color HOVER_COLOR = new Color(255, 255, 255, 80);
    private static final Color CELL_BG_LIGHT = new Color(255, 255, 255, 20); // Trắng trong suốt nhẹ
    private static final Color CELL_BG_DARK = new Color(0, 0, 0, 15); // Đen trong suốt nhẹ
    private int lastMoveRow = -1;
    private int lastMoveCol = -1;
    private boolean isInputEnabled = true;
    private int hoverRow = -1;
    private int hoverCol = -1;

    public GameBoardPanel(int size) {
        this.size = size;
        this.board = new char[size][size];
        setLayout(null);
        setBackground(new Color(0, 0, 0, 0));
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        try {
            String imagePath = "src/images/banco.jpg";
            File imageFile = new File(imagePath);
            if (imageFile.exists()) {
                backgroundImage = new ImageIcon(imagePath).getImage();
                System.out.println("Đã tải thành công hình bàn cờ từ: " + imagePath);
            } else {
                System.out.println("Không tìm thấy file hình bàn cờ tại: " + imagePath);
                // Thử tải từ resource
                backgroundImage = new ImageIcon(getClass().getResource("/images/banco.jpg")).getImage();
                if (backgroundImage != null) {
                    System.out.println("Đã tải thành công hình bàn cờ từ resource");
                }
            }
        } catch (Exception e) {
            System.out.println("Lỗi khi tải hình bàn cờ: " + e.getMessage());
            e.printStackTrace();
        }

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                board[i][j] = ' ';
            }
        }

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (isInputEnabled && controller != null && controller.isPlayerTurn()) {
                    int panelSize = Math.min(getWidth(), getHeight());
                    int cellSize = panelSize / size;

                    int startX = (getWidth() - (cellSize * size)) / 2;
                    int startY = (getHeight() - (cellSize * size)) / 2;
                    
                    int col = (e.getX() - startX) / cellSize;
                    int row = (e.getY() - startY) / cellSize;
                    
                    if (row >= 0 && row < size && col >= 0 && col < size) {
                        if (board[row][col] == ' ') {
                            controller.makeMove(row, col);
                        } else {
                            // Display error message if the cell is already occupied
                            JOptionPane.showMessageDialog(GameBoardPanel.this,
                                    "Ô này đã được đánh!",
                                    "Lỗi",
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                hoverRow = -1;
                hoverCol = -1;
                repaint();
            }
        });
        
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (isInputEnabled) {
                    int panelSize = Math.min(getWidth(), getHeight());
                    int cellSize = panelSize / size;
                    int startX = (getWidth() - (cellSize * size)) / 2;
                    int startY = (getHeight() - (cellSize * size)) / 2;
                    
                    int col = (e.getX() - startX) / cellSize;
                    int row = (e.getY() - startY) / cellSize;
                    
                    if (row >= 0 && row < size && col >= 0 && col < size && board[row][col] == ' ') {
                        if (hoverRow != row || hoverCol != col) {
                            hoverRow = row;
                            hoverCol = col;
                            repaint();
                        }
                    } else {
                        if (hoverRow != -1 || hoverCol != -1) {
                            hoverRow = -1;
                            hoverCol = -1;
                            repaint();
                        }
                    }
                }
            }
        });
    }

    public void setController(GameController controller) {
        this.controller = controller;
    }

    public char[][] getBoard() {
        return board;
    }

    public void resetBoard() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                board[i][j] = ' ';
            }
        }
        lastMoveRow = -1;
        lastMoveCol = -1;
        hoverRow = -1;
        hoverCol = -1;
        isInputEnabled = true;
        repaint();
    }

    public void setCell(int row, int col, char value) {
        if (row >= 0 && row < size && col >= 0 && col < size) {
            board[row][col] = value;
            lastMoveRow = row;
            lastMoveCol = col;
            repaint();
        }
    }

    public int[] getLastMove() {
        return new int[]{lastMoveRow, lastMoveCol};
    }

    public boolean isInputEnabled() {
        return isInputEnabled;
    }

    public void setInputEnabled(boolean enabled) {
        this.isInputEnabled = enabled;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        
        // Vẽ hình nền
        if (backgroundImage != null) {
            g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
        
        // Vẽ overlay tối lên hình nền để làm nổi bật ô cờ
        g2d.setColor(new Color(0, 0, 0, 190)); // Đen với opacity 190/255 (~75%)
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        // Calculate cell size based on the smaller dimension to maintain square aspect ratio
        int panelSize = Math.min(getWidth(), getHeight());
        int cellSize = panelSize / size;
        
        // Calculate the starting point to center the board
        int startX = (getWidth() - (cellSize * size)) / 2;
        int startY = (getHeight() - (cellSize * size)) / 2;
        
        // Vẽ viền ngoài bàn cờ với hiệu ứng phát sáng
        g2d.setStroke(new BasicStroke(5.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.setColor(new Color(255, 215, 0, 200)); // Vàng gold
        g2d.drawRect(startX - 2, startY - 2, cellSize * size + 4, cellSize * size + 4);
        
        // Viền trong sáng hơn
        g2d.setStroke(new BasicStroke(2.0f));
        g2d.setColor(new Color(255, 235, 150, 150));
        g2d.drawRect(startX - 1, startY - 1, cellSize * size + 2, cellSize * size + 2);
        
        // Vẽ pattern checkerboard với nền trong suốt
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                int x = startX + col * cellSize;
                int y = startY + row * cellSize;
                
                // Checkerboard pattern nhẹ cho ô trống
                if (board[row][col] == ' ') {
                    if ((row + col) % 2 == 0) {
                        g2d.setColor(CELL_BG_LIGHT);
                    } else {
                        g2d.setColor(CELL_BG_DARK);
                    }
                    g2d.fillRect(x, y, cellSize, cellSize);
                }
            }
        }
        
        // Vẽ lưới với viền rõ ràng
        g2d.setColor(new Color(255, 215, 0, 100)); // Vàng trong suốt
        g2d.setStroke(new BasicStroke(1.5f));
        for (int i = 1; i < size; i++) {
            g2d.drawLine(startX, startY + i * cellSize, startX + cellSize * size, startY + i * cellSize);
            g2d.drawLine(startX + i * cellSize, startY, startX + i * cellSize, startY + cellSize * size);
        }
        
        // Vẽ số thứ tự hàng/cột
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2d.setColor(new Color(255, 255, 255, 220));
        for (int i = 0; i < size; i++) {
            // Số cột (trên)
            String colNum = String.valueOf(i + 1);
            int colX = startX + i * cellSize + cellSize / 2 - g2d.getFontMetrics().stringWidth(colNum) / 2;
            
            // Shadow cho text
            g2d.setColor(new Color(0, 0, 0, 150));
            g2d.drawString(colNum, colX + 1, startY - 9);
            g2d.setColor(new Color(255, 255, 255, 240));
            g2d.drawString(colNum, colX, startY - 10);
            
            // Số hàng (trái)
            String rowNum = String.valueOf(i + 1);
            int rowY = startY + i * cellSize + cellSize / 2 + 5;
            g2d.setColor(new Color(0, 0, 0, 150));
            g2d.drawString(rowNum, startX - 24, rowY + 1);
            g2d.setColor(new Color(255, 255, 255, 240));
            g2d.drawString(rowNum, startX - 25, rowY);
        }
        
        // Vẽ hiệu ứng hover
        if (hoverRow >= 0 && hoverCol >= 0 && board[hoverRow][hoverCol] == ' ') {
            int hx = startX + hoverCol * cellSize;
            int hy = startY + hoverRow * cellSize;
            
            // Nền hover sáng
            g2d.setColor(HOVER_COLOR);
            g2d.fillRect(hx + 1, hy + 1, cellSize - 2, cellSize - 2);
            
            // Viền hover phát sáng
            g2d.setColor(new Color(255, 255, 255, 200));
            g2d.setStroke(new BasicStroke(2.5f));
            g2d.drawRect(hx + 2, hy + 2, cellSize - 4, cellSize - 4);
        }
        
        // Vẽ quân cờ và highlight nước đi cuối
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (board[row][col] != ' ') {
                    int x = startX + col * cellSize;
                    int y = startY + row * cellSize;
                    
                    drawPiece(g2d, x, y, cellSize, board[row][col], row == lastMoveRow && col == lastMoveCol);
                }
            }
        }
    }
    
    private void drawPiece(Graphics2D g2d, int x, int y, int cellSize, char piece, boolean isLastMove) {
        int pieceSize = cellSize * 4 / 5;
        int offset = (cellSize - pieceSize) / 2;
        int centerX = x + cellSize / 2;
        int centerY = y + cellSize / 2;
        
        // Highlight nước đi cuối với hiệu ứng phát sáng mạnh
        if (isLastMove) {
            // Hiệu ứng glow nhiều lớp
            for (int i = 0; i < 4; i++) {
                g2d.setColor(new Color(255, 215, 0, 60 - i * 10));
                g2d.setStroke(new BasicStroke(6.0f - i * 1.5f));
                g2d.drawRoundRect(x + 3 - i, y + 3 - i, 
                                 cellSize - 6 + i * 2, cellSize - 6 + i * 2, 8, 8);
            }
        }
        
        if (piece == 'X') {
            // Vẽ X với gradient và shadow mạnh hơn
            Color xLight = new Color(255, 120, 120);
            Color xDark = new Color(200, 50, 50);
            
            // Shadow đậm
            g2d.setColor(new Color(0, 0, 0, 120));
            g2d.setStroke(new BasicStroke(pieceSize / 7.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawLine(x + offset + 4, y + offset + 4, x + offset + pieceSize + 4, y + offset + pieceSize + 4);
            g2d.drawLine(x + offset + pieceSize + 4, y + offset + 4, x + offset + 4, y + offset + pieceSize + 4);
            
            // X chính với gradient
            GradientPaint gp = new GradientPaint(centerX, centerY - pieceSize / 2, xLight, 
                                                 centerX, centerY + pieceSize / 2, xDark);
            g2d.setPaint(gp);
            g2d.setStroke(new BasicStroke(pieceSize / 7.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawLine(x + offset, y + offset, x + offset + pieceSize, y + offset + pieceSize);
            g2d.drawLine(x + offset + pieceSize, y + offset, x + offset, y + offset + pieceSize);
            
            // Highlight sáng
            g2d.setColor(new Color(255, 200, 200, 150));
            g2d.setStroke(new BasicStroke(pieceSize / 14.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawLine(x + offset + pieceSize / 5, y + offset + pieceSize / 10, 
                        x + offset + pieceSize * 9 / 10, y + offset + pieceSize * 4 / 5);
            
            // Viền ngoài để tăng độ nét
            g2d.setColor(new Color(150, 30, 30, 100));
            g2d.setStroke(new BasicStroke(pieceSize / 10.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawLine(x + offset - 1, y + offset - 1, x + offset + pieceSize + 1, y + offset + pieceSize + 1);
            g2d.drawLine(x + offset + pieceSize + 1, y + offset - 1, x + offset - 1, y + offset + pieceSize + 1);
            
        } else if (piece == 'O') {
            // Vẽ O với gradient và shadow mạnh hơn
            Color oLight = new Color(120, 200, 255);
            Color oDark = new Color(30, 120, 200);
            
            // Shadow đậm
            g2d.setColor(new Color(0, 0, 0, 120));
            g2d.setStroke(new BasicStroke(pieceSize / 7.0f));
            g2d.drawOval(x + offset + 4, y + offset + 4, pieceSize, pieceSize);
            
            // O chính với gradient
            GradientPaint gp = new GradientPaint(centerX, centerY - pieceSize / 2, oLight, 
                                                 centerX, centerY + pieceSize / 2, oDark);
            g2d.setPaint(gp);
            g2d.setStroke(new BasicStroke(pieceSize / 7.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawOval(x + offset, y + offset, pieceSize, pieceSize);
            
            // Inner highlight arc
            g2d.setColor(new Color(200, 230, 255, 180));
            g2d.setStroke(new BasicStroke(pieceSize / 14.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawArc(x + offset + pieceSize / 5, y + offset + pieceSize / 8, 
                       pieceSize * 3 / 5, pieceSize * 3 / 5, 45, 180);
            
            // Viền ngoài để tăng độ nét
            g2d.setColor(new Color(20, 80, 150, 100));
            g2d.setStroke(new BasicStroke(pieceSize / 10.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawOval(x + offset - 1, y + offset - 1, pieceSize + 2, pieceSize + 2);
        }
    }
}
