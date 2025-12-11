package Caro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Rectangle2D;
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
    private static final Border HIGHLIGHT_BORDER = BorderFactory.createLineBorder(Color.YELLOW, 3);
    private static final Border NO_HIGHLIGHT_BORDER = BorderFactory.createEmptyBorder(3, 3, 3, 3);

    public StatusPanel(ImageIcon iconX, ImageIcon iconO) {
        this.iconX = iconX;
        this.iconO = iconO;

        setLayout(new BorderLayout(0, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(236, 240, 241));

        JPanel infoPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        infoPanel.setBackground(new Color(236, 240, 241));

        lblStatus = new JLabel("Lượt chơi: X");
        lblStatus.setFont(LABEL_FONT);
        lblStatus.setHorizontalAlignment(SwingConstants.CENTER);

        ImageIcon resizedX = resizeIcon(this.iconX, 50, 50);
        ImageIcon resizedO = resizeIcon(this.iconO, 50, 50);

        scoreLabelX = new JLabel(": X", resizedX, SwingConstants.CENTER);
        scoreLabelX.setFont(LABEL_FONT);
        scoreLabelX.setHorizontalAlignment(SwingConstants.CENTER);
        scoreLabelX.setForeground(new Color(231, 76, 60));
        scoreLabelX.setBorder(NO_HIGHLIGHT_BORDER);

        scoreLabelO = new JLabel(": 0", resizedO, SwingConstants.CENTER);
        scoreLabelO.setFont(LABEL_FONT);
        scoreLabelO.setForeground(new Color(52, 152, 219));
        scoreLabelO.setBorder(NO_HIGHLIGHT_BORDER);

        panelX = createPlayerPanel(scoreLabelX);
        panelO = createPlayerPanel(scoreLabelO);

        infoPanel.add(lblStatus);
        infoPanel.add(panelX);
        infoPanel.add(panelO);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        buttonPanel.setBackground(new Color(236, 240, 241));

        btnReset = createStyledButton("Chơi lại", "↺", RESET_BUTTON_COLOR, RESET_HOVER_COLOR, RESET_PRESSED_COLOR);
        btnHistory = createStyledButton("Lịch sử", "📋", HISTORY_BUTTON_COLOR, HISTORY_HOVER_COLOR, HISTORY_PRESSED_COLOR);
        btnBack = createStyledButton("Quay lại", "←", BACK_BUTTON_COLOR, BACK_HOVER_COLOR, BACK_PRESSED_COLOR);

        buttonPanel.add(btnReset);
        buttonPanel.add(btnHistory);
        buttonPanel.add(btnBack);

        add(infoPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);

        setCurrentPlayer('X'); // Mặc định ban đầu
    }

    private ImageIcon resizeIcon(ImageIcon icon, int width, int height) {
        Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    private JPanel createPlayerPanel(JLabel label) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(new Color(236, 240, 241));
        panel.add(label, BorderLayout.CENTER);
        panel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));
        return panel;
    }

    private JButton createStyledButton(String text, String icon, Color baseColor, Color hoverColor, Color pressedColor) {
        JButton button = new JButton(icon + "  " + text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                g2.setColor(new Color(0, 0, 0, 30));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);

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
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
            }

            public void mousePressed(MouseEvent e) {
                button.setBackground(pressedColor);
            }

            public void mouseReleased(MouseEvent e) {
                button.setBackground(hoverColor);
            }
        });

        return button;
    }

    // Gọi hàm này từ game chính để cập nhật người chơi đang đến lượt
    public void setCurrentPlayer(char currentPlayer) {
        if (currentPlayer == 'X') {
            panelX.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 4));
            panelO.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));
            lblStatus.setText("Lượt chơi: X");
        } else {
            panelX.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));
            panelO.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 4));
            lblStatus.setText("Lượt chơi: O");
        }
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
        scoreLabelX.setText(": " + xScore);
        scoreLabelO.setText(": " + oScore);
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
        this.revalidate();
        this.repaint();
    }
}
