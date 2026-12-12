use std::fs;

fn solve(input: &str) -> i128 {
    let mut acc: i128 = 2026;
    for line in input.lines() {
        let body = line.strip_prefix("acc = ").expect("no prefix");
        let (op, condition) = match body.split_once(" if acc ") {
            Some((op, condition)) => (op, Some(condition)),
            None => (body, None),
        };
        if let Some(condition) = condition {
            let (sign, limit) = condition.split_once(' ').expect("bad condition");
            let limit: i128 = limit.parse().expect("NaN");
            let holds = if sign == "<" { acc < limit } else { acc > limit };
            if !holds {
                continue;
            }
        }
        if let Some(x) = op.strip_prefix("acc + ") {
            acc += x.parse::<i128>().expect("NaN");
        } else {
            let x = op.strip_suffix(" - acc").expect("bad op");
            acc = x.parse::<i128>().expect("NaN") - acc;
        }
    }
    acc
}

fn main() {
    let input = fs::read_to_string("../inputs/day11.txt").expect("input failed");
    let result = solve(&input);
    println!("{}", result);
}
