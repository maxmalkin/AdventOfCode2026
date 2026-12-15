import { readFileSync } from 'fs';

type Shape = [string, number, number];
type Step = [number, number, number];

const SHAPES: Shape[] = [
    ['|', 2, 3],
    ['-', 3, 12],
    ['F', 5, 10],
    ['7', 7, 6],
    ['L', 11, 9],
    ['J', 13, 5],
];

const STEPS: Step[] = [
    [1, -1, 0],
    [2, 1, 0],
    [4, 0, -1],
    [8, 0, 1],
];

function opposite(bit: number): number {
    switch (bit) {
        case 1:
            return 2;
        case 2:
            return 1;
        case 4:
            return 8;
        default:
            return 4;
    }
}

function trailingZeros(x: number): number {
    return x === 0 ? 16 : 31 - Math.clz32(x & -x);
}

function countOnes(x: number): number {
    let count = 0;
    for (let v = x; v !== 0; v &= v - 1) count++;
    return count;
}

class Board {
    height: number;
    width: number;

    constructor(height: number, width: number) {
        this.height = height;
        this.width = width;
    }

    neighbor(index: number, dr: number, dc: number): number | null {
        const r = Math.floor(index / this.width) + dr;
        const c = (index % this.width) + dc;
        if (r < 0 || c < 0 || r >= this.height || c >= this.width) {
            return null;
        }
        return r * this.width + c;
    }

    propagate(options: Uint16Array, queue: number[]): boolean {
        while (queue.length > 0) {
            const index = queue.pop() as number;
            let kept = 0;
            for (let mask = 0; mask < 16; mask++) {
                if (((options[index] >> mask) & 1) === 0) {
                    continue;
                }
                const fits = STEPS.every(([bit, dr, dc]) => {
                    const connects = (mask & bit) !== 0;
                    const n = this.neighbor(index, dr, dc);
                    if (n === null) return !connects;
                    const opp = opposite(bit);
                    for (let other = 0; other < 16; other++) {
                        if (((options[n] >> other) & 1) === 1 && ((other & opp) !== 0) === connects) {
                            return true;
                        }
                    }
                    return false;
                });
                if (fits) {
                    kept |= 1 << mask;
                }
            }
            if (kept === 0) {
                return false;
            }
            if (kept !== options[index]) {
                options[index] = kept;
                queue.push(index);
                for (const [, dr, dc] of STEPS) {
                    const n = this.neighbor(index, dr, dc);
                    if (n !== null) queue.push(n);
                }
            }
        }
        return true;
    }

    singleLoop(options: Uint16Array): boolean {
        const masks = Array.from(options, (o) => trailingZeros(o));
        const total = masks.filter((m) => m !== 0).length;
        const start = masks.findIndex((m) => m !== 0);
        if (start < 0) {
            return false;
        }
        let seen = 0;
        let at = start;
        let fromBit = 0;
        for (;;) {
            seen += 1;
            const step = STEPS.find(([bit]) => (masks[at] & bit) !== 0 && bit !== fromBit);
            if (!step) throw new Error('no exit');
            const [bit, dr, dc] = step;
            const n = this.neighbor(at, dr, dc);
            if (n === null) throw new Error('off board');
            at = n;
            fromBit = opposite(bit);
            if (at === start) {
                return seen === total;
            }
        }
    }

    noEarlyLoop(options: Uint16Array): boolean {
        let total = 0;
        for (const o of options) if (o !== 1) total++;
        const parent: number[] = Array.from(options, (_, i) => i);
        const size: number[] = new Array(options.length).fill(1);
        const forward: Step[] = [
            [2, 1, 0],
            [8, 0, 1],
        ];
        for (let index = 0; index < options.length; index++) {
            if (countOnes(options[index]) !== 1 || options[index] === 1) {
                continue;
            }
            const mask = trailingZeros(options[index]);
            for (const [bit, dr, dc] of forward) {
                if ((mask & bit) === 0) {
                    continue;
                }
                const n = this.neighbor(index, dr, dc);
                if (n === null) throw new Error('off board');
                if (countOnes(options[n]) !== 1) {
                    continue;
                }
                let a = index;
                while (parent[a] !== a) {
                    parent[a] = parent[parent[a]];
                    a = parent[a];
                }
                let b = n;
                while (parent[b] !== b) {
                    parent[b] = parent[parent[b]];
                    b = parent[b];
                }
                if (a === b) {
                    if (size[a] !== total) {
                        return false;
                    }
                } else {
                    parent[a] = b;
                    size[b] += size[a];
                }
            }
        }
        return true;
    }

    search(options: Uint16Array): Uint16Array | null {
        const index = options.findIndex((o) => countOnes(o) > 1);
        if (index < 0) {
            return this.singleLoop(options) ? options : null;
        }
        for (let mask = 0; mask < 16; mask++) {
            if (((options[index] >> mask) & 1) === 0) {
                continue;
            }
            const trial = options.slice();
            trial[index] = 1 << mask;
            const queue = [index];
            for (const [, dr, dc] of STEPS) {
                const n = this.neighbor(index, dr, dc);
                if (n !== null) queue.push(n);
            }
            if (this.propagate(trial, queue) && this.noEarlyLoop(trial)) {
                const found = this.search(trial);
                if (found) return found;
            }
        }
        return null;
    }
}

function solve(input: string): number {
    const grid = input.split('\n');
    if (grid[grid.length - 1] === '') grid.pop();
    const board = new Board(grid.length, grid[0].length);

    const cells = grid.flatMap((row) => [...row]);
    let options = Uint16Array.from(cells, (c) => {
        if (c === '#') return 1;
        if (c === '.') return SHAPES.reduce((acc, s) => acc | (1 << s[2]), 0);
        const shape = SHAPES.find((s) => s[0] === c);
        if (!shape) throw new Error('bad tile');
        return 1 << shape[2];
    });

    const all = Array.from(options, (_, i) => i);
    if (!board.propagate(options, all)) throw new Error('contradiction');
    const solved = board.search(options);
    if (!solved) throw new Error('no loop');
    options = solved;

    let total = 0;
    options.forEach((option, index) => {
        const mask = trailingZeros(option);
        if (mask !== 0) {
            const shape = SHAPES.find((s) => s[2] === mask);
            if (!shape) throw new Error('no shape');
            const r = Math.floor(index / board.width);
            const c = index % board.width;
            total += shape[1] * (1 + r + 1000 * c);
        }
    });
    return total;
}

const input = readFileSync('../inputs/day9.txt', 'utf-8');
const result = solve(input);
console.log(result);
