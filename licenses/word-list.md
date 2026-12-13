# Word list

`app/src/main/assets/dictionary/words.txt` is the list of real words that earn points back ([ADR 0010](../docs/decisions/0010-word-list-and-points-back.md)).

It comes from ENABLE (Enhanced North American Benchmark Lexicon), which its authors placed in the public domain. The copy used is `enable1.txt` from github.com/dolph/dictionary.

It was filtered on December 13, 2026:

- Kept words of 4 to 12 letters, A to Z only, in capitals.
- Took out offensive words, using the single-word entries of the LDNOOBW English list (github.com/LDNOOBW/List-of-Dirty-Naughty-Obscene-and-Otherwise-Bad-Words), and their plural and verb forms (s, es, ed, er, ers, ing, y, ies). That took out 293 words. The filter list isn't kept in this repo.

The result is 151,044 words. To add or take out a word, edit the file directly: one word per line, in capitals.
