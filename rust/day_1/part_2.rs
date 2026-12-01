use std::fs;

fn solve(_input: &str) -> i64 {
    0
}

fn main() {
    let input = fs::read_to_string("../inputs/day_1.txt").expect("Failed to read input file");
    let result = solve(&input);
    println!("{}", result);
}
