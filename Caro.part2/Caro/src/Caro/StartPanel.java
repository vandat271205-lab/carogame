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
    private static final Color START_BUTTON_COLOR = new Color(46, 204, 113);
    private static final Color START_BUTTON_HOVER = new Color(39, 174, 96);
    private static final Color START_BUTTON_PRESSED = new Color(34, 153, 84);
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
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new BoxLayout(buttonsPanel, BoxLayout.Y_AXIS));
        buttonsPanel.setOpaque(false);

        btnVsPlayer = createStyledButton("CHƠI HAI NGƯỜI");
        btnVsPlayer.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonsPanel.add(btnVsPlayer);
        buttonsPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        btnVsAI = createStyledButton("CHƠI VỚI MÁY");
        btnVsAI.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonsPanel.add(btnVsAI);
        buttonsPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        btnBack = createStyledButton("THOÁT GAME");
        btnBack.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonsPanel.add(btnBack);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        add(buttonsPanel, gbc);

        btnVsPlayer.addActionListener(e -> {
            mainFrame.showCharacterSelection();
        });

        btnVsAI.addActionListener(e -> {
            mainFrame.getContentPane().removeAll();
            mainFrame.add(new AICharacterSelectionPanel(mainFrame, "Dễ"));
            mainFrame.revalidate();
            mainFrame.repaint();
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
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                // Draw gradient background with depth
                GradientPaint gp = new GradientPaint(
                    0, 0, getBackground(),
                    0, getHeight(), getBackground().darker().darker()
                );
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 25, 25));

                // Draw glossy effect on top
                GradientPaint glossy = new GradientPaint(
                    0, 0, new Color(255, 255, 255, 40),
                    0, getHeight() / 2, new Color(255, 255, 255, 0)
                );
                g2.setPaint(glossy);
                g2.fill(new RoundRectangle2D.Float(2, 2, getWidth() - 4, getHeight() / 2, 23, 23));

                // Draw border with glow
                g2.setColor(new Color(255, 255, 255, 80));
                g2.setStroke(new BasicStroke(2.5f));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 25, 25));

                // Draw icon on the left side
                int iconSize = 28;
                int iconX = 35;
                int iconY = (getHeight() - iconSize) / 2;
                
                if (getText().contains("HAI NGƯỜI")) {
                    drawTwoPlayersIcon(g2, iconX, iconY, iconSize);
                } else if (getText().contains("VỚI MÁY")) {
                    drawRobotIcon(g2, iconX, iconY, iconSize);
                } else if (getText().contains("THOÁT")) {
                    drawExitIcon(g2, iconX, iconY, iconSize);
                }

                // Draw text centered (not overlapping with icon)
                FontMetrics fm = g2.getFontMetrics();
                String displayText = getText();
                int textWidth = fm.stringWidth(displayText);
                int textX = (getWidth() + 70 - textWidth) / 2; // Shift right to avoid icon
                int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                
                // Text shadow for depth
                g2.setColor(new Color(0, 0, 0, 150));
                g2.drawString(displayText, textX + 1, textY + 2);
                
                // Main text
                g2.setColor(Color.WHITE);
                g2.drawString(displayText, textX, textY);
            }
            
            private void drawTwoPlayersIcon(Graphics2D g2, int x, int y, int size) {
                int personSize = (int)(size * 0.7);
                int offset = size / 3;
                
                // First person (back) with shadow
                g2.setColor(new Color(0, 0, 0, 60));
                g2.fillOval(x + 1 + personSize / 3, y + 1, personSize / 2, personSize / 2);
                g2.fillRoundRect(x + 1, y + 1 + personSize / 2, personSize, personSize / 2, 8, 8);
                
                g2.setColor(new Color(255, 255, 255, 200));
                g2.fillOval(x + personSize / 3, y, personSize / 2, personSize / 2);
                g2.fillRoundRect(x, y + personSize / 2, personSize, personSize / 2, 8, 8);
                
                // Second person (front) with shadow
                g2.setColor(new Color(0, 0, 0, 60));
                g2.fillOval(x + 1 + offset + personSize / 3, y + 1, personSize / 2, personSize / 2);
                g2.fillRoundRect(x + 1 + offset, y + 1 + personSize / 2, personSize, personSize / 2, 8, 8);
                
                g2.setColor(Color.WHITE);
                g2.fillOval(x + offset + personSize / 3, y, personSize / 2, personSize / 2);
                g2.fillRoundRect(x + offset, y + personSize / 2, personSize, personSize / 2, 8, 8);
            }
            
            private void drawRobotIcon(Graphics2D g2, int x, int y, int size) {
                int centerX = x + size / 2;
                
                // Shadow
                g2.setColor(new Color(0, 0, 0, 60));
                g2.fillRoundRect(x + 1 + size / 6, y + 1, size * 2 / 3, size / 3, 5, 5);
                g2.fillRoundRect(x + 1 + size / 6, y + 1 + size / 2, size * 2 / 3, size / 2, 5, 5);
                
                // Head
                g2.setColor(Color.WHITE);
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
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(x + size / 6, y + size / 2, size * 2 / 3, size / 2, 5, 5);
                
                // Body light
                g2.setColor(new Color(52, 152, 219));
                g2.fillOval(centerX - 4, y + size * 2 / 3, 8, 8);
            }
            
            private void drawExitIcon(Graphics2D g2, int x, int y, int size) {
                int center = size / 2;
                
                // Circle background with shadow
                g2.setColor(new Color(0, 0, 0, 60));
                g2.fillOval(x + 1, y + 1, size, size);
                
                g2.setColor(new Color(255, 100, 100));
                g2.fillOval(x, y, size, size);
                
                // X mark
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int padding = size / 4;
                g2.drawLine(x + padding, y + padding, x + size - padding, y + size - padding);
                g2.drawLine(x + size - padding, y + padding, x + padding, y + size - padding);
            }
        };

        button.setFont(BUTTON_FONT);
        button.setBackground(BUTTON_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(380, 65));
        button.setMinimumSize(new Dimension(380, 65));
        button.setMaximumSize(new Dimension(380, 65));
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

    private JButton createStyledButton(String text, Color baseColor, Color hoverColor, Color pressedColor) {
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
        button.setBackground(baseColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(380, 65));
        button.setMinimumSize(new Dimension(380, 65));
        button.setMaximumSize(new Dimension(380, 65));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
                button.repaint();
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
                button.repaint();
            }

            public void mousePressed(MouseEvent e) {
                button.setBackground(pressedColor);
                button.repaint();
            }

            public void mouseReleased(MouseEvent e) {
                button.setBackground(hoverColor);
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
