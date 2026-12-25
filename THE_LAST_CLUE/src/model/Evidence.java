package model;

public abstract class Evidence {
    private final String title;

    protected Evidence(String title) { this.title = title; }

    public String getTitle() { return title; }
    public abstract EvidenceType getType();
    public abstract String getFinding();
    public abstract String analyze();        // polymorphic: result depends on the subclass

    @Override public String toString() { return title; }
}
