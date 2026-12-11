use std::collections::VecDeque;
use std::fs;

fn region_cost(region: &str) -> u64 {
    let grid: Vec<&[u8]> = region.lines().map(|line| line.as_bytes()).collect();
    let mut robots = Vec::new();
    let mut shelters = Vec::new();
    for (r, row) in grid.iter().enumerate() {
        for (c, &tile) in row.iter().enumerate() {
            match tile {
                b'@' => robots.push((r, c)),
                b'S' => shelters.push((r, c)),
                _ => {}
            }
        }
    }

    let costs: Vec<Vec<u64>> = robots
        .iter()
        .map(|&start| {
            let mut dist = vec![vec![u64::MAX; grid[0].len()]; grid.len()];
            dist[start.0][start.1] = 0;
            let mut queue = VecDeque::from([start]);
            while let Some((r, c)) = queue.pop_front() {
                for (nr, nc) in [(r - 1, c), (r + 1, c), (r, c - 1), (r, c + 1)] {
                    if grid[nr][nc] != b'#' && dist[nr][nc] == u64::MAX {
                        dist[nr][nc] = dist[r][c] + 1;
                        queue.push_back((nr, nc));
                    }
                }
            }
            shelters.iter().map(|&(r, c)| dist[r][c]).collect()
        })
        .collect();

    let mut best = vec![u64::MAX; 1 << shelters.len()];
    best[0] = 0;
    for mask in 0..best.len() {
        if best[mask] == u64::MAX {
            continue;
        }
        let robot = mask.count_ones() as usize;
        if robot == robots.len() {
            continue;
        }
        for (s, &cost) in costs[robot].iter().enumerate() {
            if mask >> s & 1 == 0 && cost != u64::MAX {
                let next = mask | 1 << s;
                best[next] = best[next].min(best[mask] + cost);
            }
        }
    }

    best.iter()
        .enumerate()
        .filter(|(mask, _)| mask.count_ones() as usize == robots.len())
        .map(|(_, &cost)| cost)
        .min()
        .expect("no assignment")
}

fn solve(input: &str) -> u64 {
    input
        .split("\n\n")
        .filter(|region| !region.trim().is_empty())
        .map(region_cost)
        .product()
}

fn main() {
    let input = fs::read_to_string("../inputs/day10.txt").expect("input failed");
    let result = solve(&input);
    println!("{}", result);
}
