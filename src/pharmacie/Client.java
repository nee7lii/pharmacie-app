package pharmacie;

/** Modèle client : nom et prénom séparés, conformément au MLD. */
public class Client {
    public final int id;
    public String nom, prenom, telephone, email, adresse;

    public Client(int id, String nom, String prenom, String telephone, String email, String adresse) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.email = email;
        this.adresse = adresse;
    }

    public String fullName() { return (nom + " " + prenom).trim(); }
}
