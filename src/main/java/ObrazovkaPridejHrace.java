import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;

/**
 * Třída reprezentující uživatelské rozhraní pro přidání nového hráče.
 * Dědí z JPanel a využívá komponenty definované v hlavní třídě Main.
 */
public class ObrazovkaPridejHrace extends JPanel {

    // --- UI Komponenty ---
    private JTextField txtJmeno, txtPozice, txtCislo;
    private JComboBox<Tym> cbTym; // Rozbalovací seznam, který pracuje přímo s objekty třídy Tym
    private Main hlavniOkno;      // Reference na hlavní okno pro přístup k metodám a barvám
    private JLabel lblCesta;      // Label zobrazující název vybraného souboru obrázku
    private String aktualniCestaObliceje = ""; // Dočasná cesta k vybranému obrázku v PC

    /**
     * Konstruktor inicializuje vzhled formuláře a rozvržení prvků.
     */
    public ObrazovkaPridejHrace(Main hlavniOkno) {
        this.hlavniOkno = hlavniOkno;
        setLayout(new BorderLayout());
        setBackground(hlavniOkno.BARVA_POZADI);

        // Hlavní panel formuláře s vertikálním řazením prvků (BoxLayout)
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(hlavniOkno.BARVA_POZADI);
        formPanel.setBorder(new EmptyBorder(30, 50, 30, 50)); // Odsazení od okrajů okna

        // --- Vstup: Jméno hráče ---
        formPanel.add(vytvorCentrovanyLabel("Jméno hráče:"));
        txtJmeno = hlavniOkno.vytvorTextField();
        txtJmeno.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(txtJmeno);

        // --- Vstup: Pozice ---
        formPanel.add(vytvorCentrovanyLabel("Pozice:"));
        txtPozice = hlavniOkno.vytvorTextField();
        txtPozice.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(txtPozice);

        // --- Vstup: Číslo dresu ---
        formPanel.add(vytvorCentrovanyLabel("Číslo dresu:"));
        txtCislo = hlavniOkno.vytvorTextField();
        txtCislo.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(txtCislo);

        // --- Vstup: Výběr týmu ---
        formPanel.add(vytvorCentrovanyLabel("Přiřadit k týmu:"));
        cbTym = hlavniOkno.vytvorComboBox(new DefaultComboBoxModel<>());
        cbTym.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(cbTym);

        // Mezera před sekcí s obrázkem
        formPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // --- Sekce: Nahrání obrázku (obličeje) ---
        JLabel lblLogoText = hlavniOkno.vytvorLabel("Obličej:");
        lblLogoText.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(lblLogoText);

        JButton btnLogo = hlavniOkno.vytvorTlacitko("Vybrat obrázek...");
        btnLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblCesta = new JLabel("Soubor nevybrán");
        lblCesta.setForeground(Color.GRAY);
        lblCesta.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Akce pro otevření dialogu výběru souboru
        btnLogo.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            // Nastavení filtru, aby uživatel viděl pouze obrázky
            FileNameExtensionFilter filter = new FileNameExtensionFilter("Obrázky (jpg, png, gif)", "jpg", "png", "gif", "jpeg");
            fc.setFileFilter(filter);

            int vysledek = fc.showOpenDialog(this);
            if (vysledek == JFileChooser.APPROVE_OPTION) {
                File vybranySoubor = fc.getSelectedFile();
                aktualniCestaObliceje = vybranySoubor.getAbsolutePath(); // Uložení absolutní cesty
                lblCesta.setText(vybranySoubor.getName()); // Zobrazení názvu souboru
                lblCesta.setForeground(hlavniOkno.BARVA_AKCENTU); // Zvýraznění textu po výběru
            }
        });
        formPanel.add(btnLogo);
        formPanel.add(lblCesta);

        formPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // --- Ovládací tlačítka ---
        JButton btnUlozit = hlavniOkno.vytvorTlacitko("ULOŽIT HRÁČE");
        btnUlozit.setBackground(hlavniOkno.BARVA_AKCENTU);
        btnUlozit.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnUlozit.addActionListener(e -> ulozitHrace());

        JButton btnZpet = hlavniOkno.vytvorTlacitko("Zpět");
        btnZpet.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnZpet.addActionListener(e -> hlavniOkno.prepniObrazovku("Menu"));

        formPanel.add(btnUlozit);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Malá mezera mezi tlačítky
        formPanel.add(btnZpet);

        // Přidání panelu do ScrollPane (kdyby se formulář nevešel na výšku)
        add(new JScrollPane(formPanel), BorderLayout.CENTER);
    }

    /**
     * Pomocná metoda pro vytvoření popisku, který je centrovaný a má vnitřní okraje.
     */
    private JLabel vytvorCentrovanyLabel(String text) {
        JLabel l = hlavniOkno.vytvorLabel(text);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        l.setBorder(new EmptyBorder(10, 0, 5, 0)); // Mezera nad a pod textem
        return l;
    }

    /**
     * Validuje data, zkopíruje obrázek do projektu a vytvoří novou instanci hráče.
     */
    private void ulozitHrace() {
        try {
            String jmeno = txtJmeno.getText().trim();
            String pozice = txtPozice.getText().trim();
            String cisloText = txtCislo.getText().trim();
            Tym vybranyTym = (Tym) cbTym.getSelectedItem();

            // Základní validace vstupů
            if (jmeno.isEmpty() || pozice.isEmpty() || cisloText.isEmpty() || vybranyTym == null) {
                JOptionPane.showMessageDialog(this, "Vyplňte prosím všechna pole!");
                return;
            }

            // Kopírování obrázku do vnitřní složky projektu 'src/main/resources/faces'
            // Metoda zkopirujObrazekDoProjektu vrátí relativní cestu, kterou uložíme k hráči
            String novaCesta = hlavniOkno.zkopirujObrazekDoProjektu(aktualniCestaObliceje, jmeno, "faces");

            // Vytvoření instance hráče (převedení čísla dresu na Integer)
            Hrac novyHrac = new Hrac(jmeno, pozice, Integer.parseInt(cisloText), vybranyTym, novaCesta);

            // Uložení do globálního seznamu a do souboru
            hlavniOkno.pridatHraceDoDatabaze(novyHrac);

            // Resetování formuláře pro další použití
            txtJmeno.setText("");
            txtPozice.setText("");
            txtCislo.setText("");
            aktualniCestaObliceje = "";
            lblCesta.setText("Soubor nevybrán");
            lblCesta.setForeground(Color.GRAY);

            // Návrat do hlavního menu
            hlavniOkno.prepniObrazovku("Menu");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Číslo dresu musí být číslice!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Chyba při ukládání: " + ex.getMessage());
        }
    }

    /**
     * Aktualizuje obsah rozbalovacího seznamu týmů.
     * Volá se vždy před zobrazením této obrazovky, aby seznam odpovídal realitě.
     */
    public void aktualizujTymy(ArrayList<Tym> seznamTymu) {
        cbTym.removeAllItems();
        for (Tym t : seznamTymu) {
            cbTym.addItem(t);
        }
    }
}