public abstract class LPGCylinder {

    private String cylinderId;
    private String cylinderType;
    private double basePrice;
    private double weight;
    private String bookingId;

    public LPGCylinder(String cylinderId, String cylinderType, 
                    double basePrice, double weight, String bookingId) {
    this.cylinderId = cylinderId;
    this.cylinderType = cylinderType;
    this.basePrice = basePrice;
    this.weight = weight;
    this.bookingId = bookingId;
}


    public String getCylinderId() { return cylinderId; }
    public void setCylinderId(String cylinderId) { this.cylinderId = cylinderId; }

    public String getCylinderType() { return cylinderType; }
    public void setCylinderType(String cylinderType) { this.cylinderType = cylinderType; }

    public double getBasePrice() { return basePrice; }
    public void setBasePrice(double basePrice) { this.basePrice = basePrice; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public abstract double calculateFinalPrice();
    public abstract void display();
}