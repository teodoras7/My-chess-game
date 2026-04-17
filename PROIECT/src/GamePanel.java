package src;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class GamePanel extends JPanel implements GameObserver {

    private Main mainFrame;
    private Game game;

    private boolean gameEnded = false;

    private JButton[][] squares = new JButton[8][8];
    private JPanel boardPanel;
    private JLabel turnLabel;

    private JLabel lblCapturedByYou;
    private JLabel lblCapturedByOpponent;

    private JLabel lblStatus;

    private JLabel lblGameId;

    private JTextArea historyArea;

    private Point selectedSquare = null;
    private boolean isBlackPerspective = false;

    private final String KING_S   = "\u265A";
    private final String QUEEN_S  = "\u265B";
    private final String ROOK_S   = "\u265C";
    private final String BISHOP_S = "\u265D";
    private final String KNIGHT_S = "\u265E";
    private final String PAWN_S   = "\u265F";

    private JPanel numbersPanel;
    private JPanel lettersPanel;

    public GamePanel(Main frame) {
        this.mainFrame = frame;
        setBackground(new Color(40, 44, 52));
        setLayout(new GridBagLayout());

        boardPanel = new JPanel(new GridLayout(8, 8));
        boardPanel.setPreferredSize(new Dimension(600, 600));
        boardPanel.setBorder(BorderFactory.createLineBorder(new Color(85, 55, 40), 20));

        initBoardGrid();

        numbersPanel = new JPanel(new GridLayout(8, 1));
        numbersPanel.setBackground(new Color(40, 44, 52));
        numbersPanel.setPreferredSize(new Dimension(30, 600));

        lettersPanel = new JPanel(new GridLayout(1, 8));
        lettersPanel.setBackground(new Color(40, 44, 52));
        lettersPanel.setPreferredSize(new Dimension(600, 30));

        JPanel sidebarPanel = createSidebar();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; add(numbersPanel, gbc);
        gbc.gridx = 1; gbc.gridy = 0; add(boardPanel, gbc);
        gbc.gridx = 1; gbc.gridy = 1; add(lettersPanel, gbc);
        gbc.gridx = 2; gbc.gridy = 0; gbc.gridheight = 2;
        gbc.insets = new Insets(0, 20, 0, 0); gbc.anchor = GridBagConstraints.NORTH;
        add(sidebarPanel, gbc);
    }

    public void setGame(Game g) {
        this.game = g;
        this.game.addObserver(this);
        this.gameEnded = false;
        this.game.leagaJucatori();

        if (lblGameId != null) {
            lblGameId.setText("ID Joc: " + game.getId());
        }

        isBlackPerspective = (game.getPlayer1().getCuloare() == Colors.BLACK);

        refreshBoardCoordinates();
        resetBoardColors();

        refreshBoard();

        updateCapturedPieces();
        updateGameStatusMessage();
        refreshMoveHistory();

        syncTurnLogic();
    }

    private void syncTurnLogic() {
        if (game == null) return;

        int movesCount = game.getHistory().size();
        Colors turnColor = (movesCount % 2 == 0) ? Colors.WHITE : Colors.BLACK;

        updateTurnLabel(turnColor);

        Player currentPlayer = (game.getPlayer1().getCuloare() == turnColor) ? game.getPlayer1() : game.getPlayer2();

        if (isComputer(currentPlayer)) {

            Timer t = new Timer(1000, e -> {
                performComputerMove(currentPlayer);
                lblStatus.setText("Calculatorul a mutat!");
                lblStatus.setForeground(new Color(0, 100, 0));

                boardPanel.repaint();

                Colors nextColor = (currentPlayer.getCuloare() == Colors.WHITE) ? Colors.BLACK : Colors.WHITE;
                updateTurnLabel(nextColor);
            });

            t.setRepeats(false);
            t.start();
        }
    }

    private boolean isComputer(Player p) {
        return p != null && "computer".equals(p.getNume());
    }

    private void handleSquareClick(int row, int col) {
        if (game == null) return;

        int movesCount = game.getHistory().size();
        Colors turnColor = (movesCount % 2 == 0) ? Colors.WHITE : Colors.BLACK;
        if (game.getPlayer1().getCuloare() != turnColor) {
            lblStatus.setText("Nu e rândul tău!");
            lblStatus.setForeground(new Color(255, 200, 0));
            return;
        }

        Position clickedPos = getLogicalPosition(row, col);

        if (selectedSquare == null) {
            Piece p = game.getBoard().getPieceAt(clickedPos);
            if (p != null && p.getColor() == game.getPlayer1().getCuloare()) {
                selectedSquare = new Point(row, col);
                squares[row][col].setBackground(new Color(255, 255, 0, 100));
                highlightPossibleMoves(clickedPos);
                lblStatus.setText("Piesă selectată: " + clickedPos);
                lblStatus.setForeground(Color.WHITE);
            }
        } else {
            if (row == selectedSquare.x && col == selectedSquare.y) {
                resetBoardColors();
                selectedSquare = null;
                updateGameStatusMessage();
            } else {
                Position from = getLogicalPosition(selectedSquare.x, selectedSquare.y);
                Position to = clickedPos;

                try {
                    game.addMove(game.getPlayer1(), from, to, false);
                    game.switchPlayer();

                    resetBoardColors();
                    selectedSquare = null;
                } catch (Exception e) {
                    lblStatus.setText("Eroare: " + e.getMessage());
                    lblStatus.setForeground(new Color(255, 80, 80));
                    resetBoardColors();
                    selectedSquare = null;
                }
            }
        }
    }

    private void performComputerMove(Player computerPlayer) {
        int movesCount = game.getHistory().size();
        Colors turnColor = (movesCount % 2 == 0) ? Colors.WHITE : Colors.BLACK;
        if (computerPlayer.getCuloare() != turnColor) return;

        int incercari = 0;
        boolean mutat = false;

        while (incercari < 10000) {
            try {
                char startFile = (char) ('A' + (int) (Math.random() * 8));
                int startRank = 1 + (int) (Math.random() * 8);
                char endFile = (char) ('A' + (int) (Math.random() * 8));
                int endRank = 1 + (int) (Math.random() * 8);

                Position from = new Position(startFile, startRank);
                Position to = new Position(endFile, endRank);

                Piece p = game.getBoard().getPieceAt(from);
                if (p != null && p.getColor() == computerPlayer.getCuloare()) {

                    game.addMove(computerPlayer, from, to, true);

                    game.switchPlayer();
                    mutat = true;
                    break;
                }
            } catch (Exception ex) { }
            incercari++;
        }

        if (!mutat) {
            checkGameStatus();
        }
    }

    @Override
    public void onMoveMade(Move move) {
        SwingUtilities.invokeLater(() -> {
            refreshBoard();
            updateCapturedPieces();
            updateGameStatusMessage();
            refreshMoveHistory();
            checkGameStatus();
        });
    }

    @Override
    public void onPlayerSwitch(Player player) {
        SwingUtilities.invokeLater(() -> {
            syncTurnLogic();
        });
    }

    private void refreshMoveHistory() {
        if (game == null) return;
        List<String> moves = game.getHistory();
        StringBuilder sb = new StringBuilder();

        int turnNumber = 1;
        for (int i = 0; i < moves.size(); i++) {
            if (i % 2 == 0) {
                sb.append(turnNumber).append(". ").append(moves.get(i));
            } else {
                sb.append("   ").append(moves.get(i)).append("\n");
                turnNumber++;
            }
        }
        historyArea.setText(sb.toString());
        historyArea.setCaretPosition(historyArea.getDocument().getLength());
    }

    private void updateGameStatusMessage() {
        if (game == null || gameEnded) return;

        int movesCount = game.getHistory().size();
        Colors turnColor = (movesCount % 2 == 0) ? Colors.WHITE : Colors.BLACK;

        Position posRege = null;
        for (ChessPair<Position, Piece> pair : game.getBoard().getPiese()) {
            if (pair.getV() instanceof King && pair.getV().getColor() == turnColor) {
                posRege = pair.getK();
                break;
            }
        }

        boolean inCheck = false;
        if (posRege != null) {
            Colors enemyColor = (turnColor == Colors.WHITE) ? Colors.BLACK : Colors.WHITE;
            for (ChessPair<Position, Piece> pair : game.getBoard().getPiese()) {
                if (pair.getV().getColor() == enemyColor) {
                    if (pair.getV().checkForCheck(game.getBoard(), posRege)) {
                        inCheck = true;
                        break;
                    }
                }
            }
        }

        if (inCheck) {
            if (turnColor == game.getPlayer1().getCuloare()) {
                lblStatus.setText("ATENȚIE: Ești în ȘAH!");
                lblStatus.setForeground(new Color(255, 80, 80));
            } else {
                lblStatus.setText("Calculatorul este în ȘAH!");
                lblStatus.setForeground(Color.GREEN);
            }
        }
    }

    private void updateCapturedPieces() {
        if (game == null) return;

        List<String> whiteCaptures = game.getCapturateDeWhite();
        List<String> blackCaptures = game.getCapturateDeBlack();

        int scoreWhite = calculateScore(whiteCaptures);
        int scoreBlack = calculateScore(blackCaptures);

        String capturedByWhiteStr = buildStringFromList(whiteCaptures, false);
        String capturedByBlackStr = buildStringFromList(blackCaptures, true);

        if (game.getPlayer1().getCuloare() == Colors.WHITE) {
            lblCapturedByYou.setText("<html>Capturate de tine <b>(+" + scoreWhite + " pts)</b>:<br/><span style='font-size:16px; color:#cccccc'>" + capturedByWhiteStr + "</span></html>");
            lblCapturedByOpponent.setText("<html>Capturate de PC:<br/><span style='font-size:16px; color:#cccccc'>" + capturedByBlackStr + "</span></html>");
        } else {
            lblCapturedByYou.setText("<html>Capturate de tine <b>(+" + scoreBlack + ")</b>:<br/><span style='font-size:16px; color:#cccccc'>" + capturedByBlackStr + "</span></html>");
            lblCapturedByOpponent.setText("<html>Capturate de PC:<br/><span style='font-size:16px; color:#cccccc'>" + capturedByWhiteStr + "</span></html>");
        }
    }

    private int calculateScore(List<String> pieces) {
        int score = 0;
        for (String type : pieces) {
            score += getPieceValue(type);
        }
        return score;
    }

    private int getPieceValue(String type) {
        switch (type) {
            case "Q": return 90;
            case "R": return 50;
            case "B": return 30;
            case "N": return 30;
            case "P": return 10;
            default: return 0;
        }
    }

    private String buildStringFromList(List<String> pieces, boolean areWhite) {
        StringBuilder sb = new StringBuilder();
        for (String type : pieces) {
            sb.append(getUnicodeForType(type, areWhite)).append(" ");
        }
        return sb.toString();
    }

    private String getUnicodeForType(String type, boolean isWhite) {
        switch (type) {
            case "Q": return isWhite ? QUEEN_S : "\u265B";
            case "R": return isWhite ? ROOK_S : "\u265C";
            case "B": return isWhite ? BISHOP_S : "\u265D";
            case "N": return isWhite ? KNIGHT_S : "\u265E";
            case "P": return isWhite ? PAWN_S : "\u265F";
            default: return "";
        }
    }

    private void refreshBoardCoordinates() {
        numbersPanel.removeAll();
        lettersPanel.removeAll();
        if (!isBlackPerspective) {
            for (int i = 8; i >= 1; i--) numbersPanel.add(createCoordinateLabel(String.valueOf(i)));
            String[] letters = {"A", "B", "C", "D", "E", "F", "G", "H"};
            for (String l : letters) lettersPanel.add(createCoordinateLabel(l));
        } else {
            for (int i = 1; i <= 8; i++) numbersPanel.add(createCoordinateLabel(String.valueOf(i)));
            String[] letters = {"H", "G", "F", "E", "D", "C", "B", "A"};
            for (String l : letters) lettersPanel.add(createCoordinateLabel(l));
        }
        numbersPanel.revalidate(); numbersPanel.repaint();
        lettersPanel.revalidate(); lettersPanel.repaint();
    }

    private void refreshBoard() {
        if (game == null) return;
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Position pos = getLogicalPosition(i, j);
                Piece p = game.getBoard().getPieceAt(pos);
                if (p != null) {
                    squares[i][j].setText(getPieceSymbol(p));
                    squares[i][j].setForeground(p.getColor() == Colors.WHITE ? Color.WHITE : Color.BLACK);
                } else {
                    squares[i][j].setText("");
                }
            }
        }
        boardPanel.repaint();
    }

    private Position getLogicalPosition(int visualRow, int visualCol) {
        int r, c;
        if (!isBlackPerspective) {
            r = 8 - visualRow; c = visualCol;
        } else {
            r = visualRow + 1; c = 7 - visualCol;
        }
        return new Position((char)('A' + c), r);
    }

    private Point getVisualPosition(Position p) {
        int logicalRank = p.getY();
        int logicalFileIdx = p.getX() - 'A';
        int row, col;
        if (!isBlackPerspective) {
            row = 8 - logicalRank; col = logicalFileIdx;
        } else {
            row = logicalRank - 1; col = 7 - logicalFileIdx;
        }
        return new Point(row, col);
    }

    private void highlightPossibleMoves(Position start) {
        for (int r = 1; r <= 8; r++) {
            for (char f = 'A'; f <= 'H'; f++) {
                Position end = new Position(f, r);
                if (game.getBoard().isValidMove(start, end)) {
                    Point visual = getVisualPosition(end);
                    if (visual.x >= 0 && visual.x < 8 && visual.y >= 0 && visual.y < 8) {
                        squares[visual.x][visual.y].setBackground(new Color(0, 255, 0, 100));
                    }
                }
            }
        }
    }

    private void checkGameStatus() {
        if (gameEnded) return;

        if (game.checkForCheckMate()) {
            gameEnded = true;
            lblStatus.setText("ȘAH MAT!");

            User curent = mainFrame.getUserCurent();
            Colors turnColor = (game.getHistory().size() % 2 == 0) ? Colors.WHITE : Colors.BLACK;
            Player loser = (game.getPlayer1().getCuloare() == turnColor) ? game.getPlayer1() : game.getPlayer2();

            int X = curent.getPoints();
            int Y = game.getPlayer2().getPoints();

            String msg;
            int puncteSchimbate;

            if (!isComputer(loser)) {
                int punctajNou = X + Y - 300;
                if (punctajNou < 0) punctajNou = 0;
                puncteSchimbate = punctajNou - X;
                msg = "Șah-Mat, ai pierdut! :(";
            } else {
                puncteSchimbate = Y + 300;
                msg = "Șah-Mat, ai castigat! :)";
            }

            mainFrame.getUserCurent().removeGame(game);
            mainFrame.getJocuri().remove(game.getId());

            mainFrame.showGameOver(msg, puncteSchimbate);
            return;
        }

        int n = game.getHistory().size();
        if (n >= 12) {
            List<String> hist = game.getHistory();
            List<String> ultimul = hist.subList(n - 4, n);
            List<String> penultimul = hist.subList(n - 8, n - 4);
            List<String> antepenultimul = hist.subList(n - 12, n - 8);

            if (ultimul.equals(penultimul) && penultimul.equals(antepenultimul)) {
                gameEnded = true;
                lblStatus.setText("REMIZĂ!");

                User curent = mainFrame.getUserCurent();
                int X = curent.getPoints();
                int Y = game.getPlayer2().getPoints();

                int puncteSchimbate = Y + 150;

                mainFrame.getUserCurent().removeGame(game);
                mainFrame.getJocuri().remove(game.getId());

                mainFrame.showGameOver("Remiză in favoarea ta :)", puncteSchimbate);
            }
        }
    }

    private JPanel createSidebar() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(40, 44, 52));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        Dimension sidebarSize = new Dimension(250, 600);
        panel.setPreferredSize(sidebarSize);
        panel.setMinimumSize(sidebarSize);

        lblGameId = new JLabel("ID Joc: -");
        lblGameId.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblGameId.setFont(new Font("Arial", Font.BOLD, 14));
        lblGameId.setForeground(new Color(150, 150, 150)); // Un gri deschis, discret

        panel.add(lblGameId);
        panel.add(Box.createVerticalStrut(15));

        turnLabel = new JLabel("Mută: -");
        turnLabel.setForeground(Color.GREEN);
        turnLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        turnLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblStatus = new JLabel("Joc pornit, succes!");
        lblStatus.setForeground(Color.LIGHT_GRAY);
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblStatus.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblHistory = new JLabel("Istoric Mutări:");
        lblHistory.setForeground(Color.WHITE);
        lblHistory.setAlignmentX(Component.CENTER_ALIGNMENT);

        historyArea = new JTextArea(8, 15);
        historyArea.setEditable(false);
        historyArea.setBackground(new Color(60, 63, 65));
        historyArea.setForeground(Color.WHITE);
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        historyArea.setBorder(new javax.swing.border.EmptyBorder(5, 5, 5, 5));

        JScrollPane scrollHistory = new JScrollPane(historyArea);
        scrollHistory.setAlignmentX(Component.CENTER_ALIGNMENT);
        scrollHistory.setMaximumSize(new Dimension(220, 150));

        lblCapturedByYou = new JLabel("Capturate de tine: -");
        lblCapturedByYou.setForeground(Color.LIGHT_GRAY);
        lblCapturedByYou.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblCapturedByYou.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblCapturedByOpponent = new JLabel("Capturate de PC: -");
        lblCapturedByOpponent.setForeground(Color.LIGHT_GRAY);
        lblCapturedByOpponent.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblCapturedByOpponent.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnSaveExit = createStyledButton("Salvează și Ieși", new Color(46, 125, 50));
        btnSaveExit.addActionListener(e -> {
            mainFrame.write();
            mainFrame.showMenu();
        });

        JButton btnResign = createStyledButton("RESIGN", new Color(211, 47, 47));
        btnResign.addActionListener(e -> handleResign());

        panel.add(Box.createVerticalStrut(10));
        panel.add(turnLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(lblStatus);

        panel.add(Box.createVerticalStrut(20));
        panel.add(lblHistory);
        panel.add(Box.createVerticalStrut(5));
        panel.add(scrollHistory);

        panel.add(Box.createVerticalStrut(20));
        panel.add(lblCapturedByYou);
        panel.add(Box.createVerticalStrut(10));
        panel.add(lblCapturedByOpponent);

        panel.add(Box.createVerticalStrut(20));

        panel.add(Box.createVerticalGlue());

        panel.add(btnSaveExit);
        panel.add(Box.createVerticalStrut(15));
        panel.add(btnResign);
        panel.add(Box.createVerticalStrut(10));

        return panel;
    }

    private void initBoardGrid() {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                JButton btn = new JButton();
                btn.setOpaque(true);
                btn.setBorderPainted(false);
                btn.setFocusPainted(false);
                btn.setFont(new Font("Serif", Font.BOLD, 44));
                final int r = i; final int c = j;
                btn.addActionListener(e -> handleSquareClick(r, c));
                squares[i][j] = btn;
                boardPanel.add(btn);
            }
        }
    }

    private void resetBoardColors() {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if ((i + j) % 2 == 0) squares[i][j].setBackground(new Color(255, 206, 158));
                else squares[i][j].setBackground(new Color(209, 140, 79));
            }
        }
    }

    private JLabel createCoordinateLabel(String text) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        return lbl;
    }

    private void updateTurnLabel(Colors tura) {
        turnLabel.setText("Rand: " + tura);
        if (tura == Colors.WHITE) turnLabel.setForeground(Color.WHITE);
        else turnLabel.setForeground(Color.GRAY);
    }

    private String getPieceSymbol(Piece p) {
        if (p instanceof King) return KING_S;
        if (p instanceof Queen) return QUEEN_S;
        if (p instanceof Rook) return ROOK_S;
        if (p instanceof Bishop) return BISHOP_S;
        if (p instanceof Knight) return KNIGHT_S;
        if (p instanceof Pawn) return PAWN_S;
        return "?";
    }

    private void handleResign() {
        if (gameEnded) return;
        gameEnded = true;

        User curent = mainFrame.getUserCurent();
        int X = curent.getPoints();
        int Y = game.getPlayer2().getPoints();

        int punctajNou = X + Y - 150;
        if (punctajNou < 0) punctajNou = 0;
        int puncteSchimbate = punctajNou - X;

        mainFrame.getUserCurent().removeGame(game);
        mainFrame.getJocuri().remove(game.getId());

        mainFrame.showGameOver("Ai abandonat meciul :(", puncteSchimbate);
    }

    private JButton createStyledButton(String text, Color baseColor) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(220, 45));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBackground(baseColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(baseColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(baseColor);
            }
        });
        return btn;
    }

    @Override public void onPieceCaptured(Piece p) {}
}
