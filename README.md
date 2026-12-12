[README (4).md](https://github.com/user-attachments/files/36262138/README.4.md)
# AI-Powered Auto-Complete System (Trie vs. ArrayList Linear Search)

## Project Description

This is a Java console application developed for the Data Structures and Algorithms course (CCS 270-01A) at Abdullah Al Salem University. The project addresses the problem of retrieving fast word suggestions as a dictionary grows in size by implementing and comparing two data structures—a Trie (Prefix Tree) and an ArrayList-based Linear Search—using the same dataset, normalization rules, and ranking logic.

## Project Objectives

* Verify that both data structures return identical ordered suggestions for any valid prefix and selection history.
* Analyze the time and space complexity of insertion, prefix search, ranking, and frequency updates for both approaches.
* Measure and compare real insertion and prefix-search runtimes across increasing dataset sizes up to 10,000 English words.

## Technologies Used

* **Programming Language:** Java (OpenJDK 27, compatible with JDK 8 and above)
* **Libraries:** Standard Java libraries only (`ArrayList`, `HashMap`, `HashSet`, `Comparator`, and `java.io`), with no external dependencies, GUI, or machine-learning libraries
* **Storage:** In-memory data structures populated from UTF-8 text files (`google-10000-english.txt`)
* **Tools:** IntelliJ IDEA 2026.2.3, Git/GitHub, and Command-Line Terminal

## Project Structure

```text
CCS270_AutoComplete_Team_Packagee/
│
├── data/
│   ├── google-10000-english.txt       # Main dataset of 10,000 English words
│   ├── demo-words.txt                 # 7-word sample file for quick testing
│   └── synthetic-10000.txt            # Generated strings for pipeline smoke-testing
│
├── src/
│   ├── AutoComplete.java              # Common interface (insert, getSuggestions, updateFrequency, size)
│   ├── WordRecord.java                # Stores word, frequency, original rank, normalization, and top-5 ranking
│   ├── TrieNode.java                  # Trie node containing child character map and optional WordRecord
│   ├── Trie.java                      # Trie implementation (insert, prefix traversal, DFS collection, updates)
│   ├── LinearAutoComplete.java        # ArrayList sequential-search implementation
│   ├── Dataset.java                   # Loads UTF-8 word files, normalizes, removes duplicates, and populates engines
│   ├── Main.java                      # Console menu, input validation, and synchronized updates
│   ├── CorrectnessTest.java           # Automated test suite (49 checks including 100 randomized queries)
│   └── ComplexityTest.java            # Empirical timing benchmark runner
│
├── results/
│   ├── benchmark.csv                  # Saved timing results on the real dataset
│   └── verification/                  # Synthetic dataset verification logs and CSV outputs
│
├── GET_DATASET.bat                    # Windows script to download the dataset
└── README.md                          # Project documentation
```

## Installation and Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/lujainnm12/CCS270_AutoComplete_Team_Packagee.git
   cd CCS270_AutoComplete_Team_Packagee
   ```

2. Get the dataset:
   Download `google-10000-english.txt` using `GET_DATASET.bat` on Windows (or download it from `https://raw.githubusercontent.com/first20hours/google-10000-english/master/google-10000-english.txt`) and save it inside the `data/` folder as `data/google-10000-english.txt`.

3. Open in IntelliJ IDEA (optional):
   Open the project root folder, mark `src/` as **Sources Root**, select OpenJDK 27 (or JDK 8+), and make sure the working directory is set to the project root.

4. Compile the code:
   ```bash
   javac -d out src/*.java
   ```

## How to Run

1. Run the main interactive console program:
   ```bash
   java -cp out Main
   ```
   You can also run it on the small 7-word sample file without the full dataset:
   ```bash
   java -cp out Main data/demo-words.txt
   ```
   In the menu, enter `1` for Trie, `2` for Linear Search, or `0` to exit. Type an English-letter prefix to get up to 5 ranked suggestions, then pick a suggestion number to increment its frequency (or enter `0` to skip).

2. Run the correctness tests:
   ```bash
   java -cp out CorrectnessTest
   ```

3. Run the timing benchmarks:
   ```bash
   java -cp out ComplexityTest data/google-10000-english.txt ca
   ```
   To save the benchmark output into CSV files:
   ```bash
   java -cp out ComplexityTest data/google-10000-english.txt ca > results/new-benchmark.csv 2> results/new-benchmark-environment.txt
   ```

## Features

* Implements both a Trie and an ArrayList sequential search behind the same `AutoComplete` interface for fair comparison.
* Ranks up to 5 matching words by selection frequency (highest first), then original dataset rank (lowest first), with an alphabetical tie-breaker.
* Updates the selected word's frequency in memory across both engines simultaneously during the session (resets on restart).
* Normalizes inputs by trimming spaces and converting letters to lowercase, while rejecting invalid menu choices and returning an empty list for invalid direct search queries.
* Includes 49 automated correctness checks (plus 100 randomized queries) and a nanosecond timing benchmark across 5 dataset sizes (`100` to `10,000` words).

## Contributors

* Sham Wadia (`2241100900`)
* Lujain Mustafa (`2241100881`)
* Ranya Afani (`2241100853`)

College of Systems and Computer Engineering, Abdullah Al Salem University  
Course Instructor: Dr. Khaled Jamal Rabeea (`CCS 270-01A`, Fall 2026)

## License

This project is created for educational purposes as part of the CCS 270 course at Abdullah Al Salem University. Adapted from the supplied starter project and reference report by R. Abdullah and A. Saleem, using Josh Kaufman's public Google 10,000 English Words dataset.
