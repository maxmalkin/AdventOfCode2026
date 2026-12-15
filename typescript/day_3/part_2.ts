import { readFileSync } from 'fs';

function solve(input: string): number {
    const all = input.split('\n');
    if (all[all.length - 1] === '') all.pop();
    const reach = all.length + all.reduce((wide, line) => Math.max(wide, line.length), 0) + 1;
    const key = (r: number, c: number): number => (r + reach) * (4 * reach) + (c + reach);

    const trees: [number, number][] = [];
    all.forEach((line, r) => {
        for (let c = 0; c < line.length; c++) {
            if (line[c] === '#') trees.push([r, c]);
        }
    });
    const set = new Set<number>(trees.map(([r, c]) => key(r, c)));

    let sides = 0;
    for (const [r1, c1] of trees) {
        for (const [r2, c2] of trees) {
            const dr = r2 - r1;
            const dc = c2 - c1;
            if ((dr !== 0 || dc !== 0) && set.has(key(r1 + dc, c1 - dr)) && set.has(key(r2 + dc, c2 - dr))) {
                sides += 1;
            }
        }
    }
    return Math.floor(sides / 4);
}

const input = readFileSync('../inputs/day3.txt', 'utf-8');
const result = solve(input);
console.log(result);
