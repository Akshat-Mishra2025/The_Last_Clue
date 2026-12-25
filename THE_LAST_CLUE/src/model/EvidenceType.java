package model;

public enum EvidenceType {
    PHYSICAL("Physical"), DIGITAL("Digital");
    private final String label;
    EvidenceType(String label) { this.label = label; }
    public String getLabel() { return label; }
}
