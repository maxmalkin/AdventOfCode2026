use std::collections::HashMap;
use std::fs;

const TARGET: &str = "X";

fn pair(text: &str) -> (f64, f64) {
    let (x, y) = text.split_once(',').expect("no comma");
    (x.parse().expect("NaN"), y.parse().expect("NaN"))
}

fn solve(input: &str) -> String {
    let mut ids: HashMap<&str, usize> = HashMap::new();
    let mut equations = Vec::new();

    for line in input.lines() {
        let rule: Vec<&str> = line.split_whitespace().collect();
        let (terms, value) = match rule[..] {
            [name, "is", "at", at] => (vec![(name, 1.0)], pair(at)),
            [name, "is", offset, "from", base] => (vec![(name, 1.0), (base, -1.0)], pair(offset)),
            [name, "is", "between", a, "and", b] => (vec![(name, 2.0), (a, -1.0), (b, -1.0)], (0.0, 0.0)),
            _ => panic!("bad line"),
        };
        let terms: Vec<(usize, f64)> = terms
            .into_iter()
            .map(|(name, factor)| {
                let next = ids.len();
                (*ids.entry(name).or_insert(next), factor)
            })
            .collect();
        equations.push((terms, value));
    }

    let count = ids.len();
    let mut rows: Vec<Vec<f64>> = equations
        .into_iter()
        .map(|(terms, (x, y))| {
            let mut row = vec![0.0; count + 2];
            for (id, factor) in terms {
                row[id] += factor;
            }
            row[count] = x;
            row[count + 1] = y;
            row
        })
        .collect();

    let mut rank = 0;
    for col in 0..count {
        let best = (rank..rows.len()).max_by(|&a, &b| rows[a][col].abs().total_cmp(&rows[b][col].abs()));
        let Some(best) = best else { break };
        if rows[best][col].abs() < 1e-9 {
            continue;
        }
        rows.swap(rank, best);
        let lead = rows[rank][col];
        let pivot: Vec<f64> = rows[rank].iter().map(|v| v / lead).collect();
        for row in rows.iter_mut() {
            let factor = row[col];
            if factor != 0.0 {
                for (v, p) in row.iter_mut().zip(&pivot) {
                    *v -= factor * p;
                }
            }
        }
        rows[rank] = pivot;
        rank += 1;
    }

    let target = ids[TARGET];
    let row = rows
        .iter()
        .find(|row| {
            (0..count).all(|id| {
                let expected = if id == target { 1.0 } else { 0.0 };
                (row[id] - expected).abs() < 1e-6
            })
        })
        .expect("target not determined");
    format!("{},{}", row[count].round(), row[count + 1].round())
}

fn main() {
    let input = fs::read_to_string("../inputs/day7.txt").expect("input failed");
    let result = solve(&input);
    println!("{}", result);
}
