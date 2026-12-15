import { readFileSync } from 'fs';

type Point = [number, number];

function pair(text: string): Point {
    const at = text.indexOf(',');
    if (at < 0) throw new Error('no comma');
    return [Number(text.slice(0, at)), Number(text.slice(at + 1))];
}

function solve(input: string): string {
    const all = input.split('\n');
    if (all[all.length - 1] === '') all.pop();
    const rules: string[][] = all.map((line) => line.split(/\s+/).filter(Boolean));
    const known = new Map<string, Point>();

    while (!known.has('SHOVEL')) {
        const before = known.size;
        for (const rule of rules) {
            let found: [string, Point] | undefined;
            if (rule.length === 4 && rule[1] === 'is' && rule[2] === 'at') {
                found = [rule[0], pair(rule[3])];
            } else if (rule.length === 5 && rule[1] === 'is' && rule[3] === 'from') {
                const base = known.get(rule[4]);
                if (base) {
                    const [dx, dy] = pair(rule[2]);
                    found = [rule[0], [base[0] + dx, base[1] + dy]];
                }
            } else if (rule.length === 6 && rule[1] === 'is' && rule[2] === 'between' && rule[4] === 'and') {
                const p = known.get(rule[3]);
                const q = known.get(rule[5]);
                if (p && q) {
                    found = [rule[0], [Math.trunc((p[0] + q[0]) / 2), Math.trunc((p[1] + q[1]) / 2)]];
                }
            } else {
                throw new Error('bad line');
            }
            if (found) {
                known.set(found[0], found[1]);
            }
        }
        if (known.size <= before) throw new Error('SHOVEL unreachable');
    }

    const [x, y] = known.get('SHOVEL')!;
    return `${x},${y}`;
}

const input = readFileSync('../inputs/day7.txt', 'utf-8');
const result = solve(input);
console.log(result);
