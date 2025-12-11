package Caro;

public class Player {
    private char symbol;
    private int score;

    public Player(char symbol) {
        this.symbol = symbol;
        this.score = 0;
    }

    public char getSymbol() { return symbol; }
    public int getScore() { return score; }

    public void addScore() { score++; }
    public void resetScore() { score = 0; }
}