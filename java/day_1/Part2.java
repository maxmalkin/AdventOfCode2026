import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Part2 {
    public static long solve(String input) {
        Map<Long, Integer> counts = new HashMap<>();
        for (String id : input.trim().split("\\s+")) {
            counts.merge(Long.parseLong(id), 1, Integer::sum);
        }

        List<Map.Entry<Long, Integer>> ranked = new ArrayList<>(counts.entrySet());
        ranked.sort((a, b) -> Integer.compare(a.getValue(), b.getValue()));

        long product = 1;
        for (int i = 0; i < Math.min(3, ranked.size()); i++) {
            product *= ranked.get(i).getKey();
        }
        return product;
    }

    public static void main(String[] args) throws IOException {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day1.txt")));
        long result = solve(input);
        System.out.println(result);
    }
}
