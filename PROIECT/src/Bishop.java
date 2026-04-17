package src;

import java.util.ArrayList;
import java.util.List;

public class Bishop extends Piece{
    public Bishop(Colors culoare, Position pozitie){
        super(culoare, pozitie);
        this.strategie=new BishopMoveStrategy();
    }
    @Override
    public List<Position> getPossibleMoves(Board board){
        return strategie.getPossibleMoves(board, this.pozitie);
    }
    @Override
    public boolean checkForCheck(Board board, Position kingPosition){
        List<Position> mutari=getPossibleMoves(board);
        for (Position pozitii : mutari){
            if (pozitii.equals(kingPosition)){
                return true;
            }
        }
        return false;
    }
    @Override
    public char type(){
        return 'B';
    }
}
