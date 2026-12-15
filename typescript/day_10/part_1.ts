import { readFileSync } from 'fs';

type Cell = [number, number];

function countOnes(x: number): number {
    let count = 0;
    for (let v = x; v !== 0; v &= v - 1) count++;
    return count;
}

function regionCost(region: string): number {
    const grid = region.split('\n');
    if (grid[grid.length - 1] === '') grid.pop();
    const robots: Cell[] = [];
    const shelters: Cell[] = [];
    grid.forEach((row, r) => {
        [...row].forEach((tile, c) => {
            if (tile === '@') robots.push([r, c]);
            else if (tile === 'S') shelters.push([r, c]);
        });
    });

    const costs: number[][] = robots.map((start) => {
        const dist: number[][] = grid.map(() => new Array(grid[0].length).fill(Infinity));
        dist[start[0]][start[1]] = 0;
        const queue: Cell[] = [start];
        for (let head = 0; head < queue.length; head++) {
            const [r, c] = queue[head];
            const next: Cell[] = [
                [r - 1, c],
                [r + 1, c],
                [r, c - 1],
                [r, c + 1],
            ];
            for (const [nr, nc] of next) {
                if (grid[nr][nc] !== '#' && dist[nr][nc] === Infinity) {
                    dist[nr][nc] = dist[r][c] + 1;
                    queue.push([nr, nc]);
                }
            }
        }
        return shelters.map(([r, c]) => dist[r][c]);
    });

    const best: number[] = new Array(1 << shelters.length).fill(Infinity);
    best[0] = 0;
    for (let mask = 0; mask < best.length; mask++) {
        if (best[mask] === Infinity) {
            continue;
        }
        const robot = countOnes(mask);
        if (robot === robots.length) {
            continue;
        }
        costs[robot].forEach((cost, s) => {
            if (((mask >> s) & 1) === 0 && cost !== Infinity) {
                const next = mask | (1 << s);
                best[next] = Math.min(best[next], best[mask] + cost);
            }
        });
    }

    let lowest = Infinity;
    best.forEach((cost, mask) => {
        if (countOnes(mask) === robots.length) lowest = Math.min(lowest, cost);
    });
    if (lowest === Infinity) throw new Error('no assignment');
    return lowest;
}

function solve(input: string): bigint {
    return input
        .split('\n\n')
        .filter((region) => region.trim() !== '')
        .map(regionCost)
        .reduce((product, cost) => product * BigInt(cost), 1n);
}

const input = readFileSync('../inputs/day10.txt', 'utf-8');
const result = solve(input);
console.log(result.toString());
