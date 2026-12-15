def solve(input: str) -> int:
    acc = 2026
    for line in input.splitlines():
        assert line.startswith("acc = "), "no prefix"
        body = line[len("acc = ") :]
        if " if acc " in body:
            op, condition = body.split(" if acc ", 1)
            sign, limit = condition.split(" ", 1)
            limit = int(limit)
            holds = acc < limit if sign == "<" else acc > limit
            if not holds:
                continue
        else:
            op = body
        if op.startswith("acc + "):
            acc += int(op[len("acc + ") :])
        else:
            assert op.endswith(" - acc"), "bad op"
            acc = int(op[: -len(" - acc")]) - acc
    return acc


if __name__ == "__main__":
    with open("../inputs/day11.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
