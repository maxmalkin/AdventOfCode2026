import { readFileSync } from 'fs';

function solve(input: string): number {
    let pos = 0;
    let total = 0;
    for (const c of input.trim()) {
        const next = 'roygbv'.indexOf(c);
        if (next < 0) throw new Error('bad color');
        total += ((next + 5 - pos) % 6) + 1;
        pos = next;
    }
    return total;
}

const input = readFileSync('../inputs/day2.txt', 'utf-8');
const result = solve(input);
console.log(result);
