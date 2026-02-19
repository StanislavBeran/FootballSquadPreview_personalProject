import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;

/**
 * Obrazovka pro editaci detailů existujícího týmu.
 * Umožňuje změnit název, ligu v rámci daného státu nebo tým smazat.
 */
public class ObrazovkaUpravTym extends JPanel {
    private Main hlavniOkno;
    private JTextField txtNazev;
    private JComboBox<String> cbLiga;
    private Tym editovanyTym;          // Reference na konkrétní objekt týmu, který upravujeme
    private Map<String, String[]> ligyData; // Reference na mapu států a lig načtenou v Main

    public ObrazovkaUpravTym(Main hlavniOkno) {
        this.hlavniOkno = hlavniOkno;
        setLayout(new BorderLayout());
        setBackground(hlavniOkno.BARVA_POZADI);

        // Hlavní kontejner pro formulářové prvky
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(30, 100, 30, 100));

        // --- Pole pro Název ---
        content.add(hlavniOkno.vytvorLabel("Název týmu:"));
        txtNazev = hlavniOkno.vytvorTextField();
        content.add(txtNazev);

        content.add(Box.createRigidArea(new Dimension(0, 10))); // Mezera

        // --- Pole pro Ligu ---
        // Seznam lig se plní dynamicky až ve chvíli, kdy víme, o jaký tým jde (v metodě nastavTym)
        content.add(hlavniOkno.vytvorLabel("Liga:"));
        cbLiga = hlavniOkno.vytvorComboBox(new DefaultComboBoxModel<>(new String[]{"Vyber Ligu"}));
        content.add(cbLiga);

        content.add(Box.createRigidArea(new Dimension(0, 30)));

        // --- TLAČÍTKO: Uložit ---
        JButton btnUlozit = hlavniOkno.vytvorTlacitko("ULOŽIT ZMĚNY");
        btnUlozit.addActionListener(e -> {
            if (editovanyTym != null) {
                // Přepíšeme data v objektu
                editovanyTym.nazev = txtNazev.getText().trim();
                editovanyTym.liga = (String) cbLiga.getSelectedItem();

                // Uložíme celou databázi do souboru, aby změny zůstaly i po restartu
                hlavniOkno.ulozTymyDoSouboru();

                // Po uložení se vrátíme zpět na zobrazení soupisky
                hlavniOkno.prepniObrazovku("Soupiska");
            }
        });

        // --- TLAČÍTKO: Smazat ---
        JButton btnSmazat = hlavniOkno.vytvorTlacitko("SMAZAT TÝM");
        btnSmazat.setBackground(new Color(180, 40, 40)); // Varovná červená barva
        btnSmazat.addActionListener(e -> {
            // Bezpečnostní dotaz, aby uživatel nesmazal tým omylem
            int potvrzeni = JOptionPane.showConfirmDialog(this,
                    "Opravdu chcete smazat tým " + editovanyTym.nazev + " a všechny jeho hráče?",
                    "Smazat tým", JOptionPane.YES_NO_OPTION);

            if (potvrzeni == JOptionPane.YES_OPTION) {
                // Volání metody v Main, která zajistí smazání z ArrayListu i ze souboru
                hlavniOkno.smazatTym(editovanyTym);
            }
        });

        // --- TLAČÍTKO: Zpět ---
        JButton btnZpet = hlavniOkno.vytvorTlacitko("ZPĚT");
        btnZpet.addActionListener(e -> hlavniOkno.prepniObrazovku("Soupiska"));

        // Přidání všech prvků do panelu pod sebe
        content.add(btnUlozit);
        content.add(Box.createRigidArea(new Dimension(0, 10)));
        content.add(btnSmazat);
        content.add(Box.createRigidArea(new Dimension(0, 10)));
        content.add(btnZpet);

        add(content, BorderLayout.CENTER);
    }

    /**
     * Metoda, kterou volá Main těsně před zobrazením této obrazovky.
     * Naplní formulář daty konkrétního týmu.
     * * @param t Tým vybraný k úpravě
     * @param ligyData Mapa všech dostupných lig pro různé státy
     */
    public void nastavTym(Tym t, Map<String, String[]> ligyData) {
        this.editovanyTym = t;
        this.ligyData = ligyData;

        // Nastavíme text do políčka
        txtNazev.setText(t.nazev);

        // Dynamicky naplníme ComboBox ligami, které patří ke státu daného týmu
        cbLiga.removeAllItems();
        if (ligyData.containsKey(t.stat)) {
            for (String liga : ligyData.get(t.stat)) {
                cbLiga.addItem(liga);
            }
        }

        // Nastavíme, aby byla vybraná ta liga, kterou tým aktuálně má
        cbLiga.setSelectedItem(t.liga);
    }
}