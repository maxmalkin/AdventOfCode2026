def solve(input: str) -> str:
    values = [line.split(": ", 1)[1].strip() for line in input.splitlines()[:3]]
    text = values[0]
    start = int(values[1])
    length = int(values[2])

    end = start - 1 + length
    step = 1
    while len(text) < end:
        text += text[step - 1 : 2 * step - 1][::-1]
        step += 1

    return text[start - 1 : end]


if __name__ == "__main__":
    with open("../inputs/day8.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
