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
    
    // Transposition Table để cache các vị trí đã đánh giá
    private Map<String, Integer> transpositionTable = new HashMap<>();
    private int[][] killerMoves = new int[20][2]; // Lưu killer moves
    private int killerIndex = 0;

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
        int size = board.length;
        
        // ===== NƯỚC ĐI MỞ ĐẦU - TRÁNH LAG =====
        // Nước đầu tiên: Đi ngay vào trung tâm (không cần tính toán!)
        if (moveCount == 1) {
            int center = size / 2;
            if (board[center][center] == ' ') {
                return new int[]{center, center};
            }
            // Nếu trung tâm bị chiếm, đi cạnh trung tâm
            int[][] nearCenter = {{center-1, center}, {center+1, center}, 
                                  {center, center-1}, {center, center+1}};
            for (int[] pos : nearCenter) {
                if (board[pos[0]][pos[1]] == ' ') {
                    return pos;
                }
            }
        }
        
        // Nước thứ 2-3: Dùng opening book đơn giản (nhanh!)
        if (moveCount <= 3) {
            int[] openingMove = getOpeningMove(board);
            if (openingMove != null) return openingMove;
        }
        
        // Tăng depth cho từng chế độ - SIÊU KHÓ!
        // Nhưng giảm depth trong early game để tránh lag
        int maxDepth;
        if (moveCount <= 4) {
            // Early game: depth thấp hơn
            maxDepth = switch (aiLevel) {
                case "Khó" -> 5;         // Tạm thời 5 (thay vì 8)
                case "Trung bình" -> 4;  // Tạm thời 4 (thay vì 6)
                default -> 3;            // Tạm thời 3 (thay vì 4)
            };
        } else {
            // Mid-late game: depth đầy đủ
            maxDepth = switch (aiLevel) {
                case "Khó" -> 8;         // Cực sâu - AI bất bại
                case "Trung bình" -> 6;  // Rất sâu - AI rất mạnh
                default -> 4;            // "Dễ" - AI mạnh
            };
        }

        // Clear cache mỗi lần tìm kiếm mới
        transpositionTable.clear();

        // Ưu tiên tuyệt đối: Thắng ngay hoặc chặn thắng
        int[] instantWin = findWinningMove('O');
        if (instantWin != null) return instantWin;
        int[] instantBlock = findWinningMove('X');
        if (instantBlock != null) return instantBlock;

        // Tìm kiếm dãy 4 (sắp thắng) và dãy 3 mở (nguy hiểm)
        int[] critical4 = findCriticalSequence('O', 4);
        if (critical4 != null) return critical4;
        int[] block4 = findCriticalSequence('X', 4);
        if (block4 != null) return block4;
        
        // Chế độ Khó và Trung bình phải chặn dãy 3 mở
        if (!aiLevel.equals("Dễ")) {
            int[] critical3 = findCriticalSequence('O', 3);
            if (critical3 != null) return critical3;
            int[] block3 = findCriticalSequence('X', 3);
            if (block3 != null) return block3;
        }

        java.util.List<int[]> candidates = generateCandidateMoves(board);
        
        // Sắp xếp ứng viên theo điểm heuristic (move ordering quan trọng!)
        candidates.sort((a, b) -> {
            int sa = evaluateMoveAdvanced(board, a[0], a[1]);
            int sb = evaluateMoveAdvanced(board, b[0], b[1]);
            return Integer.compare(sb, sa);
        });

        // Giới hạn beam width - càng khó càng xem xét nhiều nước
        int beam = switch (aiLevel) {
            case "Khó" -> Math.min(12, candidates.size());        // Xem xét rất nhiều
            case "Trung bình" -> Math.min(10, candidates.size()); // Nhiều
            default -> Math.min(8, candidates.size());            // Vừa phải
        };
        
        if (beam < candidates.size()) {
            candidates = new ArrayList<>(candidates.subList(0, beam));
        }
        if (candidates.isEmpty()) return null;

        // Ở chế độ Dễ, thỉnh thoảng đi ngẫu nhiên
        if ("Dễ".equals(aiLevel) && random.nextInt(100) < 12) {
            return candidates.get(random.nextInt(Math.min(3, candidates.size())));
        }

        int bestScore = Integer.MIN_VALUE;
        int[] bestMove = null;
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;
        
        for (int[] move : candidates) {
            int r = move[0];
            int c = move[1];
            board[r][c] = 'O';
            int score = minimax(board, maxDepth - 1, false, alpha, beta, maxDepth);
            board[r][c] = ' ';

            // Chỉ chế độ Dễ có nhiễu nhỏ
            if ("Dễ".equals(aiLevel)) {
                score += random.nextInt(40) - 20; // Nhiễu ±20
            }

            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
                // Lưu killer move
                killerMoves[killerIndex % killerMoves.length] = move;
                killerIndex++;
            }
            alpha = Math.max(alpha, bestScore);
            
            // Cắt tỉa aggressively
            if (beta <= alpha) break;
        }
        return bestMove;
    }

    private int minimax(char[][] board, int depth, boolean maximizing, int alpha, int beta, int maxDepth) {
        // Kiểm tra transposition table trước
        String boardKey = getBoardKey(board);
        if (transpositionTable.containsKey(boardKey)) {
            return transpositionTable.get(boardKey);
        }

        Character winner = getWinner(board);
        if (winner != null) {
            int score;
            if (winner == 'O') score = 1_000_000 - (maxDepth - depth);
            else if (winner == 'X') score = -1_000_000 + (maxDepth - depth);
            else score = 0;
            transpositionTable.put(boardKey, score);
            return score;
        }

        if (depth == 0 || isBoardFull(board)) {
            int score = evaluateBoard(board);
            transpositionTable.put(boardKey, score);
            return score;
        }

        java.util.List<int[]> moves = generateCandidateMoves(board);
        if (moves.isEmpty()) {
            int score = evaluateBoard(board);
            transpositionTable.put(boardKey, score);
            return score;
        }

        // Ưu tiên killer moves
        prioritizeKillerMoves(moves);

        // Sort moves by heuristic - QUAN TRỌNG cho pruning hiệu quả
        moves.sort((a, b) -> {
            int sa = evaluateMoveAdvanced(board, a[0], a[1]);
            int sb = evaluateMoveAdvanced(board, b[0], b[1]);
            return maximizing ? Integer.compare(sb, sa) : Integer.compare(sa, sb);
        });

        // Beam width động - càng sâu càng hẹp để tránh lag
        int beam = Math.min(12, moves.size());
        if (depth <= 3) beam = Math.min(9, moves.size());
        if (depth <= 2) beam = Math.min(7, moves.size());
        if (beam < moves.size()) {
            moves = new ArrayList<>(moves.subList(0, beam));
        }

        int result;
        if (maximizing) { // AI turn
            int best = Integer.MIN_VALUE;
            for (int[] move : moves) {
                board[move[0]][move[1]] = 'O';
                int val = minimax(board, depth - 1, false, alpha, beta, maxDepth);
                board[move[0]][move[1]] = ' ';
                best = Math.max(best, val);
                alpha = Math.max(alpha, best);
                if (beta <= alpha) {
                    // Lưu killer move khi có cutoff
                    killerMoves[killerIndex % killerMoves.length] = move;
                    killerIndex++;
                    break;
                }
            }
            result = best;
        } else { // Player turn
            int best = Integer.MAX_VALUE;
            for (int[] move : moves) {
                board[move[0]][move[1]] = 'X';
                int val = minimax(board, depth - 1, true, alpha, beta, maxDepth);
                board[move[0]][move[1]] = ' ';
                best = Math.min(best, val);
                beta = Math.min(beta, best);
                if (beta <= alpha) {
                    killerMoves[killerIndex % killerMoves.length] = move;
                    killerIndex++;
                    break;
                }
            }
            result = best;
        }

        transpositionTable.put(boardKey, result);
        return result;
    }

    // Hash bàn cờ để cache trong transposition table
    private String getBoardKey(char[][] board) {
        StringBuilder key = new StringBuilder();
        int size = board.length;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                key.append(board[i][j]);
            }
        }
        return key.toString();
    }

    // Ưu tiên các killer moves (moves tốt từ lần tìm kiếm trước)
    private void prioritizeKillerMoves(java.util.List<int[]> moves) {
        for (int i = killerMoves.length - 1; i >= 0; i--) {
            int[] killer = killerMoves[i];
            if (killer == null) continue;
            
            for (int j = 0; j < moves.size(); j++) {
                int[] move = moves.get(j);
                if (move[0] == killer[0] && move[1] == killer[1]) {
                    // Đưa killer move lên đầu danh sách
                    moves.remove(j);
                    moves.add(0, move);
                    break;
                }
            }
        }
    }
    
    // Opening book - nước đi mở đầu tốt (nhanh, không cần tính toán)
    private int[] getOpeningMove(char[][] board) {
        int size = board.length;
        int center = size / 2;
        
        // Đếm số quân trên bàn
        int pieceCount = 0;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (board[i][j] != ' ') pieceCount++;
            }
        }
        
        // Nước thứ 2 của AI: Đi gần đối thủ
        if (pieceCount == 1) {
            // Tìm quân X
            for (int i = Math.max(0, center-2); i <= Math.min(size-1, center+2); i++) {
                for (int j = Math.max(0, center-2); j <= Math.min(size-1, center+2); j++) {
                    if (board[i][j] == 'X') {
                        // Đi cạnh đối thủ (tấn công)
                        int[][] adjacents = {{i-1,j}, {i+1,j}, {i,j-1}, {i,j+1},
                                            {i-1,j-1}, {i-1,j+1}, {i+1,j-1}, {i+1,j+1}};
                        for (int[] adj : adjacents) {
                            if (adj[0] >= 0 && adj[0] < size && adj[1] >= 0 && adj[1] < size
                                && board[adj[0]][adj[1]] == ' ') {
                                return adj;
                            }
                        }
                    }
                }
            }
        }
        
        // Nước thứ 3: Tiếp tục chiến thuật tấn công/phòng thủ
        if (pieceCount <= 3) {
            // Tìm vị trí tốt gần các quân hiện có
            java.util.List<int[]> goodMoves = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                for (int j = 0; j < size; j++) {
                    if (board[i][j] == ' ' && hasNeighbor(board, i, j, 1)) {
                        goodMoves.add(new int[]{i, j});
                    }
                }
            }
            if (!goodMoves.isEmpty()) {
                // Chọn vị trí gần trung tâm nhất
                goodMoves.sort((a, b) -> {
                    int distA = Math.abs(a[0]-center) + Math.abs(a[1]-center);
                    int distB = Math.abs(b[0]-center) + Math.abs(b[1]-center);
                    return Integer.compare(distA, distB);
                });
                return goodMoves.get(0);
            }
        }
        
        return null; // Không có opening move, dùng tìm kiếm thường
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
        
        // ĐÁNH GIÁ PATTERNS - trọng số siêu cao!
        score += evaluatePatterns(board, 'O') * 1000;  // AI patterns
        score -= evaluatePatterns(board, 'X') * 1000;  // Player patterns
        
        // Đánh giá từng ô trống
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (board[i][j] == ' ') {
                    score += evaluateMove(board, i, j);
                }
            }
        }
        
        // Bonus vị trí trung tâm mạnh mẽ
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (board[i][j] != ' ') {
                    int centerDist = Math.abs(i - size/2) + Math.abs(j - size/2);
                    int posBonus = Math.max(0, (size - centerDist) * 4);
                    score += (board[i][j] == 'O' ? posBonus : -posBonus);
                }
            }
        }
        
        return score;
    }

    // Đánh giá patterns - SIÊU QUAN TRỌNG
    private int evaluatePatterns(char[][] board, char player) {
        int size = board.length;
        int patternScore = 0;
        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (board[row][col] != player) continue;

                for (int[] dir : directions) {
                    int count = 1;
                    int openEnds = 0;

                    // Đếm về phía trước
                    int r = row + dir[0];
                    int c = col + dir[1];
                    while (r >= 0 && r < size && c >= 0 && c < size && board[r][c] == player) {
                        count++;
                        r += dir[0];
                        c += dir[1];
                    }
                    if (r >= 0 && r < size && c >= 0 && c < size && board[r][c] == ' ') {
                        openEnds++;
                    }

                    // Đếm về phía sau
                    r = row - dir[0];
                    c = col - dir[1];
                    while (r >= 0 && r < size && c >= 0 && c < size && board[r][c] == player) {
                        count++;
                        r -= dir[0];
                        c -= dir[1];
                    }
                    if (r >= 0 && r < size && c >= 0 && c < size && board[r][c] == ' ') {
                        openEnds++;
                    }

                    // Trọng số CỰC CAO cho patterns nguy hiểm
                    if (count >= 5) patternScore += 100000;          // THẮNG!
                    else if (count == 4 && openEnds >= 1) patternScore += 50000;  // 4 mở
                    else if (count == 4) patternScore += 30000;                   // 4 bị chặn
                    else if (count == 3 && openEnds == 2) patternScore += 8000;   // 3 mở 2 đầu
                    else if (count == 3 && openEnds == 1) patternScore += 3000;   // 3 mở 1 đầu
                    else if (count == 2 && openEnds == 2) patternScore += 800;    // 2 mở 2 đầu
                    else if (count == 2 && openEnds == 1) patternScore += 200;    // 2 mở 1 đầu
                    else if (count == 1 && openEnds >= 1) patternScore += 20;     // 1 quân mở
                }
            }
        }

        return patternScore;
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
    
    // Hàm mới: Tìm chuỗi nguy hiểm (4 liên tiếp hoặc 3 mở 2 đầu)
    private int[] findCriticalSequence(char symbol, int length) {
        char[][] board = boardPanel.getBoard();
        int size = board.length;
        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (board[row][col] != ' ') continue;
                
                // Thử đặt quân vào ô này
                board[row][col] = symbol;
                
                // Kiểm tra xem có tạo ra chuỗi nguy hiểm không
                for (int[] dir : directions) {
                    int dr = dir[0], dc = dir[1];
                    int count = 1;
                    int emptyBefore = 0, emptyAfter = 0;
                    
                    // Đếm về phía trước
                    for (int k = 1; k < WIN_LENGTH; k++) {
                        int r = row + dr * k;
                        int c = col + dc * k;
                        if (r >= 0 && r < size && c >= 0 && c < size) {
                            if (board[r][c] == symbol) count++;
                            else if (board[r][c] == ' ') {
                                emptyAfter = 1;
                                break;
                            } else break;
                        } else break;
                    }
                    
                    // Đếm về phía sau
                    for (int k = 1; k < WIN_LENGTH; k++) {
                        int r = row - dr * k;
                        int c = col - dc * k;
                        if (r >= 0 && r < size && c >= 0 && c < size) {
                            if (board[r][c] == symbol) count++;
                            else if (board[r][c] == ' ') {
                                emptyBefore = 1;
                                break;
                            } else break;
                        } else break;
                    }
                    
                    // Kiểm tra chuỗi nguy hiểm
                    if (count >= length) {
                        // Dãy 4: chặn hoặc tấn công
                        if (length == 4) {
                            board[row][col] = ' ';
                            return new int[]{row, col};
                        }
                        // Dãy 3 mở 2 đầu: rất nguy hiểm
                        if (length == 3 && emptyBefore > 0 && emptyAfter > 0) {
                            board[row][col] = ' ';
                            return new int[]{row, col};
                        }
                    }
                }
                
                board[row][col] = ' ';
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

        // Điều chỉnh trọng số dựa trên độ khó
        int aiWeight, playerWeight;
        switch (aiLevel) {
            case "Dễ":
                aiWeight = 2;
                playerWeight = 4;
                break;
            case "Trung bình":
                aiWeight = 6;
                playerWeight = 8;
                break;
            case "Khó":
                aiWeight = 10;
                playerWeight = 12; // Ưu tiên chặn cực cao
                break;
            default:
                aiWeight = 2;
                playerWeight = 4;
        }

        // Đánh giá cho AI (tấn công)
        score += evaluateDirection(board, row, col, aiSymbol, 1, 0) * aiWeight;
        score += evaluateDirection(board, row, col, aiSymbol, 0, 1) * aiWeight;
        score += evaluateDirection(board, row, col, aiSymbol, 1, 1) * aiWeight;
        score += evaluateDirection(board, row, col, aiSymbol, 1, -1) * aiWeight;

        // Đánh giá cho người chơi (phòng thủ - ưu tiên chặn)
        score += evaluateDirection(board, row, col, playerSymbol, 1, 0) * playerWeight;
        score += evaluateDirection(board, row, col, playerSymbol, 0, 1) * playerWeight;
        score += evaluateDirection(board, row, col, playerSymbol, 1, 1) * playerWeight;
        score += evaluateDirection(board, row, col, playerSymbol, 1, -1) * playerWeight;

        // Thưởng cho vị trí trung tâm (chiến lược)
        int size = board.length;
        int centerBonus = 0;
        int distToCenter = Math.abs(row - size/2) + Math.abs(col - size/2);
        centerBonus = Math.max(0, (size - distToCenter) * 2);
        score += centerBonus;

        return score;
    }
    
    // Hàm đánh giá nâng cao hơn
    private int evaluateMoveAdvanced(char[][] board, int row, int col) {
        int score = evaluateMove(board, row, col);
        
        // Phân tích pattern phức tạp
        score += analyzePatterns(board, row, col, 'O') * 15;  // Tấn công
        score += analyzePatterns(board, row, col, 'X') * 20;  // Phòng thủ ưu tiên
        
        return score;
    }
    
    // Phân tích các pattern nguy hiểm
    private int analyzePatterns(char[][] board, int row, int col, char symbol) {
        int patternScore = 0;
        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};
        int size = board.length;
        
        board[row][col] = symbol; // Đặt tạm
        
        for (int[] dir : directions) {
            int dr = dir[0], dc = dir[1];
            int consecutive = 1;
            int gaps = 0;
            int totalLength = 1;
            
            // Đếm về 2 phía
            for (int side = -1; side <= 1; side += 2) {
                for (int k = 1; k < WIN_LENGTH + 2; k++) {
                    int r = row + dr * k * side;
                    int c = col + dc * k * side;
                    if (r >= 0 && r < size && c >= 0 && c < size) {
                        if (board[r][c] == symbol) {
                            consecutive++;
                            totalLength++;
                        } else if (board[r][c] == ' ' && gaps == 0 && k < WIN_LENGTH) {
                            gaps = 1;
                            totalLength++;
                        } else break;
                    } else break;
                }
            }
            
            // Tính điểm pattern
            if (consecutive >= 4) patternScore += 10000; // Sắp thắng
            else if (consecutive == 3 && totalLength >= WIN_LENGTH) patternScore += 1000; // Dãy 3 có tiềm năng
            else if (consecutive == 3 && gaps == 0) patternScore += 500; // Dãy 3 liên tiếp
            else if (consecutive == 2 && totalLength >= WIN_LENGTH) patternScore += 100; // Dãy 2 có tiềm năng
            else if (consecutive == 2) patternScore += 50;
        }
        
        board[row][col] = ' '; // Khôi phục
        return patternScore;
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
        if (blocked == 0) { // Chuỗi mở 2 đầu - CỰC NGUY HIỂM
            if (totalCount >= WIN_LENGTH) score = 1000000;       // Thắng ngay
            else if (totalCount == WIN_LENGTH - 1) score = 50000; // 4 liên tiếp mở
            else if (totalCount == WIN_LENGTH - 2) score = 5000;  // 3 liên tiếp mở
            else if (totalCount == WIN_LENGTH - 3) score = 500;   // 2 liên tiếp mở
            else if (totalCount == WIN_LENGTH - 4) score = 50;    // 1 quân
        } else if (blocked == 1) { // Chuỗi bị chặn 1 đầu
            if (totalCount >= WIN_LENGTH) score = 500000;        // Thắng
            else if (totalCount == WIN_LENGTH - 1) score = 10000; // 4 chặn 1 đầu
            else if (totalCount == WIN_LENGTH - 2) score = 1000;  // 3 chặn 1 đầu
            else if (totalCount == WIN_LENGTH - 3) score = 100;   // 2 chặn 1 đầu
            else if (totalCount == WIN_LENGTH - 4) score = 10;    // 1 chặn 1 đầu
        } else if (blocked == 2) { // Chuỗi bị chặn 2 đầu - ít giá trị
            if (totalCount >= WIN_LENGTH) score = 100000;
            else if (totalCount == WIN_LENGTH - 1) score = 1000;
            else if (totalCount == WIN_LENGTH - 2) score = 100;
            else score = 10;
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
