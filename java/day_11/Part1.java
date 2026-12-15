import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Part1 {
    public static long solve(String input) {
        long acc = 2026;
        for (String line : input.lines().toList()) {
            if (!line.startsWith("acc = ")) {
                throw new IllegalStateException("no prefix");
            }
            String body = line.substring("acc = ".length());
            String op = body;
            String condition = null;
            int at = body.indexOf(" if acc ");
            if (at >= 0) {
                op = body.substring(0, at);
                condition = body.substring(at + " if acc ".length());
            }
            if (condition != null) {
                int space = condition.indexOf(' ');
                String sign = condition.substring(0, space);
                long limit = Long.parseLong(condition.substring(space + 1));
                boolean holds = sign.equals("<") ? acc < limit : acc > limit;
                if (!holds) {
                    continue;
                }
            }
            if (op.startsWith("acc + ")) {
                acc = Math.addExact(acc, Long.parseLong(op.substring("acc + ".length())));
            } else if (op.endsWith(" - acc")) {
                long x = Long.parseLong(op.substring(0, op.length() - " - acc".length()));
                acc = Math.subtractExact(x, acc);
            } else {
                throw new IllegalStateException("bad op");
            }
        }
        return acc;
    }

    public static void main(String[] args) throws IOException {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day11.txt")));
        long result = solve(input);
        System.out.println(result);
    }
}
