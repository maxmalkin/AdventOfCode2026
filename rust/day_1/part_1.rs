use std::cmp::Reverse;
use std::collections::HashMap;
use std::fs;

fn solve(input: &str) -> i64 {
    let mut counts: HashMap<i64, usize> = HashMap::new();
    for id in input.split_whitespace() {
        let id = id.parse().expect("ID is not a number");
        *counts.entry(id).or_insert(0) += 1;
    }

    let mut ranked: Vec<(i64, usize)> = counts.into_iter().collect();
    ranked.sort_by_key(|&(_, count)| Reverse(count));

    ranked.iter().take(3).map(|&(id, _)| id).product()
}

fn main() {
    let input = fs::read_to_string("../inputs/day_1/part_1.txt").expect("input failed");
    let result = solve(&input);
    println!("{}", result);
}
