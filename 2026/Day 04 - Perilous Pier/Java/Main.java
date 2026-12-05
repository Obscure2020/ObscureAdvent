import java.io.*;
import java.util.*;
import java.nio.file.*;

class Main {
    private static String[] readFile(Path file) throws IOException {
        return Files.lines(file).map(String::strip).filter(s -> !s.isBlank()).toList().toArray(new String[0]);
    }

    private static int process(String input){
        final int len = input.length();
        final HashSet<Character> vocab = new HashSet<>();

        for(int i=0; i<len; i++){
            final char c = input.charAt(i);
            if(c != '?'){
                vocab.add(c);
                if(vocab.size() > 1) break;
            }
        }
        if(vocab.size() <= 1) return 1;

        outer: for(int chunk_size = 2; chunk_size<len; chunk_size++){
            //chunk_size could also be considered the number of "strips"
            for(int strip_index = 0; strip_index < chunk_size; strip_index++){
                vocab.clear();
                for(int i=strip_index; i<len; i+=chunk_size){
                    final char c = input.charAt(i);
                    if(c != '?'){
                        vocab.add(c);
                        if(vocab.size() > 1) continue outer;
                    }
                }
            }
            return chunk_size;
        }

        return len;
    }

    public static void main(String[] args) throws Exception {
        final String[] lines = readFile(Paths.get("input.txt"));

        int result = 0;
        for(String l : lines) result += process(l);
        System.out.println("Part #1 - " + result);

        System.out.println("Part #2 - " + process(String.join("", lines)));
    }
}