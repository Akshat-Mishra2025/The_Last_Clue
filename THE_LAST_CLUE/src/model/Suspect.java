package model;

public class Suspect extends Interviewee {
    private final String alibi;

    public Suspect(String name, String alibi) { super(name); this.alibi = alibi; }
    public Suspect(String name) { this(name, "No alibi given."); }   // constructor overloading

    public String getAlibi() { return alibi; }
    @Override public String describe() { return "SUSPECT: " + getName() + "\n  Alibi: " + alibi; }
}
