package src;

import java.awt.Color;
import java.awt.Font;
import java.awt.Window;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.util.*;

public class Board{
    TreeSet<ChessPair<Position, Piece>> piese;

    public Board(){
        this.piese=new TreeSet<>();
    }
    public TreeSet<ChessPair<Position, Piece>> getPiese(){
        return this.piese;
    }
    public void initialize(){
        this.piese.clear(); //sa nu se amestece cu piesele de la un joc vechi
        for(char i='A'; i<'I'; i++){
            addPieceManual(PieceFactory.createPiece("P", Colors.WHITE, new Position(i, 2)));
            addPieceManual(PieceFactory.createPiece("P", Colors.BLACK, new Position(i, 7)));
        }
        //alb
        addPieceManual(PieceFactory.createPiece("R", Colors.WHITE, new Position('A', 1)));
        addPieceManual(PieceFactory.createPiece("N", Colors.WHITE, new Position('B', 1)));
        addPieceManual(PieceFactory.createPiece("B", Colors.WHITE, new Position('C', 1)));
        addPieceManual(PieceFactory.createPiece("Q", Colors.WHITE, new Position('D', 1)));
        addPieceManual(PieceFactory.createPiece("K", Colors.WHITE, new Position('E', 1)));
        addPieceManual(PieceFactory.createPiece("B", Colors.WHITE, new Position('F', 1)));
        addPieceManual(PieceFactory.createPiece("N", Colors.WHITE, new Position('G', 1)));
        addPieceManual(PieceFactory.createPiece("R", Colors.WHITE, new Position('H', 1)));
        //negru
        addPieceManual(PieceFactory.createPiece("R", Colors.BLACK, new Position('A', 8)));
        addPieceManual(PieceFactory.createPiece("N", Colors.BLACK, new Position('B', 8)));
        addPieceManual(PieceFactory.createPiece("B", Colors.BLACK, new Position('C', 8)));
        addPieceManual(PieceFactory.createPiece("Q", Colors.BLACK, new Position('D', 8)));
        addPieceManual(PieceFactory.createPiece("K", Colors.BLACK, new Position('E', 8)));
        addPieceManual(PieceFactory.createPiece("B", Colors.BLACK, new Position('F', 8)));
        addPieceManual(PieceFactory.createPiece("N", Colors.BLACK, new Position('G', 8)));
        addPieceManual(PieceFactory.createPiece("R", Colors.BLACK, new Position('H', 8)));
    }
    public void movePiece(Position from, Position to, boolean computer) throws InvalidMoveException{
        if (!isValidMove(from, to)){
            throw new InvalidMoveException("Mutare invalida");
        }
        Piece p1=getPieceAt(from);
        Piece p2=getPieceAt(to);
        Iterator<ChessPair<Position, Piece>> iterator;
        if (p2!=null){
            iterator=piese.iterator();
            while (iterator.hasNext()){
                ChessPair<Position, Piece> pereche = iterator.next();
                if (pereche.getK().equals(to)){
                    iterator.remove();
                    break;
                }
            }
        }
        iterator=piese.iterator();
        while (iterator.hasNext()){
            ChessPair<Position, Piece> pereche = iterator.next();
            if (pereche.getK().equals(from)){
                iterator.remove();
                break;
            }
        }
        p1.setPosition(to);
        this.piese.add(new ChessPair<>(p1.getPosition(), p1));
        if (p1 instanceof Pawn){
            int y=p1.getPosition().getY();
            Colors culoare=p1.getColor();
            if((culoare==Colors.WHITE && y==8) || (culoare==Colors.BLACK && y==1)){
                iterator=piese.iterator();
                while (iterator.hasNext()){
                    ChessPair<Position, Piece> pereche=iterator.next();
                    if (pereche.getK().equals(to)) {
                        iterator.remove();
                        break;
                    }
                }
                Piece n = null;
                String input = "";
                if(computer){
                    String[] optiuni = {"Q", "R", "B", "N"};
                    input = optiuni[(int)(Math.random()*4)];
                } else {
                    String[] numePiese = {"Regină", "Tură", "Nebun", "Cal"};
                    String[] coduriPiese = {"Q", "R", "B", "N"};

                    final String[] alegere = {null};

                    JButton[] butoane = new JButton[4];

                    for (int i = 0; i < 4; i++) {
                        JButton btn = new JButton(numePiese[i]);
                        String codCurent = coduriPiese[i];

                        btn.setBackground(Color.WHITE);
                        btn.setForeground(Color.BLACK);
                        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));

                        btn.setFocusPainted(false);

                        btn.setOpaque(true);

                        btn.addActionListener(e -> {
                            alegere[0] = codCurent;

                            Window w = SwingUtilities.getWindowAncestor(btn);
                            if (w != null) w.dispose();
                        });

                        butoane[i] = btn;
                    }

                    while (alegere[0] == null) {
                        JOptionPane.showOptionDialog(
                                null,
                                "Promovare Pion! Alege noua piesă:",
                                "Promovare",
                                JOptionPane.DEFAULT_OPTION,
                                JOptionPane.QUESTION_MESSAGE,
                                null,
                                butoane,
                                null
                        );
                    }

                    input = alegere[0];
                }
                n = PieceFactory.createPiece(input, culoare, to);
                this.piese.add(new ChessPair<>(n.getPosition(), n));
            }
        }
    }
    public void movePiece(Position from, Position to){
        Piece p = getPieceAt(from);
        piese.removeIf(pair -> pair.getK().equals(to));
        piese.removeIf(pair -> pair.getK().equals(from));
        p.setPosition(to);
        piese.add(new ChessPair<>(to, p));
    }
    public Piece getPieceAt(Position position){
        for (ChessPair<Position, Piece> piesa : piese){
            if (piesa.getK().equals(position)){
                return piesa.getV();
            }
        }
        return null;
    }
    public boolean isValidMove(Position from, Position to){
        Piece piesa1=getPieceAt(from);
        if (piesa1==null){
            return false;
        }
        for (Position pozitie : piesa1.getPossibleMoves(this)){
            if (pozitie.equals(to)) {
                Piece piesa2=getPieceAt(to);
                Position pozitie1=piesa1.getPosition();
                Iterator<ChessPair<Position, Piece>> iterator;
                iterator=piese.iterator();
                while (iterator.hasNext()) {
                    if (iterator.next().getK().equals(from)){
                        iterator.remove();
                        break;
                    }
                }
                if (piesa2!=null){
                    iterator=piese.iterator();
                    while (iterator.hasNext()){
                        if (iterator.next().getK().equals(to)){
                            iterator.remove();
                            break;
                        }
                    }
                }
                piesa1.setPosition(to);
                this.piese.add(new ChessPair<>(to, piesa1));
                Position pozitieK= null;
                for (ChessPair<Position, Piece> pereche : piese){
                    Piece piesa=pereche.getV();
                    if (piesa instanceof King && piesa.getColor()==piesa1.getColor()){
                        pozitieK=piesa.getPosition();
                        break;
                    }
                }
                boolean sah=false;
                for (ChessPair<Position, Piece> pair : piese){
                    Piece adversar=pair.getV();
                    if (adversar.getColor()!=piesa1.getColor()){
                        if (adversar.checkForCheck(this, pozitieK)){
                            sah=true;
                            break;
                        }
                    }
                }
                iterator=piese.iterator();
                while (iterator.hasNext()){
                    if (iterator.next().getK().equals(to)){
                        iterator.remove();
                        break;
                    }
                }
                piesa1.setPosition(from);
                this.piese.add(new ChessPair<>(from, piesa1));
                if (piesa2!=null){
                    this.piese.add(new ChessPair<>(to, piesa2));
                }
                return !sah;
            }
        }
        return false;
    }

    //JSON
    public void initializeEmpty(){
        this.piese.clear();
    }
    public void addPieceManual(Piece p) {
        if (p == null || p.getPosition() == null) return;
        this.piese.add(new ChessPair<>(p.getPosition(), p));
    }
    public void setPieceAt(Position position, Piece piece){
        Iterator<ChessPair<Position, Piece>> iterator=this.piese.iterator();
        while (iterator.hasNext()){
            ChessPair<Position, Piece> pereche=iterator.next();
            if (pereche.getK().equals(position)){
                iterator.remove();
                return;
            }
        }
        piece.setPosition(position);
        this.piese.add(new ChessPair<>(position, piece));
    }
}
