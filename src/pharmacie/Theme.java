package pharmacie;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicSpinnerUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/** Charte graphique claire et minimaliste, sans dépendance externe. */
public final class Theme {
    private Theme() { }

    // Tons inspirés des interfaces médicales : blanc, gris très pâle et vert d'eau.
    public static final Color PRIMARY = new Color(0x258E8C);
    public static final Color PRIMARY_LIGHT = new Color(0xEAF7F5);
    public static final Color BG = new Color(0xF7F9FA);
    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT = new Color(0x253139);
    public static final Color MUTED = new Color(0x76858D);
    public static final Color LINE = new Color(0xE5ECEE);
    public static final Color RED = new Color(0xBF5654);
    public static final Color NAV = WHITE;
    public static final Color NAV_HOVER = new Color(0xF4F8F8);
    public static final Color NAV_MUTED = new Color(0x63747D);
    public static final Color ACCENT = new Color(0xB9E7E2);
    public static final Color WARNING_BG = new Color(0xFFF7F2);
    public static final Color DANGER_LIGHT = new Color(0xFFF2F0);
    public static final Color DANGER_LINE = new Color(0xF5DCD8);

    public static Font font(int size, boolean bold) {
        return new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size);
    }
    public static JLabel label(String title, int size, boolean bold) {
        JLabel label = new JLabel(title);
        label.setFont(font(size, bold));
        label.setForeground(TEXT);
        return label;
    }
    public static JPanel panel(LayoutManager layout, Color color, int padding) {
        JPanel p = new JPanel(layout);
        p.setBackground(color);
        p.setBorder(new EmptyBorder(padding, padding, padding, padding));
        return p;
    }
    public static JPanel card(LayoutManager layout, int padding) {
        return new RoundedCard(layout, padding);
    }
    public static JButton button(String title, boolean filled) {
        return new SoftButton(title, filled);
    }
    public static JTextField field(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(font(13, false));
        field.setForeground(TEXT);
        field.setBackground(WHITE);
        field.setCaretColor(PRIMARY);
        field.setBorder(new RoundOutline(LINE, 11, 10, 13));
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                field.setBorder(new RoundOutline(PRIMARY, 11, 10, 13));
            }
            @Override public void focusLost(FocusEvent e) {
                field.setBorder(new RoundOutline(LINE, 11, 10, 13));
            }
        });
        return field;
    }
    public static Border fieldBorder() { return new RoundOutline(LINE, 11, 10, 13); }
    public static JPasswordField passwordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        field.setFont(font(13, false));
        field.setForeground(TEXT);
        field.setBackground(WHITE);
        field.setCaretColor(PRIMARY);
        field.setBorder(fieldBorder());
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                field.setBorder(new RoundOutline(PRIMARY, 11, 10, 13));
            }
            @Override public void focusLost(FocusEvent e) {
                field.setBorder(fieldBorder());
            }
        });
        return field;
    }
    public static void combo(JComboBox<?> combo) {
        combo.setUI(new CleanComboUI());
        combo.setFont(font(13, false));
        combo.setMaximumRowCount(8);
        combo.setBackground(WHITE);
        combo.setForeground(TEXT);
        combo.setBorder(new RoundOutline(LINE, 10, 6, 9));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean focused) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focused);
                label.setFont(font(13, false));
                label.setBorder(new EmptyBorder(3, 9, 3, 5));
                if (index < 0) {
                    label.setBackground(WHITE);
                    label.setForeground(TEXT);
                } else if (selected) {
                    label.setBackground(PRIMARY_LIGHT);
                    label.setForeground(TEXT);
                }
                return label;
            }
        });
    }
    public static void spinner(JSpinner spinner) {
        spinner.setUI(new CleanSpinnerUI());
        spinner.setFont(font(13, false));
        spinner.setBorder(new RoundOutline(LINE, 10, 6, 7));
        if (spinner.getEditor() instanceof JSpinner.DefaultEditor) {
            JFormattedTextField input = ((JSpinner.DefaultEditor)spinner.getEditor()).getTextField();
            input.setFont(font(13, false));
            input.setBackground(WHITE);
            input.setForeground(TEXT);
            input.setBorder(new EmptyBorder(5, 7, 5, 3));
        }
    }
    /** Sélecteurs sobres et indépendants des boutons bleus natifs de macOS. */
    private static final class CleanComboUI extends BasicComboBoxUI {
        @Override protected JButton createArrowButton() {
            JButton arrow = new ChevronButton(false);
            arrow.setPreferredSize(new Dimension(31, 34));
            return arrow;
        }
    }
    private static final class CleanSpinnerUI extends BasicSpinnerUI {
        @Override protected Component createNextButton() {
            JButton up = new ChevronButton(true);
            up.setPreferredSize(new Dimension(25, 17));
            installNextButtonListeners(up);
            return up;
        }
        @Override protected Component createPreviousButton() {
            JButton down = new ChevronButton(false);
            down.setPreferredSize(new Dimension(25, 17));
            installPreviousButtonListeners(down);
            return down;
        }
    }
    private static final class ChevronButton extends JButton {
        private final boolean up;
        ChevronButton(boolean up) {
            this.up = up;
            setBorder(BorderFactory.createEmptyBorder());
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D c=(Graphics2D)g.create();
            c.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            if (getModel().isRollover() && isEnabled()) {
                c.setColor(PRIMARY_LIGHT);
                c.fillRoundRect(2,2,Math.max(0,getWidth()-5),Math.max(0,getHeight()-4),8,8);
            }
            c.setStroke(new BasicStroke(1.8f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            c.setColor(isEnabled()?PRIMARY:MUTED);
            int x=getWidth()/2,y=getHeight()/2;
            if(up){c.drawLine(x-4,y+2,x,y-2);c.drawLine(x,y-2,x+4,y+2);}
            else {c.drawLine(x-4,y-2,x,y+2);c.drawLine(x,y+2,x+4,y-2);}
            c.dispose();
        }
    }
    public static void table(JTable table) {
        table.setFont(font(13, false));
        table.setForeground(TEXT);
        table.setBackground(WHITE);
        table.setRowHeight(43);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(0xF0F3F4));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(PRIMARY_LIGHT);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        for (int i = 0; i < table.getColumnCount(); i++) {
            String name = table.getColumnName(i).toLowerCase(java.util.Locale.ROOT);
            int width = name.equals("id") || name.equals("n°") ? 48
                    : name.contains("description") ? 225
                    : name.contains("médicament") ? 185
                    : name.equals("nom") || name.contains("fournisseur") || name.contains("client") ? 165
                    : name.contains("e-mail") || name.contains("adresse") ? 175
                    : name.contains("téléphone") || name.contains("date") ? 126
                    : name.contains("quantité") || name.contains("prix") || name.contains("total") ? 105
                    : name.contains("seuil") || name.contains("état") || name.contains("articles") ? 83
                    : 115;
            table.getColumnModel().getColumn(i).setPreferredWidth(width);
        }
        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 42));
        header.setFont(font(12, true));
        header.setBackground(new Color(0xF8FAFA));
        header.setForeground(new Color(0x54666E));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, selected, focus, row, col);
                l.setFont(font(12, true));
                l.setForeground(new Color(0x54666E));
                l.setBackground(new Color(0xF8FAFA));
                l.setOpaque(true);
                l.setBorder(new EmptyBorder(0, 12, 0, 8));
                return l;
            }
        });
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, column);
                setBorder(new EmptyBorder(0, 12, 0, 10));
                setBackground(selected ? PRIMARY_LIGHT : (row % 2 == 0 ? WHITE : new Color(0xFCFDFD)));
                setForeground(TEXT);
                setFont(font(13, false));
                return this;
            }
        });
    }
    /** Statuts lisibles dans les tableaux, avec badge discret et quantité en alerte. */
    public static DefaultTableCellRenderer statusRenderer(int statusColumn, int quantityColumn) {
        return new DefaultTableCellRenderer() {
            private boolean status;
            private boolean low;
            @Override public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(table, value, selected, focused, row, column);
                Object state = table.getValueAt(row, statusColumn);
                low = "FAIBLE".equals(state);
                status = column == statusColumn;
                setFont(font(13, status));
                setBorder(new EmptyBorder(0, 11, 0, 9));
                setHorizontalAlignment(status ? SwingConstants.CENTER : SwingConstants.LEFT);
                setBackground(selected ? PRIMARY_LIGHT : row % 2 == 0 ? WHITE : new Color(0xFBFCFC));
                setForeground(low && (status || column == quantityColumn) ? RED : TEXT);
                return this;
            }
            @Override protected void paintComponent(Graphics g) {
                if (!status) { super.paintComponent(g); return; }
                Graphics2D c = (Graphics2D) g.create();
                c.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                c.setColor(getBackground());
                c.fillRect(0, 0, getWidth(), getHeight());
                int pillWidth = low ? 66 : 49;
                c.setColor(low ? DANGER_LIGHT : PRIMARY_LIGHT);
                c.fillRoundRect((getWidth()-pillWidth)/2, (getHeight()-23)/2,
                        pillWidth, 23, 13, 13);
                c.dispose();
                setOpaque(false);
                super.paintComponent(g);
                setOpaque(true);
            }
        };
    }
    public static JScrollPane scroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(LINE));
        scroll.getViewport().setBackground(WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }
    public static void tabs(JTabbedPane tabs) {
        tabs.setUI(new SoftTabsUI());
        tabs.setFont(font(13, true));
        tabs.setBackground(BG);
        tabs.setForeground(TEXT);
        tabs.setBorder(new EmptyBorder(0, 0, 0, 0));
        tabs.setFocusable(false);
    }
    private static final class SoftTabsUI extends BasicTabbedPaneUI {
        @Override protected void paintContentBorder(Graphics g, int placement, int selectedIndex) { }
        @Override protected void paintTabBorder(Graphics g, int placement, int index,
                int x, int y, int w, int h, boolean selected) { }
        @Override protected void paintTabBackground(Graphics g, int placement, int index,
                int x, int y, int w, int h, boolean selected) {
            Graphics2D c = (Graphics2D) g.create();
            c.setColor(selected ? WHITE : BG);
            c.fillRect(x, y, w, h);
            if (selected) {
                c.setColor(PRIMARY);
                c.fillRoundRect(x + 9, y + h - 4, Math.max(0, w - 18), 3, 3, 3);
            }
            c.dispose();
        }
        @Override protected Insets getTabInsets(int placement, int index) {
            return new Insets(9, 15, 9, 15);
        }
        @Override protected Insets getContentBorderInsets(int placement) { return new Insets(0, 0, 0, 0); }
    }
    private static final class RoundedCard extends JPanel {
        RoundedCard(LayoutManager layout, int padding) {
            super(layout);
            setOpaque(false);
            setBorder(new EmptyBorder(padding, padding, padding, padding));
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D c = (Graphics2D) g.create();
            c.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            c.setColor(WHITE);
            c.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 19, 19);
            c.setColor(LINE);
            c.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 19, 19);
            c.dispose();
        }
    }
    /** Bouton d'action avec pictogramme léger et retours hover/focus, sans dépendance. */
    private static final class SoftButton extends JButton {
        private final boolean filled;
        private final boolean danger;

        SoftButton(String title, boolean filled) {
            super(title.startsWith("+ ") ? title.substring(2) : title);
            this.filled = filled;
            String label = title.toLowerCase(Locale.ROOT);
            this.danger = label.startsWith("supprimer") || label.startsWith("retirer");
            setFont(font(13, true));
            setForeground(danger ? RED : filled ? WHITE : TEXT);
            setBackground(filled ? PRIMARY : WHITE);
            setBorder(new EmptyBorder(11, 16, 11, 17));
            setContentAreaFilled(false);
            setOpaque(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setIconTextGap(8);
            setHorizontalAlignment(SwingConstants.CENTER);
            setVerticalAlignment(SwingConstants.CENTER);
            String symbol = iconFor(label);
            if (symbol != null) setIcon(new ActionIcon(this, symbol));
            setToolTipText(title.replace("+ ", ""));
            getAccessibleContext().setAccessibleName(getText());
        }

        @Override public void setEnabled(boolean enabled) {
            super.setEnabled(enabled);
            setForeground(!enabled ? MUTED : danger ? RED : filled ? WHITE : TEXT);
            setCursor(enabled ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                              : Cursor.getDefaultCursor());
            repaint();
        }

        private static String iconFor(String title) {
            if (title.contains("cherch")) return "search";
            if (title.startsWith("+ ") || title.contains("ajout") || title.contains("panier")) return "plus";
            if (title.contains("modifi")) return "edit";
            if (title.contains("supprim") || title.contains("retir")) return "delete";
            if (title.contains("actualis")) return "refresh";
            if (title.contains("pdf") || title.contains("facture")) return "file";
            if (title.contains("valid") || title.contains("enregistr")) return "check";
            if (title.contains("vider")) return "clear";
            if (title.contains("connect")) return "enter";
            return null;
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D c = (Graphics2D) g.create();
            c.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            c.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            boolean hovered = getModel().isRollover() && isEnabled();
            boolean pressed = getModel().isPressed() && isEnabled();
            Color color;
            Color outline = null;
            if (!isEnabled()) {
                color = new Color(0xF1F4F4);
                outline = LINE;
            } else if (danger) {
                color = pressed ? new Color(0xF9DFDC) : hovered ? DANGER_LIGHT : WHITE;
                outline = DANGER_LINE;
            } else if (filled) {
                color = pressed ? new Color(0x176C69) : hovered ? new Color(0x1A7F7D) : PRIMARY;
            } else {
                color = pressed ? new Color(0xDDF2F0) : hovered ? PRIMARY_LIGHT : WHITE;
                outline = hovered ? new Color(0xA9DCD7) : LINE;
            }
            int w = getWidth() - 1, h = getHeight() - 2;
            if (filled && isEnabled()) {
                c.setColor(new Color(0, 81, 78, hovered ? 37 : 22));
                c.fillRoundRect(1, 2, Math.max(0,w-2), Math.max(0,h), 13, 13);
            }
            c.setColor(color);
            c.fillRoundRect(0, 0, Math.max(0,w), Math.max(0,h), 13, 13);
            if (outline != null) {
                c.setColor(outline);
                c.setStroke(new BasicStroke(1.1f));
                c.drawRoundRect(0, 0, Math.max(0,w), Math.max(0,h), 13, 13);
            }
            if (isFocusOwner() && isEnabled()) {
                c.setColor(new Color(0x80CFC7));
                c.setStroke(new BasicStroke(1.65f));
                c.drawRoundRect(2, 2, Math.max(0,w-4), Math.max(0,h-4), 10, 10);
            }
            c.dispose();
            super.paintComponent(g);
        }
    }

    /** Icônes au trait (recherche, modification, impression...) : aucun fichier externe. */
    private static final class ActionIcon implements Icon {
        private final AbstractButton button;
        private final String kind;
        ActionIcon(AbstractButton button, String kind) { this.button = button; this.kind = kind; }
        @Override public int getIconWidth() { return 16; }
        @Override public int getIconHeight() { return 16; }
        @Override public void paintIcon(Component comp, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.translate(x, y);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color ink = !button.isEnabled() ? new Color(0x99A6AB) : button.getForeground();
            g.setColor(ink);
            g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (kind) {
                case "plus":
                    g.drawLine(8, 3, 8, 13);g.drawLine(3, 8, 13, 8);
                    break;
                case "search":
                    g.drawOval(2, 2, 9, 9);g.drawLine(10, 10, 14, 14);
                    break;
                case "edit":
                    g.drawLine(3, 11, 11, 3);g.drawLine(5, 13, 13, 5);
                    g.drawLine(3, 11, 3, 13);g.drawLine(3, 13, 5, 13);
                    g.drawLine(10, 2, 14, 6);
                    break;
                case "delete":
                    g.drawLine(4, 4, 12, 4);g.drawLine(6, 2, 10, 2);
                    g.drawRoundRect(5, 5, 6, 9, 1, 1);
                    g.drawLine(7, 7, 7, 12);g.drawLine(9, 7, 9, 12);
                    break;
                case "refresh":
                    g.drawArc(2, 2, 12, 12, 45, 285);
                    g.drawLine(12, 2, 14, 6);g.drawLine(14, 6, 10, 6);
                    break;
                case "file":
                    g.drawRoundRect(3, 1, 10, 14, 2, 2);
                    g.drawLine(6, 6, 10, 6);g.drawLine(6, 9, 11, 9);
                    g.drawLine(6, 12, 9, 12);
                    break;
                case "check":
                    g.drawLine(2, 8, 6, 12);g.drawLine(6, 12, 14, 4);
                    break;
                case "clear":
                    g.drawLine(4, 4, 12, 12);g.drawLine(12, 4, 4, 12);
                    break;
                case "enter":
                    g.drawLine(2, 8, 13, 8);g.drawLine(9, 4, 13, 8);
                    g.drawLine(9, 12, 13, 8);
                    break;
                default: break;
            }
            g.dispose();
        }
    }
    private static final class RoundOutline implements Border {
        private final Color color;
        private final int arc, vertical, horizontal;
        RoundOutline(Color color, int arc, int vertical, int horizontal) {
            this.color = color;this.arc = arc;this.vertical = vertical;this.horizontal = horizontal;
        }
        @Override public Insets getBorderInsets(Component c) {
            return new Insets(vertical, horizontal, vertical, horizontal);
        }
        @Override public boolean isBorderOpaque() { return false; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, arc, arc);
            g2.dispose();
        }
    }
}
