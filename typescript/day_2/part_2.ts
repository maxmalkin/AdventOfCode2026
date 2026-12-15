import { readFileSync } from 'fs';

function solve(input: string): number {
    const counts: number[] = [0, 0, 0, 0, 0, 0];
    for (const c of input.trim()) {
        const color = 'roygbv'.indexOf(c);
        if (color < 0) throw new Error('bad color');
        counts[color] += 1;
    }

    let pos = 0;
    let total = 0;
    const colors = counts.reduce((a, b) => a + b, 0);
    for (let i = 0; i < colors; i++) {
        let dist = 6;
        while (dist >= 1 && counts[(pos + dist) % 6] <= 0) dist--;
        if (dist < 1) throw new Error('no colors left');
        pos = (pos + dist) % 6;
        counts[pos] -= 1;
        total += dist;
    }
    return total;
}

const input = readFileSync('../inputs/day2.txt', 'utf-8');
const result = solve(input);
console.log(result);
