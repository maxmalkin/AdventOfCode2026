import { readFileSync } from 'fs';

function solve(input: string): bigint {
    let acc = 2026n;
    const all = input.split('\n');
    if (all[all.length - 1] === '') all.pop();
    for (const line of all) {
        if (!line.startsWith('acc = ')) throw new Error('no prefix');
        const body = line.slice('acc = '.length);
        const at = body.indexOf(' if acc ');
        const op = at < 0 ? body : body.slice(0, at);
        const condition = at < 0 ? null : body.slice(at + ' if acc '.length);
        if (condition !== null) {
            const space = condition.indexOf(' ');
            if (space < 0) throw new Error('bad condition');
            const sign = condition.slice(0, space);
            const limit = BigInt(condition.slice(space + 1));
            const holds = sign === '<' ? acc < limit : acc > limit;
            if (!holds) {
                continue;
            }
        }
        if (op.startsWith('acc + ')) {
            acc += BigInt(op.slice('acc + '.length));
        } else {
            if (!op.endsWith(' - acc')) throw new Error('bad op');
            const x = op.slice(0, op.length - ' - acc'.length);
            acc = BigInt(x) - acc;
        }
    }
    return acc;
}

const input = readFileSync('../inputs/day11.txt', 'utf-8');
const result = solve(input);
console.log(result.toString());
