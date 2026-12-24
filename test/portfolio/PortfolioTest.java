package portfolio;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Scanner;
import portfolio.collections.MyArrayList;
import portfolio.game.Board;
import portfolio.game.Code;
import portfolio.game.ConsoleGame;
import portfolio.spelling.Spellcheck;

/** Executable tests. Failures throw AssertionError even without the -ea flag. */
public final class PortfolioTest {
    private PortfolioTest() {}

    public static void main(String[] args) {
        checkList();
        compareLists();
        checkBoard();
        checkConsole();
        compareScores();
        checkSpelling();
        System.out.println("All checks passed.");
    }

    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }

    private static void expect(Class<? extends RuntimeException> type, Runnable operation) {
        try {
            operation.run();
        } catch (RuntimeException e) {
            if (type.isInstance(e)) {
                return;
            }
            throw e;
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }

    private static void checkList() {
        expect(IllegalArgumentException.class, () -> new MyArrayList<>(-1));
        var list = new MyArrayList<String>(0);
        list.ensureCapacity(10);
        equal(0, list.size());
        expect(IndexOutOfBoundsException.class, () -> list.get(0));
        expect(IndexOutOfBoundsException.class, () -> list.add(1, "x"));
        list.trimToSize();
        equal(0, list.capacity());
        list.add("A");
        list.add("C");
        list.add(1, "B");
        list.add(null);
        equal(4, list.capacity());
        equal(3, list.indexOf(null));
        equal(true, list.remove(null));
        var copy = list.copy();
        Object[] array = list.toArray();
        array[1] = "changed";
        equal("B", list.get(1));
        equal("A", list.set(0, "X"));
        equal(List.of("A", "B", "C"), copy);
        equal("A", array[0]);
        var iterator = list.iterator();
        list.subList(1, 3).clear();
        expect(ConcurrentModificationException.class, iterator::next);
        equal(List.of("X"), list);
        list.clear();
        equal(0, list.size());
        expect(IndexOutOfBoundsException.class, () -> list.remove(0));
        System.out.println("PASS  List boundaries, growth, copying and iteration");
    }

    private static void compareLists() {
        var actual = new MyArrayList<Integer>(0);
        var expected = new ArrayList<Integer>();
        Random random = new Random(703);
        for (int step = 0; step < 10_000; step++) {
            int index = random.nextInt(expected.size() + 1);
            Integer value = random.nextInt(5) == 0 ? null : random.nextInt(10);
            switch (random.nextInt(8)) {
                case 0, 1 -> {
                    expected.add(index, value);
                    actual.add(index, value);
                }
                case 2 -> equal(expected.add(value), actual.add(value));
                case 3 -> equal(expected.remove(value), actual.remove(value));
                case 4 -> {
                    if (index < expected.size()) {
                        equal(expected.remove(index), actual.remove(index));
                    }
                }
                case 5 -> {
                    if (index < expected.size()) {
                        equal(expected.set(index, value), actual.set(index, value));
                    }
                }
                case 6 -> {
                    int end = index + random.nextInt(expected.size() - index + 1);
                    expected.subList(index, end).clear();
                    actual.subList(index, end).clear();
                }
                case 7 -> {
                    expected.trimToSize();
                    actual.trimToSize();
                }
            }
            if (!expected.equals(actual) || actual.capacity() < actual.size()) {
                throw new AssertionError("List mismatch after step " + step + ": " + actual);
            }
        }
        System.out.println("PASS  10,000 seeded operations compared with java.util.ArrayList");
    }

    private static void checkBoard() {
        for (String invalid : new String[]{null, "", "123", "12345", "0123", "1267", "12a4"}) {
            expect(IllegalArgumentException.class, () -> new Code(invalid));
        }
        Board board = new Board(new Code("1123"));
        equal(new Code.Score(1, 2), board.guess(new Code("1211")));
        var history = board.history();
        expect(UnsupportedOperationException.class, history::clear);
        var random = new Random(42);
        equal(true, board.clue(random).isPresent());
        equal(true, board.clue(random).isEmpty());
        equal(new Code.Score(4, 0), board.guess(new Code("1123")));
        equal(1, history.size());
        equal(2, board.history().size());
        equal(true, board.solved());
        expect(IllegalStateException.class, () -> board.guess(new Code("1111")));
        System.out.println("PASS  Validation, history snapshots, one clue and solved state");
    }

    private static void checkConsole() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (var out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
             var input = new Scanner("x\n1211\nh\nc\nc\nn\nh\nc\n")) {
            new ConsoleGame(new Random(25)).play(input, out);
        }
        String text = buffer.toString(StandardCharsets.UTF_8);
        equal(true, text.contains("Enter four digits"));
        equal(true, text.contains("1211 -> "));
        equal(true, text.contains("No guesses yet."));
        equal(2, text.split("Position ", -1).length - 1);
        equal(1, text.split("No clue available", -1).length - 1);
        System.out.println("PASS  Console input, history, new round and end of input");
    }

    // Independent reference: digit counts give all shared digits, including exact matches.
    private static void compareScores() {
        int count = 1;
        for (int i = 0; i < Code.LENGTH; i++) {
            count *= Code.SYMBOLS;
        }
        Code[] codes = new Code[count];
        int[][] frequencies = new int[count][Code.SYMBOLS];
        for (int i = 0; i < count; i++) {
            int n = i;
            StringBuilder digits = new StringBuilder();
            for (int j = 0; j < Code.LENGTH; j++) {
                int symbol = n % Code.SYMBOLS;
                digits.append(symbol + 1);
                frequencies[i][symbol]++;
                n /= Code.SYMBOLS;
            }
            codes[i] = new Code(digits.toString());
        }
        for (int i = 0; i < count; i++) {
            for (int j = 0; j < count; j++) {
                int shared = 0;
                for (int k = 0; k < Code.SYMBOLS; k++) {
                    shared += Math.min(frequencies[i][k], frequencies[j][k]);
                }
                int exact = 0;
                for (int k = 0; k < Code.LENGTH; k++) {
                    if (codes[i].digits().charAt(k) == codes[j].digits().charAt(k)) {
                        exact++;
                    }
                }
                Code.Score actual = codes[i].response(codes[j]);
                if (actual.exact() != exact || actual.misplaced() != shared - exact) {
                    throw new AssertionError(codes[i] + " vs " + codes[j] + " gave " + actual);
                }
            }
        }
        System.out.println("PASS  " + (count * count) + " ordered secret/guess pairs");
    }

    private static void checkSpelling() {
        var checker = new Spellcheck(List.of("sensor", "data", "dog", "cat", "tåg", "  CAT ", ""));
        equal(true, checker.contains(" Cat "));
        equal(List.of(), checker.suggest("cat"));
        equal(List.of("cat"), checker.suggest("caat"));
        equal(List.of("dog"), checker.suggest("dg"));
        equal(List.of("dog"), checker.suggest("og"));
        equal(List.of("dog"), checker.suggest("do"));
        equal(List.of("tåg"), checker.suggest("tag"));
        equal(List.of("sensor"), checker.suggest("snesor"));
        equal(List.of("sensor data"), checker.suggest("SENSORDATA"));
        equal(List.of("sensor sensor"), checker.suggest("sensorsensor"));
        equal(List.of(), checker.suggest("zzzz"));
        equal(List.of(), checker.suggest(" "));
        equal(List.of("cart", "cat", "coat"),
                new Spellcheck(List.of("coat", "cat", "cart")).suggest("caat"));
        System.out.println("PASS  Five spelling edits, sorting, duplicates and Swedish letters");
    }
}
