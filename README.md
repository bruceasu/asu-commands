# asu-commands

An asu-tui plugin for sorting Chinese word lists by frequency, filtering and deduplicating lines, and building input-method dictionaries.

## Build and install

Use Maven and a JDK with Java 8 target support. The plugin depends on `me.asu:asu-tui-api:1.2.0-SNAPSHOT`. If Maven cannot resolve it, run `mvn install` in the matching asu-tui API module first. Use the same API build as your launcher.

1. Run `mvn clean package` in this repository.
2. Copy `target/asu-commands-1.1.0-SNAPSHOT.jar` into the launcher's `plugins/` directory.
3. Start or restart asu-tui and enter `cn-sort -h` at its prompt. Each command accepts `-h` or `--help`.

## Commands

Run these commands at the asu-tui prompt. Paths are relative to the working directory.

| Command | Input and behavior | Output |
| --- | --- | --- |
| `cn-sort [-s\|-t\|-p] [-d REGEX -c N] [-o FILE] INPUT` | Sort complete lines by simplified character frequency (default), traditional character frequency (`-t`), or simplified phrase frequency (`-p`). Equal ranks keep their input order. Unknown entries sort last. | `INPUT.out` or the file given by `-o` |
| `line-filter -b BASE [-d REGEX -c N] INPUT` | Compare each input line or selected field against whole lines in `BASE`. Keep the original lines in input order. | Matches in `INPUT.in`, other lines in `INPUT.not-in` |
| `line-unique FILE [FILE ...]` | Keep the first occurrence of each distinct line in each file. | **Replaces each input file in place** |
| `code -py INPUT` | Encode one phrase per line. Choose full pinyin (`-py`), Xiaohe double pinyin (`-he`), Wubi (`-wb`), Cangjie (`-cj`), Quick (`-sc`), or a custom mapping (`-b FILE`). Emit one row for each complete encoding. | `coded.txt` in the working directory |
| `full2sp-he INPUT` | Convert a word followed by whitespace-separated, toneless lowercase pinyin syllables to Xiaohe double pinyin. Rows containing an unknown syllable are skipped. | `INPUT.sp` |
| `syllables-to-four INPUT` | Build a phrase code from one two-letter code per character. For two characters, join both codes. For three, use the first letter of the first two codes and the full third code. For longer phrases, use the initials of the first three and last codes. | `INPUT.out` |

`cn-sort` and `line-filter` use the whole line as the key by default. With `-d`, the separator is a Java regular expression and `-c` selects a zero-based field (default `0`). For example, `cn-sort -p -d , -c 1 entries.csv` ranks simple comma-delimited lines by their second field.

The commands that generate output files read UTF-8 by default. Use `-e CHARSET` for another input encoding. For `line-filter -b` and `code -b`, the base or mapping file uses the input encoding unless `-be CHARSET` is supplied. Generated text is UTF-8. `line-unique` compares line contents byte for byte, uses the platform line ending, and expects single-byte CR or LF line separators.

## Example

Put `中国` on one line in `phrases.txt`, then run the following at the asu-tui prompt.

```text
code -py phrases.txt
full2sp-he coded.txt
syllables-to-four coded.txt.sp
```

One encoding of `中国` is `zhong guo`. The second command converts it to `vs go`, and the third writes `中国` and `vsgo` separated by a tab in `coded.txt.sp.out`.

For a custom dictionary, put one word and one code on each mapping line, separated by whitespace. Repeat a word on separate lines to supply alternate codes. `code -b mapping.txt phrases.txt` uses every combination that covers the whole phrase. Phrases with no complete match produce no row.
