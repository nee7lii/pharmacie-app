package pharmacie;

import java.util.*;

/** Stockage temporaire en mémoire : sera remplacé par un DAO JDBC. */
public final class FournisseurStore {
    private static final List<Fournisseur> ITEMS=new ArrayList<>();
    private static int nextId=3;
    static {
        ITEMS.add(new Fournisseur(1,"Distrib Pharma","0524001122","contact@distrib.example","Marrakech"));
        ITEMS.add(new Fournisseur(2,"Medisud","0522003344","info@medisud.example","Casablanca"));
    }
    private FournisseurStore() {}
    public static synchronized List<Fournisseur> all(){return new ArrayList<>(ITEMS);}
    public static synchronized void add(String nom,String tel,String email,String adresse){ITEMS.add(new Fournisseur(nextId++,nom,tel,email,adresse));}
    public static synchronized void update(int id,String nom,String tel,String email,String adresse){
        for(Fournisseur f:ITEMS)if(f.id==id){f.nom=nom;f.telephone=tel;f.email=email;f.adresse=adresse;return;}
    }
    public static synchronized void delete(int id){ITEMS.removeIf(f->f.id==id);}
}
