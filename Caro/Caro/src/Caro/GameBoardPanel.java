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
    private static final Color LINE_COLOR = new Color(184, 139, 74);
    private static final Color X_COLOR = new Color(220, 53, 69);
    private static final Color O_COLOR = new Color(0, 123, 255);
    private int lastMoveRow = -1;
    private int lastMoveCol = -1;
    private boolean isInputEnabled = true;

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
                    // Calculate cell size based on the smaller dimension to maintain square aspect ratio
                    int panelSize = Math.min(getWidth(), getHeight());
                    int cellSize = panelSize / size;
                    
                    // Calculate the starting point to center the board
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
        
        if (backgroundImage != null) {
            g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
        
        // Calculate cell size based on the smaller dimension to maintain square aspect ratio
        int panelSize = Math.min(getWidth(), getHeight());
        int cellSize = panelSize / size;
        
        // Calculate the starting point to center the board
        int startX = (getWidth() - (cellSize * size)) / 2;
        int startY = (getHeight() - (cellSize * size)) / 2;
        
        g2d.setColor(LINE_COLOR);
        g2d.setStroke(new BasicStroke(3.0f));
        // Draw the main board border
        g2d.drawRect(startX, startY, cellSize * size, cellSize * size);
        
        g2d.setStroke(new BasicStroke(2.0f));
        // Draw grid lines
        for (int i = 1; i < size; i++) {
            g2d.drawLine(startX, startY + i * cellSize, startX + cellSize * size, startY + i * cellSize);
            g2d.drawLine(startX + i * cellSize, startY, startX + i * cellSize, startY + cellSize * size);
        }
        
        // Draw pieces and last move highlight
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (board[row][col] != ' ') {
                    int fontSize = cellSize * 2 / 3;
                    Font cellFont = new Font("Arial", Font.BOLD, fontSize);
                    g2d.setFont(cellFont);
                    
                    String text = String.valueOf(board[row][col]);
                    FontMetrics fm = g2d.getFontMetrics();
                    int textX = startX + col * cellSize + (cellSize - fm.stringWidth(text)) / 2;
                    int textY = startY + row * cellSize + ((cellSize - fm.getHeight()) / 2) + fm.getAscent();
                    
                    g2d.setColor(new Color(0, 0, 0, 30));
                    g2d.drawString(text, textX + 2, textY + 2);
                    
                    g2d.setColor(board[row][col] == 'X' ? X_COLOR : O_COLOR);
                    g2d.drawString(text, textX, textY);

                    if (row == lastMoveRow && col == lastMoveCol) {
                        g2d.setColor(new Color(255, 255, 0, 100)); // Highlight with yellow
                        g2d.fillOval(startX + col * cellSize + 5, startY + row * cellSize + 5, 
                                   cellSize - 10, cellSize - 10);
                    }
                }
            }
        }
    }
}
