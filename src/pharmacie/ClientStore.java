package pharmacie;

import java.util.*;

/** Stockage temporaire en mémoire : sera remplacé par un DAO JDBC. */
public final class ClientStore {
    private static final List<Client> ITEMS=new ArrayList<>();
    private static int nextId=3;
    static {
        ITEMS.add(new Client(1,"Fatima Zahra","0612345678","fatima@example.com","Marrakech"));
        ITEMS.add(new Client(2,"Youssef Amrani","0623456789","youssef@example.com","Casablanca"));
    }
    private ClientStore() {}
    public static synchronized List<Client> all(){return new ArrayList<>(ITEMS);}
    public static synchronized void add(String nom,String tel,String email,String adresse){ITEMS.add(new Client(nextId++,nom,tel,email,adresse));}
    public static synchronized void update(int id,String nom,String tel,String email,String adresse){
        for(Client c:ITEMS)if(c.id==id){c.nom=nom;c.telephone=tel;c.email=email;c.adresse=adresse;return;}
    }
    public static synchronized void delete(int id){ITEMS.removeIf(c->c.id==id);}
}
