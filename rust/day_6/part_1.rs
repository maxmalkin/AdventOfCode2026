use std::collections::{HashMap, HashSet};
use std::fs;

fn solve(input: &str) -> u32 {
    let mut links: HashMap<u32, HashSet<u32>> = HashMap::new();
    for line in input.lines().filter(|line| !line.trim().is_empty()) {
        let (light, others) = line.trim().split_once('-').expect("bad line");
        let light: u32 = light.parse().expect("NaN");
        for other in others.split(',') {
            let other: u32 = other.parse().expect("NaN");
            links.entry(light).or_default().insert(other);
            links.entry(other).or_default().insert(light);
        }
    }

    let size = (links.len() as f64).sqrt().round() as usize;
    assert_eq!(size * size, links.len(), "not a square grid");

    let corner = *links
        .iter()
        .find(|(_, neighbors)| neighbors.len() == 2)
        .expect("no corner")
        .0;
    let mut placed = HashSet::from([corner]);
    let mut top = vec![corner];
    while top.len() < size {
        let here = top[top.len() - 1];
        let next = *links[&here]
            .iter()
            .find(|n| links[n].len() < 4 && !placed.contains(n))
            .expect("not a grid");
        placed.insert(next);
        top.push(next);
    }

    let mut grid = vec![top];
    for _ in 1..size {
        let row: Vec<u32> = grid[grid.len() - 1]
            .iter()
            .map(|above| {
                *links[above]
                    .iter()
                    .find(|n| !placed.contains(n))
                    .expect("not a grid")
            })
            .collect();
        placed.extend(&row);
        grid.push(row);
    }
    grid[size / 2][size / 2]
}

fn main() {
    let input = fs::read_to_string("../inputs/day6.txt").expect("input failed");
    let result = solve(&input);
    println!("{}", result);
}
