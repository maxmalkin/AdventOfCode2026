import { readFileSync } from 'fs';

function solve(input: string): bigint {
    const counts = new Map<bigint, number>();
    for (const word of input.split(/\s+/).filter(Boolean)) {
        const id = BigInt(word);
        counts.set(id, (counts.get(id) ?? 0) + 1);
    }

    const ranked: [bigint, number][] = [...counts].sort((a, b) => b[1] - a[1]);

    return ranked.slice(0, 3).reduce((product, [id]) => product * id, 1n);
}

const input = readFileSync('../inputs/day1.txt', 'utf-8');
const result = solve(input);
console.log(result.toString());
