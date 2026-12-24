package portfolio.game;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.random.RandomGenerator;
import portfolio.collections.MyArrayList;

/** Owns one round. The console decides when to start a new one. */
public final class Board {
    public record Turn(Code guess, Code.Score score) {}

    private final Code secret;
    private final MyArrayList<Turn> history = new MyArrayList<>();
    private boolean clueUsed;

    public Board(Code secret) {
        this.secret = Objects.requireNonNull(secret);
    }

    public Code.Score guess(Code code) {
        if (solved()) {
            throw new IllegalStateException("Start a new round to guess again.");
        }
        Code.Score score = secret.response(code);
        history.add(new Turn(code, score));
        return score;
    }

    public boolean solved() {
        return !history.isEmpty() && history.get(history.size() - 1).score().solved();
    }

    public List<Turn> history() {
        return List.copyOf(history);
    }

    public Optional<String> clue(RandomGenerator random) {
        if (clueUsed || solved()) {
            return Optional.empty();
        }
        int index = random.nextInt(Code.LENGTH);
        clueUsed = true;
        return Optional.of("Position " + (index + 1) + " is " + secret.digits().charAt(index));
    }

    public Code solution() {
        return secret;
    }
}
