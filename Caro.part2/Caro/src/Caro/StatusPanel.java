package Caro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.border.Border;

public class StatusPanel extends JPanel {
    private JLabel lblStatus;
    private JButton btnReset, btnBack, btnHistory;
    private JLabel scoreLabelX, scoreLabelO;
    private JPanel panelX, panelO;
    private ImageIcon iconX, iconO;

    private static final Color RESET_BUTTON_COLOR = new Color(46, 204, 113);
    private static final Color RESET_HOVER_COLOR = new Color(39, 174, 96);
    private static final Color RESET_PRESSED_COLOR = new Color(34, 139, 34);

    private static final Color HISTORY_BUTTON_COLOR = new Color(155, 89, 182);
    private static final Color HISTORY_HOVER_COLOR = new Color(142, 68, 173);
    private static final Color HISTORY_PRESSED_COLOR = new Color(123, 31, 162);

    private static final Color BACK_BUTTON_COLOR = new Color(231, 76, 60);
    private static final Color BACK_HOVER_COLOR = new Color(192, 57, 43);
    private static final Color BACK_PRESSED_COLOR = new Color(169, 50, 38);

    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font SCORE_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private static final Border HIGHLIGHT_BORDER = BorderFactory.createLineBorder(new Color(255, 215, 0), 4);
    private static final Border NO_HIGHLIGHT_BORDER = BorderFactory.createLineBorder(new Color(150, 150, 150), 2);

    public StatusPanel(ImageIcon iconX, ImageIcon iconO) {
        this.iconX = iconX;
        this.iconO = iconO;

        setLayout(new BorderLayout(0, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        setOpaque(true);
        setBackground(new Color(44, 62, 80));

        // ===== PANEL THÔNG TIN TRẠNG THÁI =====
        JPanel infoPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        infoPanel.setOpaque(false);
        infoPanel.setPreferredSize(new Dimension(0, 80));

        // Label trạng thái
        JPanel statusWrapper = new JPanel(new BorderLayout());
        statusWrapper.setOpaque(false);
        lblStatus = createStyledStatusLabel("Lượt chơi: X");
        statusWrapper.add(lblStatus, BorderLayout.CENTER);
        
        // Panel điểm số
        panelX = createModernPlayerPanel(iconX, "X", new Color(231, 76, 60));
        panelO = createModernPlayerPanel(iconO, "0", new Color(52, 152, 219));

        infoPanel.add(statusWrapper);
        infoPanel.add(panelX);
        infoPanel.add(panelO);

        // ===== PANEL BUTTONS =====
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setPreferredSize(new Dimension(0, 50));

        btnReset = createModernButton("Chơi lại", "↺", RESET_BUTTON_COLOR, RESET_HOVER_COLOR, RESET_PRESSED_COLOR);
        btnHistory = createModernButton("Lịch sử", "📋", HISTORY_BUTTON_COLOR, HISTORY_HOVER_COLOR, HISTORY_PRESSED_COLOR);
        btnBack = createModernButton("Quay lại", "←", BACK_BUTTON_COLOR, BACK_HOVER_COLOR, BACK_PRESSED_COLOR);

        buttonPanel.add(btnReset);
        buttonPanel.add(btnHistory);
        buttonPanel.add(btnBack);

        add(infoPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);

        setCurrentPlayer('X');
        setPreferredSize(new Dimension(0, 165));
    }

    private JLabel createStyledStatusLabel(String text) {
        JLabel label = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                if (!isOpaque() && getBackground().getAlpha() < 255) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                    // Vẽ nền gradient
                    GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(52, 73, 94),
                        0, getHeight(), new Color(44, 62, 80)
                    );
                    g2d.setPaint(gradient);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                    // Vẽ viền sáng
                    g2d.setColor(new Color(255, 255, 255, 50));
                    g2d.setStroke(new BasicStroke(1.5f));
                    g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);

                    g2d.dispose();
                }
                super.paintComponent(g);
            }
        };
        
        label.setFont(LABEL_FONT);
        label.setForeground(Color.WHITE);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setVerticalAlignment(SwingConstants.CENTER);
        label.setOpaque(false);
        label.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        
        return label;
    }

    private JPanel createModernPlayerPanel(ImageIcon icon, String score, Color accentColor) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Vẽ nền gradient với màu accent
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 200),
                    0, getHeight(), new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 160)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                // Vẽ hiệu ứng glossy
                GradientPaint glossy = new GradientPaint(
                    0, 0, new Color(255, 255, 255, 50),
                    0, getHeight() / 2, new Color(255, 255, 255, 0)
                );
                g2d.setPaint(glossy);
                g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() / 2, 10, 10);

                g2d.dispose();
            }
        };

        panel.setLayout(new BorderLayout(8, 0));
        panel.setOpaque(false);
        panel.setBorder(NO_HIGHLIGHT_BORDER);

        // Icon
        if (icon != null) {
            ImageIcon resizedIcon = resizeIcon(icon, 45, 45);
            JLabel iconLabel = new JLabel(resizedIcon);
            iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 5));
            panel.add(iconLabel, BorderLayout.WEST);
        }

        // Score label - Lưu vào biến instance
        JLabel scoreLabel = new JLabel(": " + score);
        scoreLabel.setFont(SCORE_FONT);
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Gán vào biến instance
        if (score.equals("X") || accentColor.getRed() > 200) {
            this.scoreLabelX = scoreLabel;
        } else {
            this.scoreLabelO = scoreLabel;
        }

        panel.add(scoreLabel, BorderLayout.CENTER);

        return panel;
    }

    private ImageIcon resizeIcon(ImageIcon icon, int width, int height) {
        if (icon == null) return null;
        Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    private JButton createModernButton(String text, String icon, Color baseColor, Color hoverColor, Color pressedColor) {
        JButton button = new JButton(text) {
            private boolean isHovered = false;
            private boolean isPressed = false;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                // Chọn màu dựa trên trạng thái
                Color currentColor = isPressed ? pressedColor : (isHovered ? hoverColor : baseColor);

                // Vẽ nền gradient
                GradientPaint gradient = new GradientPaint(
                    0, 0, currentColor,
                    0, getHeight(), currentColor.darker()
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                // Vẽ hiệu ứng glossy
                GradientPaint glossy = new GradientPaint(
                    0, 0, new Color(255, 255, 255, 40),
                    0, getHeight() / 2, new Color(255, 255, 255, 0)
                );
                g2d.setPaint(glossy);
                g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() / 2 - 2, 13, 13);

                // Vẽ viền sáng
                g2d.setColor(new Color(255, 255, 255, 80));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 15, 15);

                // Vẽ icon
                int iconSize = 20;
                int iconX = 18;
                int iconY = (getHeight() - iconSize) / 2;
                
                g2d.setColor(Color.WHITE);
                if (getText().contains("Chơi lại")) {
                    IconDrawer.drawRefreshIcon(g2d, iconX, iconY, iconSize);
                } else if (getText().contains("Lịch sử")) {
                    IconDrawer.drawHistoryIcon(g2d, iconX, iconY, iconSize);
                } else if (getText().contains("Quay lại")) {
                    IconDrawer.drawBackIcon(g2d, iconX, iconY, iconSize);
                }

                // Vẽ text với shadow
                FontMetrics fm = g2d.getFontMetrics();
                String displayText = getText();
                int textWidth = fm.stringWidth(displayText);
                int textX = (getWidth() + 35 - textWidth) / 2;
                int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                
                // Shadow
                g2d.setColor(new Color(0, 0, 0, 100));
                g2d.drawString(displayText, textX + 1, textY + 1);
                
                // Main text
                g2d.setColor(Color.WHITE);
                g2d.drawString(displayText, textX, textY);

                g2d.dispose();
            }
            
            public void setHovered(boolean h) { isHovered = h; }
            public void setPressed(boolean p) { isPressed = p; }
        };

        button.setFont(BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                try {
                    java.lang.reflect.Method m = button.getClass().getMethod("setHovered", boolean.class);
                    m.invoke(button, true);
                    button.repaint();
                } catch (Exception ex) {}
            }

            public void mouseExited(MouseEvent e) {
                try {
                    java.lang.reflect.Method mh = button.getClass().getMethod("setHovered", boolean.class);
                    java.lang.reflect.Method mp = button.getClass().getMethod("setPressed", boolean.class);
                    mh.invoke(button, false);
                    mp.invoke(button, false);
                    button.repaint();
                } catch (Exception ex) {}
            }

            public void mousePressed(MouseEvent e) {
                try {
                    java.lang.reflect.Method m = button.getClass().getMethod("setPressed", boolean.class);
                    m.invoke(button, true);
                    button.repaint();
                } catch (Exception ex) {}
            }

            public void mouseReleased(MouseEvent e) {
                try {
                    java.lang.reflect.Method m = button.getClass().getMethod("setPressed", boolean.class);
                    m.invoke(button, false);
                    button.repaint();
                } catch (Exception ex) {}
            }
        });

        return button;
    }

    public void setCurrentPlayer(char currentPlayer) {
        if (currentPlayer == 'X') {
            panelX.setBorder(HIGHLIGHT_BORDER);
            panelO.setBorder(NO_HIGHLIGHT_BORDER);
            lblStatus.setText("Lượt chơi: X");
        } else {
            panelX.setBorder(NO_HIGHLIGHT_BORDER);
            panelO.setBorder(HIGHLIGHT_BORDER);
            lblStatus.setText("Lượt chơi: O");
        }
        repaint();
    }

    public JLabel getStatusLabel() {
        return lblStatus;
    }

    public JButton getBtnReset() {
        return btnReset;
    }

    public JButton getBtnBack() {
        return btnBack;
    }

    public JButton getBtnHistory() {
        return btnHistory;
    }

    public void updateScores(int xScore, int oScore) {
        if (scoreLabelX != null) scoreLabelX.setText(": " + xScore);
        if (scoreLabelO != null) scoreLabelO.setText(": " + oScore);
    }
    
    public void highlightPlayer(char player) {
        if (player == 'X') {
            panelX.setBorder(HIGHLIGHT_BORDER);
            panelO.setBorder(NO_HIGHLIGHT_BORDER);
        } else if (player == 'O') {
            panelO.setBorder(HIGHLIGHT_BORDER);
            panelX.setBorder(NO_HIGHLIGHT_BORDER);
        } else {
            panelX.setBorder(NO_HIGHLIGHT_BORDER);
            panelO.setBorder(NO_HIGHLIGHT_BORDER);
        }
        repaint();
    }
}
