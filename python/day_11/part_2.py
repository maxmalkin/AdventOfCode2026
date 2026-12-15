WIDE = 1 << 100


def clip(spans: list, low: int, high: int) -> list:
    clipped = []
    for a, b in spans:
        a, b = max(a, low), min(b, high)
        if a <= b:
            clipped.append((a, b))
    return clipped


def merge(spans: list) -> list:
    spans.sort()
    merged = []
    for a, b in spans:
        if merged and a <= merged[-1][1] + 1:
            merged[-1] = (merged[-1][0], max(merged[-1][1], b))
        else:
            merged.append((a, b))
    return merged


def solve(input: str) -> int:
    spans = [(2026, 2026)]
    for line in reversed(input.splitlines()):
        assert line.startswith("acc = "), "no prefix"
        body = line[len("acc = ") :]
        if " if acc " in body:
            op, condition = body.split(" if acc ", 1)
        else:
            op, condition = body, None

        if op.startswith("acc + "):
            x = int(op[len("acc + ") :])
            before = [(a - x, b - x) for a, b in spans]
        else:
            assert op.endswith(" - acc"), "bad op"
            x = int(op[: -len(" - acc")])
            before = [(x - b, x - a) for a, b in spans]

        if condition is None:
            spans = before
        else:
            sign, limit = condition.split(" ", 1)
            limit = int(limit)
            if sign == "<":
                run, skip = (-WIDE, limit - 1), (limit, WIDE)
            else:
                run, skip = (limit + 1, WIDE), (-WIDE, limit)
            spans = clip(before, run[0], run[1]) + clip(spans, skip[0], skip[1])
        spans = merge(spans)
    return sum(b - a + 1 for a, b in spans)


if __name__ == "__main__":
    with open("../inputs/day11.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
