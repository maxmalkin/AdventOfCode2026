import { readFileSync } from 'fs';

function number(digits: string): bigint {
    return BigInt(digits);
}

function press(value: bigint, button: string): bigint {
    if (button === 'oct') {
        return number(value.toString(8));
    } else if (button === 'bksp') {
        return value / 10n;
    } else if (button.startsWith('*')) {
        return value * number(button.slice(1));
    } else if (button.startsWith('/')) {
        return value / number(button.slice(1));
    } else if (button.includes('->')) {
        const at = button.indexOf('->');
        const from = button.slice(0, at);
        const to = button.slice(at + 2);
        return number(value.toString().replaceAll(from, to));
    } else {
        return number(`${value}${button}`);
    }
}

function solve(input: string): bigint {
    const buttons: string[] = input
        .split(/\s+/)
        .filter(Boolean)
        .map((button) => button.replace(/^[\[\]]+|[\[\]]+$/g, ''));

    const seen = new Set<bigint>([0n]);
    const pending: bigint[] = [0n];
    while (pending.length > 0) {
        const value = pending.pop() as bigint;
        for (const button of buttons) {
            const next = press(value, button);
            if (next <= 9999n && !seen.has(next)) {
                seen.add(next);
                pending.push(next);
            }
        }
    }
    let total = 0n;
    for (const value of seen) total += value;
    return total;
}

const input = readFileSync('../inputs/day5.txt', 'utf-8');
const result = solve(input);
console.log(result.toString());
