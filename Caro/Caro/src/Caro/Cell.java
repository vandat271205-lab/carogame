package Caro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Cell extends JButton {
    private final int row;
    private final int col;
    private char value = ' ';
    private static final Color BOARD_COLOR = new Color(0, 0, 0, 0);
    private static final Color LINE_COLOR = new Color(0, 0, 0);
    private static final Color X_COLOR = new Color(220, 53, 69);
    private static final Color O_COLOR = new Color(0, 123, 255);
    private static final Color HOVER_COLOR = new Color(0, 0, 0, 30);

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
        setFont(new Font("Arial", Font.BOLD, 28));
        setBackground(BOARD_COLOR);
        setBorder(BorderFactory.createEmptyBorder());
        setFocusPainted(false);
        setContentAreaFilled(false);
        setOpaque(true);
        
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                setBackground(HOVER_COLOR);
                repaint();
            }
            public void mouseExited(MouseEvent e) {
                setBackground(BOARD_COLOR);
                repaint();
            }
        });
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public char getValue() { return value; }

    public void setValue(char value) {
        this.value = value;
        setText(String.valueOf(value));
        setEnabled(false);
        if (value == 'X') {
            setForeground(X_COLOR);
        } else if (value == 'O') {
            setForeground(O_COLOR);
        }
    }

    public void reset() {
        value = ' ';
        setText("");
        setEnabled(true);
        setForeground(Color.BLACK);
    }

    public boolean isEmpty() {
        return value == ' ';
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        g2d.setColor(getBackground());
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        g2d.setColor(LINE_COLOR);
        g2d.setStroke(new BasicStroke(3.0f));
        
        g2d.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight() - 1);
        g2d.drawLine(0, getHeight() - 1, getWidth() - 1, getHeight() - 1);
        
        if (value != ' ') {
            int fontSize = Math.min(getWidth(), getHeight()) * 2 / 3;
            Font cellFont = new Font("Arial", Font.BOLD, fontSize);
            g2d.setFont(cellFont);
            
            FontMetrics fm = g2d.getFontMetrics();
            String text = String.valueOf(value);
            int x = (getWidth() - fm.stringWidth(text)) / 2;
            int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
            
            g2d.setColor(new Color(0, 0, 0, 20));
            g2d.drawString(text, x + 3, y + 3);
            g2d.setColor(new Color(0, 0, 0, 40));
            g2d.drawString(text, x + 2, y + 2);
            g2d.setColor(new Color(0, 0, 0, 60));
            g2d.drawString(text, x + 1, y + 1);
            
            GradientPaint textGradient = new GradientPaint(
                0, 0, value == 'X' ? X_COLOR : O_COLOR,
                getWidth(), getHeight(), value == 'X' ? 
                    new Color(200, 35, 51) : new Color(0, 98, 204)
            );
            g2d.setPaint(textGradient);
            g2d.drawString(text, x, y);
        }
    }
}
