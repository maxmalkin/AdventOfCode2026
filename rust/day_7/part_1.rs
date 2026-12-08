use std::collections::HashMap;
use std::fs;

fn pair(text: &str) -> (i64, i64) {
    let (x, y) = text.split_once(',').expect("no comma");
    (x.parse().expect("NaN"), y.parse().expect("NaN"))
}

fn solve(input: &str) -> String {
    let rules: Vec<Vec<&str>> = input.lines().map(|line| line.split_whitespace().collect()).collect();
    let mut known: HashMap<&str, (i64, i64)> = HashMap::new();

    while !known.contains_key("SHOVEL") {
        let before = known.len();
        for rule in &rules {
            let found = match rule[..] {
                [name, "is", "at", at] => Some((name, pair(at))),
                [name, "is", offset, "from", base] => known.get(base).map(|&(x, y)| {
                    let (dx, dy) = pair(offset);
                    (name, (x + dx, y + dy))
                }),
                [name, "is", "between", a, "and", b] => known
                    .get(a)
                    .zip(known.get(b))
                    .map(|(p, q)| (name, ((p.0 + q.0) / 2, (p.1 + q.1) / 2))),
                _ => panic!("bad line"),
            };
            if let Some((name, at)) = found {
                known.insert(name, at);
            }
        }
        assert!(known.len() > before, "SHOVEL unreachable");
    }

    let (x, y) = known["SHOVEL"];
    format!("{x},{y}")
}

fn main() {
    let input = fs::read_to_string("../inputs/day7.txt").expect("input failed");
    let result = solve(&input);
    println!("{}", result);
}
