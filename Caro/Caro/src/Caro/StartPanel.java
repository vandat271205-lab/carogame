package Caro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.geom.Rectangle2D;
import java.io.File;

public class StartPanel extends JPanel {
    private JButton btnVsPlayer;
    private JButton btnVsAI;
    private JButton btnBack;
    private Image backgroundImage;
    private Main mainFrame;
    private static final Color BUTTON_COLOR = new Color(52, 152, 219);
    private static final Color BUTTON_HOVER_COLOR = new Color(41, 128, 185);
    private static final Color BUTTON_PRESSED_COLOR = new Color(36, 113, 163);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 18);

    public StartPanel(Main mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.gridx = 0;

        // Load background image
        try {
            String imagePath = "src/images/bgcaro.jpg";
            File imageFile = new File(imagePath);
            if (imageFile.exists()) {
                backgroundImage = new ImageIcon(imagePath).getImage();
                System.out.println("Đã tải thành công hình nền từ: " + imagePath);
            } else {
                System.out.println("Không tìm thấy file hình nền tại: " + imagePath);
                // Thử tải từ resource
                backgroundImage = new ImageIcon(getClass().getResource("/images/bgcaro.jpg")).getImage();
                if (backgroundImage != null) {
                    System.out.println("Đã tải thành công hình nền từ resource");
                }
            }
        } catch (Exception e) {
            System.out.println("Lỗi khi tải hình nền: " + e.getMessage());
            e.printStackTrace();
        }

        // Title Panel
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        JLabel titleLabel = new JLabel("GAME CARO");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        titleLabel.setForeground(new Color(255, 255, 255));
        titlePanel.add(titleLabel);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 50, 0);
        add(titlePanel, gbc);

        // Buttons Panel
        JPanel buttonsPanel = new JPanel(new GridLayout(3, 1, 0, 20));
        buttonsPanel.setOpaque(false);

        btnVsPlayer = createStyledButton("▶ CHƠI HAI NGƯỜI");
        btnVsAI = createStyledButton("⚡ CHƠI VỚI MÁY");
        btnBack = createStyledButton("✖ THOÁT GAME");

        buttonsPanel.add(btnVsPlayer);
        buttonsPanel.add(btnVsAI);
        buttonsPanel.add(btnBack);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        add(buttonsPanel, gbc);

        btnVsPlayer.addActionListener(e -> {
            mainFrame.showCharacterSelection();
        });

        btnVsAI.addActionListener(e -> {
            String[] levels = {"Dễ", "Trung bình", "Khó"};
            String level = (String) JOptionPane.showInputDialog(this, "Chọn độ khó:", "Chế độ chơi với máy",
                    JOptionPane.PLAIN_MESSAGE, null, levels, levels[0]);
            if (level != null) {
                mainFrame.getContentPane().removeAll();
                mainFrame.add(new AICharacterSelectionPanel(mainFrame, level));
                mainFrame.revalidate();
                mainFrame.repaint();
            }
        });

        btnBack.addActionListener(e -> {
            System.exit(0);
        });
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw gradient background
                GradientPaint gp = new GradientPaint(0, 0, getBackground(),
                        0, getHeight(), getBackground().darker());
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));

                // Draw border
                g2.setColor(new Color(255, 255, 255, 50));
                g2.setStroke(new BasicStroke(2));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 20, 20));

                // Draw text
                FontMetrics fm = g2.getFontMetrics();
                Rectangle2D r = fm.getStringBounds(getText(), g2);
                int x = (getWidth() - (int) r.getWidth()) / 2;
                int y = (getHeight() - (int) r.getHeight()) / 2 + fm.getAscent();
                g2.setColor(getForeground());
                g2.drawString(getText(), x, y);
            }
        };

        button.setFont(BUTTON_FONT);
        button.setBackground(BUTTON_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(300, 60));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(BUTTON_HOVER_COLOR);
                button.repaint();
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(BUTTON_COLOR);
                button.repaint();
            }

            public void mousePressed(MouseEvent e) {
                button.setBackground(BUTTON_PRESSED_COLOR);
                button.repaint();
            }

            public void mouseReleased(MouseEvent e) {
                button.setBackground(BUTTON_HOVER_COLOR);
                button.repaint();
            }
        });

        return button;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            // Draw background image with overlay
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            
            // Add dark overlay
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    private int askBoardSize() {
        String input = JOptionPane.showInputDialog(this, "Nhập kích thước bàn cờ (ví dụ: 15):", "15");
        try {
            int size = Integer.parseInt(input);
            if (size >= 5 && size <= 30) return size;
            else JOptionPane.showMessageDialog(this, "Kích thước hợp lệ là từ 5 đến 30.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số nguyên hợp lệ.");
        }
        return -1;
    }
}
