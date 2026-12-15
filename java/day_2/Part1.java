import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Part1 {
    public static long solve(String input) {
        int pos = 0;
        long total = 0;
        for (char c : input.trim().toCharArray()) {
            int next = "roygbv".indexOf(c);
            if (next < 0) {
                throw new IllegalArgumentException("bad color");
            }
            total += (next + 5 - pos + 6) % 6 + 1;
            pos = next;
        }
        return total;
    }

    public static void main(String[] args) throws IOException {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day2.txt")));
        long result = solve(input);
        System.out.println(result);
    }
}
