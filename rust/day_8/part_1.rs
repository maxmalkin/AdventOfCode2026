use std::fs;

fn solve(input: &str) -> String {
    let mut values = input.lines().map(|line| line.split_once(": ").expect("no value").1.trim());
    let mut text = values.next().expect("no seed").as_bytes().to_vec();
    let start: usize = values.next().expect("no start").parse().expect("NaN");
    let length: usize = values.next().expect("no length").parse().expect("NaN");

    let end = start - 1 + length;
    let mut step = 1;
    while text.len() < end {
        let mut copy = text[step - 1..2 * step - 1].to_vec();
        copy.reverse();
        text.extend(copy);
        step += 1;
    }

    String::from_utf8_lossy(&text[start - 1..end]).into_owned()
}

fn main() {
    let input = fs::read_to_string("../inputs/day8.txt").expect("input failed");
    let result = solve(&input);
    println!("{}", result);
}
