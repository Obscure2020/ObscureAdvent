import java.io.*;
import java.util.*;
import java.util.stream.IntStream;
import java.nio.file.*;

class Main{
    private static final int one_coord_x = 47;
    private static final int one_coord_y = 30;

    private static final int two_coord_x = 29;
    private static final int two_coord_y = 59;

    private static final int three_coord_x = 56;
    private static final int three_coord_y = 35;

    private static final int one_two_dist_x = two_coord_x - one_coord_x;
    private static final int one_three_dist_x = three_coord_x - one_coord_x;
    private static final int two_three_dist_x = three_coord_x - two_coord_x;

    private static final int one_two_dist_y = two_coord_y - one_coord_y;
    private static final int one_three_dist_y = three_coord_y - one_coord_y;
    private static final int two_three_dist_y = three_coord_y - two_coord_y;

    private static final int coord_target_id = 2026;

    private static BitGrid readFile(Path file) throws IOException {
        String[] lines = Files.lines(file).map(String::strip).filter(s -> !s.isBlank()).toList().toArray(new String[0]);
        final int size = Arrays.stream(lines).mapToInt(s -> Integer.parseInt(s.substring(0, s.indexOf('-')))).max().getAsInt() + 1;
        BitGrid result = new BitGrid(size, size);

        for(String l : lines){
            final int mark = l.indexOf('-');
            final int cur = Integer.parseInt(l.substring(0, mark));
            final int[] dest = Arrays.stream(l.substring(mark + 1).split(",")).mapToInt(Integer::parseInt).toArray();
            for(int d : dest){
                result.setBit(cur, d, true);
                result.setBit(d, cur, true);
            }
        }

        return result;
    }

    private static int[] shortestPath(final int begin, final int end, BitGrid linkMap){
        final int size = linkMap.width;
        final int[] parents = new int[size];
        Arrays.fill(parents, -1);
        parents[begin] = begin;

        ArrayList<Integer> currentRound = new ArrayList<>();
        currentRound.add(begin);
        ArrayList<Integer> nextRound = new ArrayList<>();
        while(parents[end] < 0){
            for(int cur : currentRound){
                for(int x=0; x<size; x++){
                    if(linkMap.getBit(x, cur) && (parents[x] < 0)){
                        parents[x] = cur;
                        nextRound.add(x);
                    }
                }
            }
            currentRound.clear();
            currentRound.addAll(nextRound);
            nextRound.clear();
        }

        int step = end;
        nextRound.add(step);
        while(step != begin){
            step = parents[step];
            nextRound.add(step);
        }
        Collections.reverse(nextRound);

        return nextRound.stream().mapToInt(i -> i).toArray();
    }

    private static int[] edgeGradient(final int[] edge, final BitGrid linkMap){
        final int size = linkMap.width;
        final int[] results = new int[size];
        Arrays.fill(results, -1);
        ArrayList<Integer> currentRound = new ArrayList<>();
        for(int i : edge){
            results[i] = 0;
            currentRound.add(i);
        }
        ArrayList<Integer> nextRound = new ArrayList<>();
        while(!currentRound.isEmpty()){
            for(int cur : currentRound){
                for(int x=0; x<size; x++){
                    if(linkMap.getBit(x, cur) && (results[x] < 0)){
                        results[x] = results[cur] + 1;
                        nextRound.add(x);
                    }
                }
            }
            currentRound.clear();
            currentRound.addAll(nextRound);
            nextRound.clear();
        }
        return results;
    }

    private static boolean checkOrientationValidity(final int[] left_edge_gradient, final int[] top_edge_gradient){
        final int guess_one_coord_x = left_edge_gradient[1];
        final int guess_one_coord_y = top_edge_gradient[1];

        final int guess_two_coord_x = left_edge_gradient[2];
        final int guess_two_coord_y = top_edge_gradient[2];

        final int guess_three_coord_x = left_edge_gradient[3];
        final int guess_three_coord_y = top_edge_gradient[3];

        return (guess_two_coord_x - guess_one_coord_x == one_two_dist_x)
            && (guess_three_coord_x - guess_one_coord_x == one_three_dist_x)
            && (guess_three_coord_x - guess_two_coord_x == two_three_dist_x)
            && (guess_two_coord_y - guess_one_coord_y == one_two_dist_y)
            && (guess_three_coord_y - guess_one_coord_y == one_three_dist_y)
            && (guess_three_coord_y - guess_two_coord_y == two_three_dist_y);
    }

    public static void main(String[] args) throws Exception {
        final BitGrid linkMap = readFile(Paths.get("input.txt"));
        final int size = linkMap.width;

        final int[] corner_ids = IntStream.range(0, size).filter(i -> {
            int count = 0;
            for(int x=0; x<size; x++){
                if(linkMap.getBit(x, i)) count++;
            }
            return count == 2;
        }).sorted().toArray();

        final int corner_a = corner_ids[0];

        final ArrayList<int[]> corner_paths = new ArrayList<>(3);
        corner_paths.add(shortestPath(corner_a, corner_ids[1], linkMap));
        corner_paths.add(shortestPath(corner_a, corner_ids[2], linkMap));
        corner_paths.add(shortestPath(corner_a, corner_ids[3], linkMap));
        Collections.sort(corner_paths, Comparator.comparingInt(arr -> arr.length));

        assert corner_paths.get(0).length == corner_paths.get(1).length;
        assert corner_paths.get(0).length < corner_paths.get(2).length;
        assert (corner_paths.get(0).length & 1) == 1;

        final int corner_b = corner_paths.get(0)[corner_paths.get(0).length - 1];
        final int corner_c = corner_paths.get(1)[corner_paths.get(1).length - 1];
        final int corner_d = corner_paths.get(2)[corner_paths.get(2).length - 1];

        final int[] path_c_d = shortestPath(corner_c, corner_d, linkMap);
        assert path_c_d.length == corner_paths.get(0).length;

        final int mid_a_b = corner_paths.get(0)[corner_paths.get(0).length / 2];
        final int mid_c_d = path_c_d[path_c_d.length / 2];

        final int[] path_center = shortestPath(mid_a_b, mid_c_d, linkMap);
        final int center = path_center[path_center.length / 2];
        System.out.println("Part #1 - " + center);

        final int[][] proposals = new int[][]{
            {corner_a, corner_b, corner_c},
            {corner_c, corner_a, corner_d},
            {corner_d, corner_c, corner_b},
            {corner_b, corner_d, corner_a},
            {corner_b, corner_a, corner_d},
            {corner_d, corner_b, corner_c},
            {corner_c, corner_d, corner_a},
            {corner_a, corner_c, corner_b},
        };

        HashMap<IntPair, int[]> gradientCache = new HashMap<>();

        for(int[] row : proposals){
            final int guess_alpha = row[0];
            final int guess_beta = row[1];
            final int guess_gamma = row[2];

            IntPair top_edge_basis = new IntPair(guess_alpha, guess_beta);
            int[] top_edge_gradient = gradientCache.get(top_edge_basis);
            if(top_edge_gradient == null){
                top_edge_gradient = edgeGradient(shortestPath(top_edge_basis.one, top_edge_basis.two, linkMap), linkMap);
                gradientCache.put(top_edge_basis, top_edge_gradient);
            }

            IntPair left_edge_basis = new IntPair(guess_alpha, guess_gamma);
            int[] left_edge_gradient = gradientCache.get(left_edge_basis);
            if(left_edge_gradient == null){
                left_edge_gradient = edgeGradient(shortestPath(left_edge_basis.one, left_edge_basis.two, linkMap), linkMap);
                gradientCache.put(left_edge_basis, left_edge_gradient);
            }

            if(checkOrientationValidity(left_edge_gradient, top_edge_gradient)){
                final int target_x = (one_coord_x - left_edge_gradient[1]) + left_edge_gradient[coord_target_id];
                final int target_y = (one_coord_y - top_edge_gradient[1]) + top_edge_gradient[coord_target_id];
                System.out.println("Part #2 - " + target_x + "," + target_y);
                return;
            }
        }

        throw new AssertionError("Somehow, no valid orientation was found for Part #2.");
    }
}