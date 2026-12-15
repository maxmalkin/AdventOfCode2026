import { readFileSync } from 'fs';

type Point = [number, number];
type Term = [string, number];

const TARGET = 'X';

function pair(text: string): Point {
    const at = text.indexOf(',');
    if (at < 0) throw new Error('no comma');
    return [Number(text.slice(0, at)), Number(text.slice(at + 1))];
}

function roundAway(value: number): number {
    return Math.sign(value) * Math.round(Math.abs(value));
}

function solve(input: string): string {
    const ids = new Map<string, number>();
    const equations: [[number, number][], Point][] = [];

    const all = input.split('\n');
    if (all[all.length - 1] === '') all.pop();
    for (const line of all) {
        const rule = line.split(/\s+/).filter(Boolean);
        let terms: Term[];
        let value: Point;
        if (rule.length === 4 && rule[1] === 'is' && rule[2] === 'at') {
            terms = [[rule[0], 1.0]];
            value = pair(rule[3]);
        } else if (rule.length === 5 && rule[1] === 'is' && rule[3] === 'from') {
            terms = [[rule[0], 1.0], [rule[4], -1.0]];
            value = pair(rule[2]);
        } else if (rule.length === 6 && rule[1] === 'is' && rule[2] === 'between' && rule[4] === 'and') {
            terms = [[rule[0], 2.0], [rule[3], -1.0], [rule[5], -1.0]];
            value = [0.0, 0.0];
        } else {
            throw new Error('bad line');
        }
        const numbered = terms.map(([name, factor]): [number, number] => {
            if (!ids.has(name)) ids.set(name, ids.size);
            return [ids.get(name)!, factor];
        });
        equations.push([numbered, value]);
    }

    const count = ids.size;
    const rows: number[][] = equations.map(([terms, [x, y]]) => {
        const row: number[] = new Array(count + 2).fill(0.0);
        for (const [id, factor] of terms) {
            row[id] += factor;
        }
        row[count] = x;
        row[count + 1] = y;
        return row;
    });

    let rank = 0;
    for (let col = 0; col < count; col++) {
        if (rank >= rows.length) break;
        let best = rank;
        for (let i = rank + 1; i < rows.length; i++) {
            if (Math.abs(rows[i][col]) >= Math.abs(rows[best][col])) best = i;
        }
        if (Math.abs(rows[best][col]) < 1e-9) {
            continue;
        }
        [rows[rank], rows[best]] = [rows[best], rows[rank]];
        const lead = rows[rank][col];
        const pivot: number[] = rows[rank].map((v) => v / lead);
        for (const row of rows) {
            const factor = row[col];
            if (factor !== 0.0) {
                for (let i = 0; i < row.length; i++) {
                    row[i] -= factor * pivot[i];
                }
            }
        }
        rows[rank] = pivot;
        rank += 1;
    }

    const target = ids.get(TARGET)!;
    const row = rows.find((row) => {
        for (let id = 0; id < count; id++) {
            const expected = id === target ? 1.0 : 0.0;
            if (Math.abs(row[id] - expected) >= 1e-6) return false;
        }
        return true;
    });
    if (!row) throw new Error('target not determined');
    return `${roundAway(row[count])},${roundAway(row[count + 1])}`;
}

const input = readFileSync('../inputs/day7.txt', 'utf-8');
const result = solve(input);
console.log(result);
