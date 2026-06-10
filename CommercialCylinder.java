public class CommercialCylinder extends LPGCylinder {
    private String businessLicense;
    private int quantity;

    public CommercialCylinder(String cylinderId, String cylinderType,
                               double basePrice, double weight,
                               String bookingId, String businessLicense,
                               int quantity) {
        super(cylinderId, cylinderType, basePrice, weight, bookingId);
        this.businessLicense = businessLicense;
        this.quantity = quantity;
    }

    public String getBusinessLicense() { return businessLicense; }
    public void setBusinessLicense(String businessLicense) { this.businessLicense = businessLicense; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double calculateFinalPrice() {
        double discount = 0;
        if (quantity >= 10) {
            discount = getBasePrice() * 0.05; // 5% discount
        } else if (quantity >= 5) {
            discount = getBasePrice() * 0.03; // 3% discount
        }
        return getBasePrice() - discount;
    }
    public void display() {
        System.out.println("Commercial Cylinder");
        System.out.println("Cylinder ID: " + getCylinderId());
        System.out.println("Base Price: " + getBasePrice());
        System.out.println("Business License: " + businessLicense);
        System.out.println("Quantity: " + quantity);
        System.out.println("Final Price: " + calculateFinalPrice());
    }
}