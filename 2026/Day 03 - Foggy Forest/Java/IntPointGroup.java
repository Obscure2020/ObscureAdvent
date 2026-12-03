import java.util.Arrays;

public class IntPointGroup {
    private final IntPoint[] points;
    private final int hash;

    public IntPointGroup(IntPoint... points){
        this.points = points;
        Arrays.sort(this.points);

        int work = 1;
        for(IntPoint p : this.points){
            work = 31 * work + p.x;
            work = 31 * work + p.y;
        }
        hash = work;
    }

    @Override
    public boolean equals(Object other){
        if(other instanceof IntPointGroup other_group){
            return Arrays.equals(points, other_group.points);
        }
        return false;
    }

    @Override
    public int hashCode(){
        return hash;
    }
}