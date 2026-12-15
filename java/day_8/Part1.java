import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class Part1 {
    static String value(String line) {
        return line.substring(line.indexOf(": ") + 2).trim();
    }

    public static String solve(String input) {
        List<String> lines = input.lines().toList();
        StringBuilder text = new StringBuilder(value(lines.get(0)));
        int start = Integer.parseInt(value(lines.get(1)));
        int length = Integer.parseInt(value(lines.get(2)));

        int end = start - 1 + length;
        int step = 1;
        while (text.length() < end) {
            String copy = new StringBuilder(text.substring(step - 1, 2 * step - 1)).reverse().toString();
            text.append(copy);
            step++;
        }

        return text.substring(start - 1, end);
    }

    public static void main(String[] args) throws IOException {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day8.txt")));
        String result = solve(input);
        System.out.println(result);
    }
}
