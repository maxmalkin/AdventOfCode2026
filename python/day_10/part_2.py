import heapq
from collections import deque
from math import prod

MOVES = [(-1, 0), (1, 0), (0, -1), (0, 1)]
FAR = 2**32 - 1


class Room:
    def __init__(self, trans, before, start, shelter):
        self.trans = trans
        self.before = before
        self.start = start
        self.shelter = shelter


def tile(grid: list, r: int, c: int) -> str:
    if r < 0 or c < 0:
        raise IndexError("off the grid")
    return grid[r][c]


def find(grid: list, cells: list, tile: str) -> int:
    found = [i for i, (a, b) in enumerate(cells) if grid[a][b] == tile]
    assert len(found) == 1, "room needs one robot and one shelter"
    return found[0]


def rooms(grid: list) -> list:
    height, width = len(grid), len(grid[0])
    owner = [[-1] * width for _ in range(height)]
    local = [[0] * width for _ in range(height)]
    result = []
    for r in range(height):
        for c in range(width):
            if grid[r][c] == "#" or owner[r][c] != -1:
                continue
            id = len(result)
            cells = [(r, c)]
            owner[r][c] = id
            queue = deque([(r, c)])
            while queue:
                a, b = queue.popleft()
                for dr, dc in MOVES:
                    na, nb = a + dr, b + dc
                    if tile(grid, na, nb) != "#" and owner[na][nb] == -1:
                        owner[na][nb] = id
                        queue.append((na, nb))
                        cells.append((na, nb))
            for i, (a, b) in enumerate(cells):
                local[a][b] = i

            trans = [[], [], [], []]
            before = [None] * 4
            for d, (dr, dc) in enumerate(MOVES):
                before[d] = [[] for _ in cells]
                for i, (a, b) in enumerate(cells):
                    na, nb = a + dr, b + dc
                    to = i if tile(grid, na, nb) == "#" else local[na][nb]
                    trans[d].append(to)
                    before[d][to].append(i)
            result.append(
                Room(trans, before, find(grid, cells, "@"), find(grid, cells, "S"))
            )
    return result


def pair_distances(x: Room, y: Room) -> list:
    width = len(y.trans[0])
    dist = [FAR] * (len(x.trans[0]) * width)
    dist[x.shelter * width + y.shelter] = 0
    queue = deque([(x.shelter, y.shelter)])
    while queue:
        a, b = queue.popleft()
        here = dist[a * width + b]
        for d in range(4):
            ys = y.before[d][b]
            for pa in x.before[d][a]:
                base = pa * width
                for pb in ys:
                    if dist[base + pb] == FAR:
                        dist[base + pb] = here + 1
                        queue.append((pa, pb))
    return dist


def region_cost(region: str) -> int:
    grid = region.splitlines()
    rs = rooms(grid)
    count = len(rs)

    tables = []
    for i in range(count):
        for j in range(i + 1, count):
            tables.append((i, j, len(rs[j].trans[0]), pair_distances(rs[i], rs[j])))

    def estimate(state: tuple) -> int:
        return max(
            (dist[state[i] * width + state[j]] for i, j, width, dist in tables),
            default=0,
        )

    start = tuple(room.start for room in rs)
    goal = tuple(room.shelter for room in rs)
    best = {start: 0}
    heap = [(estimate(start), 0, start)]
    while heap:
        _, steps, state = heapq.heappop(heap)
        if state == goal:
            return steps
        if best[state] < steps:
            continue
        for d in range(4):
            nxt = tuple(room.trans[d][at] for at, room in zip(state, rs))
            left = estimate(nxt)
            if left == FAR:
                continue
            known = best.get(nxt)
            if known is None or steps + 1 < known:
                best[nxt] = steps + 1
                heapq.heappush(heap, (steps + 1 + left, steps + 1, nxt))
    raise RuntimeError("no way to shelter")


def solve(input: str) -> int:
    regions = [region for region in input.split("\n\n") if region.strip()]
    return prod(region_cost(region) for region in regions)


if __name__ == "__main__":
    with open("../inputs/day10.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
