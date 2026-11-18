package pharmacie;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Simulation atomique d'une vente ; à remplacer par une transaction JDBC/MySQL. */
public final class SaleStore {
    private static final List<Sale> ITEMS=new ArrayList<>();
    private static int nextId=1;
    private SaleStore(){}
    public static synchronized List<Sale> all(){return new ArrayList<>(ITEMS);}
    public static synchronized boolean hasMedicine(int id){
        for(Sale sale:ITEMS)for(Sale.Line l:sale.lines)if(l.medicineId==id)return true;
        return false;
    }
    public static synchronized boolean hasClient(int id){
        for(Sale sale:ITEMS)if(sale.clientId==id)return true;
        return false;
    }
    public static synchronized Sale record(int clientId, List<Sale.Line> requested){
        if(requested==null||requested.isEmpty())throw new IllegalArgumentException("Le panier est vide.");
        Client client=null;
        for(Client c:ClientStore.all())if(c.id==clientId){client=c;break;}
        if(client==null)throw new IllegalArgumentException("Client introuvable.");
        // Vérifier toutes les lignes avant de modifier la moindre quantité.
        java.util.Map<Integer,Integer> totals=new java.util.LinkedHashMap<>();
        java.util.Map<Integer,Medicine> medicines=new java.util.HashMap<>();
        for(Medicine m:MedicineStore.all())medicines.put(m.id,m);
        for(Sale.Line line:requested){
            if(line.quantity<=0)throw new IllegalArgumentException("Quantité invalide.");
            Medicine m=medicines.get(line.medicineId);
            if(m==null)throw new IllegalArgumentException("Un médicament du panier n'existe plus.");
            int sum;
            try{sum=Math.addExact(totals.getOrDefault(m.id,0),line.quantity);}
            catch(ArithmeticException ex){throw new IllegalArgumentException("Quantité trop grande.");}
            totals.put(m.id,sum);
        }
        for(java.util.Map.Entry<Integer,Integer> entry:totals.entrySet()){
            Medicine m=medicines.get(entry.getKey());
            if(m.quantity<entry.getValue())throw new IllegalArgumentException("Stock insuffisant pour « "+m.name+" » (disponible : "+m.quantity+").");
        }
        List<Sale.Line> snapshot=new ArrayList<>();
        for(Sale.Line line:requested){
            Medicine m=medicines.get(line.medicineId);
            snapshot.add(new Sale.Line(m.id,m.name,line.quantity,m.price));
        }
        Sale sale=new Sale(nextId,LocalDateTime.now(),client.id,client.nom,snapshot);
        for(java.util.Map.Entry<Integer,Integer> entry:totals.entrySet()){
            medicines.get(entry.getKey()).quantity-=entry.getValue();
        }
        ITEMS.add(sale);nextId++;
        return sale;
    }
}
