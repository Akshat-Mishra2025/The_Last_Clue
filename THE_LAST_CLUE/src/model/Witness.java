package model;

public class Witness extends Interviewee {
    private final String role;

    public Witness(String name, String role) { super(name); this.role = role; }

    public String getRole() { return role; }
    @Override public String describe() { return "WITNESS: " + getName() + " (" + role + ")"; }
}
