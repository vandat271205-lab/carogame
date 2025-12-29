    package Caro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.io.File;

public class Main extends JFrame {
    public void showCharacterSelection() {
        System.out.println("Debug: Hiển thị màn hình chọn nhân vật");
        getContentPane().removeAll();
        add(new CharacterSelectionPanel(this));
        revalidate();
        repaint();
    }
    private String player1Character = "Player 1";
    private String player2Character = "Player 2";
    public void setSelectedCharacters(String char1, String char2) {
        this.player1Character = char1;
        this.player2Character = char2;

        // Cập nhật tiêu đề cửa sổ
        this.setTitle("Game Caro - " + char1 + " vs " + char2);

        // In ra console để kiểm tra
        System.out.println("Nhân vật đã chọn - Player 1: " + char1 + ", Player 2: " + char2);
    }

    // Thêm getter methods
    public String getPlayer1Character() {
        return player1Character;
    }

    public String getPlayer2Character() {
        return player2Character;
    }
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private GameController controller;
    private java.util.List<String> history = new ArrayList<>();
    private java.util.List<String> pvpHistory = new ArrayList<>();  // Lịch sử chơi với người
    private java.util.List<String> pveHistory = new ArrayList<>();  // Lịch sử chơi với máy
    private int xWins = 0;
    private int oWins = 0;
    private int draws = 0;
    private int pvpXWins = 0;  // Số lần thắng của X trong chế độ chơi với người
    private int pvpOWins = 0;  // Số lần thắng của O trong chế độ chơi với người
    private int pvpDraws = 0;  // Số lần hòa trong chế độ chơi với người
    private int pveWins = 0;   // Số lần thắng của người chơi với máy
    private int pveLosses = 0; // Số lần thua của người chơi với máy
    private int pveDraws = 0;  // Số lần hòa trong chế độ chơi với máy

    public Main() {
        setTitle("🎮 Game Caro");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        // Bỏ undecorated để hiển thị thanh tiêu đề và icon
        // setUndecorated(true);

        // Đặt icon cho game
        try {
            java.util.List<Image> icons = new java.util.ArrayList<>();
            icons.add(GameIcon.createSmallIcon());      // 16x16
            icons.add(GameIcon.createMediumIcon());     // 32x32
            icons.add(GameIcon.createLargeIcon());      // 64x64
            icons.add(GameIcon.createExtraLargeIcon()); // 128x128
            setIconImages(icons);
            System.out.println("✓ Icon game đã được tạo thành công!");
        } catch (Exception e) {
            System.out.println("⚠ Không thể tạo icon: " + e.getMessage());
            e.printStackTrace();
        }

        // Khởi tạo với StartPanel
        add(new StartPanel(this));
        revalidate();
        repaint();
    }

    public void startGame(boolean vsAI, String aiLevel, int size) {
        System.out.println("Debug: Main.startGame được gọi");
        System.out.println("Debug: vsAI=" + vsAI + ", size=" + size);
        System.out.println("Debug: Player 1 Character: " + player1Character);
        System.out.println("Debug: Player 2 Character: " + player2Character);

        try {
            System.out.println("Debug: Tạo GameBoardPanel với size=" + size);
            GameBoardPanel gameBoardPanel = new GameBoardPanel(size);
            
            // Load character icons
            ImageIcon iconX = null;
            ImageIcon iconO = null;
            try {
                String imagePath1 = "src/images/" + player1Character + ".png";
                String imagePath2 = "src/images/" + player2Character + ".png";
                File imageFile1 = new File(imagePath1);
                File imageFile2 = new File(imagePath2);

                if (imageFile1.exists() && imageFile2.exists()) {
                    iconX = new ImageIcon(imagePath1);
                    iconO = new ImageIcon(imagePath2);
                    System.out.println("Đã tải thành công icon từ đường dẫn file");
                } else {
                    System.out.println("Không tìm thấy file icon, thử tải từ resource");
                    iconX = new ImageIcon(getClass().getResource("/images/" + player1Character + ".png"));
                    iconO = new ImageIcon(getClass().getResource("/images/" + player2Character + ".png"));
                }
                System.out.println("Debug: Tải iconX thành công: " + (iconX != null));
                System.out.println("Debug: Tải iconO thành công: " + (iconO != null));
            } catch (Exception e) {
                System.out.println("Không thể tải hình ảnh nhân vật: " + e.getMessage());
                e.printStackTrace();
                // Use default text if icons can't be loaded
                iconX = null;
                iconO = null;
            }

            StatusPanel statusPanel = new StatusPanel(iconX, iconO);

            System.out.println("Debug: Tạo GameController");
            // Chọn danh sách lịch sử phù hợp dựa trên chế độ chơi
            java.util.List<String> currentHistory = vsAI ? pveHistory : pvpHistory;
            controller = new GameController(gameBoardPanel, statusPanel, vsAI, aiLevel, currentHistory, this);

            // Sử dụng FocusedGamePanel để tạo hiệu ứng làm mờ xung quanh bàn cờ
            FocusedGamePanel focusedBoard = new FocusedGamePanel(gameBoardPanel);
            
            JPanel gamePanel = new JPanel(new BorderLayout(0, 0));
            gamePanel.setBackground(new Color(30, 39, 46)); // Màu nền tối để tăng hiệu ứng
            gamePanel.add(focusedBoard, BorderLayout.CENTER);
            gamePanel.add(statusPanel, BorderLayout.SOUTH);

            System.out.println("Debug: Chuyển sang màn hình game");
            getContentPane().removeAll();
            add(gamePanel);
            revalidate();
            repaint();

            System.out.println("Debug: Bắt đầu game");
            controller.startGame();

            statusPanel.getBtnBack().addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn quay lại?", "Xác nhận", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    System.out.println("Debug: Quay lại màn hình chính");
                    getContentPane().removeAll();
                    add(new StartPanel(this));
                    revalidate();
                    repaint();
                    controller.resetGame();
                }
            });

            statusPanel.getBtnHistory().addActionListener(e -> {
                StringBuilder sb = new StringBuilder();
                if (vsAI) {
                    // Hiển thị thống kê chế độ chơi với máy
                    sb.append("=== THỐNG KÊ CHƠI VỚI MÁY ===\n");
                    sb.append("Người chơi thắng: ").append(pveWins).append(" lần\n");
                    sb.append("Máy thắng: ").append(pveLosses).append(" lần\n");
                    sb.append("Hòa: ").append(pveDraws).append(" lần\n");
                    sb.append("\nTrận đấu gần nhất:\n");
                    if (pveHistory.isEmpty()) {
                        sb.append("Chưa có trận đấu nào được ghi lại.\n");
                    } else {
                        sb.append(pveHistory.get(pveHistory.size() - 1)).append("\n");
                    }
                } else {
                    // Hiển thị thống kê chế độ chơi với người
                    sb.append("=== THỐNG KÊ CHƠI VỚI NGƯỜI ===\n");
                    sb.append("X thắng: ").append(pvpXWins).append(" lần\n");
                    sb.append("O thắng: ").append(pvpOWins).append(" lần\n");
                    sb.append("Hòa: ").append(pvpDraws).append(" lần\n");
                    sb.append("\nTrận đấu gần nhất:\n");
                    if (pvpHistory.isEmpty()) {
                        sb.append("Chưa có trận đấu nào được ghi lại.\n");
                    } else {
                        sb.append(pvpHistory.get(pvpHistory.size() - 1)).append("\n");
                    }
                }
                JOptionPane.showMessageDialog(this, sb.toString(), "Thống kê & Lịch sử", JOptionPane.INFORMATION_MESSAGE);
            });

            statusPanel.getBtnReset().addActionListener(e -> {
                controller.resetGame();
            });
        } catch (Exception e) {
            System.out.println("Debug: Lỗi trong Main.startGame: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void updateStatistics(char winner) {
        if (controller.isVsAI()) {
            // Cập nhật thống kê cho chế độ chơi với máy
            if (winner == 'X') {
                pveWins++;
            } else if (winner == 'O') {
                pveLosses++;
            } else {
                pveDraws++;
            }
        } else {
            // Cập nhật thống kê cho chế độ chơi với người
            if (winner == 'X') {
                pvpXWins++;
            } else if (winner == 'O') {
                pvpOWins++;
            } else {
                pvpDraws++;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}