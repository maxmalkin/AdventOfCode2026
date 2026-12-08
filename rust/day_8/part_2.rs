use std::fs;

const OFFSET: u64 = 100_000_000_000_000;

fn letter(seed: &[u8], mut index: u64) -> char {
    while index >= seed.len() as u64 {
        let past = index - seed.len() as u64;
        let step = (1 + (8 * past + 1).isqrt()) / 2;
        let into = past - step * (step - 1) / 2;
        index = 2 * step - 2 - into;
    }
    seed[index as usize] as char
}

fn solve(input: &str) -> String {
    let mut values = input.lines().map(|line| line.split_once(": ").expect("no value").1.trim());
    let seed = values.next().expect("no seed").as_bytes();
    let start: u64 = values.next().expect("no start").parse().expect("NaN");
    let length: u64 = values.next().expect("no length").parse().expect("NaN");

    let first = start + OFFSET - 1;
    (first..first + length).map(|index| letter(seed, index)).collect()
}

fn main() {
    let input = fs::read_to_string("../inputs/day8.txt").expect("input failed");
    let result = solve(&input);
    println!("{}", result);
}
