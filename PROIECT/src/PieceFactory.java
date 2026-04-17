package src;

public class PieceFactory {
    public static Piece createPiece(String tip, Colors culoare, Position pozitie) {
        if (tip==null) {
            return null;
        }
        switch (tip) {
            case "P":
                return new Pawn(culoare, pozitie);
            case "R":
                return new Rook(culoare, pozitie);
            case "N":
                return new Knight(culoare, pozitie);
            case "B":
                return new Bishop(culoare, pozitie);
            case "Q":
                return new Queen(culoare, pozitie);
            case "K":
                return new King(culoare, pozitie);
            default:
                throw new IllegalArgumentException("Tip de piesă necunoscut: " + tip);
        }
    }
}
