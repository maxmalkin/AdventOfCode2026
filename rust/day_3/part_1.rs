use std::fs;

fn solve(input: &str) -> usize {
    let grid: Vec<&[u8]> = input.lines().map(str::as_bytes).collect();
    let tree = |r: usize, c: usize| grid.get(r).and_then(|row| row.get(c)) == Some(&b'#');

    let mut squares = 0;
    for top in 0..grid.len() {
        for left in 0..grid[top].len() {
            if !tree(top, left) {
                continue;
            }
            for right in left + 1..grid[top].len() {
                let bottom = top + (right - left);
                if tree(top, right) && tree(bottom, left) && tree(bottom, right) {
                    squares += 1;
                }
            }
        }
    }
    squares
}

fn main() {
    let input = fs::read_to_string("../inputs/day3.txt").expect("input failed");
    let result = solve(&input);
    println!("{}", result);
}
