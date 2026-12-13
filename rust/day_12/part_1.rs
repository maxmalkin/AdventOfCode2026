use std::cmp::Reverse;
use std::collections::{BinaryHeap, HashMap, VecDeque};
use std::fs;

const EXPANSIONS: usize = 8;

type Port = (usize, u64);
type Summary = Vec<(Port, Port, u64)>;

struct Room {
    template: Vec<Vec<u8>>,
    mundane: Vec<Vec<u8>>,
}

fn parse(input: &str) -> HashMap<u8, Room> {
    let mut rooms = HashMap::new();
    let lines: Vec<&str> = input.lines().collect();
    let mut i = 0;
    while i < lines.len() {
        if let Some(rest) = lines[i].strip_prefix("Room \"") {
            let name = rest.as_bytes()[0];
            i += 2;
            let mut template = Vec::new();
            while !lines[i].is_empty() {
                template.push(lines[i].as_bytes().to_vec());
                i += 1;
            }
            i += 1;
            let mut mundane = Vec::new();
            while i < lines.len() && !lines[i].is_empty() {
                mundane.push(lines[i].as_bytes().to_vec());
                i += 1;
            }
            rooms.insert(name, Room { template, mundane });
        } else {
            i += 1;
        }
    }
    rooms
}

fn doors(mundane: &[Vec<u8>]) -> [(usize, usize); 4] {
    let last = mundane.len() - 1;
    let left = mundane.iter().position(|row| row[0] == b'.').expect("no left door");
    let right = mundane.iter().position(|row| row[last] == b'.').expect("no right door");
    let top = mundane[0].iter().position(|&c| c == b'.').expect("no top door");
    let bottom = mundane[last].iter().position(|&c| c == b'.').expect("no bottom door");
    [(left, 0), (right, last), (0, top), (last, bottom)]
}

fn along(side: usize, door: (usize, usize)) -> u64 {
    if side < 2 {
        door.0 as u64
    } else {
        door.1 as u64
    }
}

fn base_summary(mundane: &[Vec<u8>]) -> Summary {
    let size = mundane.len();
    let doors = doors(mundane);
    let mut summary = Vec::new();
    for (a, &start) in doors.iter().enumerate() {
        let mut dist = vec![vec![u64::MAX; size]; size];
        dist[start.0][start.1] = 0;
        let mut queue = VecDeque::from([start]);
        while let Some((r, c)) = queue.pop_front() {
            let candidates = [
                (r.wrapping_sub(1), c),
                (r + 1, c),
                (r, c.wrapping_sub(1)),
                (r, c + 1),
            ];
            for (nr, nc) in candidates {
                if nr < size && nc < size && mundane[nr][nc] == b'.' && dist[nr][nc] == u64::MAX {
                    dist[nr][nc] = dist[r][c] + 1;
                    queue.push_back((nr, nc));
                }
            }
        }
        for (b, &end) in doors.iter().enumerate() {
            if a != b && dist[end.0][end.1] != u64::MAX {
                summary.push(((a, along(a, start)), (b, along(b, end)), dist[end.0][end.1]));
            }
        }
    }
    summary
}

fn compose(template: &[Vec<u8>], children: &HashMap<u8, Summary>, size: u64) -> Summary {
    let n = template.len();
    let mut ids: HashMap<(usize, usize, usize, u64), usize> = HashMap::new();
    let mut edges: Vec<Vec<(usize, u64)>> = Vec::new();
    let mut id_of = |key: (usize, usize, usize, u64), edges: &mut Vec<Vec<(usize, u64)>>| {
        *ids.entry(key).or_insert_with(|| {
            edges.push(Vec::new());
            edges.len() - 1
        })
    };

    for r in 0..n {
        for c in 0..n {
            for &(a, b, w) in &children[&template[r][c]] {
                let from = id_of((r, c, a.0, a.1), &mut edges);
                let to = id_of((r, c, b.0, b.1), &mut edges);
                edges[from].push((to, w));
            }
        }
    }

    let keys: Vec<(usize, usize, usize, u64)> = ids.keys().copied().collect();
    for &(r, c, side, idx) in &keys {
        let neighbor = match side {
            1 if c + 1 < n => Some((r, c + 1, 0, idx)),
            3 if r + 1 < n => Some((r + 1, c, 2, idx)),
            _ => None,
        };
        if let Some(key) = neighbor {
            if let Some(&other) = ids.get(&key) {
                let here = ids[&(r, c, side, idx)];
                edges[here].push((other, 1));
                edges[other].push((here, 1));
            }
        }
    }

    let mut boundary: Vec<(usize, Port)> = Vec::new();
    for &(r, c, side, idx) in &keys {
        let port = match side {
            0 if c == 0 => Some(r as u64 * size + idx),
            1 if c == n - 1 => Some(r as u64 * size + idx),
            2 if r == 0 => Some(c as u64 * size + idx),
            3 if r == n - 1 => Some(c as u64 * size + idx),
            _ => None,
        };
        if let Some(port) = port {
            boundary.push((ids[&(r, c, side, idx)], (side, port)));
        }
    }

    let mut summary = Vec::new();
    for &(source, from) in &boundary {
        let mut dist = vec![u64::MAX; edges.len()];
        dist[source] = 0;
        let mut heap = BinaryHeap::from([Reverse((0u64, source))]);
        while let Some(Reverse((d, node))) = heap.pop() {
            if d > dist[node] {
                continue;
            }
            for &(next, w) in &edges[node] {
                if d + w < dist[next] {
                    dist[next] = d + w;
                    heap.push(Reverse((d + w, next)));
                }
            }
        }
        for &(target, to) in &boundary {
            if to != from && dist[target] != u64::MAX {
                summary.push((from, to, dist[target]));
            }
        }
    }
    summary
}

fn solve(input: &str) -> u64 {
    let rooms = parse(input);
    let mut summaries: HashMap<u8, Summary> = rooms
        .iter()
        .map(|(&name, room)| (name, base_summary(&room.mundane)))
        .collect();
    let mut size = rooms[&b'T'].mundane.len() as u64;
    for _ in 0..=EXPANSIONS {
        summaries = rooms
            .iter()
            .map(|(&name, room)| (name, compose(&room.template, &summaries, size)))
            .collect();
        size *= rooms[&b'T'].template.len() as u64;
    }
    summaries[&b'T']
        .iter()
        .filter(|(from, to, _)| from.0 == 0 && to.0 == 1)
        .map(|&(_, _, w)| w)
        .min()
        .expect("no route")
}

fn main() {
    let input = fs::read_to_string("../inputs/day12.txt").expect("input failed");
    let result = solve(&input);
    println!("{}", result);
}
