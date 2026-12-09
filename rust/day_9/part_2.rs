use std::fs;

const SHAPES: [(u8, u64, usize); 6] = [
    (b'|', 2, 3),
    (b'-', 3, 12),
    (b'F', 5, 10),
    (b'7', 7, 6),
    (b'L', 11, 9),
    (b'J', 13, 5),
];

const STEPS: [(usize, i32, i32); 4] = [(1, -1, 0), (2, 1, 0), (4, 0, -1), (8, 0, 1)];

struct Board {
    height: usize,
    width: usize,
}

impl Board {
    fn neighbor(&self, index: usize, dr: i32, dc: i32) -> Option<usize> {
        let r = (index / self.width) as i32 + dr;
        let c = (index % self.width) as i32 + dc;
        if r < 0 || c < 0 || r >= self.height as i32 || c >= self.width as i32 {
            None
        } else {
            Some(r as usize * self.width + c as usize)
        }
    }

    fn propagate(&self, options: &mut [u16], mut queue: Vec<usize>) -> bool {
        while let Some(index) = queue.pop() {
            let mut kept = 0u16;
            for mask in 0..16usize {
                if options[index] >> mask & 1 == 0 {
                    continue;
                }
                let fits = STEPS.iter().all(|&(bit, dr, dc)| {
                    let connects = mask & bit != 0;
                    match self.neighbor(index, dr, dc) {
                        None => !connects,
                        Some(n) => {
                            let opposite = match bit {
                                1 => 2,
                                2 => 1,
                                4 => 8,
                                _ => 4,
                            };
                            (0..16usize).any(|other| {
                                options[n] >> other & 1 == 1 && (other & opposite != 0) == connects
                            })
                        }
                    }
                });
                if fits {
                    kept |= 1 << mask;
                }
            }
            if kept == 0 {
                return false;
            }
            if kept != options[index] {
                options[index] = kept;
                queue.push(index);
                for &(_, dr, dc) in &STEPS {
                    if let Some(n) = self.neighbor(index, dr, dc) {
                        queue.push(n);
                    }
                }
            }
        }
        true
    }

    fn single_loop(&self, options: &[u16]) -> bool {
        let masks: Vec<usize> = options.iter().map(|o| o.trailing_zeros() as usize).collect();
        let total = masks.iter().filter(|&&m| m != 0).count();
        let start = match masks.iter().position(|&m| m != 0) {
            Some(start) => start,
            None => return false,
        };
        let mut seen = 0;
        let mut at = start;
        let mut from_bit = 0;
        loop {
            seen += 1;
            let (bit, dr, dc) = *STEPS
                .iter()
                .find(|&&(bit, _, _)| masks[at] & bit != 0 && bit != from_bit)
                .expect("no exit");
            at = self.neighbor(at, dr, dc).expect("off board");
            from_bit = match bit {
                1 => 2,
                2 => 1,
                4 => 8,
                _ => 4,
            };
            if at == start {
                return seen == total;
            }
        }
    }

    fn no_early_loop(&self, options: &[u16]) -> bool {
        let total = options.iter().filter(|&&o| o != 1).count();
        let mut parent: Vec<usize> = (0..options.len()).collect();
        let mut size = vec![1usize; options.len()];
        for index in 0..options.len() {
            if options[index].count_ones() != 1 || options[index] == 1 {
                continue;
            }
            let mask = options[index].trailing_zeros() as usize;
            for &(bit, dr, dc) in &[(2usize, 1, 0), (8usize, 0, 1)] {
                if mask & bit == 0 {
                    continue;
                }
                let n = self.neighbor(index, dr, dc).expect("off board");
                if options[n].count_ones() != 1 {
                    continue;
                }
                let mut a = index;
                while parent[a] != a {
                    parent[a] = parent[parent[a]];
                    a = parent[a];
                }
                let mut b = n;
                while parent[b] != b {
                    parent[b] = parent[parent[b]];
                    b = parent[b];
                }
                if a == b {
                    if size[a] != total {
                        return false;
                    }
                } else {
                    parent[a] = b;
                    size[b] += size[a];
                }
            }
        }
        true
    }

    fn search(&self, options: &mut Vec<u16>) -> bool {
        let pick = options.iter().position(|o| o.count_ones() > 1);
        let index = match pick {
            None => return self.single_loop(options),
            Some(index) => index,
        };
        for mask in 0..16usize {
            if options[index] >> mask & 1 == 0 {
                continue;
            }
            let mut trial = options.clone();
            trial[index] = 1 << mask;
            let mut queue = vec![index];
            for &(_, dr, dc) in &STEPS {
                if let Some(n) = self.neighbor(index, dr, dc) {
                    queue.push(n);
                }
            }
            if self.propagate(&mut trial, queue) && self.no_early_loop(&trial) && self.search(&mut trial) {
                *options = trial;
                return true;
            }
        }
        false
    }
}

fn solve(input: &str) -> u64 {
    let grid: Vec<&[u8]> = input.lines().map(|line| line.as_bytes()).collect();
    let board = Board {
        height: grid.len(),
        width: grid[0].len(),
    };

    let mut options: Vec<u16> = grid
        .iter()
        .flat_map(|row| row.iter())
        .map(|&c| match c {
            b'#' => 1,
            b'.' => SHAPES.iter().fold(0, |acc, s| acc | 1 << s.2),
            _ => 1 << SHAPES.iter().find(|s| s.0 == c).expect("bad tile").2,
        })
        .collect();

    let all = (0..options.len()).collect();
    assert!(board.propagate(&mut options, all), "contradiction");
    assert!(board.search(&mut options), "no loop");

    let mut total = 0;
    for (index, option) in options.iter().enumerate() {
        let mask = option.trailing_zeros() as usize;
        if mask != 0 {
            let cost = SHAPES.iter().find(|s| s.2 == mask).expect("no shape").1;
            let r = (index / board.width) as u64;
            let c = (index % board.width) as u64;
            total += cost * (1 + r + 1000 * c);
        }
    }
    total
}

fn main() {
    let input = fs::read_to_string("../inputs/day9.txt").expect("input failed");
    let result = solve(&input);
    println!("{}", result);
}
