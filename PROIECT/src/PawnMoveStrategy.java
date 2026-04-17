package src;

import java.util.ArrayList;
import java.util.List;

public class PawnMoveStrategy implements MoveStrategy{
    @Override
    public List<Position> getPossibleMoves(Board board, Position pozitie){
        char x=pozitie.getX();
        int y=pozitie.getY();
        Piece piesa1, piesa2, piesa;
        Colors culoare=board.getPieceAt(pozitie).getColor();
        List<Position> mutari=new ArrayList<>();
        Position p, p1, p2;
        if(y==2 && culoare==Colors.WHITE){
            p=new Position(x, y+2);
            piesa1=board.getPieceAt(p);
            p2=new Position(x, y+1);
            piesa2=board.getPieceAt(p2);
            if(piesa1==null && piesa2==null){
                mutari.add(p);
            }
        }
        if(y==7 && culoare==Colors.BLACK){
            p=new Position(x, y-2);
            piesa1=board.getPieceAt(p);
            p2=new Position(x, y-1);
            piesa2=board.getPieceAt(p2);
            if(piesa1==null && piesa2==null){
                mutari.add(p);
            }
        }
        if(culoare==Colors.WHITE){
            p=new Position(x, y+1);
            piesa=board.getPieceAt(p);
            if(piesa==null){
                mutari.add(p);
            }
        }
        if(culoare==Colors.BLACK){
            p=new Position(x, y-1);
            piesa=board.getPieceAt(p);
            if(piesa==null){
                mutari.add(p);
            }
        }
        if(culoare==Colors.WHITE){
            if(x<'H'){
                p=new Position((char)(x+1), y+1);
                piesa=board.getPieceAt(p);
                if(piesa!=null && piesa.getColor()!=culoare){
                    mutari.add(p);
                }
            }
            if(x>'A'){
                p=new Position((char)(x-1), y+1);
                piesa=board.getPieceAt(p);
                if(piesa!=null && piesa.getColor()!=culoare){
                    mutari.add(p);
                }
            }
        }
        if(culoare==Colors.BLACK){
            if(x<'H'){
                p=new Position((char)(x+1), y-1);
                piesa=board.getPieceAt(p);
                if(piesa!=null && piesa.getColor()!=culoare){
                    mutari.add(p);
                }
            }
            if(x>'A'){
                p=new Position((char)(x-1), y-1);
                piesa=board.getPieceAt(p);
                if(piesa!=null && piesa.getColor()!=culoare){
                    mutari.add(p);
                }
            }
        }
        return mutari;
    }
}
