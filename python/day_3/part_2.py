def solve(input: str) -> int:
    trees = {
        (r, c)
        for r, line in enumerate(input.splitlines())
        for c, b in enumerate(line)
        if b == "#"
    }

    sides = 0
    for r1, c1 in trees:
        for r2, c2 in trees:
            dr, dc = r2 - r1, c2 - c1
            if (
                (dr, dc) != (0, 0)
                and (r1 + dc, c1 - dr) in trees
                and (r2 + dc, c2 - dr) in trees
            ):
                sides += 1
    return sides // 4


if __name__ == "__main__":
    with open("../inputs/day3.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
