package ders;

import ders.exception.PenyimpananException;
import ders.service.DatabaseRepository;
import ders.service.FileRepository;
import ders.service.PenyimpananData;
import ders.service.Posko;
import ders.ui.MainFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel"); }
            catch (Exception ignored) { /* memakai tampilan bawaan */ }

            PenyimpananData repo;
            Posko posko;
            try {                                   // utama: database MariaDB
                DatabaseRepository db = DatabaseRepository.dariFile("db.properties");
                posko = db.muat();
                repo = db;
            } catch (PenyimpananException e) {      // cadangan: file lokal
                JOptionPane.showMessageDialog(null,
                    "Tidak dapat terhubung ke database MariaDB:\n" + e.getMessage()
                    + "\n\nAplikasi dijalankan dengan penyimpanan file lokal (ders-data.ser)\n"
                    + "sampai database dapat diakses. Data di database tidak terpengaruh.",
                    "Database tidak tersedia", JOptionPane.WARNING_MESSAGE);
                repo = new FileRepository("ders-data.ser");
                try { posko = repo.muat(); } catch (PenyimpananException ex) { posko = new Posko(); posko.isiDataAwal(); }
            }
            new MainFrame(posko, repo).setVisible(true);
        });
    }
}
