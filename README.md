# Java portfolio

Three small Java projects from my coursework at Luleå University of Technology, adapted with AI assistance for refactoring, tests and documentation.

- [Mastermind](src/portfolio/game/Code.java) scores four-digit guesses, handles repeated digits and saves the guess history in my own list.
- [MyArrayList](src/portfolio/collections/MyArrayList.java) is a generic dynamic array with indexed insertion, removal and automatic resizing.
- [Spellcheck](src/portfolio/spelling/Spellcheck.java) suggests corrections by adding, deleting, replacing or swapping letters, or by splitting a word in two.

## Run with JDK 21

From the repository root, compile the code, run the demo and check the [tests](test/portfolio/PortfolioTest.java).

```sh
javac -encoding UTF-8 -Xlint:all -Werror -d out "@sources.txt"
java -cp out portfolio.Main demo
java -cp out portfolio.PortfolioTest
```

To play, run `java -cp out portfolio.Main play`. To try the spell checker, run `java -cp out portfolio.Main spell` and enter `caat` or `sensordata`.
