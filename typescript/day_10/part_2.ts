import { readFileSync } from 'fs';

type Cell = [number, number];
type Entry = [number, number, number[]];

const MOVES: Cell[] = [
    [-1, 0],
    [1, 0],
    [0, -1],
    [0, 1],
];
const FAR = 4294967295;

interface Room {
    trans: number[][];
    before: number[][][];
    start: number;
    shelter: number;
}

interface Table {
    i: number;
    j: number;
    width: number;
    dist: Uint32Array;
}

class Heap {
    private items: Entry[] = [];

    private less(a: Entry, b: Entry): boolean {
        if (a[0] !== b[0]) return a[0] < b[0];
        if (a[1] !== b[1]) return a[1] < b[1];
        for (let k = 0; k < a[2].length; k++) {
            if (a[2][k] !== b[2][k]) return a[2][k] < b[2][k];
        }
        return false;
    }

    push(item: Entry): void {
        const items = this.items;
        items.push(item);
        let at = items.length - 1;
        while (at > 0) {
            const up = (at - 1) >> 1;
            if (!this.less(items[at], items[up])) break;
            [items[at], items[up]] = [items[up], items[at]];
            at = up;
        }
    }

    pop(): Entry | undefined {
        const items = this.items;
        const top = items[0];
        const last = items.pop();
        if (items.length > 0 && last) {
            items[0] = last;
            let at = 0;
            for (;;) {
                const left = 2 * at + 1;
                const right = left + 1;
                let small = at;
                if (left < items.length && this.less(items[left], items[small])) small = left;
                if (right < items.length && this.less(items[right], items[small])) small = right;
                if (small === at) break;
                [items[at], items[small]] = [items[small], items[at]];
                at = small;
            }
        }
        return top;
    }
}

function rooms(grid: string[]): Room[] {
    const owner: number[][] = grid.map(() => new Array(grid[0].length).fill(-1));
    const local: number[][] = grid.map(() => new Array(grid[0].length).fill(0));
    const result: Room[] = [];
    for (let r = 0; r < grid.length; r++) {
        for (let c = 0; c < grid[0].length; c++) {
            if (grid[r][c] === '#' || owner[r][c] !== -1) {
                continue;
            }
            const id = result.length;
            const cells: Cell[] = [[r, c]];
            owner[r][c] = id;
            const queue: Cell[] = [[r, c]];
            for (let head = 0; head < queue.length; head++) {
                const [a, b] = queue[head];
                for (const [dr, dc] of MOVES) {
                    const na = a + dr;
                    const nb = b + dc;
                    if (grid[na][nb] !== '#' && owner[na][nb] === -1) {
                        owner[na][nb] = id;
                        queue.push([na, nb]);
                        cells.push([na, nb]);
                    }
                }
            }
            cells.forEach(([a, b], i) => {
                local[a][b] = i;
            });
            const find = (tile: string): number => {
                const found: number[] = [];
                cells.forEach(([a, b], i) => {
                    if (grid[a][b] === tile) found.push(i);
                });
                if (found.length !== 1) throw new Error('room needs one robot and one shelter');
                return found[0];
            };
            const trans: number[][] = [[], [], [], []];
            const before: number[][][] = [[], [], [], []];
            MOVES.forEach(([dr, dc], d) => {
                before[d] = cells.map((): number[] => []);
                cells.forEach(([a, b], i) => {
                    const na = a + dr;
                    const nb = b + dc;
                    const to = grid[na][nb] === '#' ? i : local[na][nb];
                    trans[d].push(to);
                    before[d][to].push(i);
                });
            });
            result.push({ trans, before, start: find('@'), shelter: find('S') });
        }
    }
    return result;
}

function pairDistances(x: Room, y: Room): Uint32Array {
    const width = y.trans[0].length;
    const dist = new Uint32Array(x.trans[0].length * width).fill(FAR);
    dist[x.shelter * width + y.shelter] = 0;
    const queue: Cell[] = [[x.shelter, y.shelter]];
    for (let head = 0; head < queue.length; head++) {
        const [a, b] = queue[head];
        const here = dist[a * width + b];
        for (let d = 0; d < 4; d++) {
            for (const pa of x.before[d][a]) {
                for (const pb of y.before[d][b]) {
                    if (dist[pa * width + pb] === FAR) {
                        dist[pa * width + pb] = here + 1;
                        queue.push([pa, pb]);
                    }
                }
            }
        }
    }
    return dist;
}

function regionCost(region: string): number {
    const grid = region.split('\n');
    if (grid[grid.length - 1] === '') grid.pop();
    const all = rooms(grid);
    const count = all.length;

    const tables: Table[] = [];
    for (let i = 0; i < count; i++) {
        for (let j = i + 1; j < count; j++) {
            tables.push({ i, j, width: all[j].trans[0].length, dist: pairDistances(all[i], all[j]) });
        }
    }
    const estimate = (state: number[]): number => {
        let worst = 0;
        for (const t of tables) {
            const d = t.dist[state[t.i] * t.width + state[t.j]];
            if (d > worst) worst = d;
        }
        return worst;
    };

    const start = all.map((room) => room.start);
    const goal = all.map((room) => room.shelter);
    const goalKey = goal.join(',');
    const best = new Map<string, number>([[start.join(','), 0]]);
    const heap = new Heap();
    heap.push([estimate(start), 0, start]);
    for (let top = heap.pop(); top; top = heap.pop()) {
        const [, steps, state] = top;
        const key = state.join(',');
        if (key === goalKey) {
            return steps;
        }
        if (best.get(key)! < steps) {
            continue;
        }
        for (let d = 0; d < 4; d++) {
            const next = state.map((at, k) => all[k].trans[d][at]);
            const left = estimate(next);
            if (left === FAR) {
                continue;
            }
            const nextKey = next.join(',');
            const known = best.get(nextKey);
            if (known === undefined || steps + 1 < known) {
                best.set(nextKey, steps + 1);
                heap.push([steps + 1 + left, steps + 1, next]);
            }
        }
    }
    throw new Error('no way to shelter');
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
