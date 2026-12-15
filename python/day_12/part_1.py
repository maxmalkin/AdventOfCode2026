import heapq
from collections import deque

EXPANSIONS = 8
FAR = 2**64 - 1


def parse(input: str) -> dict:
    rooms = {}
    lines = input.splitlines()
    i = 0
    while i < len(lines):
        if lines[i].startswith('Room "'):
            name = lines[i][len('Room "')]
            i += 2
            template = []
            while lines[i] != "":
                template.append(lines[i])
                i += 1
            i += 1
            mundane = []
            while i < len(lines) and lines[i] != "":
                mundane.append(lines[i])
                i += 1
            rooms[name] = (template, mundane)
        else:
            i += 1
    return rooms


def doors(mundane: list) -> list:
    last = len(mundane) - 1
    left = next(r for r, row in enumerate(mundane) if row[0] == ".")
    right = next(r for r, row in enumerate(mundane) if row[last] == ".")
    top = mundane[0].index(".")
    bottom = mundane[last].index(".")
    return [(left, 0), (right, last), (0, top), (last, bottom)]


def along(side: int, door: tuple) -> int:
    return door[0] if side < 2 else door[1]


def base_summary(mundane: list) -> list:
    size = len(mundane)
    ds = doors(mundane)
    summary = []
    for a, start in enumerate(ds):
        dist = [[FAR] * size for _ in range(size)]
        dist[start[0]][start[1]] = 0
        queue = deque([start])
        while queue:
            r, c = queue.popleft()
            for nr, nc in [(r - 1, c), (r + 1, c), (r, c - 1), (r, c + 1)]:
                if (
                    0 <= nr < size
                    and 0 <= nc < size
                    and mundane[nr][nc] == "."
                    and dist[nr][nc] == FAR
                ):
                    dist[nr][nc] = dist[r][c] + 1
                    queue.append((nr, nc))
        for b, end in enumerate(ds):
            if a != b and dist[end[0]][end[1]] != FAR:
                summary.append(
                    ((a, along(a, start)), (b, along(b, end)), dist[end[0]][end[1]])
                )
    return summary


def compose(template: list, children: dict, size: int) -> list:
    n = len(template)
    ids = {}
    edges = []

    def id_of(key: tuple) -> int:
        found = ids.get(key)
        if found is None:
            edges.append([])
            found = ids[key] = len(edges) - 1
        return found

    for r in range(n):
        for c in range(n):
            for a, b, w in children[template[r][c]]:
                src = id_of((r, c, a[0], a[1]))
                to = id_of((r, c, b[0], b[1]))
                edges[src].append((to, w))

    for r, c, side, idx in list(ids):
        neighbor = None
        if side == 1 and c + 1 < n:
            neighbor = (r, c + 1, 0, idx)
        elif side == 3 and r + 1 < n:
            neighbor = (r + 1, c, 2, idx)
        if neighbor is not None and neighbor in ids:
            other = ids[neighbor]
            here = ids[(r, c, side, idx)]
            edges[here].append((other, 1))
            edges[other].append((here, 1))

    boundary = []
    for (r, c, side, idx), node in ids.items():
        port = None
        if (side == 0 and c == 0) or (side == 1 and c == n - 1):
            port = r * size + idx
        elif (side == 2 and r == 0) or (side == 3 and r == n - 1):
            port = c * size + idx
        if port is not None:
            boundary.append((node, (side, port)))

    summary = []
    for source, origin in boundary:
        dist = [FAR] * len(edges)
        dist[source] = 0
        heap = [(0, source)]
        while heap:
            d, node = heapq.heappop(heap)
            if d > dist[node]:
                continue
            for nxt, w in edges[node]:
                if d + w < dist[nxt]:
                    dist[nxt] = d + w
                    heapq.heappush(heap, (d + w, nxt))
        for target, to in boundary:
            if to != origin and dist[target] != FAR:
                summary.append((origin, to, dist[target]))
    return summary


def solve(input: str) -> int:
    rooms = parse(input)
    summaries = {name: base_summary(room[1]) for name, room in rooms.items()}
    size = len(rooms["T"][1])
    for _ in range(EXPANSIONS + 1):
        summaries = {
            name: compose(room[0], summaries, size) for name, room in rooms.items()
        }
        size *= len(rooms["T"][0])
    return min(w for origin, to, w in summaries["T"] if origin[0] == 0 and to[0] == 1)


if __name__ == "__main__":
    with open("../inputs/day12.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
