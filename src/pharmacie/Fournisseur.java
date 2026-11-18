package pharmacie;

public class Fournisseur {
    public final int id;
    public String nom, telephone, email, adresse;
    public Fournisseur(int id, String nom, String telephone, String email, String adresse) {
        this.id=id; this.nom=nom; this.telephone=telephone; this.email=email; this.adresse=adresse;
    }
}
