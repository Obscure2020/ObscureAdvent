import java.util.*;

public class IntPoint {
    private static final HexFormat hf = HexFormat.of().withUpperCase();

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

    public String hexStr(){
        return hf.toHexDigits(x) + hf.toHexDigits(y);
    }

    public static String groupHexStr(IntPoint... input){
        ArrayList<String> chunks = new ArrayList<>(input.length);
        for(IntPoint p : input) chunks.add(p.hexStr());
        Collections.sort(chunks);
        StringBuilder sb = new StringBuilder(chunks.size() * 16);
        for(String s : chunks) sb.append(s);
        return sb.toString();
    }
}