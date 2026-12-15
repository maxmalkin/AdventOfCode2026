def solve(input: str) -> int:
    grid = input.splitlines()

    def tree(r: int, c: int) -> bool:
        return r < len(grid) and c < len(grid[r]) and grid[r][c] == "#"

    squares = 0
    for top in range(len(grid)):
        for left in range(len(grid[top])):
            if not tree(top, left):
                continue
            for right in range(left + 1, len(grid[top])):
                bottom = top + (right - left)
                if tree(top, right) and tree(bottom, left) and tree(bottom, right):
                    squares += 1
    return squares


if __name__ == "__main__":
    with open("../inputs/day3.txt", "r") as f:
        input = f.read()
        result = solve(input)
        print(result)
