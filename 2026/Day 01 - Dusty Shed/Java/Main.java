import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;

class Main{
    private static int[] readFile(Path target) throws IOException {
        return Files.lines(target).filter(s -> !s.isBlank()).mapToInt(s -> Integer.parseInt(s.strip())).toArray();
    }

    private static HashMap<Integer, Integer> getFrequencies(int[] input){
        HashMap<Integer, Integer> result = new HashMap<>();
        for(int i : input){
            int prev = result.getOrDefault(i, 0);
            result.put(i, prev + 1);
        }
        return result;
    }

    private static int getKeyWithMaxValue(HashMap<Integer, Integer> input){
        int max_key = -1;
        int max_val = 0;
        for(HashMap.Entry<Integer, Integer> e : input.entrySet()){
            final int key = e.getKey();
            final int val = e.getValue();
            if(val > max_val){
                max_val = val;
                max_key = key;
            }
        }
        return max_key;
    }

    private static int getKeyWithMinValue(HashMap<Integer, Integer> input){
        int min_key = -1;
        int min_val = Integer.MAX_VALUE;
        for(HashMap.Entry<Integer, Integer> e : input.entrySet()){
            final int key = e.getKey();
            final int val = e.getValue();
            if(val < min_val){
                min_val = val;
                min_key = key;
            }
        }
        return min_key;
    }

    public static void main(String[] args) throws Exception {
        final int[] input = readFile(Paths.get("input.txt"));

        int result = 1;
        HashMap<Integer, Integer> freq = getFrequencies(input);
        for(int i=0; i<3; i++){
            final int key = getKeyWithMaxValue(freq);
            result *= key;
            freq.remove(key);
        }
        System.out.println("Part #1 - " + result);

        result = 1;
        if(freq.size() < 3) freq = getFrequencies(input);
        for(int i=0; i<3; i++){
            final int key = getKeyWithMinValue(freq);
            result *= key;
            freq.remove(key);
        }
        System.out.println("Part #2 - " + result);
    }
}