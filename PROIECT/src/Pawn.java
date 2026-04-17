package src;

import java.util.ArrayList;
import java.util.List;

public class Pawn extends Piece{
    public Pawn(Colors culoare, Position pozitie) {
        super(culoare, pozitie);
        this.strategie=new PawnMoveStrategy();
    }
    @Override
    public List<Position> getPossibleMoves(Board board){
        return strategie.getPossibleMoves(board, this.pozitie);
    }
    @Override
    public boolean checkForCheck(Board board, Position kingPosition){
        char x=pozitie.getX();
        int y=pozitie.getY();
        Position p;
        if(this.culoare==Colors.BLACK){
            if(x<'H'){
                p=new Position((char)(x+1), y-1);
                if(p.equals(kingPosition)){
                    return true;
                }
            }
            if(x>'A'){
                p=new Position((char)(x-1), y-1);
                if(p.equals(kingPosition)){
                    return true;
                }
            }
        }
        if(this.culoare==Colors.WHITE){
            if(x<'H'){
                p=new Position((char)(x+1), y+1);
                if(p.equals(kingPosition)){
                    return true;
                }
            }
            if(x>'A'){
                p=new Position((char)(x-1), y+1);
                if(p.equals(kingPosition)){
                    return true;
                }
            }
        }
        return false;
    }
    @Override
    public char type(){
        return 'P';
    }
}
