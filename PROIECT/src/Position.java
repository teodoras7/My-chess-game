package src;

public class Position implements Comparable<Position>{
    char x;
    int y;

    public Position(char x, int y){
        this.x=x;
        this.y=y;
    }
    public Position(String pos){ //pentru JSON
        this.x= pos.charAt(0);
        this.y= Character.getNumericValue(pos.charAt(1));
    }
    public char getX(){
        return x;
    }
    public int getY(){
        return y;
    }
    public boolean equals(Object o){
        //ca sa nu mai am eroare la equals
        if (o==null || getClass()!=o.getClass()) return false;

        Position p=(Position) o;
        return x==p.x && y==p.y;
    }
    public String toString(){
        return ""+x+y;
    }
    public int compareTo(Position o){
        if (this.y!=o.y) {
            return Integer.compare(this.y, o.y);
        }
        return Character.compare(this.x, o.x);
    }
}
