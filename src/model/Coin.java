package model;

import java.util.Random;

public class Coin {

    private final Random random = new Random();

    public String flip() {
        return random.nextBoolean() ? "Heads" : "Tails";
    }
}