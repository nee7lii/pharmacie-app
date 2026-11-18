package pharmacie;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Réceptions en mémoire. Remplacer par DAO et transaction JDBC dans V5. */
public final class SupplyStore {
    private static final List<Supply> ITEMS = new ArrayList<>();
    private static int nextId=1;
    private SupplyStore() {}

    public static synchronized List<Supply> all() { return new ArrayList<>(ITEMS); }
    public static synchronized boolean hasSupplier(int supplierId) {
        for(Supply s:ITEMS) if(s.supplierId==supplierId) return true;
        return false;
    }
    public static synchronized boolean hasMedicine(int medicineId) {
        for(Supply s:ITEMS) if(s.medicineId==medicineId) return true;
        return false;
    }
    public static synchronized Supply receive(int supplierId,int medicineId,int quantity) {
        if(quantity<=0) throw new IllegalArgumentException("La quantité doit être supérieure à zéro.");
        Fournisseur supplier=null;
        for(Fournisseur f:FournisseurStore.all()) if(f.id==supplierId){supplier=f;break;}
        if(supplier==null) throw new IllegalArgumentException("Fournisseur introuvable.");
        Medicine medicine=null;
        for(Medicine m:MedicineStore.all()) if(m.id==medicineId){medicine=m;break;}
        if(medicine==null) throw new IllegalArgumentException("Médicament introuvable.");
        final int stockAfter;
        try { stockAfter=Math.addExact(medicine.quantity,quantity); }
        catch(ArithmeticException ex){throw new IllegalArgumentException("Quantité trop grande : dépassement du stock maximum.");}
        Supply entry=new Supply(nextId,supplier.id,supplier.nom,medicine.id,medicine.name,
                quantity,LocalDateTime.now(),medicine.quantity,stockAfter);
        // La validation de toutes les données précède la modification du stock.
        medicine.quantity=stockAfter;
        ITEMS.add(entry);
        nextId++;
        return entry;
    }
}
