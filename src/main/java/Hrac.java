import javax.swing.*;
import java.awt.*;

/**
 * Reprezentuje entitu hráče v systému.
 * Obsahuje osobní údaje, vazbu na tým a grafickou ikonu.
 */
public class Hrac {
    String jmeno;
    String pozice;
    int cislo;
    Tym tym; // Reference na objekt týmu, ke kterému hráč patří
    String cestaKObliceji;
    ImageIcon ikona;

    public Hrac(String jmeno, String pozice, int cislo, Tym tym, String cestaKObliceji) {
        this.jmeno = jmeno;
        this.pozice = pozice;
        this.cislo = cislo;
        this.tym = tym;
        this.cestaKObliceji = cestaKObliceji;

        // Načtení a transformace obrázku na ikonu 32x32 pixelů
        if (cestaKObliceji != null && !cestaKObliceji.isEmpty()) {
            try {
                ImageIcon originalniIkona = new ImageIcon(cestaKObliceji);
                if (originalniIkona.getIconWidth() != -1) {
                    Image img = originalniIkona.getImage();
                    Image zmenseny = img.getScaledInstance(32, 32, Image.SCALE_SMOOTH);
                    this.ikona = new ImageIcon(zmenseny);
                }
            } catch (Exception e) {
                System.err.println("Nepodařilo se načíst ikonu pro hráče: " + jmeno);
                this.ikona = null;
            }
        }
    }

    @Override
    public String toString() {
        // Formátování pro zobrazení v seznamech
        String nazevTymu = (tym != null) ? tym.nazev : "Bez týmu";
        return jmeno + " (#" + cislo + ") - " + pozice + " [" + nazevTymu + "]";
    }
}