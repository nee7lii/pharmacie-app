package pharmacie;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Modèle de vente : données chargées depuis MySQL ou panier temporaire. */
public final class Sale {
    public static final class Line {
        public final int medicineId;
        public final String medicineName;
        public final int quantity;
        public final double unitPrice;
        public Line(int medicineId, String medicineName, int quantity, double unitPrice) {
            this.medicineId=medicineId;this.medicineName=medicineName;
            this.quantity=quantity;this.unitPrice=unitPrice;
        }
        public double total(){return unitPrice*quantity;}
    }
    public final int id;
    public final LocalDateTime date;
    public final int clientId;
    public final String clientName;
    public final List<Line> lines;
    public final double total;
    Sale(int id, LocalDateTime date, int clientId, String clientName, List<Line> lines){
        this.id=id;this.date=date;this.clientId=clientId;this.clientName=clientName;
        this.lines=Collections.unmodifiableList(new ArrayList<>(lines));
        double sum=0;for(Line line:lines)sum+=line.total();this.total=sum;
    }
}
