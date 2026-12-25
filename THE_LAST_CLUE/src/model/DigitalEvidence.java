package model;

public class DigitalEvidence extends Evidence {
    private final String finding;

    public DigitalEvidence(String title, String finding) { super(title); this.finding = finding; }

    @Override public EvidenceType getType() { return EvidenceType.DIGITAL; }
    @Override public String getFinding() { return finding; }
    @Override public String analyze() { return "Cyber report: " + finding; }
}
