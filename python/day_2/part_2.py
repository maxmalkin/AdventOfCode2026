def solve(input: str) -> int:
    counts = [0] * 6
    for c in input.strip():
        counts["roygbv".index(c)] += 1

    pos = 0
    total = 0
    for _ in range(sum(counts)):
        dist = next(d for d in range(6, 0, -1) if counts[(pos + d) % 6] > 0)
        pos = (pos + dist) % 6
        counts[pos] -= 1
        total += dist
    return total


if __name__ == "__main__":
    with open("../inputs/day2.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
