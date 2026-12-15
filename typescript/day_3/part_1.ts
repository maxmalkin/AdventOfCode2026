import { readFileSync } from 'fs';

function lines(text: string): string[] {
    const all = text.split('\n');
    if (all[all.length - 1] === '') all.pop();
    return all;
}

function solve(input: string): number {
    const grid = lines(input);
    const tree = (r: number, c: number): boolean => grid[r]?.[c] === '#';

    let squares = 0;
    for (let top = 0; top < grid.length; top++) {
        for (let left = 0; left < grid[top].length; left++) {
            if (!tree(top, left)) {
                continue;
            }
            for (let right = left + 1; right < grid[top].length; right++) {
                const bottom = top + (right - left);
                if (tree(top, right) && tree(bottom, left) && tree(bottom, right)) {
                    squares += 1;
                }
            }
        }
    }
    return squares;
}

const input = readFileSync('../inputs/day3.txt', 'utf-8');
const result = solve(input);
console.log(result);
