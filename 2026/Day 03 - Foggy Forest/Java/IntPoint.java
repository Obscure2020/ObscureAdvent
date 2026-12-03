public class IntPoint implements Comparable<IntPoint> {
    public final int x;
    public final int y;

    public IntPoint(int x, int y){
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean equals(Object other){
        if(other instanceof IntPoint other_point){
            return (x == other_point.x) && (y == other_point.y);
        }
        return false;
    }

    @Override
    public int hashCode(){
        return 31 * x + y;
    }

    public int compareTo(IntPoint other){
        int score = y - other.y;
        if(score == 0) score = x - other.x;
        return score;
    }
}