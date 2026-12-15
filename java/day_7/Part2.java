import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Part2 {
    static final String TARGET = "X";

    static double[] pair(String text) {
        int comma = text.indexOf(',');
        return new double[] {Double.parseDouble(text.substring(0, comma)), Double.parseDouble(text.substring(comma + 1))};
    }

    static int id(Map<String, Integer> ids, String name) {
        return ids.computeIfAbsent(name, k -> ids.size());
    }

    static long round(double v) {
        return (long) (Math.signum(v) * Math.floor(Math.abs(v) + 0.5));
    }

    public static String solve(String input) {
        Map<String, Integer> ids = new HashMap<>();
        List<int[]> termIds = new ArrayList<>();
        List<double[]> termFactors = new ArrayList<>();
        List<double[]> values = new ArrayList<>();

        for (String line : input.lines().toList()) {
            String[] rule = line.trim().split("\\s+");
            if (rule.length == 4 && rule[1].equals("is") && rule[2].equals("at")) {
                termIds.add(new int[] {id(ids, rule[0])});
                termFactors.add(new double[] {1.0});
                values.add(pair(rule[3]));
            } else if (rule.length == 5 && rule[1].equals("is") && rule[3].equals("from")) {
                int a = id(ids, rule[0]);
                int b = id(ids, rule[4]);
                termIds.add(new int[] {a, b});
                termFactors.add(new double[] {1.0, -1.0});
                values.add(pair(rule[2]));
            } else if (rule.length == 6 && rule[1].equals("is") && rule[2].equals("between")
                    && rule[4].equals("and")) {
                int a = id(ids, rule[0]);
                int b = id(ids, rule[3]);
                int c = id(ids, rule[5]);
                termIds.add(new int[] {a, b, c});
                termFactors.add(new double[] {2.0, -1.0, -1.0});
                values.add(new double[] {0.0, 0.0});
            } else {
                throw new IllegalStateException("bad line");
            }
        }

        int count = ids.size();
        List<double[]> rows = new ArrayList<>();
        for (int i = 0; i < termIds.size(); i++) {
            double[] row = new double[count + 2];
            for (int j = 0; j < termIds.get(i).length; j++) {
                row[termIds.get(i)[j]] += termFactors.get(i)[j];
            }
            row[count] = values.get(i)[0];
            row[count + 1] = values.get(i)[1];
            rows.add(row);
        }

        int rank = 0;
        for (int col = 0; col < count; col++) {
            if (rank >= rows.size()) {
                break;
            }
            int best = rank;
            for (int r = rank + 1; r < rows.size(); r++) {
                if (Math.abs(rows.get(r)[col]) >= Math.abs(rows.get(best)[col])) {
                    best = r;
                }
            }
            if (Math.abs(rows.get(best)[col]) < 1e-9) {
                continue;
            }
            double[] tmp = rows.get(rank);
            rows.set(rank, rows.get(best));
            rows.set(best, tmp);
            double lead = rows.get(rank)[col];
            double[] pivot = rows.get(rank).clone();
            for (int k = 0; k < pivot.length; k++) {
                pivot[k] /= lead;
            }
            for (double[] row : rows) {
                double factor = row[col];
                if (factor != 0.0) {
                    for (int k = 0; k < row.length; k++) {
                        row[k] -= factor * pivot[k];
                    }
                }
            }
            rows.set(rank, pivot);
            rank++;
        }

        int target = ids.get(TARGET);
        for (double[] row : rows) {
            boolean match = true;
            for (int i = 0; i < count; i++) {
                double expected = i == target ? 1.0 : 0.0;
                if (Math.abs(row[i] - expected) >= 1e-6) {
                    match = false;
                    break;
                }
            }
            if (match) {
                return round(row[count]) + "," + round(row[count + 1]);
            }
        }
        throw new IllegalStateException("target not determined");
    }

    public static void main(String[] args) throws IOException {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day7.txt")));
        String result = solve(input);
        System.out.println(result);
    }
}
