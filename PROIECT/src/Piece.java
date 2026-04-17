package src;

public abstract class Piece implements ChessPiece{
    Colors culoare;
    Position pozitie;
    MoveStrategy strategie;
    public Piece(Colors culoare, Position pozitie){
        this.culoare=culoare;
        this.pozitie=pozitie;
    }
    public Colors getColor(){
        return culoare;
    }
    public Position getPosition(){
        return pozitie;
    }
    public void setPosition(Position position){
        pozitie=position;
    }
}
