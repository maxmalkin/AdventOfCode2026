import { readFileSync } from 'fs';

type Point = [number, number];

const ANCHORS: [number, Point][] = [
    [1, [47, 30]],
    [2, [29, 59]],
    [3, [56, 35]],
];
const TARGET = 2026;

function buildGrid(input: string): number[][] {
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
    return grid;
}

function solve(input: string): string {
    const at = new Map<number, Point>();
    buildGrid(input).forEach((lights, row) => {
        lights.forEach((light, col) => at.set(light, [col, row]));
    });

    for (const swap of [false, true]) {
        for (const flipX of [1, -1]) {
            for (const flipY of [1, -1]) {
                const turn = ([col, row]: Point): Point => {
                    const [a, b] = swap ? [row, col] : [col, row];
                    return [a * flipX, b * flipY];
                };
                const [first, goal] = ANCHORS[0];
                const [tx, ty] = turn(at.get(first)!);
                const dx = goal[0] - tx;
                const dy = goal[1] - ty;
                const place = (light: number): Point => {
                    const [x, y] = turn(at.get(light)!);
                    return [x + dx, y + dy];
                };
                const fits = ANCHORS.every(([light, anchor]) => {
                    const [x, y] = place(light);
                    return x === anchor[0] && y === anchor[1];
                });
                if (fits) {
                    const [x, y] = place(TARGET);
                    return `${x},${y}`;
                }
            }
        }
    }
    throw new Error('no orientation fits');
}

const input = readFileSync('../inputs/day6.txt', 'utf-8');
const result = solve(input);
console.log(result);
