package pharmacie;

import java.util.*;

// Temporary in-memory store. Later a JDBC DAO will replace this implementation.
public final class MedicineStore {
    private static final java.util.List<Medicine> ITEMS = new ArrayList<>();
    private static int nextId=4;
    static {
        ITEMS.add(new Medicine(1,"Paracétamol 500 mg","Antalgique",12.50,45,10));
        ITEMS.add(new Medicine(2,"Amoxicilline 1 g","Antibiotique",38.00,5,10));
        ITEMS.add(new Medicine(3,"Vitamine C 1000 mg","Complément",29.90,20,8));
    }
    private MedicineStore() {}
    public static synchronized java.util.List<Medicine> all() { return new ArrayList<>(ITEMS); }
    public static synchronized void add(String name,String category,double price,int quantity,int threshold) { ITEMS.add(new Medicine(nextId++,name,category,price,quantity,threshold)); }
    public static synchronized void update(int id,String name,String category,double price,int quantity,int threshold) {
        for(Medicine m:ITEMS) if(m.id==id) {m.name=name;m.category=category;m.price=price;m.quantity=quantity;m.threshold=threshold;return;}
    }
    public static synchronized void delete(int id) { ITEMS.removeIf(m->m.id==id); }
}
