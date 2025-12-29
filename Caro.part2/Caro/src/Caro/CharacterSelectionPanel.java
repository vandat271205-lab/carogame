package Caro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.geom.Rectangle2D;
import java.io.File;

public class CharacterSelectionPanel extends JPanel {
    private JFrame parentFrame;
    private String selectedCharacter1 = "";
    private String selectedCharacter2 = "";
    private JLabel player1Label, player2Label;
    private JButton startGameButton, backButton;
    private JButton[] player1Buttons = new JButton[5];
    private JButton[] player2Buttons = new JButton[5];
    private int boardSize = 10;
    private static final Color BUTTON_COLOR = new Color(52, 152, 219);
    private static final Color BUTTON_HOVER_COLOR = new Color(41, 128, 185);
    private static final Color BUTTON_PRESSED_COLOR = new Color(36, 113, 163);
    private static final Color SELECTED_COLOR = new Color(46, 204, 113);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 16);

    private JButton selectedButton1 = null; // Track selected button for Player 1
    private JButton selectedButton2 = null; // Track selected button for Player 2

    // Character image paths
    private String[] characterImages = {
            "/images/Doraemon.png",
            "/images/Nobita.png",
            "/images/Jaian.png",
            "/images/Suneo.png",
            "/images/Shizuka.png"
    };

    private String[] characterNames = {
            "Doraemon", "Nobita", "Jaian", "Suneo", "Shizuka"
    };

    public CharacterSelectionPanel(JFrame parent) {
        this.parentFrame = parent;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(35, 39, 46));

        // Title
        JLabel titleLabel = new JLabel("CHỌN NHÂN VẬT CHO HAI NGƯỜI CHƠI", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(255, 215, 0));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Main panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(35, 39, 46));
        GridBagConstraints gbc = new GridBagConstraints();

        // Player 1 selection
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(20, 30, 10, 30);
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel p1TitlePanel = new JPanel();
        p1TitlePanel.setBackground(new Color(35, 39, 46));
        JLabel p1Title = new JLabel("NGƯỜI CHƠI 1");
        p1Title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        p1Title.setForeground(new Color(220, 53, 69));
        p1TitlePanel.add(p1Title);
        mainPanel.add(p1TitlePanel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(10, 30, 10, 30);
        JPanel player1Panel = createCharacterPanel(true);
        mainPanel.add(player1Panel, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(5, 30, 20, 30);
        player1Label = new JLabel("Chưa chọn nhân vật", JLabel.CENTER);
        player1Label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        player1Label.setForeground(new Color(255, 193, 7));
        mainPanel.add(player1Label, gbc);

        // Player 2 selection
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.insets = new Insets(20, 30, 10, 30);

        JPanel p2TitlePanel = new JPanel();
        p2TitlePanel.setBackground(new Color(35, 39, 46));
        JLabel p2Title = new JLabel("NGƯỜI CHƠI 2");
        p2Title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        p2Title.setForeground(new Color(52, 152, 219));
        p2TitlePanel.add(p2Title);
        mainPanel.add(p2TitlePanel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(10, 30, 10, 30);
        JPanel player2Panel = createCharacterPanel(false);
        mainPanel.add(player2Panel, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(5, 30, 20, 30);
        player2Label = new JLabel("Chưa chọn nhân vật", JLabel.CENTER);
        player2Label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        player2Label.setForeground(new Color(255, 193, 7));
        mainPanel.add(player2Label, gbc);

        add(mainPanel, BorderLayout.CENTER);

        // Bottom panel with buttons
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(35, 39, 46));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        buttonPanel.setBackground(new Color(35, 39, 46));

        backButton = createStyledButton("QUAY LẠI", new Color(108, 117, 125), new Color(73, 80, 87), new Color(52, 58, 64));
        startGameButton = createStyledButton("BẮT ĐẦU GAME", new Color(108, 117, 125), new Color(73, 80, 87), new Color(52, 58, 64));
        startGameButton.setEnabled(false);

        backButton.addActionListener(e -> goBack());
        startGameButton.addActionListener(e -> startGame());

        // Add a MouseListener to show message even if button is disabled
        startGameButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Check if the button is disabled (meaning characters are not fully selected)
                if (!startGameButton.isEnabled()) {
                    JOptionPane.showMessageDialog(CharacterSelectionPanel.this,
                            "Vui lòng chọn đầy đủ nhân vật cho cả hai người chơi!",
                            "Thông báo",
                            JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        buttonPanel.add(backButton);
        buttonPanel.add(startGameButton);

        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createCharacterPanel(boolean isPlayer1) {
        JPanel panel = new JPanel(new GridLayout(1, 5, 15, 15));
        panel.setBackground(new Color(35, 39, 46));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton[] buttons = isPlayer1 ? player1Buttons : player2Buttons;

        for (int i = 0; i < 5; i++) {
            JButton charButton = createCharacterButton(i, isPlayer1);
            buttons[i] = charButton;
            panel.add(charButton);
        }

        return panel;
    }

    private JButton createCharacterButton(int index, boolean isPlayer1) {
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color currentBgColor;
                if (!isEnabled()) { // Check if the button is disabled (selected)
                    currentBgColor = SELECTED_COLOR; // Use selected color when disabled
                     // Add a semi-transparent overlay to dim the color
                    g2.setColor(new Color(0, 0, 0, 100)); // Black with 100 alpha (out of 255)
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 15, 15));

                } else if (getModel().isPressed()) {
                    currentBgColor = BUTTON_PRESSED_COLOR;
                } else if (getModel().isRollover()) {
                    currentBgColor = BUTTON_HOVER_COLOR;
                } else {
                    currentBgColor = BUTTON_COLOR;
                }

                 if (isEnabled()) { // Draw the main background only if enabled
                    g2.setColor(currentBgColor);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 15, 15));
                 }

                // Draw border
                g2.setColor(new Color(255, 255, 255, 50));
                g2.setStroke(new BasicStroke(2));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 15, 15));

                // Draw character image
                try {
                    String imagePath = "src/images/" + characterNames[index] + ".png";
                    File imageFile = new File(imagePath);
                    Image img;
                    if (imageFile.exists()) {
                        img = new ImageIcon(imagePath).getImage();
                    } else {
                        img = new ImageIcon(getClass().getResource(characterImages[index])).getImage();
                    }
                    if (img != null) {
                        int imgSize = Math.min(getWidth(), getHeight()) - 20;
                        g2.drawImage(img, (getWidth() - imgSize) / 2, (getHeight() - imgSize) / 2, 
                                   imgSize, imgSize, this);
                    }
                } catch (Exception e) {
                    System.out.println("Lỗi khi tải hình ảnh nhân vật: " + e.getMessage());
                }

                // Draw character name
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                String text = characterNames[index];
                int textX = (getWidth() - fm.stringWidth(text)) / 2;
                int textY = getHeight() - 10;
                g2.drawString(text, textX, textY);

                // Add a dark overlay when disabled
                if (!isEnabled()) {
                    g2.setColor(new Color(0, 0, 0, 150)); // Black with 150 alpha (more opaque)
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 15, 15));
                }

            }
        };

        button.setPreferredSize(new Dimension(100, 120));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        final int characterIndex = index;
        button.addActionListener(e -> selectCharacter(characterIndex, isPlayer1));
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.repaint();
            }
            public void mouseExited(MouseEvent e) {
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
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                // Draw gradient background
                GradientPaint gp = new GradientPaint(
                    0, 0, getBackground(),
                    0, getHeight(), getBackground().darker()
                );
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));

                // Draw glossy effect
                GradientPaint glossy = new GradientPaint(
                    0, 0, new Color(255, 255, 255, 30),
                    0, getHeight() / 2, new Color(255, 255, 255, 0)
                );
                g2.setPaint(glossy);
                g2.fill(new RoundRectangle2D.Float(2, 2, getWidth() - 4, getHeight() / 2, 18, 18));

                // Draw border
                g2.setColor(new Color(255, 255, 255, 80));
                g2.setStroke(new BasicStroke(2));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 20, 20));

                // Draw icon
                int iconSize = 24;
                int iconX = 25;
                int iconY = (getHeight() - iconSize) / 2;
                
                if (getText().contains("QUAY LẠI")) {
                    IconDrawer.drawBackIcon(g2, iconX, iconY, iconSize);
                } else if (getText().contains("BẮT ĐẦU")) {
                    IconDrawer.drawPlayIcon(g2, iconX, iconY, iconSize);
                }

                // Draw text
                g2.setColor(Color.WHITE);
                g2.setFont(BUTTON_FONT);
                FontMetrics fm = g2.getFontMetrics();
                Rectangle2D r = fm.getStringBounds(getText(), g2);
                int textX = (getWidth() + 30 - (int) r.getWidth()) / 2;
                int textY = (getHeight() - (int) r.getHeight()) / 2 + fm.getAscent();
                
                // Text shadow
                g2.setColor(new Color(0, 0, 0, 100));
                g2.drawString(getText(), textX + 1, textY + 1);
                
                // Main text
                g2.setColor(Color.WHITE);
                g2.drawString(getText(), textX, textY);
            }
        };

        button.setFont(BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(280, 50));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        return button;
    }

    private void selectCharacter(int index, boolean isPlayer1) {
        JButton[] buttons = isPlayer1 ? player1Buttons : player2Buttons;
        JLabel label = isPlayer1 ? player1Label : player2Label;
        JButton previouslySelectedButton = isPlayer1 ? selectedButton1 : selectedButton2;

        // If a button was previously selected for this player, re-enable it and reset its color
        if (previouslySelectedButton != null) {
            previouslySelectedButton.setEnabled(true);
            previouslySelectedButton.setBackground(BUTTON_COLOR);
            previouslySelectedButton.repaint(); // Repaint to show the color change
        }

        // Get the newly selected button
        JButton newlySelectedButton = buttons[index];

        // Set the background color and disable the newly selected button
        newlySelectedButton.setBackground(SELECTED_COLOR);
        newlySelectedButton.setEnabled(false); // Disable the button after selection
        newlySelectedButton.repaint(); // Repaint to show the color change

        // Update the tracking field
        if (isPlayer1) {
            selectedButton1 = newlySelectedButton;
            selectedCharacter1 = characterNames[index];
            label.setText("✅ Đã chọn: " + characterNames[index]);
        } else {
            selectedButton2 = newlySelectedButton;
            selectedCharacter2 = characterNames[index];
            label.setText("Đã chọn: " + characterNames[index]);
        }
        label.setForeground(new Color(46, 204, 113));

        // Update start button state
        updateStartButtonState();
    }

    private void updateStartButtonState() {
        if (!selectedCharacter1.isEmpty() && !selectedCharacter2.isEmpty()) {
            startGameButton.setEnabled(true);
            startGameButton.setBackground(new Color(46, 204, 113));
            startGameButton.setText("BẮT ĐẦU GAME - " + boardSize + "x" + boardSize);
        } else {
            startGameButton.setEnabled(false);
            startGameButton.setBackground(new Color(108, 117, 125));
            startGameButton.setText("BẮT ĐẦU GAME");
        }
    }

    private void startGame() {
        if (selectedCharacter1.isEmpty() || selectedCharacter2.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn đầy đủ nhân vật cho cả hai người chơi!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return; // Stop the game start process
        }

        try {
            if (parentFrame instanceof Main) {
                Main mainFrame = (Main) parentFrame;
                mainFrame.setSelectedCharacters(selectedCharacter1, selectedCharacter2);
                mainFrame.startGame(false, null, boardSize);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "❌ Lỗi khi bắt đầu game: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void goBack() {
        try {
            if (parentFrame instanceof Main) {
                Main mainFrame = (Main) parentFrame;
                mainFrame.getContentPane().removeAll();
                mainFrame.add(new StartPanel(mainFrame));
                mainFrame.revalidate();
                mainFrame.repaint();
            }
        } catch (Exception ex) {
            parentFrame.dispose();
        }
    }

    // Getter methods
    public String getSelectedCharacter1() { return selectedCharacter1; }
    public String getSelectedCharacter2() { return selectedCharacter2; }
    public int getBoardSize() { return boardSize; }

    // Method để test giao diện riêng
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Chọn Nhân Vật - Game Caro");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);
            frame.setLocationRelativeTo(null);
            frame.add(new CharacterSelectionPanel(frame));
            frame.setVisible(true);
        });
    }
}