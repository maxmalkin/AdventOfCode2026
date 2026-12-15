import { readFileSync } from 'fs';

type Spans = [bigint, bigint][];

const WIDE = 1n << 100n;

function max(a: bigint, b: bigint): bigint {
    return a > b ? a : b;
}

function min(a: bigint, b: bigint): bigint {
    return a < b ? a : b;
}

function clip(spans: Spans, low: bigint, high: bigint): Spans {
    const result: Spans = [];
    for (const [first, second] of spans) {
        const a = max(first, low);
        const b = min(second, high);
        if (a <= b) result.push([a, b]);
    }
    return result;
}

function compare(x: bigint, y: bigint): number {
    return x < y ? -1 : x > y ? 1 : 0;
}

function merge(spans: Spans): Spans {
    spans.sort((p, q) => compare(p[0], q[0]) || compare(p[1], q[1]));
    const merged: Spans = [];
    for (const [a, b] of spans) {
        const last = merged[merged.length - 1];
        if (last && a <= last[1] + 1n) {
            last[1] = max(last[1], b);
        } else {
            merged.push([a, b]);
        }
    }
    return merged;
}

function solve(input: string): bigint {
    let spans: Spans = [[2026n, 2026n]];
    const all = input.split('\n');
    if (all[all.length - 1] === '') all.pop();
    for (const line of all.reverse()) {
        if (!line.startsWith('acc = ')) throw new Error('no prefix');
        const body = line.slice('acc = '.length);
        const at = body.indexOf(' if acc ');
        const op = at < 0 ? body : body.slice(0, at);
        const condition = at < 0 ? null : body.slice(at + ' if acc '.length);

        let before: Spans;
        if (op.startsWith('acc + ')) {
            const x = BigInt(op.slice('acc + '.length));
            before = spans.map(([a, b]): [bigint, bigint] => [a - x, b - x]);
        } else {
            if (!op.endsWith(' - acc')) throw new Error('bad op');
            const x = BigInt(op.slice(0, op.length - ' - acc'.length));
            before = spans.map(([a, b]): [bigint, bigint] => [x - b, x - a]);
        }

        if (condition === null) {
            spans = before;
        } else {
            const space = condition.indexOf(' ');
            if (space < 0) throw new Error('bad condition');
            const sign = condition.slice(0, space);
            const limit = BigInt(condition.slice(space + 1));
            const [run, skip]: [[bigint, bigint], [bigint, bigint]] =
                sign === '<' ? [[-WIDE, limit - 1n], [limit, WIDE]] : [[limit + 1n, WIDE], [-WIDE, limit]];
            spans = [...clip(before, run[0], run[1]), ...clip(spans, skip[0], skip[1])];
        }
        spans = merge(spans);
    }
    let total = 0n;
    for (const [a, b] of spans) total += b - a + 1n;
    return total;
}

const input = readFileSync('../inputs/day11.txt', 'utf-8');
const result = solve(input);
console.log(result.toString());
