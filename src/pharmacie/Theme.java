package pharmacie;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public final class Theme {
    private Theme() {}
    public static final Color PRIMARY = new Color(0x006876);
    public static final Color PRIMARY_LIGHT = new Color(0xE0F1F2);
    public static final Color BG = new Color(0xF7F9FB);
    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT = new Color(0x191C1E);
    public static final Color MUTED = new Color(0x515F74);
    public static final Color LINE = new Color(0xE2E8EC);
    public static final Color RED = new Color(0xB42318);
    public static Font font(int size, boolean bold) { return new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size); }
    public static JLabel label(String s, int size, boolean bold) {
        JLabel l = new JLabel(s); l.setFont(font(size, bold)); l.setForeground(TEXT); return l;
    }
    public static JPanel panel(LayoutManager lm, Color color, int pad) {
        JPanel p = new JPanel(lm); p.setBackground(color); p.setBorder(new EmptyBorder(pad,pad,pad,pad)); return p;
    }
    public static JButton button(String title, boolean filled) {
        JButton b = new JButton(title); b.setFocusPainted(false); b.setFont(font(13,true));
        b.setBackground(filled ? PRIMARY : WHITE); b.setForeground(filled ? WHITE : PRIMARY);
        b.setOpaque(true); b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(filled ? PRIMARY : LINE),new EmptyBorder(10,16,10,16)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b;
    }
    public static JTextField field(int columns) { JTextField f = new JTextField(columns); f.setFont(font(14,false)); f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(9,10,9,10))); return f; }
}
