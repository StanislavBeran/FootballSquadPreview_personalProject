import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Obrazovka zobrazující interaktivní fotbalové hřiště a soupisku týmu.
 * Umožňuje měnit formace a dosazovat konkrétní hráče na pozice.
 */
public class ObrazovkaSoupiska extends JPanel {
    private Main hlavniOkno;
    private JLabel lblNazevTymu;
    private JPanel panelHriste;   // Horní část se zeleným trávníkem
    private JPanel panelLavicka;  // Spodní část se zbývajícími hráči
    private JComboBox<String> cbFormace;
    private Tym aktualniTym;
    private ArrayList<Hrac> vsichniHraci;

    // Mapa uchovávající, který hráč je na kterém slotu (0-10) na hřišti
    private Map<Integer, Hrac> rozestaveni = new HashMap<>();

    public ObrazovkaSoupiska(Main hlavniOkno) {
        this.hlavniOkno = hlavniOkno;
        this.vsichniHraci = new ArrayList<>();
        setLayout(new BorderLayout());
        setBackground(hlavniOkno.BARVA_POZADI);

        // --- HORNÍ PANEL: Informace a nastavení ---
        JPanel horniPanel = new JPanel(new BorderLayout());
        horniPanel.setBackground(hlavniOkno.BARVA_POZADI);
        horniPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        // Zobrazení názvu aktuálně prohlíženého týmu
        lblNazevTymu = hlavniOkno.vytvorLabel("Soupiska");
        lblNazevTymu.setFont(new Font("Segoe UI", Font.BOLD, 22));
        horniPanel.add(lblNazevTymu, BorderLayout.WEST);

        // Panel pro výběr formace a úpravy vpravo nahoře
        JPanel volbyPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        volbyPanel.setOpaque(false);

        volbyPanel.add(hlavniOkno.vytvorLabel("Formace: "));
        cbFormace = new JComboBox<>(new String[]{
                "4-4-2", "4-3-3", "4-2-3-1", "4-4-1-1", "4-2-2-2",
                "4-1-4-1", "3-5-2", "3-4-3", "3-5-1-1", "3-3-2-2"
        });
        cbFormace.addActionListener(e -> aktualizujPoziceNaHristi());
        volbyPanel.add(cbFormace);

        JButton btnUpravitTym = hlavniOkno.vytvorTlacitko("UPRAVIT TÝM");
        btnUpravitTym.setPreferredSize(new Dimension(140, 30));
        btnUpravitTym.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnUpravitTym.addActionListener(e -> {
            if (aktualniTym != null) {
                hlavniOkno.prepniNaUpravuTymu(aktualniTym);
            }
        });
        volbyPanel.add(btnUpravitTym);

        horniPanel.add(volbyPanel, BorderLayout.EAST);

        // --- STŘED: FOTBALOVÉ HŘIŠTĚ ---
        // Vlastní vykreslování čar hřiště pomocí paintComponent
        panelHriste = new JPanel(null) { // null layout pro přesné umístění hráčů na souřadnice
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                vykresliFotbaloveHriste(g);
            }
        };
        panelHriste.setBackground(new Color(34, 139, 34)); // Trávníkově zelená

        // Přepočítá pozice hráčů, pokud uživatel změní velikost okna
        panelHriste.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                aktualizujPoziceNaHristi();
            }
        });

        // --- SPODNÍ ČÁST: LAVIČKA (Náhradníci) ---
        panelLavicka = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panelLavicka.setBackground(hlavniOkno.BARVA_TLACITKA);

        JScrollPane scrollLavicka = new JScrollPane(panelLavicka);
        scrollLavicka.setPreferredSize(new Dimension(0, 150));
        scrollLavicka.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.WHITE), "Lavička", 0, 0, null, Color.WHITE));

        // SplitPane umožňuje měnit poměr mezi hřištěm a lavičkou tažením myši
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelHriste, scrollLavicka);
        splitPane.setDividerLocation(450);
        splitPane.setResizeWeight(1.0);
        splitPane.setBorder(null);

        JButton btnZpet = hlavniOkno.vytvorTlacitko("ZPĚT NA VÝBĚR");
        btnZpet.addActionListener(e -> hlavniOkno.prepniObrazovku("VyberTym"));

        add(horniPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        add(btnZpet, BorderLayout.SOUTH);
    }

    /**
     * Vykreslí bílé čáry fotbalového hřiště (vápna, středový kruh atd.).
     */
    private void vykresliFotbaloveHriste(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(3));

        int w = panelHriste.getWidth();
        int h = panelHriste.getHeight();
        if (w < 50 || h < 50) return;

        g2.drawRect(20, 20, w - 40, h - 40); // Autové čáry
        g2.drawLine(20, h / 2, w - 20, h / 2); // Půlící čára
        g2.drawOval(w / 2 - 50, h / 2 - 50, 100, 100); // Středový kruh
        g2.drawRect(w / 2 - 100, 20, 200, 80); // Horní pokutové území
        g2.drawRect(w / 2 - 100, h - 100, 200, 80); // Dolní pokutové území
    }

    /**
     * Inicializuje obrazovku pro konkrétní tým.
     */
    public void zobrazTym(Tym t, ArrayList<Hrac> hraci) {
        this.aktualniTym = t;
        this.vsichniHraci = hraci;
        this.rozestaveni.clear(); // Při přepnutí týmu vyčistíme hřiště
        lblNazevTymu.setText(t.nazev);
        aktualizujPoziceNaHristi();
    }

    /**
     * Klíčová metoda: Vymaže hřiště a znovu na něj vykreslí 11 slotů dle formace.
     */
    private void aktualizujPoziceNaHristi() {
        panelHriste.removeAll();
        panelLavicka.removeAll();

        int sirkaHriste = panelHriste.getWidth();
        int vyskaHriste = panelHriste.getHeight();
        if (vsichniHraci == null || aktualniTym == null || sirkaHriste < 100) return;

        String formace = (String) cbFormace.getSelectedItem();
        double[][] souradnice = ziskejSouradniceFormace(formace);

        // Vykreslení 11 pozic pro hráče
        for (int i = 0; i < 11; i++) {
            final int slotIndex = i;
            Hrac h = rozestaveni.get(slotIndex);

            JPanel slotContainer = new JPanel(new BorderLayout());
            slotContainer.setOpaque(false);

            JButton btnFoto = new JButton();
            btnFoto.setPreferredSize(new Dimension(60, 60));
            btnFoto.setContentAreaFilled(false);
            btnFoto.setFocusPainted(false);
            btnFoto.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));

            // Pokud je v tomto slotu hráč, zobrazíme fotku, jinak symbol "+"
            if (h != null) {
                if (h.cestaKObliceji != null && !h.cestaKObliceji.isEmpty()) {
                    ImageIcon icon = new ImageIcon(h.cestaKObliceji);
                    Image img = icon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
                    btnFoto.setIcon(new ImageIcon(img));
                } else {
                    btnFoto.setText(h.jmeno.substring(0, 1).toUpperCase());
                    btnFoto.setForeground(Color.WHITE);
                }
            } else {
                btnFoto.setText("+");
                btnFoto.setForeground(new Color(255,255,255,150));
            }

            // Kliknutí na slot otevře menu pro výběr hráče
            btnFoto.addActionListener(e -> vyberHraceProSlot(slotIndex, formace));

            JLabel lblJmeno = new JLabel(h == null ? "" : h.jmeno, SwingConstants.CENTER);
            lblJmeno.setForeground(Color.WHITE);
            lblJmeno.setFont(new Font("Segoe UI", Font.BOLD, 11));

            slotContainer.add(btnFoto, BorderLayout.CENTER);
            slotContainer.add(lblJmeno, BorderLayout.SOUTH);

            // Výpočet pozice: relativní souřadnice (0.0 - 1.0) se násobí pixely panelu
            int posX = (int) (souradnice[i][0] * sirkaHriste) - 40;
            int posY = (int) (souradnice[i][1] * vyskaHriste) - 40;
            slotContainer.setBounds(posX, posY, 80, 80);

            panelHriste.add(slotContainer);
        }

        // Zobrazení zbývajících hráčů (těch, co nejsou na hřišti) na lavičce
        for (Hrac h : vsichniHraci) {
            if (h.tym.nazev.equals(aktualniTym.nazev) && !rozestaveni.containsValue(h)) {
                vytvorKartuNaLavicku(h);
            }
        }

        panelHriste.revalidate();
        panelHriste.repaint();
        panelLavicka.revalidate();
        panelLavicka.repaint();
    }

    /**
     * Vytvoří malou kartu hráče pro spodní panel (lavičku).
     */
    private void vytvorKartuNaLavicku(Hrac h) {
        JPanel hracKarta = new JPanel(new BorderLayout());
        hracKarta.setOpaque(false);
        hracKarta.setPreferredSize(new Dimension(75, 95));

        JButton btnFoto = new JButton();
        btnFoto.setContentAreaFilled(false);
        btnFoto.setFocusPainted(false);
        btnFoto.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));

        if (h.cestaKObliceji != null && !h.cestaKObliceji.isEmpty()) {
            Image img = new ImageIcon(h.cestaKObliceji).getImage().getScaledInstance(75, 95, Image.SCALE_SMOOTH);
            btnFoto.setIcon(new ImageIcon(img));
        } else {
            btnFoto.setText(h.jmeno.substring(0, 1).toUpperCase());
            btnFoto.setForeground(Color.WHITE);
        }

        // Kliknutím na náhradníka se automaticky přidá na první volné místo na hřišti
        btnFoto.addActionListener(e -> {
            for(int i=0; i<11; i++) {
                if(!rozestaveni.containsKey(i)) {
                    rozestaveni.put(i, h);
                    aktualizujPoziceNaHristi();
                    break;
                }
            }
        });

        // Zobrazení příjmení (text za první mezerou)
        int spaceIndex = h.jmeno.indexOf(" ");
        String zobrazeneJmeno = (spaceIndex != -1) ? h.jmeno.substring(spaceIndex).trim() : h.jmeno;
        JLabel jm = new JLabel(zobrazeneJmeno, SwingConstants.CENTER);
        jm.setForeground(Color.WHITE);
        jm.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        hracKarta.add(btnFoto, BorderLayout.CENTER);
        hracKarta.add(jm, BorderLayout.SOUTH);
        panelLavicka.add(hracKarta);
    }

    /**
     * Otevře kontextové menu, které doporučí vhodné hráče pro danou pozici na hřišti.
     */
    private void vyberHraceProSlot(int slotIndex, String formace) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem odebrat = new JMenuItem("Odebrat z hřiště");
        odebrat.addActionListener(e -> {
            rozestaveni.remove(slotIndex);
            aktualizujPoziceNaHristi();
        });
        menu.add(odebrat);
        menu.addSeparator();

        // Jednoduchá logika pro určení typu pozice (Brankář, Obránce, Záložník, Útočník)
        String[] pomocnaFormace = formace.split("-");
        String doporucenaPozice = "";
        if (slotIndex == 0) doporucenaPozice = "BR";
        else if (slotIndex <= Integer.parseInt(pomocnaFormace[0])) doporucenaPozice = "OB";
        else if (slotIndex <= Integer.parseInt(pomocnaFormace[0]) + Integer.parseInt(pomocnaFormace[1])) doporucenaPozice = "ZÁ";
        else doporucenaPozice = "ÚT";

        JLabel labelDoporuceni = new JLabel("  Doporučení (" + doporucenaPozice + "):");
        labelDoporuceni.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelDoporuceni.setForeground(Color.GRAY);
        menu.add(labelDoporuceni);

        // Nejdříve v menu zobrazíme hráče s odpovídající pozicí (označeni hvězdičkou)
        for (Hrac h : vsichniHraci) {
            if (h.tym.nazev.equals(aktualniTym.nazev) && !rozestaveni.containsValue(h)) {
                if (h.pozice.equalsIgnoreCase(doporucenaPozice)) {
                    JMenuItem polozka = new JMenuItem("★ " + h.jmeno + " (" + h.pozice + ")");
                    polozka.addActionListener(e -> {
                        rozestaveni.put(slotIndex, h);
                        aktualizujPoziceNaHristi();
                    });
                    menu.add(polozka);
                }
            }
        }

        menu.addSeparator();
        JLabel labelOstatni = new JLabel("  Ostatní:");
        labelOstatni.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelOstatni.setForeground(Color.GRAY);
        menu.add(labelOstatni);

        // Následně v menu zobrazíme zbytek týmu
        for (Hrac h : vsichniHraci) {
            if (h.tym.nazev.equals(aktualniTym.nazev) && !rozestaveni.containsValue(h)) {
                if (!h.pozice.equalsIgnoreCase(doporucenaPozice)) {
                    JMenuItem polozka = new JMenuItem(h.jmeno + " (" + h.pozice + ")");
                    polozka.addActionListener(e -> {
                        rozestaveni.put(slotIndex, h);
                        aktualizujPoziceNaHristi();
                    });
                    menu.add(polozka);
                }
            }
        }

        if (panelHriste.getComponentCount() > slotIndex) {
            JPanel invoker = (JPanel) panelHriste.getComponent(slotIndex);
            menu.show(invoker, 0, invoker.getHeight());
        }
    }

    /**
     * Databáze souřadnic pro různé fotbalové formace.
     * Každý řádek obsahuje 11 dvojic [X, Y], kde 0.0 je levý/horní okraj a 1.0 pravý/dolní.
     */
    private double[][] ziskejSouradniceFormace(String formace) {

        switch (formace) {
            case "4-2-3-1": return new double[][]{{0.5, 0.9}, {0.15, 0.75}, {0.38, 0.75}, {0.62, 0.75}, {0.85, 0.75}, {0.35, 0.55}, {0.65, 0.55}, {0.2, 0.35}, {0.5, 0.35}, {0.8, 0.35}, {0.5, 0.15}};
            case "4-4-1-1": return new double[][]{{0.5, 0.9}, {0.15, 0.75}, {0.38, 0.75}, {0.62, 0.75}, {0.85, 0.75}, {0.15, 0.5}, {0.38, 0.5}, {0.62, 0.5}, {0.85, 0.5}, {0.5, 0.3}, {0.5, 0.12}};
            case "4-2-2-2": return new double[][]{{0.5, 0.9}, {0.15, 0.75}, {0.38, 0.75}, {0.62, 0.75}, {0.85, 0.75}, {0.35, 0.55}, {0.65, 0.55}, {0.3, 0.35}, {0.7, 0.35}, {0.4, 0.15}, {0.6, 0.15}};
            case "4-1-4-1": return new double[][]{{0.5, 0.9}, {0.15, 0.75}, {0.38, 0.75}, {0.62, 0.75}, {0.85, 0.75}, {0.5, 0.6}, {0.15, 0.4}, {0.38, 0.4}, {0.62, 0.4}, {0.85, 0.4}, {0.5, 0.15}};
            case "3-4-3": return new double[][]{{0.5, 0.9}, {0.25, 0.75}, {0.5, 0.75}, {0.75, 0.75}, {0.15, 0.5}, {0.38, 0.5}, {0.62, 0.5}, {0.85, 0.5}, {0.2, 0.2}, {0.5, 0.15}, {0.8, 0.2}};
            case "3-5-1-1": return new double[][]{{0.5, 0.9}, {0.25, 0.75}, {0.5, 0.75}, {0.75, 0.75}, {0.15, 0.5}, {0.32, 0.5}, {0.5, 0.5}, {0.68, 0.5}, {0.85, 0.5}, {0.5, 0.3}, {0.5, 0.12}};
            case "3-3-2-2": return new double[][]{{0.5, 0.9}, {0.25, 0.75}, {0.5, 0.75}, {0.75, 0.75}, {0.2, 0.55}, {0.5, 0.55}, {0.8, 0.55}, {0.35, 0.35}, {0.65, 0.35}, {0.4, 0.15}, {0.6, 0.15}};
            case "4-3-3": return new double[][]{{0.5, 0.9}, {0.15, 0.75}, {0.38, 0.75}, {0.62, 0.75}, {0.85, 0.75}, {0.3, 0.5}, {0.5, 0.5}, {0.7, 0.5}, {0.2, 0.25}, {0.5, 0.15}, {0.8, 0.25}};
            case "3-5-2": return new double[][]{{0.5, 0.9}, {0.25, 0.75}, {0.5, 0.75}, {0.75, 0.75}, {0.15, 0.5}, {0.35, 0.5}, {0.5, 0.5}, {0.65, 0.5}, {0.85, 0.5}, {0.4, 0.2}, {0.6, 0.2}};
            default: return new double[][]{{0.5, 0.9}, {0.15, 0.75}, {0.38, 0.75}, {0.62, 0.75}, {0.85, 0.75}, {0.15, 0.5}, {0.38, 0.5}, {0.62, 0.5}, {0.85, 0.5}, {0.4, 0.2}, {0.6, 0.2}};
        }
    }
}