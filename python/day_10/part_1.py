from collections import deque
from math import prod

FAR = 2**64 - 1


def region_cost(region: str) -> int:
    grid = region.splitlines()
    robots = []
    shelters = []
    for r, row in enumerate(grid):
        for c, tile in enumerate(row):
            if tile == "@":
                robots.append((r, c))
            elif tile == "S":
                shelters.append((r, c))

    costs = []
    for start in robots:
        dist = [[FAR] * len(grid[0]) for _ in grid]
        dist[start[0]][start[1]] = 0
        queue = deque([start])
        while queue:
            r, c = queue.popleft()
            for nr, nc in [(r - 1, c), (r + 1, c), (r, c - 1), (r, c + 1)]:
                if nr < 0 or nc < 0:
                    raise IndexError("off the grid")
                if grid[nr][nc] != "#" and dist[nr][nc] == FAR:
                    dist[nr][nc] = dist[r][c] + 1
                    queue.append((nr, nc))
        costs.append([dist[r][c] for r, c in shelters])

    best = [FAR] * (1 << len(shelters))
    best[0] = 0
    for mask in range(len(best)):
        if best[mask] == FAR:
            continue
        robot = mask.bit_count()
        if robot == len(robots):
            continue
        for s, cost in enumerate(costs[robot]):
            if mask >> s & 1 == 0 and cost != FAR:
                nxt = mask | 1 << s
                best[nxt] = min(best[nxt], best[mask] + cost)

    done = [cost for mask, cost in enumerate(best) if mask.bit_count() == len(robots)]
    return min(done)


def solve(input: str) -> int:
    regions = [region for region in input.split("\n\n") if region.strip()]
    return prod(region_cost(region) for region in regions)


if __name__ == "__main__":
    with open("../inputs/day10.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
