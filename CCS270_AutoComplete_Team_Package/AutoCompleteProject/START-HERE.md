# CCS270 — Auto-Complete System | Team study package

1. Extract the ZIP. Open the `AutoCompleteProject` folder (the folder containing `src`, `data`, and this file) in IntelliJ IDEA.
2. Set a Java SDK (the source also compiles with Java 8 compatibility; JDK 17 or 21 is suitable). Right-click `src` > Mark Directory as > Sources Root. Set each Run Configuration's working directory to this project folder.
3. **Real dataset is not embedded:** copy `google-10000-english.txt` from Sham's working project into `data/` (preferred, exact same input), or run `GET_DATASET.bat` on Windows to download the original file. If network access is blocked or the download fails, download the file manually from https://raw.githubusercontent.com/first20hours/google-10000-english/master/google-10000-english.txt and save it in `data/` under the exact filename. Do not rename synthetic data as real data.
4. Run `Main.java` and test both choices with `ca`. Select a suggestion in one engine and check its position in the other. Run `CorrectnessTest.java`, then `ComplexityTest.java` using the real dataset and the same prefix. Expect 49 passed checks; times will differ between runs and devices. For an offline demo set Main's Program arguments to `data/demo-words.txt`.
5. Read `report/CCS270_AutoComplete_Report_Final_Checked.docx`. It is the previously reviewed report, copied unchanged; fill the GitHub URL and actual individual contributions, confirm instructor/team size and source-reuse permission before submitting. `results/benchmark.csv` contains the team's original reported real-data results used in the report. Do not replace them with synthetic results or new runs without updating the report.

## Study allocation (proposed, not a record of completed contributions)
- Sham: `AutoComplete`, `TrieNode`, `Trie`; report pages 3–6 (intro, architecture, Trie algorithms and complexity); slides 1–5.
- Lujain: `WordRecord`, `Dataset`, `LinearAutoComplete`, `Main`; pages 4–7 (dataset, list algorithms, ranking, implementation); slides 6–10 and live demo.
- Ranya: `CorrectnessTest`, `ComplexityTest`; pages 8–12 (testing, timing, results, conclusion); slides 11–15.
- All three should be able to explain and modify every class for the oral exam. The official template specifies two students; confirm the exception.

## Before course submission
Complete the report placeholders, verify the real dataset and source permissions, make the presentation, and add the accessible team GitHub link. This is a study/share package, not the complete final course submission. Do not publicly upload student personal details unnecessarily. See README.md for attribution and details.
