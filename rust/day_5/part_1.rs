use std::collections::HashSet;
use std::fs;

fn number(digits: &str) -> u64 {
    digits.parse().expect("NaN")
}

fn press(value: u64, button: &str) -> u64 {
    if button == "oct" {
        number(&format!("{value:o}"))
    } else if button == "bksp" {
        value / 10
    } else if let Some(factor) = button.strip_prefix('*') {
        value * number(factor)
    } else if let Some(divisor) = button.strip_prefix('/') {
        value / number(divisor)
    } else if let Some((from, to)) = button.split_once("->") {
        number(&value.to_string().replace(from, to))
    } else {
        number(&format!("{value}{button}"))
    }
}

fn solve(input: &str) -> u64 {
    let buttons: Vec<&str> = input
        .split_whitespace()
        .map(|button| button.trim_matches(['[', ']']))
        .collect();

    let mut seen = HashSet::from([0]);
    let mut latest = vec![0];
    for _ in 0..3 {
        latest = latest
            .iter()
            .flat_map(|&value| buttons.iter().map(move |button| press(value, button)))
            .collect();
        seen.extend(&latest);
    }
    seen.iter().sum()
}

fn main() {
    let input = fs::read_to_string("../inputs/day5.txt").expect("input failed");
    let result = solve(&input);
    println!("{}", result);
}
