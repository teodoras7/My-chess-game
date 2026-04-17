package src;

public class PenaltyStrategy implements ScoreStrategy{
    private int penalizare;
    public PenaltyStrategy(int penalizare) {
        this.penalizare=penalizare;
    }
    @Override
    public int calculScor(int scorVechi, int scorParcurs) {
        if(scorVechi+scorParcurs<penalizare) return 0;
        return scorVechi+scorParcurs-penalizare;
    }
}
