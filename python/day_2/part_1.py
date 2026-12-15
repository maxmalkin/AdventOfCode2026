def solve(input: str) -> int:
    pos = 0
    total = 0
    for c in input.strip():
        nxt = "roygbv".index(c)
        total += (nxt + 5 - pos) % 6 + 1
        pos = nxt
    return total


if __name__ == "__main__":
    with open("../inputs/day2.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
