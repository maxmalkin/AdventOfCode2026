use std::fs;

fn shortest(code: &[u8]) -> usize {
    (1..code.len())
        .find(|&len| {
            (0..len).all(|start| {
                let mut known = code[start..].iter().step_by(len).filter(|&&c| c != b'?');
                let first = known.next();
                known.all(|c| Some(c) == first)
            })
        })
        .unwrap_or(code.len())
}

fn solve(input: &str) -> usize {
    input
        .lines()
        .map(|line| shortest(line.trim().as_bytes()))
        .sum()
}

fn main() {
    let input = fs::read_to_string("../inputs/day4.txt").expect("input failed");
    let result = solve(&input);
    println!("{}", result);
}
