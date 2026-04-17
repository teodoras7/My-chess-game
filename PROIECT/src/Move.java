package src;

public class Move {
    private Colors culoare;
    private Position plecare, sosire;
    private Piece capturat;

    public Position getPlecare() {
        return plecare;
    }

    public Position getSosire() {
        return sosire;
    }

    public Move(Colors culoare, Position plecare, Position sosire, Piece capturat){
        this.culoare=culoare;
        this.plecare=plecare;
        this.sosire=sosire;
        this.capturat=capturat;
    }
    public Move(String culoare, String from, String to){ //pentru JSON
        if ("WHITE".equalsIgnoreCase(culoare)){
            this.culoare=Colors.WHITE;
        } else {
            this.culoare=Colors.BLACK;
        }
        this.plecare=new Position(from);
        this.sosire=new Position(to);
        this.capturat=null;
    }
}
