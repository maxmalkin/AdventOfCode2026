def shortest(code: str) -> int:
    for length in range(1, len(code)):
        if all(consistent(code[start::length]) for start in range(length)):
            return length
    return len(code)


def consistent(chars: str) -> bool:
    known = [c for c in chars if c != "?"]
    return all(c == known[0] for c in known)


def solve(input: str) -> int:
    return sum(shortest(line.strip()) for line in input.splitlines())


if __name__ == "__main__":
    with open("../inputs/day4.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
