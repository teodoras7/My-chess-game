package src;

import java.util.ArrayList;
import java.util.List;

public class RookMoveStrategy implements MoveStrategy{
    public List<Position> getPossibleMoves(Board board, Position pozitie){
        char x=pozitie.getX();
        int y=pozitie.getY();
        Piece piesa;
        Colors culoare=board.getPieceAt(pozitie).getColor();
        List<Position> mutari=new ArrayList<>();
        Position p;
        for(int i=y+1; i<9;i++){
            p=new Position(x, i);
            piesa=board.getPieceAt(p);
            if(piesa==null){
                mutari.add(p);
            } else {
                if(piesa.getColor()!=culoare){
                    mutari.add(p);
                }
                break;
            }
        }
        for(int i=y-1; i>0;i--){
            p=new Position(x, i);
            piesa=board.getPieceAt(p);
            if(piesa==null){
                mutari.add(p);
            } else {
                if(piesa.getColor()!=culoare){
                    mutari.add(p);
                }
                break;
            }
        }
        for(char i=(char)(x+1); i<'I'; i++){
            p=new Position(i, y);
            piesa=board.getPieceAt(p);
            if(piesa==null){
                mutari.add(p);
            } else {
                if(piesa.getColor()!=culoare){
                    mutari.add(p);
                }
                break;
            }
        }
        for(char i=(char)(x-1); i>='A'; i--){
            p=new Position(i, y);
            piesa=board.getPieceAt(p);
            if(piesa==null){
                mutari.add(p);
            } else {
                if(piesa.getColor()!=culoare){
                    mutari.add(p);
                }
                break;
            }
        }
        return mutari;
    }
}
