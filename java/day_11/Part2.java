import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Part2 {
    static final BigInteger WIDE = BigInteger.ONE.shiftLeft(100);

    static List<BigInteger[]> clip(List<BigInteger[]> spans, BigInteger low, BigInteger high) {
        List<BigInteger[]> out = new ArrayList<>();
        for (BigInteger[] s : spans) {
            BigInteger a = s[0].max(low);
            BigInteger b = s[1].min(high);
            if (a.compareTo(b) <= 0) {
                out.add(new BigInteger[] {a, b});
            }
        }
        return out;
    }

    static List<BigInteger[]> merge(List<BigInteger[]> spans) {
        List<BigInteger[]> sorted = new ArrayList<>(spans);
        sorted.sort((p, q) -> {
            int c = p[0].compareTo(q[0]);
            return c != 0 ? c : p[1].compareTo(q[1]);
        });
        List<BigInteger[]> merged = new ArrayList<>();
        for (BigInteger[] s : sorted) {
            BigInteger[] last = merged.isEmpty() ? null : merged.get(merged.size() - 1);
            if (last != null && s[0].compareTo(last[1].add(BigInteger.ONE)) <= 0) {
                last[1] = last[1].max(s[1]);
            } else {
                merged.add(new BigInteger[] {s[0], s[1]});
            }
        }
        return merged;
    }

    public static BigInteger solve(String input) {
        List<BigInteger[]> spans = new ArrayList<>();
        spans.add(new BigInteger[] {BigInteger.valueOf(2026), BigInteger.valueOf(2026)});
        List<String> lines = input.lines().toList();
        for (int n = lines.size() - 1; n >= 0; n--) {
            String line = lines.get(n);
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

            List<BigInteger[]> before = new ArrayList<>();
            if (op.startsWith("acc + ")) {
                BigInteger x = new BigInteger(op.substring("acc + ".length()));
                for (BigInteger[] s : spans) {
                    before.add(new BigInteger[] {s[0].subtract(x), s[1].subtract(x)});
                }
            } else if (op.endsWith(" - acc")) {
                BigInteger x = new BigInteger(op.substring(0, op.length() - " - acc".length()));
                for (BigInteger[] s : spans) {
                    before.add(new BigInteger[] {x.subtract(s[1]), x.subtract(s[0])});
                }
            } else {
                throw new IllegalStateException("bad op");
            }

            if (condition == null) {
                spans = before;
            } else {
                int space = condition.indexOf(' ');
                String sign = condition.substring(0, space);
                BigInteger limit = new BigInteger(condition.substring(space + 1));
                BigInteger negWide = WIDE.negate();
                List<BigInteger[]> all;
                if (sign.equals("<")) {
                    all = clip(before, negWide, limit.subtract(BigInteger.ONE));
                    all.addAll(clip(spans, limit, WIDE));
                } else {
                    all = clip(before, limit.add(BigInteger.ONE), WIDE);
                    all.addAll(clip(spans, negWide, limit));
                }
                spans = all;
            }
            spans = merge(spans);
        }

        BigInteger total = BigInteger.ZERO;
        for (BigInteger[] s : spans) {
            total = total.add(s[1].subtract(s[0]).add(BigInteger.ONE));
        }
        return total;
    }

    public static void main(String[] args) throws IOException {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day11.txt")));
        BigInteger result = solve(input);
        System.out.println(result);
    }
}
