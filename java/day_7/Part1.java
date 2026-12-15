import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Part1 {
    static long[] pair(String text) {
        int comma = text.indexOf(',');
        return new long[] {Long.parseLong(text.substring(0, comma)), Long.parseLong(text.substring(comma + 1))};
    }

    public static String solve(String input) {
        List<String[]> rules = input.lines().map(line -> line.trim().split("\\s+")).toList();
        Map<String, long[]> known = new HashMap<>();

        while (!known.containsKey("SHOVEL")) {
            int before = known.size();
            for (String[] rule : rules) {
                String name = rule[0];
                long[] at = null;
                if (rule.length == 4 && rule[1].equals("is") && rule[2].equals("at")) {
                    at = pair(rule[3]);
                } else if (rule.length == 5 && rule[1].equals("is") && rule[3].equals("from")) {
                    long[] base = known.get(rule[4]);
                    if (base != null) {
                        long[] d = pair(rule[2]);
                        at = new long[] {base[0] + d[0], base[1] + d[1]};
                    }
                } else if (rule.length == 6 && rule[1].equals("is") && rule[2].equals("between")
                        && rule[4].equals("and")) {
                    long[] p = known.get(rule[3]);
                    long[] q = known.get(rule[5]);
                    if (p != null && q != null) {
                        at = new long[] {(p[0] + q[0]) / 2, (p[1] + q[1]) / 2};
                    }
                } else {
                    throw new IllegalStateException("bad line");
                }
                if (at != null) {
                    known.put(name, at);
                }
            }
            if (known.size() <= before) {
                throw new IllegalStateException("SHOVEL unreachable");
            }
        }

        long[] shovel = known.get("SHOVEL");
        return shovel[0] + "," + shovel[1];
    }

    public static void main(String[] args) throws IOException {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day7.txt")));
        String result = solve(input);
        System.out.println(result);
    }
}
