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


def solve(input: str) -> int:
    grid = input.splitlines()
    height = len(grid)
    width = len(grid[0])
    all_shapes = 0
    for shape in SHAPES:
        all_shapes |= 1 << shape[2]
    by_char = {shape[0]: 1 << shape[2] for shape in SHAPES}

    options = []
    for row in grid:
        line = []
        for c in row:
            if c == "#":
                line.append(1)
            elif c == ".":
                line.append(all_shapes)
            else:
                line.append(by_char[c])
        options.append(line)

    changed = True
    while changed:
        changed = False
        for r in range(height):
            for c in range(width):
                around = tuple(
                    options[r + dr][c + dc]
                    if 0 <= r + dr < height and 0 <= c + dc < width
                    else -1
                    for _, dr, dc in STEPS
                )
                kept = keep(options[r][c], around)
                if kept != options[r][c]:
                    options[r][c] = kept
                    changed = True

    cost_of = {shape[2]: shape[1] for shape in SHAPES}
    total = 0
    for r in range(height):
        for c in range(width):
            o = options[r][c]
            if grid[r][c] != "#" and o & (o - 1) == 0:
                total += cost_of[o.bit_length() - 1] * (1 + r + 1000 * c)
    return total


if __name__ == "__main__":
    with open("../inputs/day9.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
