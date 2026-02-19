import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Hlavní třída aplikace Football Squad Preview.
 * Spravuje GUI (Swing), přepínání obrazovek a persistence dat (ukládání/načítání).
 */
public class Main extends JFrame {

    // --- Komponenty pro správu obrazovek (CardLayout) ---
    private JPanel cards; // Kontejner pro všechny obrazovky
    private CardLayout cardLayout; // Správce rozvržení pro přepínání oken
    private ObrazovkaPridejHrace obrazovkaHrace;
    private ObrazovkaSoupiska obrazovkaSoupiska;
    private ObrazovkaVyberTym obrazovkaVyberTym;
    private ObrazovkaUpravHrace obrazovkaUpravHrace;
    private ObrazovkaUpravTym obrazovkaUpravTym;

    // --- Datové struktury (In-memory databáze) ---
    private ArrayList<Tym> databazeTymu = new ArrayList<>();
    private DefaultListModel<Tym> listModel = new DefaultListModel<>();
    private ArrayList<Hrac> databazeHracu = new ArrayList<>();

    // --- Grafické konstanty (Styling) ---
    public final Color BARVA_POZADI = new Color(33, 37, 41);  // Tmavě šedá
    public final Color BARVA_TLACITKA = new Color(52, 58, 64); // Světlejší šedá
    public final Color BARVA_TEXTU = new Color(248, 249, 250); // Téměř bílá
    public final Color BARVA_AKCENTU = new Color(13, 110, 253); // Modrá (Bootstrap primární)

    // Mapa pro uložení států a jejich příslušných lig
    private Map<String, String[]> ligyData = new HashMap<>();

    /**
     * Spouštěcí metoda aplikace.
     */
    public static void main(String[] args) {
        // Spuštění Swingu ve vyhrazeném vlákně (Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }

    /**
     * Konstruktor hlavní třídy - inicializace okna a dat.
     */
    public Main() {
        setTitle("Football Squad Preview");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Vycentrování okna na střed obrazovky

        // Načtení dat ze souborů při startu
        nactiNarodyZeSouboru("src/main/resources/data.txt");
        nactiTymyZeSouboru();
        nactiHraceZeSouboru();

        // Inicializace CardLayoutu a jednotlivých panelů (obrazovek)
        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);

        obrazovkaSoupiska = new ObrazovkaSoupiska(this);
        obrazovkaHrace = new ObrazovkaPridejHrace(this);
        obrazovkaVyberTym = new ObrazovkaVyberTym(this);
        obrazovkaUpravHrace = new ObrazovkaUpravHrace(this);
        obrazovkaUpravTym = new ObrazovkaUpravTym(this);

        // Registrace obrazovek do CardLayoutu pod unikátními názvy
        cards.add(vytvorHlavniMenu(), "Menu");
        cards.add(obrazovkaVyberTym, "VyberTym");
        cards.add(new ObrazovkaPridejTym(this, ligyData), "PridejTym");
        cards.add(obrazovkaHrace, "PridejHrace");
        cards.add(obrazovkaSoupiska, "Soupiska");
        cards.add(obrazovkaUpravHrace, "UpravHrace");
        cards.add(obrazovkaUpravTym, "UpravTym");

        add(cards);
    }

    /**
     * Přidá nový tým do paměti a uloží změny na disk.
     */
    public void pridatTymDoDatabaze(Tym t) {
        databazeTymu.add(t);
        listModel.addElement(t);
        ulozTymyDoSouboru();
        JOptionPane.showMessageDialog(this, "Tým uložen!");
    }

    /**
     * Přidá nového hráče do paměti a uloží změny na disk.
     */
    public void pridatHraceDoDatabaze(Hrac h) {
        databazeHracu.add(h);
        ulozHraceDoSouboru();
        JOptionPane.showMessageDialog(this, "Hráč " + h.jmeno + " byl uložen do týmu " + h.tym.nazev);
    }

    /**
     * Vytvoří panel hlavního menu s tlačítky.
     */
    private JPanel vytvorHlavniMenu() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BARVA_POZADI);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 50, 10, 50); // Mezery mezi tlačítky

        // Definice tlačítek a jejich akcí
        JButton btnVybratTym = vytvorTlacitko("VYBRAT TÝM");
        btnVybratTym.addActionListener(e -> prepniObrazovku("VyberTym"));

        JButton btnPridatTym = vytvorTlacitko("PŘIDAT TÝM");
        btnPridatTym.addActionListener(e -> prepniObrazovku("PridejTym"));

        JButton btnPridatHrace = vytvorTlacitko("PŘIDAT HRÁČE");
        btnPridatHrace.addActionListener(e -> prepniObrazovku("PridejHrace"));

        JButton btnUpravitHrace = vytvorTlacitko("UPRAVIT HRÁČE");
        btnUpravitHrace.addActionListener(e -> prepniObrazovku("UpravHrace"));

        JButton btnUkoncit = vytvorTlacitko("UKONČIT APLIKACI");
        btnUkoncit.setBackground(new Color(150, 40, 40)); // Červené tlačítko pro ukončení
        btnUkoncit.addActionListener(e -> {
            int potvrzeni = JOptionPane.showConfirmDialog(
                    this, "Opravdu chcete aplikaci ukončit?", "Ukončení", JOptionPane.YES_NO_OPTION
            );
            if (potvrzeni == JOptionPane.YES_OPTION) System.exit(0);
        });

        // Rozmístění tlačítek pod sebe
        gbc.gridy = 0; p.add(btnVybratTym, gbc);
        gbc.gridy = 1; p.add(btnPridatTym, gbc);
        gbc.gridy = 2; p.add(btnPridatHrace, gbc);
        gbc.gridy = 3; p.add(btnUpravitHrace, gbc);
        gbc.gridy = 4; p.add(btnUkoncit, gbc);

        return p;
    }

    /**
     * Helper metoda pro vytvoření stylovaného textového popisku.
     */
    public JLabel vytvorLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(BARVA_TEXTU);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return l;
    }

    /**
     * Přepne viditelnou obrazovku a aktualizuje data v cílové obrazovce.
     */
    public void prepniObrazovku(String nazev) {
        if (nazev.equals("VyberTym")) {
            obrazovkaVyberTym.aktualizujStrom(databazeTymu);
        } else if (nazev.equals("PridejHrace")) {
            obrazovkaHrace.aktualizujTymy(databazeTymu);
        } else if (nazev.equals("UpravHrace")) {
            obrazovkaUpravHrace.aktualizujSeznam();
        }
        cardLayout.show(cards, nazev);
    }

    /**
     * Helper metoda pro vytvoření stylovaného textového pole.
     */
    public JTextField vytvorTextField() {
        JTextField t = new JTextField();
        t.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        t.setBackground(BARVA_TLACITKA);
        t.setForeground(BARVA_TEXTU);
        t.setCaretColor(BARVA_TEXTU);
        t.setBorder(BorderFactory.createLineBorder(BARVA_AKCENTU, 1));
        return t;
    }

    /**
     * Helper metoda pro vytvoření stylovaného rozbalovacího seznamu.
     */
    public <E> JComboBox<E> vytvorComboBox(ComboBoxModel<E> model) {
        JComboBox<E> cb = new JComboBox<>(model);
        cb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        cb.setBackground(BARVA_TLACITKA);
        cb.setForeground(BARVA_TEXTU);
        cb.setAlignmentX(Component.CENTER_ALIGNMENT);
        return cb;
    }

    /**
     * Helper metoda pro vytvoření tlačítka s hover efektem (změna barvy při najetí myší).
     */
    public JButton vytvorTlacitko(String text) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(200, 45));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        btn.setForeground(BARVA_TEXTU);
        btn.setBackground(BARVA_TLACITKA);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);

        // Přidání efektu při najetí myši
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(BARVA_AKCENTU); }
            public void mouseExited(MouseEvent e) { btn.setBackground(BARVA_TLACITKA); }
        });
        return btn;
    }

    /**
     * Načte data hráčů z textového souboru a propojí je s objekty týmů.
     */
    public void nactiHraceZeSouboru() {
        File soubor = new File("src/main/resources/players.txt");
        if (!soubor.exists()) return;

        try (Scanner s = new Scanner(soubor, "UTF-8")) {
            while (s.hasNextLine()) {
                String[] data = s.nextLine().split(";");
                if (data.length >= 5) {
                    String jmeno = data[0];
                    String pozice = data[1];
                    int cislo = Integer.parseInt(data[2]);
                    String nazevTymu = data[3];
                    String cestaKObliceji = data[4];

                    // Najdeme objekt týmu v naší existující databázi podle názvu
                    Tym nalezenyTym = null;
                    for (Tym t : databazeTymu) {
                        if (t.nazev.equals(nazevTymu)) {
                            nalezenyTym = t;
                            break;
                        }
                    }

                    if (nalezenyTym != null) {
                        databazeHracu.add(new Hrac(jmeno, pozice, cislo, nalezenyTym, cestaKObliceji));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Chyba při načítání hráčů.");
        }
    }

    /**
     * Načte pomocná data (státy a ligy) pro formuláře.
     */
    private void nactiNarodyZeSouboru(String cesta) {
        try {
            Scanner s = new Scanner(new File(cesta), "UTF-8");
            while (s.hasNextLine()) {
                String r = s.nextLine();
                if (r.contains(":")) {
                    String[] c = r.split(":");
                    String[] l = c[1].split(",");
                    for (int i=0; i<l.length; i++) l[i] = l[i].trim();
                    ligyData.put(c[0].trim(), l);
                }
            }
            s.close();
        } catch (FileNotFoundException e) { System.err.println("Soubor data.txt nenalezen!"); }
    }

    /**
     * Načte uložené týmy ze souboru teams.txt.
     */
    public void nactiTymyZeSouboru() {
        File soubor = new File("src/main/resources/teams.txt");
        if (!soubor.exists()) return;

        try (Scanner s = new Scanner(soubor, "UTF-8")) {
            while (s.hasNextLine()) {
                String radek = s.nextLine();
                String[] data = radek.split(";");
                if (data.length >= 4) {
                    Tym t = new Tym(data[0], data[1], data[2], data[3]);
                    databazeTymu.add(t);
                    listModel.addElement(t);
                }
            }
            System.out.println("Týmy byly načteny ze souboru.");
        } catch (IOException e) {
            System.err.println("Chyba při načítání týmů: " + e.getMessage());
        }
    }

    /**
     * Uloží aktuální seznam týmů do souboru.
     */
    public void ulozTymyDoSouboru() {
        try (PrintWriter pw = new PrintWriter(new File("src/main/resources/teams.txt"), "UTF-8")) {
            for (Tym t : databazeTymu) {
                pw.println(t.nazev + ";" + t.stat + ";" + t.liga + ";" + t.cestaKLogu);
            }
            System.out.println("Týmy byly uloženy do souboru.");
        } catch (IOException e) {
            System.err.println("Chyba při ukládání týmů: " + e.getMessage());
        }
    }

    /**
     * Uloží aktuální seznam hráčů do souboru.
     */
    public void ulozHraceDoSouboru() {
        try (PrintWriter pw = new PrintWriter(new File("src/main/resources/players.txt"), "UTF-8")) {
            for (Hrac h : databazeHracu) {
                pw.println(h.jmeno + ";" + h.pozice + ";" + h.cislo + ";" + h.tym.nazev + ";" + h.cestaKObliceji);
            }
        } catch (IOException e) {
            System.err.println("Chyba při ukládání hráčů.");
        }
    }

    /**
     * Vezme soubor z jakéhokoliv místa v PC a zkopíruje ho do složky projektu.
     * Tím zajistíme, že obrázky budou vždy dostupné i po přenesení aplikace.
     */
    public String zkopirujObrazekDoProjektu(String puvodniCesta, String nazev, String podslozka) {
        if (puvodniCesta == null || puvodniCesta.isEmpty()) return "";
        try {
            File src = new File(puvodniCesta);
            if (!src.exists()) return puvodniCesta;

            Path cilovaSlozka = Paths.get("src/main/resources", podslozka);
            Files.createDirectories(cilovaSlozka);

            // Získání přípony souboru (např. .png)
            String pripona = "";
            int i = src.getName().lastIndexOf('.');
            if (i > 0) pripona = src.getName().substring(i);

            // Úprava názvu pro souborový systém (náhrada mezer podtržítky)
            String cistyNazev = nazev.replaceAll("\\s+", "_");
            Path cil = cilovaSlozka.resolve(cistyNazev + pripona);

            // Fyzické kopírování souboru
            Files.copy(src.toPath(), cil, StandardCopyOption.REPLACE_EXISTING);

            return "src/main/resources/" + podslozka + "/" + cistyNazev + pripona;
        } catch (Exception e) {
            System.err.println("Chyba při kopírování: " + e.getMessage());
            return puvodniCesta;
        }
    }

    /**
     * Přepne na obrazovku se soupiskou konkrétního týmu.
     */
    public void otevriSoupisku(Tym t) {
        obrazovkaSoupiska.zobrazTym(t, databazeHracu);
        prepniObrazovku("Soupiska");
    }

    /**
     * Přepne do editačního režimu pro vybraný tým.
     */
    public void prepniNaUpravuTymu(Tym tym) {
        obrazovkaUpravTym.nastavTym(tym, ligyData);
        prepniObrazovku("UpravTym");
    }

    // --- Gettery pro přístup k "databázi" ---
    public ArrayList<Hrac> getDatabazeHracu() { return databazeHracu; }
    public ArrayList<Tym> getDatabazeTymu() { return databazeTymu; }

    /**
     * Uloží kompletně všechna data (týmy i hráče).
     */
    public void ulozVse() {
        ulozHraceDoSouboru();
        ulozTymyDoSouboru();
    }

    /**
     * Smaže tým a automaticky odstraní i všechny jeho hráče.
     */
    public void smazatTym(Tym tym) {
        databazeTymu.remove(tym);
        databazeHracu.removeIf(h -> h.tym.equals(tym)); // Smazání hráčů patřících týmu
        ulozVse();
        obrazovkaVyberTym.aktualizujStrom(databazeTymu);
        prepniObrazovku("Menu");
    }
}