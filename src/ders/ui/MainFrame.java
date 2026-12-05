package ders.ui;

import ders.service.PenyimpananData;
import ders.service.Posko;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;

/** Jendela aplikasi; seluruh isi tampilan berada pada MainPanel. */
public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    public MainFrame(Posko posko, PenyimpananData repo) {
        super("DERS - Disaster Emergency Response System  [penyimpanan: " + repo.getNama() + "]");
        MainPanel panel = new MainPanel(posko, repo);
        setContentPane(panel);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { panel.simpan(); dispose(); System.exit(0); }
        });
        setSize(1150, 640);
        setLocationRelativeTo(null);
    }
}
