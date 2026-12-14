import java.util.Random;
import java.util.Set;

public class Casino {
    private static final Random RNG = new Random();

    private static final double ROULETTE_EVEN_ODD_MULTIPLIER = 1.0;
    private static final double ROULETTE_GREEN_MULTIPLIER = 20.0;
    private static final double COIN_FLIP_MULTIPLIER = 1.0;
    private static final double DICE_HIGH_LOW_MULTIPLIER = 1.25;
    private static final double DICE_SEVEN_MULTIPLIER = 5.0;

    private static final int SECRET_LOSS_NUM = 8;
    private static final int SECRET_LOSS_CHANCE = 10;
    private static final String SECRET_LOSS_MESSAGE = "The house always wins. It's better if you didn't try again.";

    private static final int REVERSED_STRING = 6;
    private static final int REVERSED_STRING_CHANCE = 10;

    private static final Set<Integer> RED_NUMBERS = Set.of(1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36);

    private static boolean rigged() {
        return RNG.nextInt(SECRET_LOSS_CHANCE) == SECRET_LOSS_NUM;
    }

    private static boolean reversed(){
        return RNG.nextInt(REVERSED_STRING_CHANCE) == REVERSED_STRING;
    }

    public static String playRoulette(Player player, double betAmount, int bet) {
        if (bet < 1 || bet > 5) return "Invalid bet.";
        String error = betValidator(player, betAmount);
        if (error != null) return error;

        player.deductBalance(betAmount);

        int randNum = RNG.nextInt(37);
        boolean isGreen = randNum == 0;
        boolean isRed = RED_NUMBERS.contains(randNum);
        boolean isBlack = !isGreen && !isRed;
        boolean isEven = randNum % 2 == 0 && !isGreen;
        boolean isOdd = randNum % 2 != 0;

        String color = isGreen ? "green" : (isRed ? "red" : "black");
        String spin = "The ball landed on " + randNum + " (" + color + "). ";

        double multiplier = 0;
        if ((bet == 1 && isEven) || (bet == 2 && isOdd) || (bet == 3 && isRed) || (bet == 4 && isBlack)) {
            multiplier = ROULETTE_EVEN_ODD_MULTIPLIER;
        } else if (bet == 5 && isGreen) {
            multiplier = ROULETTE_GREEN_MULTIPLIER;
        }

        if (multiplier > 0) {
            double winnings = betAmount * multiplier;
            player.addBalance(betAmount + winnings);
            return spin + winMessage(player, winnings);
        }
        return spin + lossMessage(player);
    }

    public static String coinFlip(Player player, double betAmount, int bet) {
        if (bet != 1 && bet != 2) return "Invalid bet.";
        String error = betValidator(player, betAmount);
        if (error != null) return error;

        player.deductBalance(betAmount);

        int randFlip = RNG.nextInt(2) + 1;
        String side = (randFlip == 1) ? "Heads" : "Tails";
        boolean rigged = rigged();

        if (!rigged && bet == randFlip) {
            double winnings = betAmount * COIN_FLIP_MULTIPLIER;
            player.addBalance(betAmount + winnings);
            return side + "! " + winMessage(player, winnings);
        }
        if (rigged) return side + ". " + SECRET_LOSS_MESSAGE;

        return side + ". " + lossMessage(player);
    }

    public static String diceRolls(Player player, double betAmount, int bet) {
        if (bet < 1 || bet > 3) return "Invalid bet.";
        String error = betValidator(player, betAmount);
        if (error != null) return error;

        player.deductBalance(betAmount);

        int die1 = RNG.nextInt(6) + 1;
        int die2 = RNG.nextInt(6) + 1;
        int roll = die1 + die2;
        boolean rigged = rigged();

        double multiplier = 0;
        if (bet == 1 && roll > 7) multiplier = DICE_HIGH_LOW_MULTIPLIER;
        if (bet == 2 && roll < 7) multiplier = DICE_HIGH_LOW_MULTIPLIER;
        if (bet == 3 && roll == 7) multiplier = DICE_SEVEN_MULTIPLIER;

        String rolled = "You rolled " + roll + " (" + die1 + " + " + die2 + "). ";

        if (!rigged && multiplier > 0) {
            double winnings = betAmount * multiplier;
            player.addBalance(betAmount + winnings);
            return rolled + winMessage(player, winnings);
        }
        if (rigged) return rolled + SECRET_LOSS_MESSAGE;

        return rolled + lossMessage(player);
    }

    private static String betValidator(Player player, double betAmount) {
        if (!(betAmount > 0)) {
            return "Invalid. Bet should be more than 0.";
        }
        if (betAmount > player.getBalance()) {
            return "Invalid. Bet should be less than or equal to your balance.";
        }
        return null;
    }

    private static String money(double amount) {
        return String.format("%,.2f", amount);
    }

    private static String winMessage(Player player, double amount) {
        String message = "Congratulations! You just won $" + money(amount) + " and you now have $" + money(player.getBalance()) + " in your account!";
        String reversedMessage = "";
        if(reversed()){
            for(int i = 0; i < message.length(); i++){
                reversedMessage = message.charAt(i) + reversedMessage;
            }
            return reversedMessage;
        } else{
            return message;
        }
    }

    private static String lossMessage(Player player) {
        if (rigged()) {
            return SECRET_LOSS_MESSAGE;
        }
        return "You lost! Better luck next time!";
    }
}