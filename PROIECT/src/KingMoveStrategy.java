package src;

import java.util.ArrayList;
import java.util.List;

public class KingMoveStrategy implements MoveStrategy{
    public List<Position> getPossibleMoves(Board board, Position pozitie){
        char x=pozitie.getX();
        int y=pozitie.getY();
        Piece piesa;
        Colors culoare=board.getPieceAt(pozitie).getColor();
        List<Position> mutari=new ArrayList<>();
        Position p;
        if(x!='A'){
            if(y>1){
                p=new Position((char)(x-1), y-1);
                piesa=board.getPieceAt(p);
                if((piesa==null || piesa.getColor()!=culoare) && adversar(board, p, culoare)){
                    mutari.add(p);
                }
            }
            p=new Position((char)(x-1), y);
            piesa=board.getPieceAt(p);
            if((piesa==null || piesa.getColor()!=culoare) && adversar(board, p, culoare)){
                mutari.add(p);
            }
            if(y<8){
                p=new Position((char)(x-1), y+1);
                piesa=board.getPieceAt(p);
                if((piesa==null || piesa.getColor()!=culoare) && adversar(board, p, culoare)){
                    mutari.add(p);
                }
            }
        }
        if(x!='H'){
            if(y>1){
                p=new Position((char)(x+1), y-1);
                piesa=board.getPieceAt(p);
                if((piesa==null || piesa.getColor()!=culoare) && adversar(board, p, culoare)){
                    mutari.add(p);
                }
            }
            p=new Position((char)(x+1), y);
            piesa=board.getPieceAt(p);
            if((piesa==null || piesa.getColor()!=culoare) && adversar(board, p, culoare)){
                mutari.add(p);
            }
            if(y<8){
                p=new Position((char)(x+1), y+1);
                piesa=board.getPieceAt(p);
                if((piesa==null || piesa.getColor()!=culoare) && adversar(board, p, culoare)){
                    mutari.add(p);
                }
            }
        }
        if(y>1){
            p=new Position(x, y-1);
            piesa=board.getPieceAt(p);
            if((piesa==null || piesa.getColor()!=culoare) && adversar(board, p, culoare)){
                mutari.add(p);
            }
        }
        if(y<8){
            p=new Position(x, y+1);
            piesa=board.getPieceAt(p);
            if((piesa==null || piesa.getColor()!=culoare) && adversar(board, p, culoare)){
                mutari.add(p);
            }
        }
        return mutari;
    }
    public boolean adversar(Board board, Position p, Colors culoare){
        char x=p.getX();
        int y=p.getY();
        Piece piesa;
        Position pozitie;
        if(x!='A'){
            if(y>1){
                pozitie=new Position((char)(x-1), y-1);
                piesa=board.getPieceAt(pozitie);
                if (piesa!=null && piesa instanceof King && piesa.getColor()!=culoare){
                    return false;
                }
            }
            pozitie=new Position((char)(x-1), y);
            piesa=board.getPieceAt(pozitie);
            if (piesa!=null && piesa instanceof King && piesa.getColor()!=culoare){
                return false;
            }
            if(y<8){
                pozitie=new Position((char)(x-1), y+1);
                piesa=board.getPieceAt(pozitie);
                if (piesa!=null && piesa instanceof King && piesa.getColor()!=culoare){
                    return false;
                }
            }
        }
        if(x!='H'){
            if(y>1){
                pozitie=new Position((char)(x+1), y-1);
                piesa=board.getPieceAt(pozitie);
                if (piesa!=null && piesa instanceof King && piesa.getColor()!=culoare){
                    return false;
                }
            }
            pozitie=new Position((char)(x+1), y);
            piesa=board.getPieceAt(pozitie);
            if (piesa!=null && piesa instanceof King && piesa.getColor()!=culoare){
                return false;
            }
            if(y<8){
                pozitie=new Position((char)(x+1), y+1);
                piesa=board.getPieceAt(pozitie);
                if (piesa!=null && piesa instanceof King && piesa.getColor()!=culoare){
                    return false;
                }
            }
        }
        if(y>1){
            pozitie=new Position(x, y-1);
            piesa=board.getPieceAt(pozitie);
            if (piesa!=null && piesa instanceof King && piesa.getColor()!=culoare){
                return false;
            }
        }
        if(y<8){
            pozitie=new Position(x, y+1);
            piesa=board.getPieceAt(pozitie);
            if (piesa!=null && piesa instanceof King && piesa.getColor()!=culoare){
                return false;
            }
        }
        for (char i='A'; i<'I'; i++){
            for (int j=1; j<9; j++){
                pozitie=new Position(i, j);
                piesa=board.getPieceAt(pozitie);
                if (piesa!= null && piesa.getColor()!=culoare){
                    if (piesa instanceof King) {
                        continue;
                    }
                    if (piesa.checkForCheck(board, p)){
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
