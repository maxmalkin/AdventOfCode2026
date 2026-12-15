ANCHORS = [(1, (47, 30)), (2, (29, 59)), (3, (56, 35))]
TARGET = 2026


def build_grid(input: str) -> list:
    links = {}
    for line in input.splitlines():
        if not line.strip():
            continue
        light, others = line.strip().split("-", 1)
        light = int(light)
        for other in others.split(","):
            other = int(other)
            links.setdefault(light, set()).add(other)
            links.setdefault(other, set()).add(light)

    size = round(len(links) ** 0.5)
    assert size * size == len(links), "not a square grid"

    corner = next(light for light, neighbors in links.items() if len(neighbors) == 2)
    placed = {corner}
    top = [corner]
    while len(top) < size:
        here = top[-1]
        nxt = next(n for n in links[here] if len(links[n]) < 4 and n not in placed)
        placed.add(nxt)
        top.append(nxt)

    grid = [top]
    for _ in range(1, size):
        row = [next(n for n in links[above] if n not in placed) for above in grid[-1]]
        placed.update(row)
        grid.append(row)
    return grid


def turn(pos: tuple, orient: tuple) -> tuple:
    swap, flip_x, flip_y = orient
    col, row = pos
    a, b = (row, col) if swap else (col, row)
    return (a * flip_x, b * flip_y)


def place(pos: tuple, orient: tuple, shift: tuple) -> tuple:
    x, y = turn(pos, orient)
    return (x + shift[0], y + shift[1])


def solve(input: str) -> str:
    at = {}
    for row, lights in enumerate(build_grid(input)):
        for col, light in enumerate(lights):
            at[light] = (col, row)

    for swap in [False, True]:
        for flip_x in [1, -1]:
            for flip_y in [1, -1]:
                orient = (swap, flip_x, flip_y)
                first, goal = ANCHORS[0]
                tx, ty = turn(at[first], orient)
                shift = (goal[0] - tx, goal[1] - ty)
                if all(
                    place(at[light], orient, shift) == goal for light, goal in ANCHORS
                ):
                    x, y = place(at[TARGET], orient, shift)
                    return f"{x},{y}"
    raise RuntimeError("no orientation fits")


if __name__ == "__main__":
    with open("../inputs/day6.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
