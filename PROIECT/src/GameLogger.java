package src;

public class GameLogger implements GameObserver {
    @Override
    public void onMoveMade(Move move) {
        System.out.println("[OBSERVER] Mutare inregistrata:"+move.getPlecare()+"-"+move.getSosire());
    }
    @Override
    public void onPieceCaptured(Piece piece) {
        System.out.println("[OBSERVER] Piesa capturata:"+piece.type()+" "+piece.getColor());
    }
    @Override
    public void onPlayerSwitch(Player currentPlayer) {
        if ("Eu".equals(currentPlayer.getNume())) {
            System.out.println("[OBSERVER] Este randul tau (" + currentPlayer.getCuloare() + ")");
        } else {
            System.out.println("[OBSERVER] Este randul calculatorului...");
        }
    }
}
