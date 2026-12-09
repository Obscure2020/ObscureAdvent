import java.nio.file.*;
import java.util.regex.*;
import java.io.IOException;

class Main {
    private static String seed = "";

    private static char getExtendedChar(long index){
        long len = seed.length();
        if(index < len) return seed.charAt((int) index);

        long chunk_size = 1;
        while(len <= index){
            len += chunk_size;
            chunk_size++;
        }
        final long round = chunk_size - 2;
        final long end_dist = len - index - 1;
        return getExtendedChar(round + end_dist);
    }

    private static long[] readFile(Path file) throws IOException {
        final String body = Files.readString(file);
        final Pattern regex = Pattern.compile("Seed: (.+)\\RPassword start: (\\d+)\\RPassword length: (\\d+)");
        final Matcher matcher = regex.matcher(body);
        if(matcher.find()){
            seed = matcher.group(1);
            long start = Long.parseLong(matcher.group(2)) - 1;
            long len = Long.parseLong(matcher.group(3));
            return new long[] {start, len};
        } else {
            throw new AssertionError("Input does not match expected form.");
        }
    }

    public static void main(String[] args) throws Exception {
        final long[] params = readFile(Paths.get("input.txt"));
        final long len = params[1];
        long start = params[0];
        long end = start + len;

        System.out.print("Part #1 - ");
        for(long l=start; l<end; l++) System.out.print(getExtendedChar(l));
        System.out.println();

        start += 100000000000000L;
        end = start + len;

        System.out.print("Part #2 - ");
        for(long l=start; l<end; l++) System.out.print(getExtendedChar(l));
        System.out.println();
    }
}