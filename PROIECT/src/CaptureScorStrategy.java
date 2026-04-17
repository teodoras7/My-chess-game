package src;

public class CaptureScorStrategy implements CaptureStrategy{
    @Override
    public int calculScor(Piece piesa) {
        if (piesa==null) return 0;
        switch (piesa.type()) {
            case 'Q': return 90;
            case 'R': return 50;
            case 'B': return 30;
            case 'N': return 30;
            case 'P': return 10;
            default: return 0;
        }
    }
}
