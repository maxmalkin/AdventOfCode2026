import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Part2 {
    static int shortest(String code) {
        for (int len = 1; len < code.length(); len++) {
            boolean ok = true;
            for (int start = 0; start < len && ok; start++) {
                char first = 0;
                for (int i = start; i < code.length(); i += len) {
                    char c = code.charAt(i);
                    if (c == '?') {
                        continue;
                    }
                    if (first == 0) {
                        first = c;
                    } else if (c != first) {
                        ok = false;
                        break;
                    }
                }
            }
            if (ok) {
                return len;
            }
        }
        return code.length();
    }

    public static long solve(String input) {
        StringBuilder code = new StringBuilder();
        for (String line : input.lines().toList()) {
            code.append(line.trim());
        }
        return shortest(code.toString());
    }

    public static void main(String[] args) throws IOException {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day4.txt")));
        long result = solve(input);
        System.out.println(result);
    }
}
