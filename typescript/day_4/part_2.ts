import { readFileSync } from 'fs';

function consistent(code: string, len: number): boolean {
    for (let start = 0; start < len; start++) {
        let first = '';
        for (let i = start; i < code.length; i += len) {
            const c = code[i];
            if (c === '?') continue;
            if (first === '') first = c;
            else if (c !== first) return false;
        }
    }
    return true;
}

function shortest(code: string): number {
    for (let len = 1; len < code.length; len++) {
        if (consistent(code, len)) return len;
    }
    return code.length;
}

function solve(input: string): number {
    const all = input.split('\n');
    if (all[all.length - 1] === '') all.pop();
    const code = all.map((line) => line.trim()).join('');
    return shortest(code);
}

const input = readFileSync('../inputs/day4.txt', 'utf-8');
const result = solve(input);
console.log(result);
