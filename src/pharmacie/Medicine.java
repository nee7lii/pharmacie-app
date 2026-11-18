package pharmacie;

public class Medicine {
    public final int id;
    public String name, category;
    public double price;
    public int quantity, threshold;
    public Medicine(int id, String name, String category, double price, int quantity, int threshold) {
        this.id=id; this.name=name; this.category=category; this.price=price; this.quantity=quantity; this.threshold=threshold;
    }
}
