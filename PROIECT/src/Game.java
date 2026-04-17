package src;

import java.util.ArrayList;
import java.util.List;

public class Game{
    private int ID;
    private Board tabla;
    private List<Player> jucatori;
    List<Move> mutari;
    int index;
    private Player jucator1,  jucator2;
    private List<String> history=new ArrayList<>();
    private List<String> capturateDeWhite = new ArrayList<>();
    private List<String> capturateDeBlack = new ArrayList<>();

    private List<GameObserver> observator=new ArrayList<>();

    public List<String> getCapturateDeWhite() {
        return capturateDeWhite;
    }
    public void setCapturateDeWhite(List<String> capturateDeWhite) {
        this.capturateDeWhite = capturateDeWhite;
    }
    public List<String> getCapturateDeBlack() {
        return capturateDeBlack;
    }
    public void setCapturateDeBlack(List<String> capturateDeBlack) {
        this.capturateDeBlack = capturateDeBlack;
    }
    public List<String> getHistory(){
        return history;
    }
    public Player getPlayer1() {
        return this.jucator1;
    }
    public Player getPlayer2() {
        return this.jucator2;
    }
    public Game() { //pentru JSON
        this.tabla = new Board();
        this.jucatori = new ArrayList<>();
        this.mutari = new ArrayList<>();
        this.index = 0;
    }
    public Game(int ID, Player p1, Player p2){
        this.ID=ID;
        this.tabla=new Board();
        this.jucatori=new ArrayList<>();
        jucatori.add(p1);
        jucatori.add(p2);
        jucator1=p1;
        jucator2=p2;
        this.mutari=new ArrayList<>();
        this.index=0;
    }
    public int getId() {
        return ID;
    }

    public void addObserver(GameObserver observator) {
        this.observator.add(observator);
    }
    public void removeObserver(GameObserver observer) {
        this.observator.remove(observer);
    }
    private void notifyMoveMade(Move move) {
        for (GameObserver o : observator) {
            o.onMoveMade(move);
        }
    }
    private void notifyPieceCaptured(Piece piece) {
        for (GameObserver o : observator) {
            o.onPieceCaptured(piece);
        }
    }
    private void notifyPlayerSwitch(Player player) {
        for (GameObserver o : observator) {
            o.onPlayerSwitch(player);
        }
    }
    public void start(){
        tabla.initialize();
        jucatori.get(0).setBoard(tabla);
        jucatori.get(1).setBoard(tabla);
        mutari.clear();
        if (jucatori.get(0).getCuloare()==Colors.WHITE){
            index=0;
        }else{
            index=1;
        }
        notifyPlayerSwitch(jucatori.get(index));
    }
    public void resume(){
        jucatori.get(0).setBoard(tabla);
        jucatori.get(1).setBoard(tabla);
        System.out.println("Joc reluat");
    }
    public void switchPlayer(){
        if (index==1){
            index=0;
        }else{
            index=1;
        }
        notifyPlayerSwitch(jucatori.get(index));
    }
    public boolean checkForCheckMate(){
        Player jucator=jucatori.get(index);
        Colors culoare=jucator.getCuloare();
        Position pozitieRege = null;
        List<ChessPair<Position, Piece>> pieseleMele=jucator.getOwnedPieces();
        for (ChessPair<Position, Piece> pereche : pieseleMele) {
            if (pereche.getV() instanceof King) {
                pozitieRege = pereche.getK();
                break;
            }
        }
        boolean sah=false;
        for (ChessPair<Position, Piece> pereche : tabla.getPiese()){
            Piece adversar=pereche.getV();
            if (adversar.getColor() != culoare) {
                if (adversar.checkForCheck(tabla, pozitieRege)){
                    sah=true;
                    break;
                }
            }
        }
        if (!sah) {
            return false;
        }
        for (ChessPair<Position, Piece> pereche : new ArrayList<>(pieseleMele)){
            Piece piesa=pereche.getV();
            Position pozitie1=pereche.getK();
            for (Position pozitie2 : piesa.getPossibleMoves(tabla)){
                if (tabla.isValidMove(pozitie1, pozitie2)){
                    Piece piesaCapturata=tabla.getPieceAt(pozitie2);
                        Position copie= pozitieRege;
                        tabla.movePiece(pozitie1, pozitie2);
                        if (piesa instanceof King) pozitieRege=pozitie2;
                        boolean sah2=false;
                        for (ChessPair<Position, Piece> pereche2 : new ArrayList<>(tabla.getPiese())){
                            Piece adversar=pereche2.getV();
                            if (adversar.getColor()!=culoare){
                                if (adversar.checkForCheck(tabla, pozitieRege)){
                                    sah2=true;
                                    break;
                                }
                            }
                        }
                        tabla.movePiece(pozitie2, pozitie1);
                        if (piesaCapturata != null){
                            tabla.addPieceManual(piesaCapturata);
                        }
                        pozitieRege=copie;
                        if (!sah2) {
                            return false;
                        }
                }
            }
        }
        return true;
    }
    public void addMove(Player p, Position from, Position to, boolean computer) throws Exception {
        Piece piesa=tabla.getPieceAt(from);
        Piece tinta=tabla.getPieceAt(to);

        if (piesa==null) {
            throw new Exception("Nu este nicio piesă la "+from);
        }
        if (piesa.getColor()!=p.getCuloare()) {
            throw new Exception("Nu poți muta piesa adversarului!");
        }
        if (!tabla.isValidMove(from, to)) {
            throw new Exception("Mutare invalidă pentru această piesă!");
        }

        boolean captura=(tinta!=null && tinta.getColor()!=p.getCuloare());

        if (captura) {
            String simbol=String.valueOf(tinta.type());
            if (p.getCuloare()==Colors.WHITE) {
                capturateDeWhite.add(simbol);
            } else {
                capturateDeBlack.add(simbol);
            }
        }
        p.makeMove(from, to, this.tabla, computer);
        history.add(from.toString() + "-" + to.toString());
        Piece capturat = null;
        if (captura) {
            capturat = tinta;
        }

        Move mutare = new Move(p.getCuloare(), from, to, capturat);
        mutari.add(mutare);

        notifyMoveMade(mutare);

        if (capturat != null) {
            notifyPieceCaptured(capturat);
        }
    }
    public void setCurrentPlayerColor(String c) {
        Colors culoare;
        if("WHITE".equals(c)){
            culoare=Colors.WHITE;
        } else {
            culoare=Colors.BLACK;
        }
        if (jucatori != null && !jucatori.isEmpty()) {
            if (jucatori.get(0).getCuloare() == culoare) {
                this.index = 0;
            } else {
                this.index = 1;
            }
        }
    }
    public Board getBoard(){
        return tabla;
    }
    public void setBoard(List<Piece> pieseIncarcate) {
        this.tabla = new Board();
        this.tabla.initializeEmpty();

        for (Piece p : pieseIncarcate) {
            this.tabla.addPieceManual(p);
        }

        if (jucator1 != null) jucator1.setBoard(this.tabla);
        if (jucator2 != null) jucator2.setBoard(this.tabla);

        leagaJucatori();
    }
    public void setMoves(List<Move> mutari) {
        this.mutari = mutari;
    }
    public void setPlayers(Player p1, Player p2) {
        jucator1 = p1;
        jucator2 = p2;
    }
    public void leagaJucatori() {
        if (this.jucator1!= null) this.jucator1.setTabla(this.tabla);
        if (this.jucator2!= null) this.jucator2.setTabla(this.tabla);
    }
    public void setId(int ID) {
        this.ID = ID;
    }
    public void setPlayers(List<Player> players) {
        this.jucatori = players;
        if (players != null && players.size() >= 2) {
            this.jucator1 = players.get(0);
            this.jucator2 = players.get(1);
        }
    }
}
