use std::fs;

fn solve(input: &str) -> usize {
    let mut counts = [0usize; 6];
    for c in input.trim().chars() {
        counts["roygbv".find(c).expect("bad color")] += 1;
    }

    let mut pos = 0;
    let mut total = 0;
    for _ in 0..counts.iter().sum() {
        let dist = (1..=6)
            .rev()
            .find(|d| counts[(pos + d) % 6] > 0)
            .expect("no colors left");
        pos = (pos + dist) % 6;
        counts[pos] -= 1;
        total += dist;
    }
    total
}

fn main() {
    let input = fs::read_to_string("../inputs/day2.txt").expect("input failed");
    let result = solve(&input);
    println!("{}", result);
}
