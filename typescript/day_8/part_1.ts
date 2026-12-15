import { readFileSync } from 'fs';

function value(line: string): string {
    const at = line.indexOf(': ');
    if (at < 0) throw new Error('no value');
    return line.slice(at + 2).trim();
}

function solve(input: string): string {
    const all = input.split('\n');
    if (all[all.length - 1] === '') all.pop();
    const values = all.slice(0, 3).map(value);
    const text: string[] = [...values[0]];
    const start = Number(values[1]);
    const length = Number(values[2]);

    const end = start - 1 + length;
    let step = 1;
    while (text.length < end) {
        const copy = text.slice(step - 1, 2 * step - 1);
        copy.reverse();
        text.push(...copy);
        step += 1;
    }

    return text.slice(start - 1, end).join('');
}

const input = readFileSync('../inputs/day8.txt', 'utf-8');
const result = solve(input);
console.log(result);
