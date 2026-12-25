package model;

public class Detective extends Person {
    private int totalScore;

    public Detective(String name) { super(name); }

    public void addScore(int points) { totalScore += points; }
    public int getTotalScore() { return totalScore; }
    @Override public String describe() { return "Detective " + getName() + ", score " + totalScore; }
}
