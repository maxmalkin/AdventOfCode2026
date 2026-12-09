use std::fs;

const SHAPES: [(u8, u64, u8); 6] = [
    (b'|', 2, 3),
    (b'-', 3, 12),
    (b'F', 5, 10),
    (b'7', 7, 6),
    (b'L', 11, 9),
    (b'J', 13, 5),
];

fn opposite(bit: u8) -> u8 {
    match bit {
        1 => 2,
        2 => 1,
        4 => 8,
        _ => 4,
    }
}

fn solve(input: &str) -> u64 {
    let grid: Vec<&[u8]> = input.lines().map(|line| line.as_bytes()).collect();
    let height = grid.len();
    let width = grid[0].len();
    let steps: [(u8, i32, i32); 4] = [(1, -1, 0), (2, 1, 0), (4, 0, -1), (8, 0, 1)];

    let mut options: Vec<Vec<Vec<u8>>> = grid
        .iter()
        .map(|row| {
            row.iter()
                .map(|&c| match c {
                    b'#' => vec![0],
                    b'.' => SHAPES.iter().map(|s| s.2).collect(),
                    _ => vec![SHAPES.iter().find(|s| s.0 == c).expect("bad tile").2],
                })
                .collect()
        })
        .collect();

    let mut changed = true;
    while changed {
        changed = false;
        for r in 0..height {
            for c in 0..width {
                let before = options[r][c].len();
                let kept: Vec<u8> = options[r][c]
                    .iter()
                    .copied()
                    .filter(|&mask| {
                        steps.iter().all(|&(bit, dr, dc)| {
                            let connects = mask & bit != 0;
                            let nr = r as i32 + dr;
                            let nc = c as i32 + dc;
                            if nr < 0 || nc < 0 || nr >= height as i32 || nc >= width as i32 {
                                return !connects;
                            }
                            options[nr as usize][nc as usize]
                                .iter()
                                .any(|&other| (other & opposite(bit) != 0) == connects)
                        })
                    })
                    .collect();
                if kept.len() != before {
                    options[r][c] = kept;
                    changed = true;
                }
            }
        }
    }

    let mut total = 0;
    for r in 0..height {
        for c in 0..width {
            if grid[r][c] != b'#' && options[r][c].len() == 1 {
                let cost = SHAPES.iter().find(|s| s.2 == options[r][c][0]).expect("no shape").1;
                total += cost * (1 + r as u64 + 1000 * c as u64);
            }
        }
    }
    total
}

fn main() {
    let input = fs::read_to_string("../inputs/day9.txt").expect("input failed");
    let result = solve(&input);
    println!("{}", result);
}
