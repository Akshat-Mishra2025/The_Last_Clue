package model;

public class PhysicalEvidence extends Evidence {
    private final String finding;

    public PhysicalEvidence(String title, String finding) { super(title); this.finding = finding; }

    @Override public EvidenceType getType() { return EvidenceType.PHYSICAL; }
    @Override public String getFinding() { return finding; }
    @Override public String analyze() { return "Lab report: " + finding; }
}
