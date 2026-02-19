import javax.swing.*;
import java.awt.*;

/**
 * Reprezentuje tým, pod který spadají hráči.
 */
public class Tym {
    String nazev;
    String stat;
    String liga;
    String cestaKLogu;
    ImageIcon ikona;

    public Tym(String nazev, String stat, String liga, String cestaKLogu) {
        this.nazev = nazev;
        this.stat = stat;
        this.liga = liga;
        this.cestaKLogu = cestaKLogu;

        // Zpracování loga týmu do standardizované velikosti
        if (cestaKLogu != null && !cestaKLogu.isEmpty()) {
            try {
                Image img = new ImageIcon(cestaKLogu).getImage();
                Image zmenseny = img.getScaledInstance(32, 32, Image.SCALE_SMOOTH);
                this.ikona = new ImageIcon(zmenseny);
            } catch (Exception e) {
                this.ikona = null;
            }
        }
    }

    @Override
    public String toString() {
        return nazev + " (" + liga + ")";
    }
}