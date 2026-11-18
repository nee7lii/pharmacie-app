package pharmacie;

import java.time.LocalDateTime;

/** Une réception de médicament depuis un fournisseur (simulation en mémoire). */
public final class Supply {
    public final int id, supplierId, medicineId, quantity;
    public final String supplierName, medicineName;
    public final LocalDateTime date;
    public final int stockBefore, stockAfter;

    Supply(int id, int supplierId, String supplierName, int medicineId,
           String medicineName, int quantity, LocalDateTime date,
           int stockBefore, int stockAfter) {
        this.id=id; this.supplierId=supplierId; this.supplierName=supplierName;
        this.medicineId=medicineId; this.medicineName=medicineName;
        this.quantity=quantity; this.date=date;
        this.stockBefore=stockBefore; this.stockAfter=stockAfter;
    }
}
