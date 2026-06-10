public class DomesticCylinder extends LPGCylinder {
    private double subsidyAmount;
    private String citizenshipNumber;

    public DomesticCylinder(String cylinderId, String cylinderType,
                             double basePrice, double weight,
                             String bookingId, double subsidyAmount,
                             String citizenshipNumber) {
        super(cylinderId, cylinderType, basePrice, weight, bookingId);

        if (citizenshipNumber.length() != 12 || !citizenshipNumber.matches("[0-9]+")) {
            throw new IllegalArgumentException("Citizenship number must be exactly 12 numeric digits!");
        }

        this.subsidyAmount = subsidyAmount;
        this.citizenshipNumber = citizenshipNumber;
    }

    public double getSubsidyAmount() { return subsidyAmount; }
    public void setSubsidyAmount(double subsidyAmount) { this.subsidyAmount = subsidyAmount; }

    public String getCitizenshipNumber() { return citizenshipNumber; }
    public void setCitizenshipNumber(String citizenshipNumber) { this.citizenshipNumber = citizenshipNumber; }

    public double calculateFinalPrice() {
        return getBasePrice() - subsidyAmount;
    }

    public void display() {
        System.out.println("Domestic Cylinder");
        System.out.println("Cylinder ID: " + getCylinderId());
        System.out.println("Base Price: " + getBasePrice());
        System.out.println("Subsidy: " + subsidyAmount);
        System.out.println("Final Price: " + calculateFinalPrice());
        System.out.println("Citizenship No: " + citizenshipNumber);
    }
}
