package portfolio.game;

import java.util.random.RandomGenerator;

/** A four-digit code. Repetition is allowed, and each digit is in the range 1 to 6. */
public record Code(String digits) {
    public static final int LENGTH = 4;
    public static final int SYMBOLS = 6;

    public Code {
        if (digits == null || digits.length() != LENGTH
                || !digits.chars().allMatch(c -> c >= '1' && c <= '0' + SYMBOLS)) {
            throw new IllegalArgumentException("Enter four digits from 1 to 6.");
        }
    }

    public static Code random(RandomGenerator random) {
        StringBuilder generated = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            generated.append(1 + random.nextInt(SYMBOLS));
        }
        return new Code(generated.toString());
    }

    public Score response(Code guess) {
        int exact = 0;
        int misplaced = 0;
        boolean[] secretMatched = new boolean[LENGTH];
        boolean[] guessMatched = new boolean[LENGTH];

        // Reserve exact matches before consuming any repeated digits.
        for (int i = 0; i < LENGTH; i++) {
            if (digits.charAt(i) == guess.digits.charAt(i)) {
                exact++;
                secretMatched[i] = true;
                guessMatched[i] = true;
            }
        }
        for (int i = 0; i < LENGTH; i++) {
            if (guessMatched[i]) {
                continue;
            }
            for (int j = 0; j < LENGTH; j++) {
                if (!secretMatched[j] && guess.digits.charAt(i) == digits.charAt(j)) {
                    misplaced++;
                    secretMatched[j] = true;
                    break;
                }
            }
        }
        return new Score(exact, misplaced);
    }

    @Override
    public String toString() {
        return digits;
    }

    public record Score(int exact, int misplaced) {
        public boolean solved() {
            return exact == LENGTH;
        }

        @Override
        public String toString() {
            return exact + " exact, " + misplaced + " misplaced";
        }
    }
}
