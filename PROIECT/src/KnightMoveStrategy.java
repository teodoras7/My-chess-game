package src;

import java.util.ArrayList;
import java.util.List;

public class KnightMoveStrategy implements MoveStrategy{
    public List<Position> getPossibleMoves(Board board, Position pozitie){
        char x=pozitie.getX();
        int y=pozitie.getY();
        Piece piesa;
        Colors culoare=board.getPieceAt(pozitie).getColor();
        List<Position> mutari=new ArrayList<>();
        Position p;
        if(x!='A'){
            if(y>1 && x!='B'){
                p=new Position((char)(x-2), y-1);
                piesa=board.getPieceAt(p);
                if(piesa==null || piesa.getColor()!=culoare){
                    mutari.add(p);
                }
            }
            if (y>2){
                p=new Position((char)(x-1), y-2);
                piesa=board.getPieceAt(p);
                if(piesa==null || piesa.getColor()!=culoare){
                    mutari.add(p);
                }
            }
            if(y<7){
                p=new Position((char)(x-1), y+2);
                piesa=board.getPieceAt(p);
                if(piesa==null || piesa.getColor()!=culoare){
                    mutari.add(p);
                }
            }
            if(y<8 && x!='B'){
                p=new Position((char)(x-2), y+1);
                piesa=board.getPieceAt(p);
                if(piesa==null || piesa.getColor()!=culoare){
                    mutari.add(p);
                }
            }
        }
        if(x!='H'){
            if(y>1 && x!='G'){
                p=new Position((char)(x+2), y-1);
                piesa=board.getPieceAt(p);
                if(piesa==null || piesa.getColor()!=culoare){
                    mutari.add(p);
                }
            }
            if(y>2){
                p=new Position((char)(x+1), y-2);
                piesa=board.getPieceAt(p);
                if(piesa==null || piesa.getColor()!=culoare){
                    mutari.add(p);
                }
            }
            if(y<7){
                p=new Position((char)(x+1), y+2);
                piesa=board.getPieceAt(p);
                if(piesa==null || piesa.getColor()!=culoare){
                    mutari.add(p);
                }
            }
            if(y<8 && x!='G'){
                p=new Position((char)(x+2), y+1);
                piesa=board.getPieceAt(p);
                if(piesa==null || piesa.getColor()!=culoare){
                    mutari.add(p);
                }
            }

        }
        return mutari;
    }
}
