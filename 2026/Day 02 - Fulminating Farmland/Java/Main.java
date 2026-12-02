import java.io.BufferedReader;
import java.nio.file.*;
import java.util.HashMap;

class Main{
    final static String world = "roygbv";
    final static int world_len = world.length();

    private static char getWorld(int location){
        return world.charAt(location % world_len);
    }

    private static int totalBudget(HashMap<Character, Integer> budgets){
        int result = 0;
        for(int i : budgets.values()) result += i;
        return result;
    }

    public static void main(String[] args) throws Exception {
        final String program;
        try(BufferedReader read = Files.newBufferedReader(Paths.get("input.txt"))){
            program = read.readLine().strip();
        }
        final int prog_len = program.length();

        int walk_tally = 0;

        for(int prog_count = 0; prog_count < prog_len; prog_count++){
            char prog_step = program.charAt(prog_count);
            for(int i=1; i<=world_len; i++){
                if(getWorld(walk_tally + i) == prog_step){
                    walk_tally += i;
                    break;
                }
            }
        }

        System.out.println("Part #1 - " + walk_tally);

        walk_tally = 0;
        final HashMap<Character, Integer> budgets = new HashMap<>();

        for(int prog_count = 0; prog_count < prog_len; prog_count++){
            char prog_step = program.charAt(prog_count);
            int prev_total = budgets.getOrDefault(prog_step, 0);
            budgets.put(prog_step, prev_total + 1);
        }

        while(totalBudget(budgets) > 0){
            for(int i=world_len; i>=1; i--){
                char world_cell = getWorld(walk_tally + i);
                int budget = budgets.getOrDefault(world_cell, 0);
                if(budget > 0){
                    walk_tally += i;
                    budgets.put(world_cell, budget - 1);
                    break;
                }
            }
        }

        System.out.println("Part #2 - " + walk_tally);
    }
}