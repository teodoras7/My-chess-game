package src;

import java.util.ArrayList;
import java.util.List;

public class BishopMoveStrategy implements MoveStrategy{
    public List<Position> getPossibleMoves(Board board, Position pozitie){
        char x=pozitie.getX();
        int y=pozitie.getY();
        Piece piesa;
        Colors culoare=board.getPieceAt(pozitie).getColor();
        List<Position> mutari=new ArrayList<>();
        Position p;
        char i=(char)(x+1);
        int j=y+1;
        while(i<'I' && j<9){
            p=new Position(i, j);
            piesa=board.getPieceAt(p);
            if(piesa==null){
                mutari.add(p);
            } else {
                if(piesa.getColor()!=culoare){
                    mutari.add(p);
                }
                break;
            }
            i++;
            j++;
        }
        i=(char)(x-1);
        j=y-1;
        while(i>='A' && j>0){
            p=new Position(i, j);
            piesa=board.getPieceAt(p);
            if(piesa==null){
                mutari.add(p);
            } else {
                if(piesa.getColor()!=culoare){
                    mutari.add(p);
                }
                break;
            }
            i--;
            j--;
        }
        i=(char)(x-1);
        j=y+1;
        while(i>='A' && j<9){
            p=new Position(i, j);
            piesa=board.getPieceAt(p);
            if(piesa==null){
                mutari.add(p);
            } else {
                if(piesa.getColor()!=culoare){
                    mutari.add(p);
                }
                break;
            }
            i--;
            j++;
        }
        i=(char)(x+1);
        j=y-1;
        while(i<'I' && j>0){
            p=new Position(i, j);
            piesa=board.getPieceAt(p);
            if(piesa==null){
                mutari.add(p);
            } else {
                if(piesa.getColor()!=culoare){
                    mutari.add(p);
                }
                break;
            }
            i++;
            j--;
        }
        return mutari;
    }
}
