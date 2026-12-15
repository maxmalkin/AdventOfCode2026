from math import isqrt

OFFSET = 100_000_000_000_000


def letter(seed: str, index: int) -> str:
    while index >= len(seed):
        past = index - len(seed)
        step = (1 + isqrt(8 * past + 1)) // 2
        into = past - step * (step - 1) // 2
        index = 2 * step - 2 - into
    return seed[index]


def solve(input: str) -> str:
    values = [line.split(": ", 1)[1].strip() for line in input.splitlines()[:3]]
    seed = values[0]
    start = int(values[1])
    length = int(values[2])

    first = start + OFFSET - 1
    return "".join(letter(seed, index) for index in range(first, first + length))


if __name__ == "__main__":
    with open("../inputs/day8.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
