package pharmacie;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Ticket de caisse PDF (format 80 mm), généré à partir d'une vente existante.
 *  Aucune modification de la base de données n'est nécessaire.
 */
public final class FacturePdf {
    private static final Charset PDF_TEXT = Charset.forName("windows-1252");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final int PAGE_WIDTH = 227;      // Environ 80 mm
    private static final int TEXT_WIDTH = 46;       // Caractères par ligne
    private static final int NAME_WIDTH = 18;
    private static final int QUANTITY_WIDTH = 6;
    private static final int PRICE_WIDTH = 9;
    private static final int TOTAL_WIDTH = 10;
    private static final int MAX_ITEM_ROWS = 42;   // Pagination pour les longues ventes
    private static final double FONT_SIZE = 7.0;
    private static final double LINE_HEIGHT = 11.0;
    private static final int LEFT = 15;
    private static final String RULE = "----------------------------------------------";

    private FacturePdf() { }

    /** Appelé par le bouton « Exporter la facture PDF » de SalePanel. */
    public static void export(Sale sale, Path destination) throws IOException {
        if (sale == null || sale.id <= 0 || sale.lines.isEmpty()) {
            throw new IllegalArgumentException("Sélectionnez une vente enregistrée avec ses articles.");
        }
        if (destination == null) {
            throw new IllegalArgumentException("Fichier de destination manquant.");
        }
        Files.write(destination, generate(sale));
    }

    /** Accessible aux tests du package, sans connexion à MySQL. */
    static byte[] generate(Sale sale) throws IOException {
        if (sale == null || sale.id <= 0 || sale.lines.isEmpty()) {
            throw new IllegalArgumentException("Vente invalide.");
        }
        List<List<ReceiptLine>> pages = buildPages(sale);
        int count = pages.size();
        List<byte[]> objects = new ArrayList<>();
        for (int i = 0; i < 4 + 2 * count; i++) objects.add(null);
        put(objects, 1, "<< /Type /Catalog /Pages 2 0 R >>");
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < count; i++) kids.append(6 + 2 * i).append(" 0 R ");
        put(objects, 2, "<< /Type /Pages /Count " + count + " /Kids [" + kids + "] >>");
        put(objects, 3, "<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>");
        put(objects, 4, "<< /Type /Font /Subtype /Type1 /BaseFont /Courier-Bold /Encoding /WinAnsiEncoding >>");

        for (int i = 0; i < count; i++) {
            List<ReceiptLine> rows = pages.get(i);
            int height = (int) Math.ceil(36 + rows.size() * LINE_HEIGHT);
            byte[] content = draw(rows, height).getBytes(PDF_TEXT);
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            ascii(stream, "<< /Length " + content.length + " >>\nstream\n");
            stream.write(content);
            ascii(stream, "\nendstream");
            objects.set(4 + 2 * i, stream.toByteArray());
            put(objects, 6 + 2 * i,
                    "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + PAGE_WIDTH + " " + height + "] " +
                    "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> " +
                    "/Contents " + (5 + 2 * i) + " 0 R >>");
        }
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        ascii(pdf, "%PDF-1.4\n");
        pdf.write(new byte[]{'%', (byte) 0xE2, (byte) 0xE3, (byte) 0xCF, (byte) 0xD3, '\n'});
        int[] offsets = new int[objects.size() + 1];
        for (int i = 0; i < objects.size(); i++) {
            offsets[i + 1] = pdf.size();
            ascii(pdf, (i + 1) + " 0 obj\n");
            pdf.write(objects.get(i));
            ascii(pdf, "\nendobj\n");
        }
        int xref = pdf.size();
        ascii(pdf, "xref\n0 " + (objects.size() + 1) + "\n0000000000 65535 f \n");
        for (int i = 1; i < offsets.length; i++) {
            ascii(pdf, String.format(Locale.ROOT, "%010d 00000 n \n", offsets[i]));
        }
        ascii(pdf, "trailer\n<< /Size " + offsets.length + " /Root 1 0 R >>\n" +
                "startxref\n" + xref + "\n%%EOF\n");
        return pdf.toByteArray();
    }

    private static List<List<ReceiptLine>> buildPages(Sale sale) {
        List<List<ReceiptLine>> products = new ArrayList<>();
        for (Sale.Line item : sale.lines) products.add(itemLines(item));

        List<List<ReceiptLine>> chunks = new ArrayList<>();
        List<ReceiptLine> current = new ArrayList<>();
        for (List<ReceiptLine> product : products) {
            if (!current.isEmpty() && current.size() + product.size() > MAX_ITEM_ROWS) {
                chunks.add(current);
                current = new ArrayList<>();
            }
            // Exceptionnellement, un nom très long peut dépasser une page entière.
            for (ReceiptLine row : product) {
                if (current.size() >= MAX_ITEM_ROWS) {
                    chunks.add(current);
                    current = new ArrayList<>();
                }
                current.add(row);
            }
        }
        if (!current.isEmpty()) chunks.add(current);

        List<List<ReceiptLine>> pages = new ArrayList<>();
        for (int p = 0; p < chunks.size(); p++) {
            List<ReceiptLine> rows = new ArrayList<>();
            add(rows, RULE);
            bold(rows, center("PHARMACIE"));
            add(rows, center("Ticket de caisse"));
            add(rows, RULE);
            add(rows, "Facture N° : " + String.format(Locale.ROOT, "%06d", sale.id));
            add(rows, "Date       : " + sale.date.format(DATE));
            List<String> client = wrap(clean(sale.clientName), TEXT_WIDTH - 13);
            for (int i = 0; i < client.size(); i++) {
                add(rows, (i == 0 ? "Client     : " : "             ") + client.get(i));
            }
            if (chunks.size() > 1) add(rows, "Page " + (p + 1) + " / " + chunks.size());
            add(rows, RULE);
            bold(rows, right("Médicament", NAME_WIDTH) + " " + right("Qté", QUANTITY_WIDTH) +
                    " " + right("P.U", PRICE_WIDTH) + " " + right("Total", TOTAL_WIDTH));
            add(rows, RULE);
            rows.addAll(chunks.get(p));
            add(rows, RULE);
            if (p == chunks.size() - 1) {
                String amount = money(sale.total) + " DH";
                String label = "TOTAL TTC :";
                if (amount.length() + label.length() <= TEXT_WIDTH) {
                    bold(rows, label + spaces(TEXT_WIDTH - label.length() - amount.length()) + amount);
                } else {
                    bold(rows, label);
                    bold(rows, amount);
                }
                add(rows, RULE);
                add(rows, center("Merci pour votre confiance !"));
                add(rows, RULE);
            } else {
                add(rows, center("Suite sur la page suivante"));
                add(rows, RULE);
            }
            pages.add(rows);
        }
        return pages;
    }

    private static List<ReceiptLine> itemLines(Sale.Line item) {
        List<ReceiptLine> result = new ArrayList<>();
        List<String> names = wrap(clean(item.medicineName), NAME_WIDTH);
        String qty = String.valueOf(item.quantity);
        String unit = money(item.unitPrice);
        String subtotal = money(item.total());
        if (qty.length() <= QUANTITY_WIDTH && unit.length() <= PRICE_WIDTH && subtotal.length() <= TOTAL_WIDTH) {
            add(result, right(names.get(0), NAME_WIDTH) + " " + left(qty, QUANTITY_WIDTH) +
                    " " + left(unit, PRICE_WIDTH) + " " + left(subtotal, TOTAL_WIDTH));
        } else {
            add(result, names.get(0));
            add(result, "  Qté : " + qty);
            for (String detail : wrap("  P.U : " + unit + " DH / Total : " + subtotal + " DH", TEXT_WIDTH)) {
                add(result, detail);
            }
        }
        for (int i = 1; i < names.size(); i++) add(result, names.get(i));
        return result;
    }

    private static String draw(List<ReceiptLine> rows, int height) {
        StringBuilder out = new StringBuilder("0 0 0 rg\n");
        for (int i = 0; i < rows.size(); i++) {
            ReceiptLine row = rows.get(i);
            double y = height - 21 - LINE_HEIGHT * i;
            out.append("BT /F").append(row.bold ? '2' : '1')
                    .append(" ").append(FONT_SIZE).append(" Tf 1 0 0 1 ")
                    .append(LEFT).append(" ")
                    .append(String.format(Locale.ROOT, "%.1f", y))
                    .append(" Tm (").append(escape(row.text)).append(") Tj ET\n");
        }
        return out.toString();
    }

    private static List<String> wrap(String value, int width) {
        List<String> result = new ArrayList<>();
        if (value.isEmpty()) {
            result.add("");
            return result;
        }
        while (value.length() > width) {
            int cut = value.lastIndexOf(' ', width);
            if (cut <= 0) cut = width;
            result.add(value.substring(0, cut).trim());
            value = value.substring(cut).trim();
        }
        if (!value.isEmpty()) result.add(value);
        return result;
    }
    private static String clean(String value) {
        return value == null ? "" : value.replaceAll("\\s+", " ").trim();
    }
    private static String right(String value, int length) { return value + spaces(Math.max(0, length - value.length())); }
    private static String left(String value, int length) { return spaces(Math.max(0, length - value.length())) + value; }
    private static String center(String value) { return spaces(Math.max(0, (TEXT_WIDTH - value.length()) / 2)) + value; }
    private static String spaces(int length) { return " ".repeat(Math.max(0, length)); }
    private static String money(double amount) { return String.format(Locale.US, "%.2f", amount); }
    private static void add(List<ReceiptLine> rows, String s) { rows.add(new ReceiptLine(s, false)); }
    private static void bold(List<ReceiptLine> rows, String s) { rows.add(new ReceiptLine(s, true)); }

    private static String escape(String value) {
        StringBuilder out = new StringBuilder();
        for (char c : value.toCharArray()) {
            if (c == '\\' || c == '(' || c == ')') out.append('\\');
            if (c == '\r' || c == '\n' || Character.isISOControl(c)) out.append(' ');
            else if (PDF_TEXT.newEncoder().canEncode(c)) out.append(c);
            else out.append('?');
        }
        return out.toString();
    }
    private static void put(List<byte[]> objects, int number, String text) {
        objects.set(number - 1, text.getBytes(StandardCharsets.US_ASCII));
    }
    private static void ascii(ByteArrayOutputStream out, String text) throws IOException {
        out.write(text.getBytes(StandardCharsets.US_ASCII));
    }
    private static final class ReceiptLine {
        final String text;
        final boolean bold;
        ReceiptLine(String text, boolean bold) { this.text = text; this.bold = bold; }
    }
}
