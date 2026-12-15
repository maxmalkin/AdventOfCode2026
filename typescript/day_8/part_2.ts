import { readFileSync } from 'fs';

const OFFSET = 100_000_000_000_000;

function isqrt(n: number): number {
    let root = Math.floor(Math.sqrt(n));
    while (root * root > n) root--;
    while ((root + 1) * (root + 1) <= n) root++;
    return root;
}

function letter(seed: string, start: number): string {
    let index = start;
    while (index >= seed.length) {
        const past = index - seed.length;
        const step = Math.floor((1 + isqrt(8 * past + 1)) / 2);
        const into = past - (step * (step - 1)) / 2;
        index = 2 * step - 2 - into;
    }
    return seed[index];
}

function value(line: string): string {
    const at = line.indexOf(': ');
    if (at < 0) throw new Error('no value');
    return line.slice(at + 2).trim();
}

function solve(input: string): string {
    const all = input.split('\n');
    if (all[all.length - 1] === '') all.pop();
    const values = all.slice(0, 3).map(value);
    const seed = values[0];
    const start = Number(values[1]);
    const length = Number(values[2]);

    const first = start + OFFSET - 1;
    let result = '';
    for (let index = first; index < first + length; index++) {
        result += letter(seed, index);
    }
    return result;
}

const input = readFileSync('../inputs/day8.txt', 'utf-8');
const result = solve(input);
console.log(result);
