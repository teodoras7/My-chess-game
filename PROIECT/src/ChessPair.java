package src;

public class ChessPair<K extends Position, V> implements Comparable<ChessPair<K, V>>{
    private K cheie;
    private V valoare;

    public ChessPair(K cheie, V valoare){
        this.cheie=cheie;
        this.valoare=valoare;
    }
    public K getK(){
        return cheie;
    }
    public void setK(K cheie){
        this.cheie=cheie;
    }
    public V getV(){
        return valoare;
    }
    public void setV(V valoare){
        this.valoare=valoare;
    }
    public String toString(){
        return cheie+": "+valoare;
    }
    public int compareTo(ChessPair<K, V> o) {
        return this.cheie.compareTo(o.cheie);
    }
}
