package model;

public abstract class Person {
    private static int created = 0;          // static: counts every Person object
    private final String name;               // final + private: encapsulation

    protected Person(String name) { this.name = name; created++; }

    public static int getCreated() { return created; }
    public String getName() { return name; }
    public abstract String describe();       // abstract: each subclass explains itself

    @Override public String toString() { return name; }
}
