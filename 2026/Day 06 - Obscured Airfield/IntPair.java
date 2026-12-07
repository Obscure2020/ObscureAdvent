public class IntPair {
    public final int one;
    public final int two;

    public IntPair(int one, int two){
        this.one = Math.min(one, two);
        this.two = Math.max(one, two);
    }

    public boolean equals(Object other){
        if(other instanceof IntPair other_point){
            return (one == other_point.one) && (two == other_point.two);
        }
        return false;
    }

    @Override
    public int hashCode(){
        return 31 * one + two;
    }
}