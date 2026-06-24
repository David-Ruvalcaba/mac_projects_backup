# Write a function that prints a chessboard pattern, with "W" being white
# square and "B" being black. Input is an integer that is the number of squares
# on the board. Output is 2D char array. For example,
# Input = 2
# Output =
# W B
# B W

#!/usr/bin/env python3
from __future__ import annotations

def chessboard(n: int, start: str = "W") -> list[list[str]]:
    """
    Return an n x n chessboard as a 2D list of 'W'/'B' strings.

    Top-left is `start` ("W" or "B"). Raises on invalid inputs.
    """
    if not isinstance(n, int):
        raise TypeError("n must be an integer")
    if n < 0:
        raise ValueError("n must be non-negative")
    if start not in ("W", "B"):
        raise ValueError("start must be 'W' or 'B'")

    colors = ("W", "B") if start == "W" else ("B", "W")
    board = [[colors[(r + c) % 2] for c in range(n)] for r in range(n)]
    return board

def print_board(board: list[list[str]]) -> None:
    for row in board:
        print(" ".join(row))

if __name__ == "__main__":
    # Example: Input = 2
    b = chessboard(4)           # -> [['W','B'], ['B','W']]
    print_board(b)