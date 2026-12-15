#!/bin/bash

run_part() {
    local file cmd
    case $lang in
        rs) file="day_${1}/part_${2}.rs"; cmd="target/release/day_${1}_part_${2}" ;;
        py) file="day_${1}/part_${2}.py"; cmd="python3 $file" ;;
        java) file="day_${1}/Part${2}.java"; cmd="java -cp out/day_${1} Part${2}" ;;
        ts) file="day_${1}/part_${2}.ts"; cmd="node $file" ;;
    esac
    if [ -f "$file" ]; then
        $cmd 2>/dev/null || echo "failed"
    else
        echo "-"
    fi
}

draw_bar() {
    local width=30 bar="" i
    local filled=$(($1 * width / $2))
    for ((i = 0; i < width; i++)); do
        if [ "$i" -lt "$filled" ]; then bar+="█"; else bar+="░"; fi
    done
    printf "\r  ${dim}building ${3:-target}...${reset} ${green}%s${reset} %d/%d" "$bar" "$1" "$2"
}

build() {
    if [ ! -t 1 ]; then
        cargo build --release --quiet
        return
    fi

    local total built=0
    total=$(grep -c '^\[\[bin\]\]' Cargo.toml)
    draw_bar 0 "$total"
    cargo build --release --message-format=json 2>/dev/null | while read -r line; do
        if [[ $line == *'"reason":"compiler-artifact"'* ]] && [ "$built" -lt "$total" ]; then
            built=$((built + 1))
            draw_bar "$built" "$total"
        fi
    done
    local status=${PIPESTATUS[0]}
    printf "\r\033[K"
    if [ "$status" -ne 0 ]; then
        cargo build --release
    fi
    return "$status"
}

build_java() {
    local files=(day_*/Part*.java) total file class built=0
    [ -f "${files[0]}" ] || return 0
    total=${#files[@]}
    [ -t 1 ] && draw_bar 0 "$total" classes
    for file in "${files[@]}"; do
        class="out/${file%.java}.class"
        if { [ ! -f "$class" ] || [ "$file" -nt "$class" ]; } && ! javac -d "out/${file%%/*}" "$file" 2>/dev/null; then
            [ -t 1 ] && printf "\r\033[K"
            javac -d "out/${file%%/*}" "$file"
            return 1
        fi
        built=$((built + 1))
        [ -t 1 ] && draw_bar "$built" "$total" classes
    done
    [ -t 1 ] && printf "\r\033[K"
    return 0
}

run_lang() {
    lang=$1
    cd "$2" || exit 1

    if [ -t 1 ]; then
        bold=$'\033[1m'
        dim=$'\033[2m'
        green=$'\033[32m'
        yellow=$'\033[33m'
        reset=$'\033[0m'
    fi

    case $lang in
        rs) build ;;
        java) build_java ;;
    esac || exit 1

    printf "\n  ${bold}Advent of Code 2026 · %s${reset}\n\n" "$3"
    printf "  ${dim}%-5s %-20s %s${reset}\n" "Day" "Part 1" "Part 2"
    printf "  ${dim}───   ──────               ──────${reset}\n"
    for day in $(ls -d day_* | sed 's/day_//' | sort -n); do
        printf "  ${bold}%-5s${reset} ${green}%-20s${reset} ${yellow}%s${reset}\n" \
            "$day" "$(run_part "$day" 1)" "$(run_part "$day" 2)"
    done
    echo
    cd ..
}

if [ $# -eq 0 ]; then
    echo "Usage: ./run.sh [--rs] [--py] [--java] [--ts]"
    exit 1
fi

for arg in "$@"; do
    case $arg in
        --rs) run_lang rs rust Rust ;;
        --py) run_lang py python Python ;;
        --java) run_lang java java Java ;;
        --ts) run_lang ts typescript TypeScript ;;
        *)
            echo "error at $arg"
            echo "flags are [--rs] [--py] [--java] [--ts]"
            exit 1
            ;;
    esac
done
