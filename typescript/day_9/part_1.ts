import { readFileSync } from 'fs';

type Shape = [string, number, number];

const SHAPES: Shape[] = [
    ['|', 2, 3],
    ['-', 3, 12],
    ['F', 5, 10],
    ['7', 7, 6],
    ['L', 11, 9],
    ['J', 13, 5],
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

function solve(input: string): number {
    const grid = input.split('\n');
    if (grid[grid.length - 1] === '') grid.pop();
    const height = grid.length;
    const width = grid[0].length;
    const steps: [number, number, number][] = [
        [1, -1, 0],
        [2, 1, 0],
        [4, 0, -1],
        [8, 0, 1],
    ];

    const options: number[][][] = grid.map((row) =>
        [...row].map((c): number[] => {
            if (c === '#') return [0];
            if (c === '.') return SHAPES.map((s) => s[2]);
            const shape = SHAPES.find((s) => s[0] === c);
            if (!shape) throw new Error('bad tile');
            return [shape[2]];
        }),
    );

    let changed = true;
    while (changed) {
        changed = false;
        for (let r = 0; r < height; r++) {
            for (let c = 0; c < width; c++) {
                const before = options[r][c].length;
                const kept = options[r][c].filter((mask) =>
                    steps.every(([bit, dr, dc]) => {
                        const connects = (mask & bit) !== 0;
                        const nr = r + dr;
                        const nc = c + dc;
                        if (nr < 0 || nc < 0 || nr >= height || nc >= width) {
                            return !connects;
                        }
                        return options[nr][nc].some((other) => ((other & opposite(bit)) !== 0) === connects);
                    }),
                );
                if (kept.length !== before) {
                    options[r][c] = kept;
                    changed = true;
                }
            }
        }
    }

    let total = 0;
    for (let r = 0; r < height; r++) {
        for (let c = 0; c < width; c++) {
            if (grid[r][c] !== '#' && options[r][c].length === 1) {
                const shape = SHAPES.find((s) => s[2] === options[r][c][0]);
                if (!shape) throw new Error('no shape');
                total += shape[1] * (1 + r + 1000 * c);
            }
        }
    }
    return total;
}

const input = readFileSync('../inputs/day9.txt', 'utf-8');
const result = solve(input);
console.log(result);
