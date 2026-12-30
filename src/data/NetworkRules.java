package data;

public record NetworkRules(int registrationNumber) {
    public int r() {
        return registrationNumber % 100;
    }

    public int homeId() {
        return r() % 50 + 1;
    }

    public boolean isClosed(int roadId) {
        return roadId % 10 == r() % 10;
    }

    // Only open roads reach this step.
    public int adjustedTime(int roadId, int minutes) {
        int divisor = r() % 4 + 3;
        if (roadId % divisor == 0) {
            return minutes + (r() % 5 + 1) * 5;
        }
        return minutes;
    }
}
