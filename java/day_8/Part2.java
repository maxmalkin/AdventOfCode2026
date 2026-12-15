import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class Part2 {
    static final long OFFSET = 100_000_000_000_000L;

    static long isqrt(long n) {
        long r = (long) Math.sqrt((double) n);
        while (r * r > n) {
            r--;
        }
        while ((r + 1) * (r + 1) <= n) {
            r++;
        }
        return r;
    }

    static char letter(String seed, long index) {
        while (index >= seed.length()) {
            long past = index - seed.length();
            long step = (1 + isqrt(8 * past + 1)) / 2;
            long into = past - step * (step - 1) / 2;
            index = 2 * step - 2 - into;
        }
        return seed.charAt((int) index);
    }

    static String value(String line) {
        return line.substring(line.indexOf(": ") + 2).trim();
    }

    public static String solve(String input) {
        List<String> lines = input.lines().toList();
        String seed = value(lines.get(0));
        long start = Long.parseLong(value(lines.get(1)));
        long length = Long.parseLong(value(lines.get(2)));

        long first = start + OFFSET - 1;
        StringBuilder out = new StringBuilder();
        for (long index = first; index < first + length; index++) {
            out.append(letter(seed, index));
        }
        return out.toString();
    }

    public static void main(String[] args) throws IOException {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day8.txt")));
        String result = solve(input);
        System.out.println(result);
    }
}
