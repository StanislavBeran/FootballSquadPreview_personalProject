import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.tree.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;

/**
 * Obrazovka pro výběr týmu pomocí hierarchického stromu (JTree).
 * Struktura: Globální databáze > Stát > Liga > Konkrétní tým.
 */
public class ObrazovkaVyberTym extends JPanel {

    private Main hlavniOkno;
    private JTree strom;
    private DefaultTreeModel treeModel;
    private DefaultMutableTreeNode root; // Kořenový uzel stromu

    public ObrazovkaVyberTym(Main hlavniOkno) {
        this.hlavniOkno = hlavniOkno;
        setLayout(new BorderLayout());
        setBackground(hlavniOkno.BARVA_POZADI);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- Nadpis ---
        JLabel nadpis = hlavniOkno.vytvorLabel("VYBERTE TÝM");
        nadpis.setFont(new Font("Segoe UI", Font.BOLD, 22));
        nadpis.setHorizontalAlignment(SwingConstants.CENTER);
        nadpis.setBorder(new EmptyBorder(0, 0, 20, 0));
        add(nadpis, BorderLayout.NORTH);

        // --- Inicializace stromu ---
        root = new DefaultMutableTreeNode("Všechny státy");
        treeModel = new DefaultTreeModel(root);
        strom = new JTree(treeModel);

        // Vzhled stromu
        strom.setBackground(hlavniOkno.BARVA_TLACITKA);
        strom.setForeground(hlavniOkno.BARVA_TEXTU);
        strom.setRowHeight(50); // Výška řádku, aby se vešla loga
        strom.setShowsRootHandles(true); // Zobrazí "pluska/mínuska" pro rozbalení
        strom.putClientProperty("JTree.lineStyle", "None"); // Modernější vzhled bez čar

        // --- Vlastní Renderer (Vykreslovač buněk) ---
        // Tato část určuje, jak bude vypadat každý řádek ve stromu (ikona, barva, text)
        DefaultTreeCellRenderer renderer = new DefaultTreeCellRenderer() {
            @Override
            public Component getTreeCellRendererComponent(JTree tree, Object value, boolean sel, boolean exp, boolean leaf, int row, boolean hasFocus) {
                super.getTreeCellRendererComponent(tree, value, sel, exp, leaf, row, hasFocus);

                DefaultMutableTreeNode node = (DefaultMutableTreeNode) value;

                // Nastavení barev pro vybraný a nevybraný řádek
                setForeground(hlavniOkno.BARVA_TEXTU);
                setBackgroundNonSelectionColor(hlavniOkno.BARVA_TLACITKA);
                setBackgroundSelectionColor(hlavniOkno.BARVA_AKCENTU);
                setTextSelectionColor(Color.WHITE);

                // Logika zobrazení obsahu uzlu
                if (node.getUserObject() instanceof Tym) {
                    // Uzel je konkrétní Tým (List/Leaf)
                    Tym t = (Tym) node.getUserObject();
                    setText(t.nazev);
                    if (t.ikona != null) {
                        setIcon(upravIkonu(t.ikona, 32, 32)); // Ikona týmu
                    }
                } else if (node.isRoot()) {
                    // Hlavní kořen "Globální databáze"
                    setText(" GLOBÁLNÍ DATABÁZE");
                    setIcon(null);
                } else {
                    // Uzel je buď Stát nebo Liga (String)
                    String nazevUzlu = node.getUserObject().toString();
                    setFont(getFont().deriveFont(Font.BOLD));

                    // Pokud je rodičem kořen, jde o STÁT
                    if (node.getParent() != null && node.getParent().equals(root)) {
                        setText(nazevUzlu.toUpperCase());
                        setIcon(nactiIkonuZProjektu("flags/" + nazevUzlu + ".png"));
                    }
                    // Jinak jde o LIGU
                    else {
                        setText(nazevUzlu);
                        // Mezery v názvu ligy nahradíme podtržítky pro načtení souboru (např. "Premier League" -> "Premier_League.png")
                        String cistyNazevLigy = nazevUzlu.replaceAll("\\s+", "_");
                        setIcon(nactiIkonuZProjektu("leagues/" + cistyNazevLigy + ".png"));
                    }
                }

                setBorder(new EmptyBorder(0, 5, 0, 5));
                return this;
            }
        };

        // Skrytí standardních ikon složek (aby tam nepřekážely ty žluté ikonky)
        renderer.setClosedIcon(null);
        renderer.setOpenIcon(null);
        renderer.setLeafIcon(null);
        strom.setCellRenderer(renderer);

        // --- Akce pro dvojklik ---
        strom.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    DefaultMutableTreeNode node = (DefaultMutableTreeNode) strom.getLastSelectedPathComponent();
                    // Pokud uživatel poklepe na "list" (tým), otevře se soupiska
                    if (node != null && node.isLeaf() && node.getUserObject() instanceof Tym) {
                        hlavniOkno.otevriSoupisku((Tym) node.getUserObject());
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(strom);
        scrollPane.setBorder(BorderFactory.createLineBorder(hlavniOkno.BARVA_TLACITKA, 1));
        add(scrollPane, BorderLayout.CENTER);

        // --- Spodní panel s tlačítkem ---
        JButton btnZpet = hlavniOkno.vytvorTlacitko("Zpět do menu");
        btnZpet.addActionListener(e -> hlavniOkno.prepniObrazovku("Menu"));

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(hlavniOkno.BARVA_POZADI);
        bottomPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        bottomPanel.add(btnZpet);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * Změní velikost ikony tak, aby se vešla do určeného čtverce,
     * ale nezměnila svůj poměr stran (aby nebyla "rozpláclá").
     */
    private ImageIcon upravIkonu(ImageIcon source, int maxWidth, int maxHeight) {
        Image img = source.getImage();
        int originalWidth = img.getWidth(null);
        int originalHeight = img.getHeight(null);

        if (originalWidth <= 0 || originalHeight <= 0) return source;

        double scale = Math.min((double) maxWidth / originalWidth, (double) maxHeight / originalHeight);
        int newWidth = (int) (originalWidth * scale);
        int newHeight = (int) (originalHeight * scale);

        Image scaledImg = img.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
        return new ImageIcon(scaledImg);
    }

    /**
     * Pokusí se načíst obrázek ze složky resources (flags nebo leagues).
     */
    private ImageIcon nactiIkonuZProjektu(String cesta) {
        String plnaCesta = "src/main/resources/" + cesta;
        File soubor = new File(plnaCesta);
        if (soubor.exists()) {
            ImageIcon icon = new ImageIcon(plnaCesta);
            return upravIkonu(icon, 24, 24);
        }
        return null;
    }

    /**
     * Přestaví celý strom na základě aktuálního seznamu týmů.
     * Automaticky vytváří větve pro státy a ligy.
     */
    public void aktualizujStrom(ArrayList<Tym> tymy) {
        root.removeAllChildren();
        for (Tym t : tymy) {
            // Najde uzel státu, pokud neexistuje, vytvoří ho
            DefaultMutableTreeNode uzelStatu = najdiNeboVytvorUzel(root, t.stat);
            // Najde uzel ligy v rámci státu
            DefaultMutableTreeNode uzelLigy = najdiNeboVytvorUzel(uzelStatu, t.liga);
            // Přidá samotný tým jako poslední článek
            uzelLigy.add(new DefaultMutableTreeNode(t));
        }
        treeModel.reload(); // Oznámí stromu, že se změnila data
        if (strom.getRowCount() > 0) {
            strom.expandRow(0); // Automaticky rozbalí první úroveň
        }
    }

    /**
     * Pomocná metoda, která prochází děti daného uzlu a hledá shodu podle názvu.
     * Pokud nenajde, vytvoří nový uzel a přidá ho.
     */
    private DefaultMutableTreeNode najdiNeboVytvorUzel(DefaultMutableTreeNode rodic, String nazev) {
        for (int i = 0; i < rodic.getChildCount(); i++) {
            DefaultMutableTreeNode dite = (DefaultMutableTreeNode) rodic.getChildAt(i);
            if (dite.getUserObject().toString().equals(nazev)) {
                return dite;
            }
        }
        DefaultMutableTreeNode novy = new DefaultMutableTreeNode(nazev);
        rodic.add(novy);
        return novy;
    }
}