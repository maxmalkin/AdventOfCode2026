import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Part2 {
    public static long solve(String input) {
        int[] counts = new int[6];
        for (char c : input.trim().toCharArray()) {
            int idx = "roygbv".indexOf(c);
            if (idx < 0) {
                throw new IllegalArgumentException("bad color");
            }
            counts[idx]++;
        }

        int remaining = 0;
        for (int n : counts) {
            remaining += n;
        }

        int pos = 0;
        long total = 0;
        for (int i = 0; i < remaining; i++) {
            int dist = 6;
            while (counts[(pos + dist) % 6] == 0) {
                dist--;
                if (dist == 0) {
                    throw new IllegalStateException("no colors left");
                }
            }
            pos = (pos + dist) % 6;
            counts[pos]--;
            total += dist;
        }
        return total;
    }

    public static void main(String[] args) throws IOException {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day2.txt")));
        long result = solve(input);
        System.out.println(result);
    }
}
