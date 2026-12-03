use std::collections::HashSet;
use std::fs;

fn solve(input: &str) -> usize {
    let trees: HashSet<(i32, i32)> = input
        .lines()
        .enumerate()
        .flat_map(|(r, line)| {
            line.bytes()
                .enumerate()
                .filter(|&(_, b)| b == b'#')
                .map(move |(c, _)| (r as i32, c as i32))
        })
        .collect();

    // treat every ordered pair of trees as one side
    let mut sides = 0;
    for &(r1, c1) in &trees {
        for &(r2, c2) in &trees {
            let (dr, dc) = (r2 - r1, c2 - c1);
            if (dr, dc) != (0, 0)
                && trees.contains(&(r1 + dc, c1 - dr))
                && trees.contains(&(r2 + dc, c2 - dr))
            {
                sides += 1;
            }
        }
    }
    sides / 4
}

fn main() {
    let input = fs::read_to_string("../inputs/day3.txt").expect("input failed");
    let result = solve(&input);
    println!("{}", result);
}
