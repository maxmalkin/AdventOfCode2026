def solve(input: str) -> int:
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
    return grid[size // 2][size // 2]


if __name__ == "__main__":
    with open("../inputs/day6.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
