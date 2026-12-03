import java.io.*;
import java.util.*;
import java.nio.file.*;

class Main {
    private static HashSet<IntPoint> readFile(Path file) throws IOException {
        String[] lines = Files.lines(file).map(String::strip).filter(s -> !s.isBlank()).toList().toArray(new String[0]);
        HashSet<IntPoint> result = new LinkedHashSet<>();
        for(int y=0; y<lines.length; y++){
            for(int x=0; x<lines[y].length(); x++){
                if(lines[y].charAt(x) == '#'){
                    result.add(new IntPoint(x, y));
                }
            }
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        final HashSet<IntPoint> world = readFile(Paths.get("input.txt"));
        final HashSet<IntPointGroup> found_aligned_squares = new HashSet<>();
        final HashSet<IntPointGroup> found_squares = new HashSet<>();

        for(IntPoint one : world){
            for(IntPoint two : world){
                if(one.equals(two)) continue;
                final int x_dist = two.x - one.x;
                final int y_dist = two.y - one.y;
                IntPoint three = new IntPoint(one.x - y_dist, one.y + x_dist);
                IntPoint four = new IntPoint(three.x + x_dist, three.y + y_dist);
                if(world.contains(three) && world.contains(four)){
                    IntPointGroup group = new IntPointGroup(one, two, three, four);
                    found_squares.add(group);
                    if((x_dist == 0) || (y_dist == 0)) found_aligned_squares.add(group);
                }
            }
        }

        System.out.println("Part #1 - " + found_aligned_squares.size());
        System.out.println("Part #2 - " + found_squares.size());
    }
}