use std::fs;

fn solve(input: &str) -> usize {
    let mut pos = 0;
    let mut total = 0;
    for c in input.trim().chars() {
        let next = "roygbv".find(c).expect("bad color");
        total += (next + 5 - pos) % 6 + 1;
        pos = next;
    }
    total
}

fn main() {
    let input = fs::read_to_string("../inputs/day2.txt").expect("input failed");
    let result = solve(&input);
    println!("{}", result);
}
