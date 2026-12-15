def press(value: int, button: str) -> int:
    if button == "oct":
        return int(format(value, "o"))
    elif button == "bksp":
        return value // 10
    elif button.startswith("*"):
        return value * int(button[1:])
    elif button.startswith("/"):
        return value // int(button[1:])
    elif "->" in button:
        old, new = button.split("->", 1)
        return int(str(value).replace(old, new))
    else:
        return int(f"{value}{button}")


def solve(input: str) -> int:
    buttons = [button.strip("[]") for button in input.split()]

    seen = {0}
    pending = [0]
    while pending:
        value = pending.pop()
        for button in buttons:
            nxt = press(value, button)
            if nxt <= 9999 and nxt not in seen:
                seen.add(nxt)
                pending.append(nxt)
    return sum(seen)


if __name__ == "__main__":
    with open("../inputs/day5.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
