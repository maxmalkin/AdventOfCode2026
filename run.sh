#!/bin/bash

run_rust() {
    cd rust
    for day in 1 2 3 4 5 6 7 8 9 10 11; do
        echo "Day $day Part 1:"
        cargo run --bin day_${day}_part_1
        echo "Day $day Part 2:"
        cargo run --bin day_${day}_part_2
    done
    cd ..
}

if [ $# -eq 0 ]; then
    echo "Usage: ./run.sh [--rs]"
    exit 1
fi

for arg in "$@"; do
    case $arg in
        --rs)
            run_rust
            ;;
        *)
            echo "error at $arg"
            echo "flags are --rs"
            exit 1
            ;;
    esac
done
