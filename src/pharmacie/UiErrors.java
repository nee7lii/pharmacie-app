package pharmacie;

import javax.swing.*;
import java.awt.*;

/** Point central d'affichage des erreurs liées aux opérations SQL et aux formulaires. */
public final class UiErrors {
    private UiErrors() { }

    public static void run(Component parent, Runnable operation) {
        try {
            operation.run();
        } catch (RuntimeException ex) {
            show(parent, ex);
        }
    }

    public static void show(Component parent, RuntimeException ex) {
        boolean invalidInput = !(ex instanceof DataError) && ex instanceof IllegalArgumentException;
        String title = invalidInput ? "Saisie incorrecte" : "Erreur PharmaCare";
        int type = invalidInput ? JOptionPane.WARNING_MESSAGE : JOptionPane.ERROR_MESSAGE;
        String message = ex.getMessage();
        if (message == null || message.isBlank()) message = "Une erreur inattendue est survenue.";
        JOptionPane.showMessageDialog(parent, message, title, type);
        if (!(ex instanceof DataError) && !invalidInput) ex.printStackTrace(System.err);
    }
}
