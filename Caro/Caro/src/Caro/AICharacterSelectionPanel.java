package Caro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.geom.Rectangle2D;
import java.io.File;

public class AICharacterSelectionPanel extends JPanel {
    private JFrame parentFrame;
    private String selectedCharacter = "";
    private JLabel playerLabel;
    private JButton startGameButton, backButton;
    private JButton[] playerButtons = new JButton[5];
    private int boardSize = 10;
    private String aiLevel;
    private static final Color BUTTON_COLOR = new Color(52, 152, 219);
    private static final Color BUTTON_HOVER_COLOR = new Color(41, 128, 185);
    private static final Color BUTTON_PRESSED_COLOR = new Color(36, 113, 163);
    private static final Color SELECTED_COLOR = new Color(46, 204, 113);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 16);

    private JButton selectedButton = null; // Track selected button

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

    public AICharacterSelectionPanel(JFrame parent, String aiLevel) {
        this.parentFrame = parent;
        this.aiLevel = aiLevel;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(35, 39, 46));

        // Title
        JLabel titleLabel = new JLabel("CHỌN NHÂN VẬT CHO NGƯỜI CHƠI", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(255, 215, 0));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Main panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(35, 39, 46));
        GridBagConstraints gbc = new GridBagConstraints();

        // Player selection
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(20, 30, 10, 30);
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel p1TitlePanel = new JPanel();
        p1TitlePanel.setBackground(new Color(35, 39, 46));
        JLabel p1Title = new JLabel("🔴 NGƯỜI CHƠI");
        p1Title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        p1Title.setForeground(new Color(220, 53, 69));
        p1TitlePanel.add(p1Title);
        mainPanel.add(p1TitlePanel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(10, 30, 10, 30);
        JPanel playerPanel = createCharacterPanel();
        mainPanel.add(playerPanel, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(5, 30, 20, 30);
        playerLabel = new JLabel("⏳ Chưa chọn nhân vật", JLabel.CENTER);
        playerLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        playerLabel.setForeground(new Color(255, 193, 7));
        mainPanel.add(playerLabel, gbc);

        // AI Panel
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.insets = new Insets(20, 30, 10, 30);

        JPanel aiTitlePanel = new JPanel();
        aiTitlePanel.setBackground(new Color(35, 39, 46));
        JLabel aiTitle = new JLabel("🤖 MÁY (" + aiLevel + ")");
        aiTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        aiTitle.setForeground(new Color(52, 152, 219));
        aiTitlePanel.add(aiTitle);
        mainPanel.add(aiTitlePanel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(10, 30, 10, 30);
        JPanel aiPanel = createAIPanel();
        mainPanel.add(aiPanel, gbc);

        add(mainPanel, BorderLayout.CENTER);

        // Bottom panel with buttons
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(35, 39, 46));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        buttonPanel.setBackground(new Color(35, 39, 46));

        backButton = createStyledButton("🔙 QUAY LẠI", new Color(108, 117, 125), new Color(73, 80, 87), new Color(52, 58, 64));
        startGameButton = createStyledButton("🎮 BẮT ĐẦU GAME", new Color(108, 117, 125), new Color(73, 80, 87), new Color(52, 58, 64));
        startGameButton.setEnabled(false);

        backButton.addActionListener(e -> goBack());
        startGameButton.addActionListener(e -> startGame());

        // Add a MouseListener to show message even if button is disabled
        startGameButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Check if the button is disabled (meaning character is not selected)
                if (!startGameButton.isEnabled()) {
                    JOptionPane.showMessageDialog(AICharacterSelectionPanel.this,
                            "Vui lòng chọn nhân vật!",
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

    private JPanel createCharacterPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 5, 15, 15));
        panel.setBackground(new Color(35, 39, 46));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (int i = 0; i < 5; i++) {
            JButton charButton = createCharacterButton(i);
            playerButtons[i] = charButton;
            panel.add(charButton);
        }

        return panel;
    }

    private JButton createCharacterButton(int index) {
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

        button.setPreferredSize(new Dimension(120, 150));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> selectCharacter(index));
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

    private JPanel createAIPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(35, 39, 46));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(52, 152, 219), 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        try {
            String imagePath = "src/images/bot.png";
            File imageFile = new File(imagePath);
            Image img;
            if (imageFile.exists()) {
                img = new ImageIcon(imagePath).getImage();
            } else {
                img = new ImageIcon(getClass().getResource("/images/bot.png")).getImage();
            }
            if (img != null) {
                Image scaledImage = img.getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                ImageIcon scaledIcon = new ImageIcon(scaledImage);
                JLabel imageLabel = new JLabel(scaledIcon);
                imageLabel.setHorizontalAlignment(JLabel.CENTER);
                panel.add(imageLabel, BorderLayout.CENTER);
            }
        } catch (Exception e) {
            System.out.println("Lỗi khi tải hình ảnh bot: " + e.getMessage());
        }

        JLabel aiLabel = new JLabel("BOT", JLabel.CENTER);
        aiLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        aiLabel.setForeground(new Color(52, 152, 219));
        aiLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        panel.add(aiLabel, BorderLayout.SOUTH);

        return panel;
    }

    private JButton createStyledButton(String text, Color baseColor, Color hoverColor, Color pressedColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw background
                if (getModel().isPressed()) {
                    g2.setColor(pressedColor);
                } else if (getModel().isRollover()) {
                    g2.setColor(hoverColor);
                } else {
                    g2.setColor(baseColor);
                }
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));

                // Draw border
                g2.setColor(new Color(255, 255, 255, 50));
                g2.setStroke(new BasicStroke(2));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 20, 20));

                // Draw text
                g2.setColor(Color.WHITE);
                g2.setFont(BUTTON_FONT);
                FontMetrics fm = g2.getFontMetrics();
                Rectangle2D r = fm.getStringBounds(getText(), g2);
                int x = (getWidth() - (int) r.getWidth()) / 2;
                int y = (getHeight() - (int) r.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), x, y);
            }
        };

        button.setFont(BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(200, 50));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        return button;
    }

    private void selectCharacter(int index) {
        // If a button was previously selected, re-enable it and reset its color
        if (selectedButton != null) {
            selectedButton.setEnabled(true);
            selectedButton.setBackground(BUTTON_COLOR);
            selectedButton.repaint(); // Repaint to show the color change
        }

        // Get the newly selected button
        JButton newlySelectedButton = playerButtons[index];

        // Set the background color and disable the newly selected button
        newlySelectedButton.setBackground(SELECTED_COLOR);
        newlySelectedButton.setEnabled(false); // Disable the button after selection
        newlySelectedButton.repaint(); // Repaint to show the color change

        // Update the tracking field and label
        selectedButton = newlySelectedButton;
        selectedCharacter = characterNames[index];
        playerLabel.setText("✅ Đã chọn: " + characterNames[index]);
        playerLabel.setForeground(new Color(46, 204, 113));

        startGameButton.setEnabled(true);
        startGameButton.setBackground(new Color(46, 204, 113));
        startGameButton.setText("🎮 BẮT ĐẦU GAME - " + boardSize + "x" + boardSize);
    }

    private void startGame() {
        try {
            if (parentFrame instanceof Main) {
                Main mainFrame = (Main) parentFrame;
                mainFrame.setSelectedCharacters(selectedCharacter, "BOT");
                mainFrame.startGame(true, aiLevel, boardSize);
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
} 