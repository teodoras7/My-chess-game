package src;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

public class Player{

    private CaptureStrategy strategie;

    String nume;
    private Colors culoare;
    private List<Piece> capturate;
    private TreeSet<ChessPair<Position, Piece> > piese;
    private int scor;
    private Board tabla;

    public String getNume() {
        return this.nume;
    }

    public Colors getColors(){
        return culoare;
    }
    public void setBoard(Board board){
        this.tabla = board;
    }
    public Player(String nume, Colors culoare){
        this.nume=nume;
        this.culoare=culoare;
        this.capturate=new ArrayList<>();
        this.piese=new TreeSet<>();
        this.scor= 0;

        this.strategie=new CaptureScorStrategy();

    }
    public Player(String nume, String c){ //pentru JSON
        this.nume=nume;
        if ("WHITE".equals(c)){
            this.culoare=Colors.WHITE;
        } else {
            this.culoare=Colors.BLACK;
        }
        this.capturate=new ArrayList<>();
        this.piese=new TreeSet<>();
        this.scor=0;

        this.strategie = new CaptureScorStrategy();

    }
    public Colors getCuloare(){
        return culoare;
    }
    public void makeMove(Position from, Position to, Board board, boolean computer) throws InvalidMoveException{
        Piece piesa1= board.getPieceAt(from);
        if (piesa1==null){
            throw new InvalidMoveException("Nu exista piesa la" + from);
        }
        if (piesa1.getColor()!=this.culoare){
            throw new InvalidMoveException("Nu poti muta piesa adversarului!");
        }
        Piece piesa2=board.getPieceAt(to);
        boolean capturare=false;
        if (piesa2!=null && piesa2.getColor()!=this.culoare){
            capturare=true;
        }
        board.movePiece(from, to, computer);
        if(capturare){
            this.capturate.add(piesa2);

            this.scor+=strategie.calculScor(piesa2);

        }
    }
    public List<Piece> getCapturedPieces(){
        return capturate;
    }
    public List<ChessPair<Position, Piece>> getOwnedPieces(){
        piese.clear();
        for (ChessPair<Position, Piece> pereche : tabla.getPiese()){
            Piece piesa=pereche.getV();
            if (piesa.getColor() == this.culoare) {
                piese.add(pereche);
            }
        }
        return new ArrayList<>(this.piese);
    }
    public int getPoints(){
        return scor;
    }
    public void setPoints(int points){
        scor=points;
    }
    public void setTabla(Board tabla) {
        this.tabla = tabla;
    }
}
