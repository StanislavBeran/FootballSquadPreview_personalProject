import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.nio.file.*;
import java.util.Map;
import java.util.TreeMap;

/**
 * Obrazovka pro vytvoření nového fotbalového týmu.
 * Obsahuje dynamické provázání výběru státu a příslušné ligy.
 */
public class ObrazovkaPridejTym extends JPanel {

    // --- UI Komponenty ---
    private JTextField txtNazev;
    private JComboBox<String> cbStat, cbLiga;
    private JLabel lblCesta;
    private String aktualniCestaLoga = ""; // Dočasná cesta k logu vybranému uživatelem
    private Main hlavniOkno;

    /**
     * Konstruktor obrazovky pro přidání týmu.
     * @param hlavniOkno Reference na hlavní okno aplikace
     * @param ligyData Mapa obsahující státy jako klíče a pole lig jako hodnoty
     */
    public ObrazovkaPridejTym(Main hlavniOkno, Map<String, String[]> ligyData) {
        this.hlavniOkno = hlavniOkno;
        setLayout(new BorderLayout());
        setBackground(hlavniOkno.BARVA_POZADI);

        // Hlavní vertikální panel pro formulář
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(hlavniOkno.BARVA_POZADI);
        formPanel.setBorder(new EmptyBorder(30, 50, 30, 50));

        // --- Sekce: Název týmu ---
        JLabel lblNazev = hlavniOkno.vytvorLabel("Název týmu:");
        lblNazev.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(lblNazev);

        txtNazev = hlavniOkno.vytvorTextField();
        txtNazev.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(txtNazev);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15))); // Mezera mezi prvky

        // --- Sekce: Národnost (Stát) ---
        JLabel lblNarodnost = hlavniOkno.vytvorLabel("Národnost:");
        lblNarodnost.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(lblNarodnost);

        DefaultComboBoxModel<String> modelStatu = new DefaultComboBoxModel<>();
        modelStatu.addElement("Vyberte stát...");

        // Použití TreeMap pro automatické abecední seřazení států v seznamu
        Map<String, String[]> ligyDataS = new TreeMap<>(ligyData);
        for (String s : ligyDataS.keySet()) modelStatu.addElement(s);

        cbStat = hlavniOkno.vytvorComboBox(modelStatu);
        cbStat.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(cbStat);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // --- Sekce: Liga ---
        JLabel lblLigaText = hlavniOkno.vytvorLabel("Liga:");
        lblLigaText.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(lblLigaText);

        // Inicializace seznamu lig (ve výchozím stavu vypnutý, dokud není vybrán stát)
        cbLiga = hlavniOkno.vytvorComboBox(new DefaultComboBoxModel<>(new String[]{"Nejdříve vyberte stát"}));
        cbLiga.setEnabled(false);
        cbLiga.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(cbLiga);

        // --- Logika provázání ComboBoxů ---
        // Listener reaguje na změnu vybraného státu a aktualizuje nabídku lig
        cbStat.addActionListener(e -> {
            String vybranyStat = (String) cbStat.getSelectedItem();
            cbLiga.removeAllItems();

            if (ligyData.containsKey(vybranyStat)) {
                // Pokud stát existuje v datech, naplníme seznam jeho ligami
                for (String l : ligyData.get(vybranyStat)) cbLiga.addItem(l);
                cbLiga.setEnabled(true);
            } else {
                // Pokud není vybrán platný stát, seznam lig se zablokuje
                cbLiga.addItem("Nejdříve vyberte stát");
                cbLiga.setEnabled(false);
            }
        });

        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // --- Sekce: Logo týmu ---
        JLabel lblLogoText = hlavniOkno.vytvorLabel("Logo týmu:");
        lblLogoText.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(lblLogoText);

        JButton btnLogo = hlavniOkno.vytvorTlacitko("Vybrat obrázek...");
        btnLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblCesta = new JLabel("Soubor nevybrán");
        lblCesta.setForeground(Color.GRAY);
        lblCesta.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Dialog pro výběr souboru loga
        btnLogo.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            FileNameExtensionFilter filter = new FileNameExtensionFilter("Obrázky (jpg, png, gif)", "jpg", "png", "gif", "jpeg");
            fc.setFileFilter(filter);

            int vysledek = fc.showOpenDialog(this);
            if (vysledek == JFileChooser.APPROVE_OPTION) {
                File vybranySoubor = fc.getSelectedFile();
                aktualniCestaLoga = vybranySoubor.getAbsolutePath(); // Uložení cesty pro pozdější kopírování
                lblCesta.setText(vybranySoubor.getName());
                lblCesta.setForeground(hlavniOkno.BARVA_AKCENTU);
            }
        });
        formPanel.add(btnLogo);
        formPanel.add(lblCesta);

        formPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // --- Ovládací tlačítka ---
        JButton btnUlozit = hlavniOkno.vytvorTlacitko("ULOŽIT TÝM");
        btnUlozit.setBackground(hlavniOkno.BARVA_AKCENTU);
        btnUlozit.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnUlozit.addActionListener(e -> ulozitTym());

        JButton btnZpet = hlavniOkno.vytvorTlacitko("Zpět");
        btnZpet.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnZpet.addActionListener(e -> hlavniOkno.prepniObrazovku("Menu"));

        formPanel.add(btnUlozit);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(btnZpet);

        // Obalení formuláře do ScrollPane pro případ malého rozlišení obrazovky
        add(new JScrollPane(formPanel), BorderLayout.CENTER);
    }

    /**
     * Metoda pro zpracování a uložení nového týmu.
     */
    private void ulozitTym() {
        String nazev = txtNazev.getText().trim();
        String stat = (String) cbStat.getSelectedItem();
        String liga = (String) cbLiga.getSelectedItem();

        // Základní validace
        if (nazev.isEmpty() || stat.equals("Vyberte stát...")) {
            JOptionPane.showMessageDialog(this, "Vyplňte prosím název a stát!");
            return;
        }

        // Fyzické zkopírování vybraného obrázku do vnitřní struktury projektu (resources/logos)
        String ulozenaCesta = hlavniOkno.zkopirujObrazekDoProjektu(aktualniCestaLoga, nazev, "logos");

        // Vytvoření instance nového týmu a přidání do databáze
        Tym novyTym = new Tym(nazev, stat, liga, ulozenaCesta);
        hlavniOkno.pridatTymDoDatabaze(novyTym);

        // Resetování formuláře do původního stavu
        txtNazev.setText("");
        cbStat.setSelectedIndex(0);
        aktualniCestaLoga = "";
        lblCesta.setText("Soubor nevybrán");
        lblCesta.setForeground(Color.GRAY);

        // Návrat do hlavního menu
        hlavniOkno.prepniObrazovku("Menu");
    }
}