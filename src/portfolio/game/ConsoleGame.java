package portfolio.game;

import java.io.PrintStream;
import java.util.Locale;
import java.util.Scanner;
import java.util.random.RandomGenerator;

public final class ConsoleGame {
    private final RandomGenerator random;

    public ConsoleGame(RandomGenerator random) {
        this.random = random;
    }

    public void play(Scanner input, PrintStream out) {
        Board board = new Board(Code.random(random));
        out.println("Guess four digits from 1 to 6. Repeats are allowed.");
        out.println("h = history, c = one clue, s = solution, n = new round, q = quit");
        while (true) {
            out.print("> ");
            out.flush();
            if (!input.hasNextLine()) {
                return;
            }
            String command = input.nextLine().strip().toLowerCase(Locale.ROOT);
            switch (command) {
                case "q" -> { return; }
                case "n" -> {
                    board = new Board(Code.random(random));
                    out.println("New round.");
                }
                case "s" -> out.println("Solution: " + board.solution());
                case "c" -> out.println(board.clue(random).orElse("No clue available."));
                case "h" -> {
                    var history = board.history();
                    if (history.isEmpty()) {
                        out.println("No guesses yet.");
                    }
                    for (Board.Turn turn : history) {
                        out.println(turn.guess() + " -> " + turn.score());
                    }
                }
                default -> {
                    if (board.solved()) {
                        out.println("Solved. Type n for a new round.");
                        continue;
                    }
                    try {
                        Code.Score result = board.guess(new Code(command));
                        out.println(result);
                        if (result.solved()) {
                            out.println("Solved! Type n for a new round.");
                        }
                    } catch (IllegalArgumentException ex) {
                        out.println(ex.getMessage());
                    }
                }
            }
        }
    }
}
