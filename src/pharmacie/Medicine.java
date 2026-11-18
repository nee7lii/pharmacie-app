package pharmacie;

public class Medicine {
    public final int id;
    public String name, description;
    public double price;
    public int quantity, threshold;
    public Medicine(int id, String name, String description, double price, int quantity, int threshold) {
        this.id=id; this.name=name; this.description=description; this.price=price; this.quantity=quantity; this.threshold=threshold;
    }
}
