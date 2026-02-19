import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Obrazovka pro správu existujících hráčů.
 * Umožňuje prohlížet seznam všech hráčů v databázi, měnit jejich údaje nebo je mazat.
 */
public class ObrazovkaUpravHrace extends JPanel {
    private Main hlavniOkno;
    private DefaultListModel<Hrac> model; // Model, který drží data pro vizuální seznam (JList)
    private JList<Hrac> seznam;           // Vizuální komponenta seznamu

    public ObrazovkaUpravHrace(Main hlavniOkno) {
        this.hlavniOkno = hlavniOkno;
        setLayout(new BorderLayout());
        setBackground(hlavniOkno.BARVA_POZADI);
        setBorder(new EmptyBorder(20, 50, 20, 50));

        // Inicializace seznamu a jeho napojení na datový model
        model = new DefaultListModel<>();
        seznam = new JList<>(model);
        seznam.setBackground(hlavniOkno.BARVA_TLACITKA);
        seznam.setForeground(Color.WHITE);
        seznam.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // Povolíme vybrat jen jednoho hráče naráz

        // Tlačítko pro vyvolání editačního okna
        JButton btnEdit = hlavniOkno.vytvorTlacitko("UPRAVIT / SMAZAT HRÁČE");
        btnEdit.addActionListener(e -> {
            Hrac h = seznam.getSelectedValue(); // Zjistíme, který hráč je v seznamu označený
            if (h != null) {
                zobrazDialog(h);
            } else {
                JOptionPane.showMessageDialog(this, "Nejdříve vyberte hráče ze seznamu!");
            }
        });

        JButton btnZpet = hlavniOkno.vytvorTlacitko("ZPĚT DO MENU");
        btnZpet.addActionListener(e -> hlavniOkno.prepniObrazovku("Menu"));

        // Rozmístění komponent: Titulek nahoře, seznam uprostřed (v posuvníku), tlačítka dole
        add(hlavniOkno.vytvorLabel("SEZNAM VŠECH HRÁČŮ"), BorderLayout.NORTH);
        add(new JScrollPane(seznam), BorderLayout.CENTER);

        JPanel panelTlacitek = new JPanel(new GridLayout(1, 2, 10, 0));
        panelTlacitek.setOpaque(false);
        panelTlacitek.add(btnEdit);
        panelTlacitek.add(btnZpet);
        add(panelTlacitek, BorderLayout.SOUTH);
    }

    /**
     * Vyčistí stávající seznam a znovu ho naplní aktuálními daty z hlavní databáze.
     * Volá se vždy při přepnutí na tuto obrazovku.
     */
    public void aktualizujSeznam() {
        model.clear();
        for (Hrac h : hlavniOkno.getDatabazeHracu()) {
            model.addElement(h);
        }
    }

    /**
     * Vytvoří a zobrazí vyskakovací okno (JOptionPane) s formulářem pro úpravu hráče.
     * @param h Objekt hráče, který byl vybrán k úpravě.
     */
    private void zobrazDialog(Hrac h) {
        // Příprava textových polí s aktuálními údaji hráče
        JTextField fJmeno = new JTextField(h.jmeno);
        JTextField fPozice = new JTextField(h.pozice);
        JTextField fCislo = new JTextField(String.valueOf(h.cislo));

        // Výběr týmu v rámci editace
        JComboBox<Tym> cbTym = new JComboBox<>();
        for (Tym t : hlavniOkno.getDatabazeTymu()) {
            cbTym.addItem(t);
        }
        cbTym.setSelectedItem(h.tym);

        // Pole objektů, které JOptionPane vykreslí jako formulář pod sebou
        Object[] pole = {
                "Jméno:", fJmeno,
                "Pozice:", fPozice,
                "Číslo:", fCislo,
                "Tým:", cbTym
        };

        // Zobrazení dialogu s vlastními tlačítky (Uložit, Smazat, Zrušit)
        int volba = JOptionPane.showOptionDialog(this, pole, "Editace hráče",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                new String[]{"Uložit", "Smazat", "Zrušit"}, "Uložit");

        if (volba == 0) { // Index 0 odpovídá tlačítku "Uložit"
            try {
                // Přepsání atributů objektu Hrac novými hodnotami z polí
                h.jmeno = fJmeno.getText();
                h.pozice = fPozice.getText();
                h.cislo = Integer.parseInt(fCislo.getText());
                h.tym = (Tym) cbTym.getSelectedItem();

                // Trvalé uložení změn do textového souboru a osvěžení UI
                hlavniOkno.ulozHraceDoSouboru();
                aktualizujSeznam();
                JOptionPane.showMessageDialog(this, "Změny uloženy.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Chyba v čísle dresu! Zadejte pouze číslice.");
            }
        } else if (volba == 1) { // Index 1 odpovídá tlačítku "Smazat"
            int potvrzeni = JOptionPane.showConfirmDialog(this, "Opravdu smazat hráče " + h.jmeno + "?", "Smazat", JOptionPane.YES_NO_OPTION);
            if (potvrzeni == JOptionPane.YES_OPTION) {
                hlavniOkno.getDatabazeHracu().remove(h);
                hlavniOkno.ulozHraceDoSouboru();
                aktualizujSeznam();
            }
        }
    }
}