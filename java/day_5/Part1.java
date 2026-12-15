import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Part1 {
    static long number(String digits) {
        return Long.parseLong(digits);
    }

    static long press(long value, String button) {
        if (button.equals("oct")) {
            return number(Long.toOctalString(value));
        } else if (button.equals("bksp")) {
            return value / 10;
        } else if (button.startsWith("*")) {
            return value * number(button.substring(1));
        } else if (button.startsWith("/")) {
            return value / number(button.substring(1));
        } else if (button.contains("->")) {
            int at = button.indexOf("->");
            String from = button.substring(0, at);
            String to = button.substring(at + 2);
            return number(Long.toString(value).replace(from, to));
        } else {
            return number(value + button);
        }
    }

    static List<String> buttons(String input) {
        List<String> buttons = new ArrayList<>();
        for (String button : input.trim().split("\\s+")) {
            buttons.add(button.replaceAll("^[\\[\\]]+|[\\[\\]]+$", ""));
        }
        return buttons;
    }

    public static long solve(String input) {
        List<String> buttons = buttons(input);

        Set<Long> seen = new HashSet<>(List.of(0L));
        List<Long> latest = List.of(0L);
        for (int i = 0; i < 3; i++) {
            List<Long> next = new ArrayList<>();
            for (long value : latest) {
                for (String button : buttons) {
                    next.add(press(value, button));
                }
            }
            latest = next;
            seen.addAll(latest);
        }
        long sum = 0;
        for (long v : seen) {
            sum += v;
        }
        return sum;
    }

    public static void main(String[] args) throws IOException {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day5.txt")));
        long result = solve(input);
        System.out.println(result);
    }
}
