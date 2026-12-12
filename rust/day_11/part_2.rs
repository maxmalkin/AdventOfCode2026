use std::fs;

type Spans = Vec<(i128, i128)>;

const WIDE: i128 = 1 << 100;

fn clip(spans: &Spans, low: i128, high: i128) -> Spans {
    spans
        .iter()
        .filter_map(|&(a, b)| {
            let (a, b) = (a.max(low), b.min(high));
            (a <= b).then_some((a, b))
        })
        .collect()
}

fn merge(mut spans: Spans) -> Spans {
    spans.sort();
    let mut merged: Spans = Vec::new();
    for (a, b) in spans {
        match merged.last_mut() {
            Some(last) if a <= last.1 + 1 => last.1 = last.1.max(b),
            _ => merged.push((a, b)),
        }
    }
    merged
}

fn solve(input: &str) -> i128 {
    let mut spans: Spans = vec![(2026, 2026)];
    for line in input.lines().rev() {
        let body = line.strip_prefix("acc = ").expect("no prefix");
        let (op, condition) = match body.split_once(" if acc ") {
            Some((op, condition)) => (op, Some(condition)),
            None => (body, None),
        };

        let before: Spans = if let Some(x) = op.strip_prefix("acc + ") {
            let x: i128 = x.parse().expect("NaN");
            spans.iter().map(|&(a, b)| (a - x, b - x)).collect()
        } else {
            let x: i128 = op.strip_suffix(" - acc").expect("bad op").parse().expect("NaN");
            spans.iter().map(|&(a, b)| (x - b, x - a)).collect()
        };

        spans = match condition {
            None => before,
            Some(condition) => {
                let (sign, limit) = condition.split_once(' ').expect("bad condition");
                let limit: i128 = limit.parse().expect("NaN");
                let (run, skip) = if sign == "<" {
                    ((-WIDE, limit - 1), (limit, WIDE))
                } else {
                    ((limit + 1, WIDE), (-WIDE, limit))
                };
                let mut all = clip(&before, run.0, run.1);
                all.extend(clip(&spans, skip.0, skip.1));
                all
            }
        };
        spans = merge(spans);
    }
    spans.iter().map(|&(a, b)| b - a + 1).sum()
}

fn main() {
    let input = fs::read_to_string("../inputs/day11.txt").expect("input failed");
    let result = solve(&input);
    println!("{}", result);
}
