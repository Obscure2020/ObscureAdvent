import java.io.*;
import java.util.*;
import java.nio.file.*;
import java.util.regex.Pattern;

class Main {
    private static final Pattern pat_num = Pattern.compile("\\d+");
    private static final Pattern pat_mult = Pattern.compile("\\*\\d+");
    private static final Pattern pat_div = Pattern.compile("/\\d+");
    private static final Pattern pat_replace = Pattern.compile("\\d+->\\d+");

    private static String[] readFile(Path file) throws IOException {
        final String line;
        try(BufferedReader read = Files.newBufferedReader(file)){
            line = read.readLine().strip();
        }
        ArrayList<String> results = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        for(int i=0; i<line.length(); i++){
            final char c = line.charAt(i);
            switch(c){
                case '[' -> sb.setLength(0);
                case ']' -> results.add(sb.toString());
                default -> sb.append(c);
            }
        }
        return results.toArray(new String[0]);
    }

    private static void normalize(StringBuilder sb){
        if(sb.length() > 0){
            if(Long.parseLong(sb.toString()) == 0L){
                sb.setLength(0);
            }
        }
    }

    private static void applyButton(String command, StringBuilder sb){
        final int cur_len = sb.length();

        if(command.equals("bksp")){
            if(cur_len > 0){
                sb.setLength(cur_len - 1);
            }
            normalize(sb);
            return;
        }

        if(command.equals("oct")){
            if(cur_len > 0){
                String octal = Long.toOctalString(Long.parseLong(sb.toString()));
                sb.setLength(0);
                sb.append(octal);
            }
            normalize(sb);
            return;
        }

        if(pat_num.matcher(command).matches()){
            if(Long.parseLong(command) == 0L){
                if(cur_len > 0) sb.append(command);
            } else {
                sb.append(command);
            }
            normalize(sb);
            return;
        }

        if(pat_mult.matcher(command).matches()){
            if(cur_len > 0){
                long cur = Long.parseLong(sb.toString());
                long mult = Long.parseLong(command.substring(1));
                sb.setLength(0);
                sb.append(cur * mult);
            }
            normalize(sb);
            return;
        }

        if(pat_div.matcher(command).matches()){
            if(cur_len > 0){
                long cur = Long.parseLong(sb.toString());
                long div = Long.parseLong(command.substring(1));
                sb.setLength(0);
                sb.append(cur / div);
            }
            normalize(sb);
            return;
        }

        if(pat_replace.matcher(command).matches()){
            String old = (cur_len > 0) ? sb.toString() : "0";
            String[] pieces = command.split("->");
            String result = old.replace(pieces[0], pieces[1]);
            sb.setLength(0);
            sb.append(result);
            normalize(sb);
            return;
        }

        throw new AssertionError("An unexpected invalid button with a value of [" + command + "] appeared.");
    }

    public static void main(String[] args) throws Exception {
        final String[] buttons = readFile(Paths.get("input.txt"));

        HashSet<Long> results = new HashSet<>();
        results.add(0L);
        StringBuilder sb = new StringBuilder();
        //One button
        for(int a=0; a<buttons.length; a++){
            sb.setLength(0);
            applyButton(buttons[a], sb);
            if(sb.length() > 0){
                results.add(Long.parseLong(sb.toString()));
            }
        }
        //Two buttons
        for(int a=0; a<buttons.length; a++){
            for(int b=0; b<buttons.length; b++){
                sb.setLength(0);
                applyButton(buttons[a], sb);
                applyButton(buttons[b], sb);
                if(sb.length() > 0){
                    results.add(Long.parseLong(sb.toString()));
                }
            }
        }
        //Three buttons
        for(int a=0; a<buttons.length; a++){
            for(int b=0; b<buttons.length; b++){
                for(int c=0; c<buttons.length; c++){
                    sb.setLength(0);
                    applyButton(buttons[a], sb);
                    applyButton(buttons[b], sb);
                    applyButton(buttons[c], sb);
                    if(sb.length() > 0){
                        results.add(Long.parseLong(sb.toString()));
                    }
                }
            }
        }
        System.out.println("Part #1 - " + results.stream().mapToLong(l -> l).sum());

        results.clear();
        results.add(0L);
        HashSet<Long> next_round = new HashSet<>();
        for(int i=0; i<buttons.length; i++){
            sb.setLength(0);
            applyButton(buttons[i], sb);
            if((sb.length() > 0) && (sb.length() <= 4)){
                long val = Long.parseLong(sb.toString());
                if(results.add(val)){
                    next_round.add(val);
                }
            }
        }
        HashSet<Long> cur_round = new HashSet<>();
        while(!next_round.isEmpty()){
            cur_round.clear();
            cur_round.addAll(next_round);
            next_round.clear();
            for(Long l : cur_round){
                for(int i=0; i<buttons.length; i++){
                    sb.setLength(0);
                    sb.append(l);
                    applyButton(buttons[i], sb);
                    if((sb.length() > 0) && (sb.length() <= 4)){
                        long val = Long.parseLong(sb.toString());
                        if(results.add(val)){
                            next_round.add(val);
                        }
                    }
                }
            }
        }
        System.out.println("Part #2 - " + results.stream().mapToLong(l -> l).sum());
    }
}