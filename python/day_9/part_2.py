import sys

SHAPES = [
    ("|", 2, 3),
    ("-", 3, 12),
    ("F", 5, 10),
    ("7", 7, 6),
    ("L", 11, 9),
    ("J", 13, 5),
]

STEPS = [(1, -1, 0), (2, 1, 0), (4, 0, -1), (8, 0, 1)]
OPPOSITE = {1: 2, 2: 1, 4: 8, 8: 4}
CACHE = {}


def keep(options: int, around: tuple) -> int:
    key = (options, around)
    kept = CACHE.get(key)
    if kept is not None:
        return kept
    kept = 0
    for mask in range(16):
        if options >> mask & 1 == 0:
            continue
        fits = True
        for (bit, _, _), other in zip(STEPS, around):
            connects = mask & bit != 0
            if other < 0:
                ok = not connects
            else:
                ok = any(
                    other >> m & 1 and (m & OPPOSITE[bit] != 0) == connects
                    for m in range(16)
                )
            if not ok:
                fits = False
                break
        if fits:
            kept |= 1 << mask
    CACHE[key] = kept
    return kept


class Board:
    def __init__(self, height: int, width: int):
        self.height = height
        self.width = width
        self.near = []
        for index in range(height * width):
            self.near.append([self.neighbor(index, dr, dc) for _, dr, dc in STEPS])

    def neighbor(self, index: int, dr: int, dc: int) -> int:
        r = index // self.width + dr
        c = index % self.width + dc
        if r < 0 or c < 0 or r >= self.height or c >= self.width:
            return -1
        return r * self.width + c

    def propagate(self, options: list, queue: list) -> bool:
        near = self.near
        while queue:
            index = queue.pop()
            around = tuple(options[n] if n >= 0 else -1 for n in near[index])
            kept = keep(options[index], around)
            if kept == 0:
                return False
            if kept != options[index]:
                options[index] = kept
                queue.append(index)
                queue.extend(n for n in near[index] if n >= 0)
        return True

    def single_loop(self, options: list) -> bool:
        masks = [o.bit_length() - 1 if o else 0 for o in options]
        total = sum(1 for m in masks if m != 0)
        start = next((i for i, m in enumerate(masks) if m != 0), None)
        if start is None:
            return False
        seen = 0
        at = start
        from_bit = 0
        while True:
            seen += 1
            for k, (bit, _, _) in enumerate(STEPS):
                if masks[at] & bit != 0 and bit != from_bit:
                    break
            else:
                raise RuntimeError("no exit")
            at = self.near[at][k]
            from_bit = OPPOSITE[bit]
            if at == start:
                return seen == total

    def no_early_loop(self, options: list) -> bool:
        total = sum(1 for o in options if o != 1)
        parent = list(range(len(options)))
        size = [1] * len(options)
        near = self.near
        for index in range(len(options)):
            o = options[index]
            if o & (o - 1) != 0 or o == 1:
                continue
            mask = o.bit_length() - 1
            for bit, k in ((2, 1), (8, 3)):
                if mask & bit == 0:
                    continue
                n = near[index][k]
                no = options[n]
                if no & (no - 1) != 0:
                    continue
                a = index
                while parent[a] != a:
                    parent[a] = parent[parent[a]]
                    a = parent[a]
                b = n
                while parent[b] != b:
                    parent[b] = parent[parent[b]]
                    b = parent[b]
                if a == b:
                    if size[a] != total:
                        return False
                else:
                    parent[a] = b
                    size[b] += size[a]
        return True

    def search(self, options: list) -> list:
        index = next((i for i, o in enumerate(options) if o & (o - 1) != 0), None)
        if index is None:
            return options if self.single_loop(options) else None
        for mask in range(16):
            if options[index] >> mask & 1 == 0:
                continue
            trial = options.copy()
            trial[index] = 1 << mask
            queue = [index] + [n for n in self.near[index] if n >= 0]
            if self.propagate(trial, queue) and self.no_early_loop(trial):
                found = self.search(trial)
                if found is not None:
                    return found
        return None


def solve(input: str) -> int:
    sys.setrecursionlimit(1_000_000)
    grid = input.splitlines()
    board = Board(len(grid), len(grid[0]))

    all_shapes = 0
    for shape in SHAPES:
        all_shapes |= 1 << shape[2]
    by_char = {shape[0]: 1 << shape[2] for shape in SHAPES}

    options = []
    for row in grid:
        for c in row:
            if c == "#":
                options.append(1)
            elif c == ".":
                options.append(all_shapes)
            else:
                options.append(by_char[c])

    assert board.propagate(options, list(range(len(options)))), "contradiction"
    options = board.search(options)
    assert options is not None, "no loop"

    cost_of = {shape[2]: shape[1] for shape in SHAPES}
    total = 0
    for index, option in enumerate(options):
        mask = (option & -option).bit_length() - 1
        if mask != 0:
            r, c = divmod(index, board.width)
            total += cost_of[mask] * (1 + r + 1000 * c)
    return total


if __name__ == "__main__":
    with open("../inputs/day9.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
