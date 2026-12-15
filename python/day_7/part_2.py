import math

TARGET = "X"


def pair(text: str) -> tuple:
    x, y = text.split(",", 1)
    return (float(x), float(y))


def rounded(value: float) -> int:
    return int(math.copysign(math.floor(abs(value) + 0.5), value))


def solve(input: str) -> str:
    ids = {}
    equations = []

    for line in input.splitlines():
        rule = line.split()
        if len(rule) == 4 and rule[1] == "is" and rule[2] == "at":
            terms, value = [(rule[0], 1.0)], pair(rule[3])
        elif len(rule) == 5 and rule[1] == "is" and rule[3] == "from":
            terms, value = [(rule[0], 1.0), (rule[4], -1.0)], pair(rule[2])
        elif (
            len(rule) == 6
            and rule[1] == "is"
            and rule[2] == "between"
            and rule[4] == "and"
        ):
            terms, value = (
                [(rule[0], 2.0), (rule[3], -1.0), (rule[5], -1.0)],
                (0.0, 0.0),
            )
        else:
            raise ValueError("bad line")
        terms = [(ids.setdefault(name, len(ids)), factor) for name, factor in terms]
        equations.append((terms, value))

    count = len(ids)
    rows = []
    for terms, (x, y) in equations:
        row = [0.0] * (count + 2)
        for id, factor in terms:
            row[id] += factor
        row[count] = x
        row[count + 1] = y
        rows.append(row)

    rank = 0
    for col in range(count):
        if rank >= len(rows):
            break
        best = rank
        for a in range(rank, len(rows)):
            if abs(rows[a][col]) >= abs(rows[best][col]):
                best = a
        if abs(rows[best][col]) < 1e-9:
            continue
        rows[rank], rows[best] = rows[best], rows[rank]
        lead = rows[rank][col]
        pivot = [v / lead for v in rows[rank]]
        for row in rows:
            factor = row[col]
            if factor != 0.0:
                for i in range(len(row)):
                    row[i] -= factor * pivot[i]
        rows[rank] = pivot
        rank += 1

    target = ids[TARGET]
    for row in rows:
        if all(
            abs(row[id] - (1.0 if id == target else 0.0)) < 1e-6 for id in range(count)
        ):
            return f"{rounded(row[count])},{rounded(row[count + 1])}"
    raise RuntimeError("target not determined")


if __name__ == "__main__":
    with open("../inputs/day7.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
