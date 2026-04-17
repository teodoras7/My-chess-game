package src;

import java.util.ArrayList;
import java.util.List;

public class King extends Piece{
    public King(Colors culoare, Position pozitie){
        super(culoare, pozitie);
        this.strategie=new KingMoveStrategy();
    }
    @Override
    public List<Position> getPossibleMoves(Board board){
        return strategie.getPossibleMoves(board, this.pozitie);
    }
    @Override
    public boolean checkForCheck(Board board, Position kingPosition){
        //regele nu poate sa dea sah
        return false;
    }
    @Override
    public char type(){
        return 'K';
    }
}
