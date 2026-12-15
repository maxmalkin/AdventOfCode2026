import { readFileSync } from 'fs';

const EXPANSIONS = 8;
const UNREACHED = (1n << 64n) - 1n;

type Port = [number, number];
type Summary = [Port, Port, bigint][];
type Key = [number, number, number, number];

interface Room {
    template: string[];
    mundane: string[];
}

class Heap {
    private items: [bigint, number][] = [];

    push(item: [bigint, number]): void {
        const items = this.items;
        items.push(item);
        let at = items.length - 1;
        while (at > 0) {
            const up = (at - 1) >> 1;
            if (items[at][0] >= items[up][0]) break;
            [items[at], items[up]] = [items[up], items[at]];
            at = up;
        }
    }

    pop(): [bigint, number] | undefined {
        const items = this.items;
        const top = items[0];
        const last = items.pop();
        if (items.length > 0 && last) {
            items[0] = last;
            let at = 0;
            for (;;) {
                const left = 2 * at + 1;
                const right = left + 1;
                let small = at;
                if (left < items.length && items[left][0] < items[small][0]) small = left;
                if (right < items.length && items[right][0] < items[small][0]) small = right;
                if (small === at) break;
                [items[at], items[small]] = [items[small], items[at]];
                at = small;
            }
        }
        return top;
    }
}

function parse(input: string): Map<string, Room> {
    const rooms = new Map<string, Room>();
    const lines = input.split('\n');
    if (lines[lines.length - 1] === '') lines.pop();
    let i = 0;
    while (i < lines.length) {
        if (lines[i].startsWith('Room "')) {
            const name = lines[i][6];
            i += 2;
            const template: string[] = [];
            while (lines[i] !== '') {
                template.push(lines[i]);
                i += 1;
            }
            i += 1;
            const mundane: string[] = [];
            while (i < lines.length && lines[i] !== '') {
                mundane.push(lines[i]);
                i += 1;
            }
            rooms.set(name, { template, mundane });
        } else {
            i += 1;
        }
    }
    return rooms;
}

function doors(mundane: string[]): [number, number][] {
    const last = mundane.length - 1;
    const left = mundane.findIndex((row) => row[0] === '.');
    const right = mundane.findIndex((row) => row[last] === '.');
    const top = [...mundane[0]].findIndex((c) => c === '.');
    const bottom = [...mundane[last]].findIndex((c) => c === '.');
    if (left < 0) throw new Error('no left door');
    if (right < 0) throw new Error('no right door');
    if (top < 0) throw new Error('no top door');
    if (bottom < 0) throw new Error('no bottom door');
    return [
        [left, 0],
        [right, last],
        [0, top],
        [last, bottom],
    ];
}

function along(side: number, door: [number, number]): number {
    return side < 2 ? door[0] : door[1];
}

function baseSummary(mundane: string[]): Summary {
    const size = mundane.length;
    const all = doors(mundane);
    const summary: Summary = [];
    all.forEach((start, a) => {
        const dist: number[][] = mundane.map(() => new Array(size).fill(Infinity));
        dist[start[0]][start[1]] = 0;
        const queue: [number, number][] = [start];
        for (let head = 0; head < queue.length; head++) {
            const [r, c] = queue[head];
            const candidates: [number, number][] = [
                [r - 1, c],
                [r + 1, c],
                [r, c - 1],
                [r, c + 1],
            ];
            for (const [nr, nc] of candidates) {
                if (nr >= 0 && nr < size && nc >= 0 && nc < size && mundane[nr][nc] === '.' && dist[nr][nc] === Infinity) {
                    dist[nr][nc] = dist[r][c] + 1;
                    queue.push([nr, nc]);
                }
            }
        }
        all.forEach((end, b) => {
            if (a !== b && dist[end[0]][end[1]] !== Infinity) {
                summary.push([[a, along(a, start)], [b, along(b, end)], BigInt(dist[end[0]][end[1]])]);
            }
        });
    });
    return summary;
}

function compose(template: string[], children: Map<string, Summary>, size: number): Summary {
    const n = template.length;
    const ids = new Map<string, number>();
    const keys: Key[] = [];
    const edges: [number, bigint][][] = [];
    const idOf = (key: Key): number => {
        const text = key.join(',');
        let id = ids.get(text);
        if (id === undefined) {
            id = edges.length;
            ids.set(text, id);
            keys.push(key);
            edges.push([]);
        }
        return id;
    };

    for (let r = 0; r < n; r++) {
        for (let c = 0; c < n; c++) {
            for (const [a, b, w] of children.get(template[r][c])!) {
                const from = idOf([r, c, a[0], a[1]]);
                const to = idOf([r, c, b[0], b[1]]);
                edges[from].push([to, w]);
            }
        }
    }

    for (const [r, c, side, idx] of keys.slice()) {
        let neighbor: Key | null = null;
        if (side === 1 && c + 1 < n) neighbor = [r, c + 1, 0, idx];
        else if (side === 3 && r + 1 < n) neighbor = [r + 1, c, 2, idx];
        if (neighbor) {
            const other = ids.get(neighbor.join(','));
            if (other !== undefined) {
                const here = ids.get([r, c, side, idx].join(','))!;
                edges[here].push([other, 1n]);
                edges[other].push([here, 1n]);
            }
        }
    }

    const boundary: [number, Port][] = [];
    for (const [r, c, side, idx] of keys) {
        let port: number | null = null;
        if (side === 0 && c === 0) port = r * size + idx;
        else if (side === 1 && c === n - 1) port = r * size + idx;
        else if (side === 2 && r === 0) port = c * size + idx;
        else if (side === 3 && r === n - 1) port = c * size + idx;
        if (port !== null) {
            boundary.push([ids.get([r, c, side, idx].join(','))!, [side, port]]);
        }
    }

    const summary: Summary = [];
    for (const [source, from] of boundary) {
        const dist = new BigUint64Array(edges.length).fill(UNREACHED);
        dist[source] = 0n;
        const heap = new Heap();
        heap.push([0n, source]);
        for (let top = heap.pop(); top; top = heap.pop()) {
            const [d, node] = top;
            if (d > dist[node]) {
                continue;
            }
            for (const [next, w] of edges[node]) {
                if (d + w < dist[next]) {
                    dist[next] = d + w;
                    heap.push([d + w, next]);
                }
            }
        }
        for (const [target, to] of boundary) {
            if ((to[0] !== from[0] || to[1] !== from[1]) && dist[target] !== UNREACHED) {
                summary.push([from, to, dist[target]]);
            }
        }
    }
    return summary;
}

function solve(input: string): bigint {
    const rooms = parse(input);
    let summaries = new Map<string, Summary>();
    for (const [name, room] of rooms) {
        summaries.set(name, baseSummary(room.mundane));
    }
    const trunk = rooms.get('T')!;
    let size = trunk.mundane.length;
    for (let round = 0; round <= EXPANSIONS; round++) {
        const next = new Map<string, Summary>();
        for (const [name, room] of rooms) {
            next.set(name, compose(room.template, summaries, size));
        }
        summaries = next;
        size *= trunk.template.length;
    }
    let best = UNREACHED;
    for (const [from, to, w] of summaries.get('T')!) {
        if (from[0] === 0 && to[0] === 1 && w < best) best = w;
    }
    if (best === UNREACHED) throw new Error('no route');
    return best;
}

const input = readFileSync('../inputs/day12.txt', 'utf-8');
const result = solve(input);
console.log(result.toString());
