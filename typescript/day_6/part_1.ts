import { readFileSync } from 'fs';

function solve(input: string): number {
    const links = new Map<number, Set<number>>();
    const link = (a: number, b: number): void => {
        if (!links.has(a)) links.set(a, new Set());
        links.get(a)!.add(b);
    };
    for (const line of input.split('\n').filter((line) => line.trim() !== '')) {
        const [lightText, othersText] = line.trim().split('-');
        const light = Number(lightText);
        for (const otherText of othersText.split(',')) {
            const other = Number(otherText);
            link(light, other);
            link(other, light);
        }
    }

    const size = Math.round(Math.sqrt(links.size));
    if (size * size !== links.size) throw new Error('not a square grid');

    const neighbors = (light: number): Set<number> => links.get(light)!;
    let corner = -1;
    for (const [light, others] of links) {
        if (others.size === 2) {
            corner = light;
            break;
        }
    }
    if (corner < 0) throw new Error('no corner');

    const placed = new Set<number>([corner]);
    const top: number[] = [corner];
    while (top.length < size) {
        const here = top[top.length - 1];
        let next = -1;
        for (const n of neighbors(here)) {
            if (neighbors(n).size < 4 && !placed.has(n)) {
                next = n;
                break;
            }
        }
        if (next < 0) throw new Error('not a grid');
        placed.add(next);
        top.push(next);
    }

    const grid: number[][] = [top];
    for (let i = 1; i < size; i++) {
        const row = grid[grid.length - 1].map((above) => {
            for (const n of neighbors(above)) {
                if (!placed.has(n)) return n;
            }
            throw new Error('not a grid');
        });
        for (const light of row) placed.add(light);
        grid.push(row);
    }
    return grid[Math.floor(size / 2)][Math.floor(size / 2)];
}

const input = readFileSync('../inputs/day6.txt', 'utf-8');
const result = solve(input);
console.log(result);
