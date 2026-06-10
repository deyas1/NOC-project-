public class Test
{
    public static void main(String[] args)
    {
        DomesticCylinder d1 = new DomesticCylinder(
            "NOC-001",
            "Domestic",
            2000,
            14.2,
            "B001",
            300,
            "123456789012"
        );

        d1.display();

        CommercialCylinder c1 = new CommercialCylinder(
            "NOC-002",
            "Commercial",
            2500,
            19,
            "B002",
            "LIC123",
            10
        );

        c1.display();
    }
}
