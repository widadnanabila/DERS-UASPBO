package ders.ui;

import ders.exception.DersException;
import ders.exception.PenyimpananException;
import ders.model.*;
import ders.service.PenyimpananData;
import ders.service.Posko;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Panel utama (Swing) dengan lima tab: Laporan, Petugas, Peralatan, Pengungsian, Rekap. */
public class MainPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private interface Aksi { void jalankan() throws Exception; }

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM HH:mm");
    private final Posko posko;
    private final PenyimpananData repo;

    private final DefaultTableModel mLaporan = model("ID", "Waktu", "Jenis", "Lokasi", "Korban", "Keparahan", "Prioritas", "Status", "Petugas");
    private final DefaultTableModel mPetugas = model("ID", "Nama", "Keahlian", "Status", "Tugas");
    private final DefaultTableModel mAlat = model("Peralatan", "Total", "Tersedia", "Digunakan");
    private final DefaultTableModel mPengungsian = model("Lokasi", "Kapasitas", "Terisi", "Sisa", "Okupansi");
    private final JTable tLaporan = new JTable(mLaporan);
    private final JTable tPengungsian = new JTable(mPengungsian);
    private final JTextArea areaDetail = new JTextArea();
    private final DefaultTableModel mRekapStatus = model("Status", "Jumlah");
    private final DefaultTableModel mRekapJenis = model("Jenis Bencana", "Jumlah Laporan", "Total Korban");
    private final DefaultTableModel mRekapPetugas = model("Keahlian", "Total", "Tersedia", "Bertugas");
    private final DefaultTableModel mRekapAntrean = model("No", "ID", "Jenis", "Lokasi", "Prioritas", "Status");
    private final JLabel lblRingkasan = new JLabel();
    private List<LaporanKejadian> tampilLaporan = new ArrayList<>();

    // komponen form laporan
    private final JComboBox<String> cbJenis = new JComboBox<>(Bencana.DAFTAR_JENIS);
    private final JTextField tfLokasi = new JTextField(14);
    private final JSpinner spKorban = new JSpinner(new SpinnerNumberModel(0, 0, 100000, 1));
    private final JLabel lblKeparahan = new JLabel("-");
    private final JComboBox<Peralatan> cbBarang = new JComboBox<>();
    private final JLabel lblParam = new JLabel();
    private final JTextField tfParam = new JTextField("0", 6);

    public MainPanel(Posko posko, PenyimpananData repo) {
        super(new BorderLayout());
        this.posko = posko;
        this.repo = repo;

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Laporan Kejadian", panelLaporan());
        tabs.addTab("Petugas", panelPetugas());
        tabs.addTab("Peralatan", panelPeralatan());
        tabs.addTab("Pengungsian", panelPengungsian());
        tabs.addTab("Rekap", panelRekap());
        add(tabs);

        refresh();
    }

    // ------------------------------------------------------------ panel Laporan
    private JPanel panelLaporan() {
        cbJenis.addActionListener(e -> { perbaruiLabelParameter(); perbaruiPratinjau(); });
        spKorban.addChangeListener(e -> perbaruiPratinjau());
        JFormattedTextField isianKorban = ((JSpinner.DefaultEditor) spKorban.getEditor()).getTextField();
        if (isianKorban.getFormatter() instanceof javax.swing.text.DefaultFormatter)   // pratinjau ikut berubah saat mengetik
            ((javax.swing.text.DefaultFormatter) isianKorban.getFormatter()).setCommitsOnValidEdit(true);
        tfParam.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { perbaruiPratinjau(); }
            @Override public void removeUpdate(DocumentEvent e) { perbaruiPratinjau(); }
            @Override public void changedUpdate(DocumentEvent e) { perbaruiPratinjau(); }
        });
        perbaruiLabelParameter();
        perbaruiPratinjau();

        JButton kirim = new JButton("Kirim Laporan");
        kirim.addActionListener(e -> jalankan(() -> {
            double param = angka(tfParam.getText(), "Parameter kejadian");
            Bencana b = Bencana.buat((String) cbJenis.getSelectedItem(), tfLokasi.getText(),
                nilai(spKorban), param);
            LaporanKejadian l = posko.buatLaporan(b);
            tfLokasi.setText("");
            info("Laporan " + l.getId() + " tercatat.\nKeparahan otomatis: " + b.getKeparahan()
                + "\nPrioritas: " + l.getPrioritas() + "/100");
        }));

        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        baris1.add(new JLabel("Jenis:")); baris1.add(cbJenis);
        baris1.add(new JLabel("Lokasi:")); baris1.add(tfLokasi);
        baris1.add(new JLabel("Korban:")); baris1.add(spKorban);
        baris1.add(lblParam); baris1.add(tfParam);
        JPanel baris2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        baris2.add(new JLabel("Keparahan (otomatis):")); baris2.add(lblKeparahan);
        baris2.add(kirim);
        JPanel form = new JPanel(new GridLayout(2, 1));
        form.setBorder(BorderFactory.createTitledBorder("Laporan Baru"));
        form.add(baris1);
        form.add(baris2);

        tLaporan.setRowHeight(24);
        tLaporan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tLaporan.setDefaultRenderer(Object.class, new RendererPrioritas());
        tLaporan.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) tampilkanDetail(); });

        areaDetail.setEditable(false);
        areaDetail.setLineWrap(true);
        areaDetail.setWrapStyleWord(true);
        areaDetail.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane detail = new JScrollPane(areaDetail);
        detail.setBorder(BorderFactory.createTitledBorder("Detail & Penugasan"));
        detail.setPreferredSize(new Dimension(300, 100));

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        tombol.add(tombol("Verifikasi", () -> posko.verifikasi(terpilih())));
        tombol.add(tombol("Alokasi Otomatis", () -> info(posko.alokasiOtomatis(terpilih()))));
        tombol.add(tombol("Tugaskan Manual...", this::dialogTugaskan));
        tombol.add(tombol("Alokasi Peralatan...", this::dialogAlat));
        tombol.add(tombol("Mulai Penanganan", () -> posko.mulaiPenanganan(terpilih())));
        tombol.add(tombol("Selesaikan", () -> posko.selesaikan(terpilih())));
        tombol.add(tombol("Hapus Laporan", this::hapusTerpilih));

        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(tLaporan), BorderLayout.CENTER);
        p.add(detail, BorderLayout.EAST);
        p.add(tombol, BorderLayout.SOUTH);
        return p;
    }

    private void perbaruiLabelParameter() {
        lblParam.setText(Bencana.buat((String) cbJenis.getSelectedItem(), "x", 0, 0).getLabelParameter() + ":");
    }

    /** Menampilkan keparahan dan prioritas hasil perhitungan otomatis sebelum laporan dikirim. */
    private void perbaruiPratinjau() {
        try {
            Bencana b = Bencana.buat((String) cbJenis.getSelectedItem(), "x",
                ((Number) spKorban.getValue()).intValue(), angka(tfParam.getText(), "Parameter kejadian"));
            lblKeparahan.setForeground(UIManager.getColor("Label.foreground"));
            lblKeparahan.setText(b.getKeparahan() + "  (prioritas " + b.hitungPrioritas() + "/100)");
        } catch (IllegalArgumentException ex) {
            lblKeparahan.setForeground(new Color(190, 0, 0));
            lblKeparahan.setText(ex.getMessage());
        }
    }

    /** Menghapus laporan yang sudah selesai setelah konfirmasi pengguna. */
    private void hapusTerpilih() throws Exception {
        LaporanKejadian l = terpilih();
        if (!l.bisaDihapus())
            throw new DersException("Hanya laporan berstatus 'Selesai' yang dapat dihapus");
        int pilihan = JOptionPane.showConfirmDialog(this,
            "Hapus laporan " + l.getId() + " (" + l.getBencana().getJenis() + " - "
                + l.getBencana().getLokasi() + ") secara permanen?",
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (pilihan == JOptionPane.YES_OPTION) posko.hapusLaporan(l);
    }

    private void dialogTugaskan() throws Exception {
        LaporanKejadian l = terpilih();
        JComboBox<Petugas> cb = new JComboBox<>();
        for (Petugas p : posko.getDaftarPetugas())
            if (p.isTersedia() && p.getKeahlian().equals(l.getBencana().getKeahlianDibutuhkan())) cb.addItem(p);
        if (cb.getItemCount() == 0)
            throw new DersException("Tidak ada petugas " + l.getBencana().getKeahlianDibutuhkan() + " yang tersedia");
        if (JOptionPane.showConfirmDialog(this, cb, "Pilih petugas untuk " + l.getId(),
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION)
            posko.tugaskanPetugas(l, (Petugas) cb.getSelectedItem());
    }

    private void dialogAlat() throws Exception {
        LaporanKejadian l = terpilih();
        JComboBox<Peralatan> cb = new JComboBox<>();
        for (Peralatan a : posko.getDaftarPeralatan())
            if (a.getStokTersedia() > 0) cb.addItem(a);
        if (cb.getItemCount() == 0)
            throw new DersException("Semua peralatan habis. Tambahkan stok di tab Peralatan terlebih dahulu.");
        Peralatan saran = posko.cariPeralatan(l.getBencana().getPeralatanDisarankan());
        if (saran != null && saran.getStokTersedia() > 0) cb.setSelectedItem(saran);

        SpinnerNumberModel mdl = new SpinnerNumberModel(1, 1, ((Peralatan) cb.getSelectedItem()).getStokTersedia(), 1);
        JSpinner jumlah = new JSpinner(mdl);
        cb.addActionListener(e -> {   // batas jumlah mengikuti stok barang yang dipilih
            Peralatan a = (Peralatan) cb.getSelectedItem();
            mdl.setMaximum(a.getStokTersedia());
            if (((Number) mdl.getValue()).intValue() > a.getStokTersedia()) mdl.setValue(a.getStokTersedia());
        });
        JPanel p = new JPanel(new GridLayout(2, 2, 6, 6));
        p.add(new JLabel("Peralatan:")); p.add(cb);
        p.add(new JLabel("Jumlah:")); p.add(jumlah);
        if (JOptionPane.showConfirmDialog(this, p, "Alokasi peralatan untuk " + l.getId(),
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            Peralatan a = (Peralatan) cb.getSelectedItem();
            int n = nilai(jumlah);
            posko.alokasikanPeralatan(l, a.getNama(), n);
            info(n + " " + a.getNama() + " dialokasikan ke " + l.getId() + ".\nSisa stok: " + a.getStokTersedia());
        }
    }

    // ------------------------------------------------------------ panel Petugas
    private JPanel panelPetugas() {
        JTextField nama = new JTextField(16);
        JComboBox<String> keahlian = new JComboBox<>(new String[]{"MEDIS", "SAR", "PEMADAM"});
        JButton tambah = new JButton("Tambah Petugas");
        tambah.addActionListener(e -> jalankan(() -> {
            posko.tambahPetugas(nama.getText(), (String) keahlian.getSelectedItem());
            nama.setText("");
        }));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        form.setBorder(BorderFactory.createTitledBorder("Petugas Baru"));
        form.add(new JLabel("Nama:")); form.add(nama);
        form.add(new JLabel("Keahlian:")); form.add(keahlian);
        form.add(tambah);
        return panelTabel(form, new JTable(mPetugas));
    }

    // ------------------------------------------------------------ panel Peralatan
    private JPanel panelPeralatan() {
        // (a) menambah stok barang yang SUDAH ada -> nama barang tetap satu
        JSpinner tambah = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
        JButton tombolStok = new JButton("Tambah Stok");
        tombolStok.addActionListener(e -> jalankan(() -> {
            Peralatan a = (Peralatan) cbBarang.getSelectedItem();
            if (a == null) throw new DersException("Belum ada barang. Daftarkan barang baru terlebih dahulu.");
            int n = nilai(tambah);
            posko.tambahStok(a.getNama(), n);
            info("Stok " + a.getNama() + " bertambah " + n + ".\nTersedia sekarang: " + a.getStokTersedia());
        }));
        JPanel formStok = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        formStok.setBorder(BorderFactory.createTitledBorder("Tambah Stok Barang yang Sudah Ada"));
        formStok.add(new JLabel("Barang:")); formStok.add(cbBarang);
        formStok.add(new JLabel("Tambah jumlah:")); formStok.add(tambah);
        formStok.add(tombolStok);

        // (b) mendaftarkan barang BARU (nama yang sudah ada ditolak)
        JTextField nama = new JTextField(16);
        JSpinner stokAwal = new JSpinner(new SpinnerNumberModel(1, 0, 100000, 1));
        JButton tombolBaru = new JButton("Daftarkan Barang Baru");
        tombolBaru.addActionListener(e -> jalankan(() -> {
            posko.tambahPeralatan(nama.getText(), nilai(stokAwal));
            nama.setText("");
        }));
        JPanel formBaru = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        formBaru.setBorder(BorderFactory.createTitledBorder("Barang Baru (nama belum ada di daftar)"));
        formBaru.add(new JLabel("Nama:")); formBaru.add(nama);
        formBaru.add(new JLabel("Stok awal:")); formBaru.add(stokAwal);
        formBaru.add(tombolBaru);

        JPanel form = new JPanel(new GridLayout(2, 1));
        form.add(formStok);
        form.add(formBaru);
        return panelTabel(form, new JTable(mAlat));
    }

    // ------------------------------------------------------------ panel Pengungsian
    private JPanel panelPengungsian() {
        JTextField nama = new JTextField(14);
        JSpinner kapasitas = new JSpinner(new SpinnerNumberModel(50, 1, 100000, 10));
        JButton tambahLokasi = new JButton("Tambah Lokasi");
        tambahLokasi.addActionListener(e -> jalankan(() -> {
            posko.tambahPengungsian(nama.getText(), nilai(kapasitas));
            nama.setText("");
        }));
        JSpinner jumlah = new JSpinner(new SpinnerNumberModel(10, 1, 100000, 5));
        JButton tambahPengungsi = new JButton("Tambah Pengungsi ke Lokasi Terpilih");
        tambahPengungsi.addActionListener(e -> jalankan(() -> {
            int r = tPengungsian.getSelectedRow();
            if (r < 0) throw new DersException("Pilih lokasi pengungsian terlebih dahulu");
            posko.getDaftarPengungsian().get(r).tambahPengungsi(nilai(jumlah));
        }));
        JButton rekomendasi = new JButton("Rekomendasi Lokasi");
        rekomendasi.addActionListener(e -> jalankan(() -> {
            LokasiPengungsian l = posko.rekomendasiPengungsian(nilai(jumlah));
            info("Lokasi yang disarankan untuk " + jumlah.getValue() + " orang: " + l.getNama());
        }));

        JPanel form = new JPanel(new GridLayout(2, 1));
        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        baris1.add(new JLabel("Lokasi baru:")); baris1.add(nama);
        baris1.add(new JLabel("Kapasitas:")); baris1.add(kapasitas); baris1.add(tambahLokasi);
        JPanel baris2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        baris2.add(new JLabel("Jumlah pengungsi:")); baris2.add(jumlah);
        baris2.add(tambahPengungsi); baris2.add(rekomendasi);
        form.add(baris1); form.add(baris2);
        form.setBorder(BorderFactory.createTitledBorder("Lokasi Pengungsian"));
        return panelTabel(form, tPengungsian);
    }

    // ------------------------------------------------------------ panel Rekap
    private JPanel panelRekap() {
        lblRingkasan.setFont(lblRingkasan.getFont().deriveFont(Font.BOLD, 14f));
        lblRingkasan.setBorder(BorderFactory.createEmptyBorder(4, 6, 8, 6));
        JPanel grid = new JPanel(new GridLayout(3, 2, 8, 8));
        grid.add(kartuTabel("Laporan per Status", mRekapStatus));
        grid.add(kartuTabel("Laporan per Jenis Bencana", mRekapJenis));
        grid.add(kartuTabel("Petugas per Keahlian", mRekapPetugas));
        grid.add(kartuTabel("Peralatan", mAlat));
        grid.add(kartuTabel("Lokasi Pengungsian", mPengungsian));
        grid.add(kartuTabel("Antrean Prioritas (Laporan Aktif)", mRekapAntrean));
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        p.add(lblRingkasan, BorderLayout.NORTH);
        p.add(grid, BorderLayout.CENTER);
        return p;
    }

    private JScrollPane kartuTabel(String judul, DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(22);
        t.setRowSelectionAllowed(false);
        JScrollPane sp = new JScrollPane(t);
        sp.setColumnHeaderView(t.getTableHeader());
        sp.setBorder(BorderFactory.createTitledBorder(judul));
        return sp;
    }

    // ------------------------------------------------------------ util UI
    private JPanel panelTabel(JPanel form, JTable tabel) {
        tabel.setRowHeight(24);
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(tabel), BorderLayout.CENTER);
        return p;
    }

    private JButton tombol(String teks, Aksi aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> jalankan(aksi));
        return b;
    }

    private static DefaultTableModel model(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private LaporanKejadian terpilih() throws DersException {
        int r = tLaporan.getSelectedRow();
        if (r < 0) throw new DersException("Pilih laporan pada tabel terlebih dahulu");
        return tampilLaporan.get(tLaporan.convertRowIndexToModel(r));
    }

    /** Membaca nilai spinner setelah memastikan angka yang sedang diketik ikut tersimpan. */
    private static int nilai(JSpinner spinner) {
        try { spinner.commitEdit(); }
        catch (java.text.ParseException e) { throw new IllegalArgumentException("Isian angka tidak valid"); }
        return ((Number) spinner.getValue()).intValue();
    }

    private static double angka(String teks, String nama) {
        try { return Double.parseDouble(teks.trim().replace(',', '.')); }
        catch (NumberFormatException e) { throw new IllegalArgumentException(nama + " harus berupa angka"); }
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Menjalankan aksi dengan penanganan exception terpusat, lalu menyimpan dan menyegarkan tampilan. */
    private void jalankan(Aksi aksi) {
        try {
            aksi.jalankan();
        } catch (DersException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Tidak dapat diproses", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input tidak valid", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Terjadi kesalahan: " + ex, "Error", JOptionPane.ERROR_MESSAGE);
        }
        simpan();
        refresh();
    }

    /** Menyimpan seluruh data ke file; dipanggil setiap perubahan dan saat aplikasi ditutup. */
    public void simpan() {
        try { repo.simpan(posko); }
        catch (PenyimpananException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal menyimpan data", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanDetail() {
        int r = tLaporan.getSelectedRow();
        areaDetail.setText(r < 0 ? "Pilih laporan untuk melihat detail penugasan."
            : tampilLaporan.get(tLaporan.convertRowIndexToModel(r)).getRingkasan());
        areaDetail.setCaretPosition(0);
    }

    private void refresh() {
        String idDipilih = null;
        int rs = tLaporan.getSelectedRow();
        if (rs >= 0 && rs < tampilLaporan.size()) idDipilih = tampilLaporan.get(tLaporan.convertRowIndexToModel(rs)).getId();

        tampilLaporan = posko.getLaporanTerurut();
        mLaporan.setRowCount(0);
        for (LaporanKejadian l : tampilLaporan) {
            Bencana b = l.getBencana();
            mLaporan.addRow(new Object[]{l.getId(), FMT.format(l.getWaktu()), b.getJenis(), b.getLokasi(),
                b.getJumlahKorban(), b.getKeparahan(), l.getPrioritas(), l.getStatus(),
                l.getPenugasan().getDaftarPetugas().size()});
        }
        if (idDipilih != null)
            for (int i = 0; i < tampilLaporan.size(); i++)
                if (tampilLaporan.get(i).getId().equals(idDipilih)) { tLaporan.setRowSelectionInterval(i, i); break; }
        tampilkanDetail();

        mPetugas.setRowCount(0);
        for (Petugas p : posko.getDaftarPetugas())
            mPetugas.addRow(new Object[]{p.getId(), p.getNama(), p.getKeahlian(),
                p.isTersedia() ? "Tersedia" : "Bertugas", p.getTugas()});

        Peralatan dipilih = (Peralatan) cbBarang.getSelectedItem();
        cbBarang.removeAllItems();
        Peralatan pulih = null;
        for (Peralatan a : posko.getDaftarPeralatan()) {
            cbBarang.addItem(a);
            if (dipilih != null && a.getNama().equals(dipilih.getNama())) pulih = a;
        }
        if (pulih != null) cbBarang.setSelectedItem(pulih);

        mAlat.setRowCount(0);
        for (Peralatan a : posko.getDaftarPeralatan())
            mAlat.addRow(new Object[]{a.getNama(), a.getStokTotal(), a.getStokTersedia(),
                a.getStokTotal() - a.getStokTersedia()});

        mPengungsian.setRowCount(0);
        for (LokasiPengungsian l : posko.getDaftarPengungsian())
            mPengungsian.addRow(new Object[]{l.getNama(), l.getKapasitas(), l.getTerisi(), l.getSisa(),
                (l.getTerisi() * 100 / l.getKapasitas()) + "%"});

        mRekapStatus.setRowCount(0);
        posko.hitungPerStatus().forEach((st, n) -> mRekapStatus.addRow(new Object[]{st, n}));
        mRekapJenis.setRowCount(0);
        posko.rekapPerJenis().forEach((j, v) -> mRekapJenis.addRow(new Object[]{j, v[0], v[1]}));
        mRekapPetugas.setRowCount(0);
        posko.rekapPetugas().forEach((k, v) -> mRekapPetugas.addRow(new Object[]{k, v[0], v[1], v[0] - v[1]}));
        mRekapAntrean.setRowCount(0);
        List<LaporanKejadian> aktif = posko.getAntreanPrioritas();
        int no = 1;
        for (LaporanKejadian l : aktif)
            mRekapAntrean.addRow(new Object[]{no++, l.getId(), l.getBencana().getJenis(),
                l.getBencana().getLokasi(), l.getPrioritas(), l.getStatus()});
        lblRingkasan.setText("Total laporan: " + posko.getDaftarLaporan().size()
            + "     |     Laporan aktif: " + aktif.size()
            + "     |     Total korban dilaporkan: " + posko.totalKorban() + " orang");
    }

    /** Mewarnai baris laporan berdasarkan tingkat prioritas. */
    private static class RendererPrioritas extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            if (!sel) {
                int m = t.convertRowIndexToModel(row);
                int prioritas = (Integer) t.getModel().getValueAt(m, 6);
                boolean selesai = t.getModel().getValueAt(m, 7) == Status.SELESAI;
                c.setBackground(selesai ? new Color(228, 228, 228)
                    : prioritas >= 75 ? new Color(255, 205, 205)
                    : prioritas >= 50 ? new Color(255, 230, 190)
                    : prioritas >= 25 ? new Color(255, 250, 200) : Color.WHITE);
                c.setForeground(Color.BLACK);
            }
            return c;
        }
    }
}