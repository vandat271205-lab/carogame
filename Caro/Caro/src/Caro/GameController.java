package Caro;

import javax.swing.*;
import java.util.*;

public class GameController {
    private GameBoardPanel boardPanel;
    private StatusPanel statusPanel;
    private boolean vsAI = false;
    private String aiLevel = "Dễ";
    private Random random = new Random();
    private java.util.List<String> history;
    private Main mainFrame;

    private boolean xTurn = true;
    private boolean gameEnded = false;
    private static final int WIN_LENGTH = 5;
    private int moveCount = 0;

    public GameController(GameBoardPanel boardPanel, StatusPanel statusPanel, boolean vsAI, String aiLevel, java.util.List<String> history, Main mainFrame) {
        this.boardPanel = boardPanel;
        this.statusPanel = statusPanel;
        this.vsAI = vsAI;
        this.aiLevel = aiLevel;
        this.history = history;
        this.mainFrame = mainFrame;
        boardPanel.setController(this);
    }

    public void startGame() {
        resetGame();
    }

    public boolean isVsAI() {
        return vsAI;
    }

    public boolean isPlayerTurn() {
        return !gameEnded && (xTurn || !vsAI);
    }

    public void makeMove(int row, int col) {
        if (gameEnded) return;

        if (boardPanel.getBoard()[row][col] != ' ' || !boardPanel.isInputEnabled()) return;

        char currentPlayerSymbol = xTurn ? 'X' : 'O';

        if ((xTurn && vsAI) || !vsAI) {
            boardPanel.setCell(row, col, currentPlayerSymbol);
            moveCount++;

            if (checkGameStatus(row, col)) {
                return;
            }

            xTurn = !xTurn;
            statusPanel.getStatusLabel().setText("Lượt chơi: " + (xTurn ? "X" : "O"));
            statusPanel.highlightPlayer(xTurn ? 'X' : 'O');

            if (vsAI && !xTurn) {
                boardPanel.setInputEnabled(false);
                SwingUtilities.invokeLater(() -> aiMove());
            }
        }
    }

    private void aiMove() {
        if (gameEnded) {
            boardPanel.setInputEnabled(true);
            return;
        }

        char[][] board = boardPanel.getBoard();
        int size = board.length;

        java.util.List<int[]> emptyCells = new ArrayList<>();
        for(int i=0; i<size; i++){
            for(int j=0; j<size; j++){
                if(board[i][j] == ' '){
                    emptyCells.add(new int[]{i, j});
                }
            }
        }

        if(emptyCells.isEmpty()) {
            checkGameStatus(-1, -1);
            boardPanel.setInputEnabled(true);
            return;
        }

        int[] finalMove = findBestMoveAlphaBeta();
        if (finalMove == null && !emptyCells.isEmpty()) {
            int randomIndex = random.nextInt(emptyCells.size());
            finalMove = emptyCells.get(randomIndex);
        }

        if (finalMove != null) {
            boardPanel.setCell(finalMove[0], finalMove[1], 'O');
            moveCount++;
            if (checkGameStatus(finalMove[0], finalMove[1])) {
                return;
            }
        }

        xTurn = true;
        statusPanel.getStatusLabel().setText("Lượt chơi: X");
        statusPanel.highlightPlayer('X');
        boardPanel.setInputEnabled(true);
    }

    private int[] findBestMoveAlphaBeta() {
        char[][] board = boardPanel.getBoard();
        int maxDepth = switch (aiLevel) {
            case "Khó" -> 4;         // giảm 1 tầng để tăng tốc nhưng vẫn sâu
            case "Trung bình" -> 4;  // giữ như cũ
            default -> 1;            // "Dễ" nhìn ngắn
        };

        java.util.List<int[]> candidates = generateCandidateMoves(board);
        // Sắp xếp ứng viên theo điểm heuristic để tăng hiệu quả tìm kiếm
        candidates.sort((a, b) -> {
            int sa = evaluateMove(board, a[0], a[1]);
            int sb = evaluateMove(board, b[0], b[1]);
            return Integer.compare(sb, sa); // giảm dần
        });

        // Giới hạn beam width để vừa tăng chất lượng vừa giữ hiệu năng
        int beam = switch (aiLevel) {
            case "Khó" -> Math.min(6, candidates.size()); // thu hẹp để tăng tốc
            case "Trung bình" -> Math.min(6, candidates.size());
            default -> candidates.size();
        };
        if (beam < candidates.size()) {
            candidates = new ArrayList<>(candidates.subList(0, beam));
        }
        if (candidates.isEmpty()) return null;

        // Ưu tiên nước thắng/chặn ngay lập tức
        int[] instantWin = findWinningMove('O');
        if (instantWin != null) return instantWin;
        int[] instantBlock = findWinningMove('X');
        if (instantBlock != null) return instantBlock;

        // Ở chế độ Dễ, có xác suất nhỏ đi ngẫu nhiên để giảm sức mạnh
        if ("Dễ".equals(aiLevel) && random.nextInt(100) < 8) {
            return candidates.get(random.nextInt(candidates.size()));
        }

        int bestScore = Integer.MIN_VALUE;
        int[] bestMove = null;
        for (int[] move : candidates) {
            int r = move[0];
            int c = move[1];
            board[r][c] = 'O';
            int score = minimax(board, maxDepth - 1, false, Integer.MIN_VALUE, Integer.MAX_VALUE, maxDepth);
            board[r][c] = ' ';

            // Chỉ Dễ có nhiễu nhỏ; Trung bình/Khó không nhiễu để tối ưu
            if ("Dễ".equals(aiLevel)) {
                int noise = random.nextInt(2);
                score += noise;
            }

            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }
        return bestMove;
    }

    private int minimax(char[][] board, int depth, boolean maximizing, int alpha, int beta, int maxDepth) {
        Character winner = getWinner(board);
        if (winner != null) {
            if (winner == 'O') return 1_000_000 - (maxDepth - depth);
            if (winner == 'X') return -1_000_000 + (maxDepth - depth);
        }

        if (depth == 0 || isBoardFull(board)) {
            return evaluateBoard(board);
        }

        java.util.List<int[]> moves = generateCandidateMoves(board);
        if (moves.isEmpty()) return evaluateBoard(board);

        if (maximizing) { // AI turn
            int best = Integer.MIN_VALUE;
            for (int[] move : moves) {
                board[move[0]][move[1]] = 'O';
                int val = minimax(board, depth - 1, false, alpha, beta, maxDepth);
                board[move[0]][move[1]] = ' ';
                best = Math.max(best, val);
                alpha = Math.max(alpha, best);
                if (beta <= alpha) break; // alpha-beta pruning
            }
            return best;
        } else { // Player turn
            int best = Integer.MAX_VALUE;
            for (int[] move : moves) {
                board[move[0]][move[1]] = 'X';
                int val = minimax(board, depth - 1, true, alpha, beta, maxDepth);
                board[move[0]][move[1]] = ' ';
                best = Math.min(best, val);
                beta = Math.min(beta, best);
                if (beta <= alpha) break;
            }
            return best;
        }
    }

    private java.util.List<int[]> generateCandidateMoves(char[][] board) {
        int size = board.length;
        java.util.List<int[]> candidates = new ArrayList<>();
        boolean hasAnyPiece = false;

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (board[i][j] != ' ') {
                    hasAnyPiece = true;
                }
            }
        }

        // Nếu bàn trống, ưu tiên trung tâm
        if (!hasAnyPiece) {
            candidates.add(new int[]{size / 2, size / 2});
            return candidates;
        }

        // Lấy các ô trống gần quân hiện có (trong bán kính 2)
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (board[i][j] == ' ' && hasNeighbor(board, i, j, 2)) {
                    candidates.add(new int[]{i, j});
                }
            }
        }

        // Nếu vẫn không có, lấy tất cả ô trống
        if (candidates.isEmpty()) {
            for (int i = 0; i < size; i++) {
                for (int j = 0; j < size; j++) {
                    if (board[i][j] == ' ') {
                        candidates.add(new int[]{i, j});
                    }
                }
            }
        }
        return candidates;
    }

    private boolean hasNeighbor(char[][] board, int row, int col, int radius) {
        int size = board.length;
        for (int dr = -radius; dr <= radius; dr++) {
            for (int dc = -radius; dc <= radius; dc++) {
                if (dr == 0 && dc == 0) continue;
                int r = row + dr;
                int c = col + dc;
                if (r >= 0 && r < size && c >= 0 && c < size && board[r][c] != ' ') {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isBoardFull(char[][] board) {
        for (char[] rows : board) {
            for (char cell : rows) {
                if (cell == ' ') return false;
            }
        }
        return true;
    }

    private Character getWinner(char[][] board) {
        int size = board.length;
        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (board[row][col] == ' ') continue;
                char symbol = board[row][col];
                for (int[] dir : directions) {
                    int dr = dir[0], dc = dir[1];
                    int count = 1;
                    for (int k = 1; k < WIN_LENGTH; k++) {
                        int r = row + dr * k;
                        int c = col + dc * k;
                        if (r >= 0 && r < size && c >= 0 && c < size && board[r][c] == symbol) {
                            count++;
                        } else break;
                    }
                    if (count >= WIN_LENGTH) return symbol;
                }
            }
        }
        return null;
    }

    private int evaluateBoard(char[][] board) {
        int size = board.length;
        int score = 0;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (board[i][j] == ' ') {
                    score += evaluateMove(board, i, j);
                }
            }
        }
        return score;
    }

    private int[] findWinningMove(char symbol) {
        char[][] board = boardPanel.getBoard();
        int size = board.length;

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (board[row][col] == ' ') {
                    board[row][col] = symbol;
                    if (checkWinTemp(board, row, col, symbol)) {
                        board[row][col] = ' ';
                        return new int[]{row, col};
                    }
                    board[row][col] = ' ';
                }
            }
        }
        return null;
    }

    private boolean checkWinTemp(char[][] tempBoard, int row, int col, char symbol) {
        int size = tempBoard.length;
        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};

        for (int[] dir : directions) {
            int dr = dir[0];
            int dc = dir[1];
            int count = 1;

            // Kiểm tra theo hướng
            for (int i = 1; i < WIN_LENGTH; i++) {
                int r = row + dr * i;
                int c = col + dc * i;
                if (r >= 0 && r < size && c >= 0 && c < size && tempBoard[r][c] == symbol) {
                    count++;
                } else {
                    break;
                }
            }

            // Kiểm tra ngược hướng
            for (int i = 1; i < WIN_LENGTH; i++) {
                int r = row - dr * i;
                int c = col - dc * i;
                if (r >= 0 && r < size && c >= 0 && c < size && tempBoard[r][c] == symbol) {
                    count++;
                } else {
                    break;
                }
            }

            if (count >= WIN_LENGTH) return true;
        }

        return false;
    }

    private int evaluateMove(char[][] board, int row, int col) {
        int score = 0;
        char aiSymbol = 'O';
        char playerSymbol = 'X';

        // Đánh giá cho AI
        int aiWeight = 2;
        int playerWeight = 3;

        // Điều chỉnh trọng số dựa trên độ khó (ưu tiên chặn/thắng rõ rệt)
        switch (aiLevel) {
            case "Dễ":
                aiWeight = 1;    // yếu
                playerWeight = 3; // chặn vừa
                break;
            case "Trung bình":
                aiWeight = 5;    // tăng tấn công
                playerWeight = 7; // tăng chặn
                break;
            case "Khó":
                aiWeight = 8;    // rất ưu tiên tấn công
                playerWeight = 10; // chặn cực gắt
                break;
        }

        // Đánh giá cho AI
        score += evaluateDirection(board, row, col, aiSymbol, 1, 0) * aiWeight;  // Ngang
        score += evaluateDirection(board, row, col, aiSymbol, 0, 1) * aiWeight;  // Dọc
        score += evaluateDirection(board, row, col, aiSymbol, 1, 1) * aiWeight;  // Chéo xuống
        score += evaluateDirection(board, row, col, aiSymbol, 1, -1) * aiWeight; // Chéo lên

        // Đánh giá cho người chơi (ưu tiên chặn)
        score += evaluateDirection(board, row, col, playerSymbol, 1, 0) * playerWeight;
        score += evaluateDirection(board, row, col, playerSymbol, 0, 1) * playerWeight;
        score += evaluateDirection(board, row, col, playerSymbol, 1, 1) * playerWeight;
        score += evaluateDirection(board, row, col, playerSymbol, 1, -1) * playerWeight;

        return score;
    }

    private int evaluateDirection(char[][] board, int row, int col, char symbol, int dr, int dc) {
        int size = board.length;
        int count = 0;
        int empty = 0;
        int blocked = 0;

        // Kiểm tra theo hướng
        for (int k = 1; k < WIN_LENGTH; k++) {
            int r = row + dr * k;
            int c = col + dc * k;
            if (r >= 0 && r < size && c >= 0 && c < size) {
                if (board[r][c] == symbol) count++;
                else if (board[r][c] == ' ') empty++;
                else { blocked++; break; }
            } else { blocked++; break; }
        }

        // Kiểm tra ngược hướng
        for (int k = 1; k < WIN_LENGTH; k++) {
            int r = row - dr * k;
            int c = col - dc * k;
            if (r >= 0 && r < size && c >= 0 && c < size) {
                if (board[r][c] == symbol) count++;
                else if (board[r][c] == ' ') empty++;
                else { blocked++; break; }
            } else { blocked++; break; }
        }

        int totalCount = count + 1;
        int score = 0;

        // Đánh giá dựa trên số quân liên tiếp và số đầu bị chặn
        if (blocked == 0) { // Chuỗi mở
            if (totalCount >= WIN_LENGTH) score = 100000;
            else if (totalCount == WIN_LENGTH - 1) score = 5000;
            else if (totalCount == WIN_LENGTH - 2 && empty >= 1) score = 500;
            else if (totalCount == WIN_LENGTH - 3 && empty >= 2) score = 50;
            else if (totalCount == WIN_LENGTH - 4 && empty >= 3) score = 5;
        } else if (blocked == 1) { // Chuỗi bị chặn 1 đầu
            if (totalCount == WIN_LENGTH - 1) score = 1000;
            else if (totalCount == WIN_LENGTH - 2 && empty >= 1) score = 100;
            else if (totalCount == WIN_LENGTH - 3 && empty >= 2) score = 10;
            else if (totalCount == WIN_LENGTH - 4 && empty >= 3) score = 1;
        }

        return score;
    }   

    private boolean checkGameStatus(int row, int col) {
        char winner = checkWin();
        if (winner != ' ') {
            gameEnded = true;
            String message;
            String statusText;

            if (vsAI && winner == 'O') {
                message = "Máy thắng!";
                statusText = "Người chiến thắng: Máy";
            } else if (vsAI && winner == 'X') {
                 message = "Bạn đã thắng!";
                 statusText = "Người chiến thắng: Bạn";
            } else {
                message = "Người chiến thắng: " + winner;
                statusText = "Người chiến thắng: " + winner;
            }

            statusPanel.getStatusLabel().setText(statusText);
            mainFrame.updateStatistics(winner);
            String result = "Winner: " + winner;
            history.add(result);
            JOptionPane.showMessageDialog(mainFrame, message, "Game Over", JOptionPane.INFORMATION_MESSAGE);
            return true;
        }

        if (moveCount == boardPanel.getBoard().length * boardPanel.getBoard().length) {
            gameEnded = true;
            statusPanel.getStatusLabel().setText("Hòa!");
            mainFrame.updateStatistics('H');
            String result = "Draw";
            history.add(result);
            JOptionPane.showMessageDialog(mainFrame, "Hòa!", "Game Over", JOptionPane.INFORMATION_MESSAGE);
            return true;
        }

        return false;
    }

    private char checkWin() {
        char[][] board = boardPanel.getBoard();
        int size = board.length;
        int[] lastMove = boardPanel.getLastMove();
        int row = lastMove[0];
        int col = lastMove[1];

        if (row == -1 || col == -1 || board[row][col] == ' ') {
             return ' ';
        }
        char symbol = board[row][col];

        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};

        for (int[] dir : directions) {
            int dr = dir[0];
            int dc = dir[1];
            int count = 1;

            for (int i = 1; i < WIN_LENGTH; i++) {
                int r = row + dr * i;
                int c = col + dc * i;
                if (r >= 0 && r < size && c >= 0 && c < size && board[r][c] == symbol) {
                    count++;
                } else {
                    break;
                }
            }

            for (int i = 1; i < WIN_LENGTH; i++) {
                int r = row - dr * i;
                int c = col - dc * i;
                if (r >= 0 && r < size && c >= 0 && c < size && board[r][c] == symbol) {
                    count++;
                } else {
                    break;
                }
            }

            if (count >= WIN_LENGTH) return symbol;
        }

        return ' ';
    }

    public void resetGame() {
        for (int i = 0; i < boardPanel.getBoard().length; i++) {
            for (int j = 0; j < boardPanel.getBoard()[0].length; j++) {
                boardPanel.getBoard()[i][j] = ' ';
            }
        }
        boardPanel.resetBoard();
        xTurn = true;
        gameEnded = false;
        moveCount = 0;
        statusPanel.getStatusLabel().setText("Lượt chơi: X");
        statusPanel.highlightPlayer('X');
        boardPanel.setInputEnabled(true);
    }
}
