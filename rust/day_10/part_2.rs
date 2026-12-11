use std::cmp::Reverse;
use std::collections::{BinaryHeap, HashMap, VecDeque};
use std::fs;

const MOVES: [(i32, i32); 4] = [(-1, 0), (1, 0), (0, -1), (0, 1)];
const FAR: u32 = u32::MAX;

struct Room {
    trans: [Vec<usize>; 4],
    before: [Vec<Vec<usize>>; 4],
    start: usize,
    shelter: usize,
}

fn rooms(grid: &[&[u8]]) -> Vec<Room> {
    let mut owner = vec![vec![usize::MAX; grid[0].len()]; grid.len()];
    let mut local = vec![vec![0usize; grid[0].len()]; grid.len()];
    let mut result = Vec::new();
    for r in 0..grid.len() {
        for c in 0..grid[0].len() {
            if grid[r][c] == b'#' || owner[r][c] != usize::MAX {
                continue;
            }
            let id = result.len();
            let mut cells = vec![(r, c)];
            owner[r][c] = id;
            let mut queue = VecDeque::from([(r, c)]);
            while let Some((a, b)) = queue.pop_front() {
                for (dr, dc) in MOVES {
                    let (na, nb) = ((a as i32 + dr) as usize, (b as i32 + dc) as usize);
                    if grid[na][nb] != b'#' && owner[na][nb] == usize::MAX {
                        owner[na][nb] = id;
                        queue.push_back((na, nb));
                        cells.push((na, nb));
                    }
                }
            }
            for (i, &(a, b)) in cells.iter().enumerate() {
                local[a][b] = i;
            }
            let find = |tile: u8| {
                let found: Vec<usize> = cells
                    .iter()
                    .enumerate()
                    .filter(|(_, &(a, b))| grid[a][b] == tile)
                    .map(|(i, _)| i)
                    .collect();
                assert_eq!(found.len(), 1, "room needs one robot and one shelter");
                found[0]
            };
            let mut trans: [Vec<usize>; 4] = Default::default();
            let mut before: [Vec<Vec<usize>>; 4] = Default::default();
            for (d, (dr, dc)) in MOVES.into_iter().enumerate() {
                before[d] = vec![Vec::new(); cells.len()];
                for (i, &(a, b)) in cells.iter().enumerate() {
                    let (na, nb) = ((a as i32 + dr) as usize, (b as i32 + dc) as usize);
                    let to = if grid[na][nb] == b'#' { i } else { local[na][nb] };
                    trans[d].push(to);
                    before[d][to].push(i);
                }
            }
            result.push(Room {
                trans,
                before,
                start: find(b'@'),
                shelter: find(b'S'),
            });
        }
    }
    result
}

fn pair_distances(x: &Room, y: &Room) -> Vec<u32> {
    let width = y.trans[0].len();
    let mut dist = vec![FAR; x.trans[0].len() * width];
    dist[x.shelter * width + y.shelter] = 0;
    let mut queue = VecDeque::from([(x.shelter, y.shelter)]);
    while let Some((a, b)) = queue.pop_front() {
        let here = dist[a * width + b];
        for d in 0..4 {
            for &pa in &x.before[d][a] {
                for &pb in &y.before[d][b] {
                    if dist[pa * width + pb] == FAR {
                        dist[pa * width + pb] = here + 1;
                        queue.push_back((pa, pb));
                    }
                }
            }
        }
    }
    dist
}

fn region_cost(region: &str) -> u64 {
    let grid: Vec<&[u8]> = region.lines().map(|line| line.as_bytes()).collect();
    let rooms = rooms(&grid);
    let count = rooms.len();

    let mut tables = Vec::new();
    for i in 0..count {
        for j in i + 1..count {
            tables.push((i, j, rooms[j].trans[0].len(), pair_distances(&rooms[i], &rooms[j])));
        }
    }
    let estimate = |state: &[u16]| {
        tables
            .iter()
            .map(|(i, j, width, dist)| dist[state[*i] as usize * width + state[*j] as usize])
            .max()
            .unwrap_or(0)
    };

    let start: Vec<u16> = rooms.iter().map(|room| room.start as u16).collect();
    let goal: Vec<u16> = rooms.iter().map(|room| room.shelter as u16).collect();
    let mut best: HashMap<Vec<u16>, u32> = HashMap::from([(start.clone(), 0)]);
    let mut heap = BinaryHeap::new();
    heap.push(Reverse((estimate(&start), 0u32, start)));
    while let Some(Reverse((_, steps, state))) = heap.pop() {
        if state == goal {
            return steps as u64;
        }
        if best[&state] < steps {
            continue;
        }
        for d in 0..4 {
            let next: Vec<u16> = state
                .iter()
                .zip(&rooms)
                .map(|(&at, room)| room.trans[d][at as usize] as u16)
                .collect();
            let left = estimate(&next);
            if left == FAR {
                continue;
            }
            if best.get(&next).map_or(true, |&known| steps + 1 < known) {
                best.insert(next.clone(), steps + 1);
                heap.push(Reverse((steps + 1 + left, steps + 1, next)));
            }
        }
    }
    panic!("no way to shelter");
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
