def pair(text: str) -> tuple:
    x, y = text.split(",", 1)
    return (int(x), int(y))


def half(total: int) -> int:
    return abs(total) // 2 * (1 if total >= 0 else -1)


def solve(input: str) -> str:
    rules = [line.split() for line in input.splitlines()]
    known = {}

    while "SHOVEL" not in known:
        before = len(known)
        for rule in rules:
            found = None
            if len(rule) == 4 and rule[1] == "is" and rule[2] == "at":
                found = (rule[0], pair(rule[3]))
            elif len(rule) == 5 and rule[1] == "is" and rule[3] == "from":
                if rule[4] in known:
                    x, y = known[rule[4]]
                    dx, dy = pair(rule[2])
                    found = (rule[0], (x + dx, y + dy))
            elif (
                len(rule) == 6
                and rule[1] == "is"
                and rule[2] == "between"
                and rule[4] == "and"
            ):
                if rule[3] in known and rule[5] in known:
                    p, q = known[rule[3]], known[rule[5]]
                    found = (rule[0], (half(p[0] + q[0]), half(p[1] + q[1])))
            else:
                raise ValueError("bad line")
            if found is not None:
                known[found[0]] = found[1]
        assert len(known) > before, "SHOVEL unreachable"

    x, y = known["SHOVEL"]
    return f"{x},{y}"


if __name__ == "__main__":
    with open("../inputs/day7.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
