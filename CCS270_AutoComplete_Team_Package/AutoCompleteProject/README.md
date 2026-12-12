# CCS270 – Auto-Complete System (working study version)

A simplified, attributed adaptation of the supplied Java reference project. It compares a Trie with ArrayList-based sequential search on the same input and ranking rules. The team should review, understand, test, and document this version before submission; no completed team implementation or authorship is implied.

## Requirements
- JDK 8 or later (tested on OpenJDK 21 with Java 8 target compatibility).
- No third-party libraries, GUI, database, or machine-learning model.
- Run commands from this project directory (the directory containing `src` and `data`).

## Get the real dataset
The supplied ZIP did not contain the word list. The intended source is Josh Kaufman's first20hours/google-10000-english repository. Download `google-10000-english.txt` from:
https://raw.githubusercontent.com/first20hours/google-10000-english/master/google-10000-english.txt

Save it as `data/google-10000-english.txt`. Source and reuse terms:
https://github.com/first20hours/google-10000-english
https://github.com/first20hours/google-10000-english/blob/master/LICENSE.md
The download was not accessible in the packaging environment; the real file is not bundled. The team previously reported 10,000 accepted words. Copy the exact file from the team’s working project or use GET_DATASET.bat (Windows) / manual download. Do not rename the synthetic data to the real dataset filename. `data/demo-words.txt` is a seven-word manual example. `data/synthetic-10000.txt` contains generated lowercase strings, not genuine English vocabulary, and is used only to smoke-test the full benchmark workflow.

## Compile and run
```sh
javac -d out src/*.java
java -cp out Main
```
In IntelliJ IDEA, open the folder as a Java project, set `src` as Sources Root, configure a JDK and the working directory to the project root, and run `Main`.

Without downloading the full dataset, try:
```sh
java -cp out Main data/demo-words.txt
```
Menu options: 1 = Trie, 2 = Linear Search, 0 = exit. Enter a nonempty English-letter prefix; select a displayed number or 0 to skip. Both methods update the selected word exactly once. The application stores frequencies in memory only; they reset on restart. Ranking is descending frequency, then ascending original zero-based dataset line rank. A lexical fallback only handles manually supplied equal ranks (unique dataset ranks make it unnecessary during normal use). Each method returns at most five suggestions. Invalid input is rejected in the menu and invalid direct method inputs do not modify the data structures (invalid prefix returns an empty list).

## Correctness tests
```sh
java -cp out CorrectnessTest
```
Includes controlled expected results, invalid and boundary inputs, duplicate insertion, ranking ties, synchronized frequency updates, dataset cleaning and 100 seeded queries checked against an independent expected-order calculation. The console transcript is a separate manually scripted input run.

## Timing tests
After obtaining the real dataset:
```sh
java -cp out ComplexityTest data/google-10000-english.txt ca > results/new-benchmark.csv 2> results/new-benchmark-environment.txt
```
`ca` is a proposed fixed prefix; the team can choose another valid prefix and report it. Each of the two methods is measured at five increasing sizes (100, 500, 1000, 5000, 10000), or a deduplicated set ending at the actual available size if smaller. Each operation has five measured trials per size/method. The CSV includes trial values, arithmetic mean and the search match count. All times are ns: insertion measures the entire batch of n words; search is average ns per lookup over 100 lookups per trial. The public operations' normalization, validation, collection, sorting and top-five selection are included where applicable; dataset file reading and construction of empty structures are excluded. Search also includes a small checksum cost to consume the result. Search structures are prepared outside the timing, with all frequencies zero. An untimed warm-up occurs at each size; method order alternates. This is a coursework benchmark, not a rigorous JMH microbenchmark. Timing noise, JIT and garbage collection can still affect results. Do not claim measured memory from this benchmark.

To reproduce the smoke test, run:
```sh
java -cp out ComplexityTest data/synthetic-10000.txt ca > results/verification/synthetic-benchmark.csv 2> results/verification/synthetic-benchmark-environment.txt
```
The bundled `results/verification/synthetic-benchmark.csv` is an actual execution on generated strings, NOT a measurement of Google 10,000 English Words. The team’s reported real-data benchmark is in results/benchmark.csv. Preserve it unless the report is updated to use a new run. Plot input size vs mean with units and legend for each operation.

## Classes
- `AutoComplete`: common interface for comparable operations.
- `WordRecord`: word, frequency, rank, input normalization and common top-five ranking.
- `TrieNode`: child map and optional terminal record.
- `Trie`: insertion, prefix traversal, DFS, frequency update.
- `LinearAutoComplete`: ArrayList baseline with duplicate scan, prefix scan and frequency update.
- `Dataset`: reads, normalizes and deduplicates the file, retaining original ranks; populates both engines identically.
- `Main`: console interaction and synchronized update.
- `CorrectnessTest`: test harness.
- `ComplexityTest`: timing trials and CSV output.

## Sources and academic integrity
Adapted from the student-supplied `Project.zip` (original Java source) and R. Abdullah and A. Saleem, “AI-powered Auto-Complete System,” CCS 270 project report, Abdullah Al Salem University (provided reference report; date unspecified). The report lists https://github.com/lujainnm12/CCS270_AutoComplete_Team_Packagee/tree/main as its repository; this adaptation is based on the uploaded files, not a verified checkout. ChatGPT reviewed, refactored, implemented tests and ran the verification. The team should obtain any necessary permission for reuse and confirm instructor rules, retain accurate attribution, review and understand each class, and update the AI-use and contributions statements to reflect actual work. The course description requires exactly two students unless the instructor authorizes an exception.
