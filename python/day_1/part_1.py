from math import prod


def solve(input: str) -> int:
    counts = {}
    for id in input.split():
        id = int(id)
        counts[id] = counts.get(id, 0) + 1

    ranked = sorted(counts.items(), key=lambda item: -item[1])

    return prod(id for id, _ in ranked[:3])


if __name__ == "__main__":
    with open("../inputs/day1.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
