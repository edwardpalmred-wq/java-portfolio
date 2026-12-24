package portfolio;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import java.util.random.RandomGenerator;
import portfolio.collections.MyArrayList;
import portfolio.game.Board;
import portfolio.game.Code;
import portfolio.game.ConsoleGame;
import portfolio.spelling.Spellcheck;

public final class Main {
    private static final List<String> EXAMPLES = List.of(
            "a", "cat", "car", "cart", "coat", "code", "cold", "data", "day",
            "dog", "filter", "hello", "house", "java", "list", "loop", "night",
            "note", "book", "rain", "sensor", "snow", "sun", "test", "train",
            "track", "world", "åre", "äpple", "öga", "spår", "tåg", "vagn");

    private Main() {}

    public static void main(String[] args) {
        String mode = args.length == 0 ? "demo" : args[0];
        switch (mode) {
            case "demo" -> demo();
            case "play" -> new ConsoleGame(RandomGenerator.getDefault())
                    .play(new Scanner(System.in), System.out);
            case "spell" -> {
                try {
                    Spellcheck checker = args.length == 1
                            ? new Spellcheck(EXAMPLES)
                            : new Spellcheck(Files.readAllLines(Path.of(args[1]), StandardCharsets.UTF_8));
                    spell(checker, new Scanner(System.in));
                } catch (IOException | IllegalArgumentException e) {
                    System.err.println("Cannot read dictionary: " + e.getMessage());
                    System.exit(1);
                }
            }
            default -> {
                System.err.println("Usage: java -cp out portfolio.Main [demo | play | spell [file]]");
                System.exit(2);
            }
        }
    }

    private static void spell(Spellcheck checker, Scanner input) {
        System.out.println("Enter one word per line. Type :q to quit.");
        while (input.hasNextLine()) {
            String word = input.nextLine().strip();
            if (word.equals(":q")) {
                return;
            }
            if (word.isEmpty()) {
                continue;
            }
            if (checker.contains(word)) {
                System.out.println("Found.");
                continue;
            }
            List<String> suggestions = checker.suggest(word);
            System.out.println(suggestions.isEmpty() ? "No suggestions." : String.join(", ", suggestions));
        }
    }

    private static void demo() {
        Board board = new Board(new Code("1123"));
        System.out.println("Code game | secret " + board.solution());
        for (String digits : List.of("1211", "3211", "1123")) {
            System.out.println(digits + " -> " + board.guess(new Code(digits)));
        }

        MyArrayList<Integer> items = new MyArrayList<>(0);
        System.out.println("\nDynamic list | capacity changes");
        for (int i = 1; i <= 10; i++) {
            int before = items.capacity();
            items.add(i);
            if (before != items.capacity()) {
                System.out.println("size " + items.size() + " -> capacity " + items.capacity());
            }
        }

        Spellcheck checker = new Spellcheck(EXAMPLES);
        System.out.println("\nSpelling | suggestions");
        for (String word : List.of("caat", "snesor", "sensordata")) {
            System.out.println(word + " -> " + checker.suggest(word));
        }
    }
}
