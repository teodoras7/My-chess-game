package src;

public class RewardStrategy implements ScoreStrategy{
    int bonus;
    public RewardStrategy(int bonus){
        this.bonus=bonus;
    }
    @Override
    public int calculScor(int scorVechi, int scorParcurs) {
        return scorVechi+scorParcurs+bonus;
    }
}
