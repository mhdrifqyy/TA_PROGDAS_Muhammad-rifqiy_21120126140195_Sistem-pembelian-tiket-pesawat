import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;


// ---------- MODUL 5 : OOP 1 (class, atribut private, constructor, getter) ----------
class Penerbangan {
    private final String kode;
    private final int idxTujuan;
    private final LocalDate tanggal;
    private final String jam;
    private final int harga;
    private final boolean[][] terisi = new boolean[8][4]; // MODUL 1: array 2 dimensi

    public Penerbangan(String kode, int idxTujuan, LocalDate tanggal, String jam, int harga, Random rnd) {
        this.kode = kode;
        this.idxTujuan = idxTujuan;
        this.tanggal = tanggal;
        this.jam = jam;
        this.harga = harga;
        // MODUL 3: perulangan bersarang mengisi kursi yang sudah terjual
        for (int r = 0; r < terisi.length; r++) {
            for (int c = 0; c < terisi[r].length; c++) {
                terisi[r][c] = rnd.nextInt(100) < 30;
            }
        }
    }

    public String getKode() { return kode; }
    public int getIdxTujuan() { return idxTujuan; }
    public LocalDate getTanggal() { return tanggal; }
    public String getJam() { return jam; }
    public int getHarga() { return harga; }
    public boolean isTerisi(int r, int c) { return terisi[r][c]; }
    public void isiKursi(int r, int c) { terisi[r][c] = true; }

    // MODUL 3: menghitung kursi yang masih kosong
    public int sisaKursi() {
        int sisa = 0;
        for (boolean[] baris : terisi) {
            for (boolean b : baris) {
                if (!b) sisa++;
            }
        }
        return sisa;
    }
}

// ---------- MODUL 6 : OOP 2 (interface, abstract class, inheritance, polymorphism) ----------
interface Cetak {
    String ringkasan();
}

abstract class Tiket implements Cetak {
    protected final Penerbangan penerbangan;
    protected final String kursi;

    Tiket(Penerbangan p, String kursi) {
        this.penerbangan = p;
        this.kursi = kursi;
    }

    abstract int hitungHarga();   // dioverride tiap subclass
    abstract String kelas();

    @Override
    public String ringkasan() {
        return "Kode      : " + penerbangan.getKode() + "\n"
             + "Maskapai  : " + TiketPesawat.maskapaiDariKode(penerbangan.getKode()) + "\n"
             + "Tujuan    : " + TiketPesawat.KOTA[penerbangan.getIdxTujuan()] + "\n"
             + "Tanggal   : " + TiketPesawat.namaHari(penerbangan.getTanggal()) + ", " + penerbangan.getTanggal() + "\n"
             + "Jam       : " + penerbangan.getJam() + "\n"
             + "Kursi     : " + kursi + " (" + kelas() + ")\n"
             + "Harga     : " + TiketPesawat.formatRupiah(hitungHarga());
    }
}

class TiketEkonomi extends Tiket {
    TiketEkonomi(Penerbangan p, String kursi) { super(p, kursi); }
    @Override int hitungHarga() { return penerbangan.getHarga(); }
    @Override String kelas() { return "Ekonomi"; }
}

class TiketBisnis extends Tiket {
    TiketBisnis(Penerbangan p, String kursi) { super(p, kursi); }
    @Override int hitungHarga() { return (int) (penerbangan.getHarga() * 1.6); }
    @Override String kelas() { return "Bisnis"; }
}

// =====================================================================
//  KOMPONEN GUI KUSTOM
// =====================================================================

// ---------- tema warna & font supaya tampilan konsisten ----------
final class Tema {
    static final Color BIRU = new Color(0x1F5FBF);
    static final Color BIRU_TUA = new Color(0x123C7A);
    static final Color BIRU_MUDA = new Color(0x9FD3FF);
    static final Color ORANYE = new Color(0xFF8C1A);
    static final Color LATAR = new Color(0xF3F6FB);
    static final Color TEKS = new Color(0x1E2A3A);
    static final Color ABU = new Color(0x6B7A90);
    static final Color GARIS = new Color(0xDDE4EE);

    private Tema() { }

    static Font font(int style, int size) { return new Font("SansSerif", style, size); }

    static void halus(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    private static int klem(int v) { return Math.max(0, Math.min(255, v)); }

    // menggelapkan / mencerahkan warna (dipakai efek hover & tekan)
    static Color geser(Color c, int d) {
        int a = c.getAlpha() < 255 ? Math.min(255, c.getAlpha() + Math.abs(d)) : 255;
        return new Color(klem(c.getRed() + d), klem(c.getGreen() + d), klem(c.getBlue() + d), a);
    }

    // menggambar awan sederhana
    static void awan(Graphics2D g2, double x, double y, double s) {
        g2.setColor(new Color(255, 255, 255, 140));
        g2.fill(new Ellipse2D.Double(x, y + 10 * s, 44 * s, 22 * s));
        g2.fill(new Ellipse2D.Double(x + 14 * s, y, 32 * s, 28 * s));
        g2.fill(new Ellipse2D.Double(x + 30 * s, y + 8 * s, 40 * s, 24 * s));
    }
}

// ---------- tombol membulat dengan efek hover ----------
class TombolBulat extends JButton {
    private final Color warna;

    TombolBulat(String teks, Color warna) {
        super(teks);
        this.warna = warna;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setForeground(Color.WHITE);
        setFont(Tema.font(Font.BOLD, 14));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.halus(g2);
        int w = getWidth(), h = getHeight();
        Color c = warna;
        if (!isEnabled()) c = Tema.GARIS;
        else if (getModel().isPressed()) c = Tema.geser(warna, -25);
        else if (getModel().isRollover()) c = Tema.geser(warna, 22);
        g2.setColor(c);
        g2.fill(new RoundRectangle2D.Double(0, 0, w, h, h, h));
        g2.setFont(getFont());
        g2.setColor(isEnabled() ? getForeground() : Tema.ABU);
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(getText())) / 2;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(getText(), tx, ty);
        g2.dispose();
    }
}

// ---------- panel membulat + bayangan lembut (dipakai untuk kartu) ----------
class PanelBulat extends JPanel {
    private final int radius;
    private final Color isi;
    private boolean bayangan = true;
    Color garis = Tema.GARIS;
    boolean sorot = false;

    PanelBulat(int radius, Color isi) {
        this.radius = radius;
        this.isi = isi;
        setOpaque(false);
    }

    PanelBulat bayangan(boolean b) { this.bayangan = b; return this; }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.halus(g2);
        int w = getWidth(), h = getHeight();
        if (bayangan) {
            g2.setColor(new Color(15, 40, 90, 14));
            g2.fill(new RoundRectangle2D.Double(0, 3, w - 1, h - 4, radius, radius));
            g2.fill(new RoundRectangle2D.Double(1, 2, w - 3, h - 4, radius, radius));
        }
        double bawah = bayangan ? h - 5 : h - 1;
        RoundRectangle2D bentuk = new RoundRectangle2D.Double(0.5, 0.5, w - 2, bawah, radius, radius);
        g2.setColor(isi);
        g2.fill(bentuk);
        g2.setColor(sorot ? Tema.ORANYE : garis);
        g2.setStroke(new BasicStroke(sorot ? 2f : 1f));
        g2.draw(bentuk);
        g2.dispose();
        super.paintComponent(g);
    }
}

// ---------- tombol kursi: 0 = kosong, 1 = terisi, 2 = dipilih ----------
class KursiButton extends JButton {
    private int status = 0;
    private boolean bisnis = false;

    KursiButton(String teks) {
        super(teks);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setMargin(new Insets(0, 0, 0, 0));
        setFont(Tema.font(Font.BOLD, 12));
    }

    void setStatus(int s) {
        status = s;
        setCursor(Cursor.getPredefinedCursor(s == 1 ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
        repaint();
    }

    void setBisnis(boolean b) { bisnis = b; }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.halus(g2);
        int w = getWidth(), h = getHeight();
        Color isi, tepi, teks;
        if (status == 1) {                       // terisi
            isi = new Color(0xD5DBE5);
            tepi = new Color(0xC2CAD6);
            teks = new Color(0x8A96A8);
        } else if (status == 2) {                // dipilih
            isi = Tema.BIRU;
            tepi = Tema.BIRU_TUA;
            teks = Color.WHITE;
        } else {                                 // kosong
            isi = bisnis ? new Color(0xFFE082) : new Color(0xC8E6C9);
            tepi = bisnis ? new Color(0xE0B83A) : new Color(0x7FBF86);
            teks = Tema.TEKS;
            if (getModel().isRollover()) isi = Tema.geser(isi, -18);
        }
        g2.setColor(isi);
        g2.fill(new RoundRectangle2D.Double(1, 3, w - 2, h - 5, 12, 12));
        g2.setColor(tepi);
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(new RoundRectangle2D.Double(1, 3, w - 2, h - 5, 12, 12));
        g2.fill(new RoundRectangle2D.Double(w * 0.22, 0.5, w * 0.56, 5, 5, 5)); // sandaran kepala
        if (status == 1) {                       // tanda silang
            g2.setColor(teks);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int cx = w / 2, cy = h / 2 + 2;
            g2.drawLine(cx - 6, cy - 6, cx + 6, cy + 6);
            g2.drawLine(cx - 6, cy + 6, cx + 6, cy - 6);
        } else {
            g2.setFont(getFont());
            g2.setColor(teks);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2,
                    (h - fm.getHeight()) / 2 + fm.getAscent() + 2);
        }
        g2.dispose();
    }
}

// ---------- GUI: panel gambar pesawat (Graphics2D) ----------
class PanelPesawat extends JPanel {
    PanelPesawat() { setPreferredSize(new Dimension(300, 110)); setOpaque(false); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight(), cy = h / 2;
        // sayap belakang & depan
        g2.setColor(new Color(0x9aa5b1));
        g2.fill(new Polygon(new int[]{w / 2 - 20, w / 2 + 30, w / 2 - 50}, new int[]{cy, cy, cy - 42}, 3));
        g2.fill(new Polygon(new int[]{w / 2 - 20, w / 2 + 30, w / 2 - 50}, new int[]{cy, cy, cy + 42}, 3));
        // badan
        g2.setColor(Color.WHITE);
        g2.fill(new RoundRectangle2D.Double(30, cy - 16, w - 60, 32, 32, 32));
        g2.setColor(Tema.BIRU);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new RoundRectangle2D.Double(30, cy - 16, w - 60, 32, 32, 32));
        g2.fillRect(50, cy + 4, w - 120, 4); // garis livery
        // ekor
        g2.setColor(Tema.ORANYE);
        g2.fill(new Polygon(new int[]{40, 70, 55}, new int[]{cy - 14, cy - 14, cy - 40}, 3));
        // MODUL 3: perulangan menggambar jendela
        for (int i = 0; i < 9; i++) {
            g2.setColor(new Color(0x7ab8f5));
            g2.fillOval(85 + i * 17, cy - 8, 9, 9);
        }
        g2.setColor(Tema.BIRU);
        g2.fillOval(w - 62, cy - 9, 14, 10); // kokpit
    }
}

// ---------- GUI: panel foto destinasi (digambar dengan kode) ----------
class PanelDestinasi extends JPanel {
    private int idx = 0;
    PanelDestinasi() { setPreferredSize(new Dimension(300, 170)); setOpaque(false); }
    void setIdx(int i) { idx = i; repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.halus(g2);
        int w = getWidth(), h = getHeight();
        g2.setClip(new RoundRectangle2D.Double(0, 0, w, h, 22, 22));
        Color c1 = TiketPesawat.WARNA[idx];
        g2.setPaint(new GradientPaint(0, 0, c1.brighter(), 0, h, c1.darker()));
        g2.fillRect(0, 0, w, h);
        // matahari + cahaya
        g2.setColor(new Color(255, 240, 160, 90));
        g2.fillOval(w - 88, 8, 68, 68);
        g2.setColor(new Color(255, 230, 120));
        g2.fillOval(w - 72, 24, 36, 36);
        Tema.awan(g2, 18, 52, 0.8);
        Tema.awan(g2, w / 2.0, 30, 0.6);
        // MODUL 3: skyline kota dengan perulangan (+ jendela menyala)
        for (int i = 0; i < 12; i++) {
            int bh = 30 + ((i * 37 + idx * 23) % 60);
            int bx = 8 + i * 24;
            g2.setColor(new Color(0, 0, 0, 90));
            g2.fillRect(bx, h - bh, 20, bh);
            for (int y = h - bh + 6, baris = 0; y < h - 6; y += 10, baris++) {
                for (int k = 0; k < 2; k++) {
                    if ((i + baris + k + idx) % 3 != 0) {
                        g2.setColor(new Color(255, 236, 160, 190));
                        g2.fillRect(bx + 4 + k * 8, y, 4, 5);
                    }
                }
            }
        }
        g2.setFont(Tema.font(Font.BOLD, 28));
        g2.setColor(new Color(0, 0, 0, 70));
        g2.drawString(TiketPesawat.KOTA[idx], 17, 40);
        g2.setColor(Color.WHITE);
        g2.drawString(TiketPesawat.KOTA[idx], 16, 39);
        g2.dispose();
    }
}

// =====================================================================
//  KELAS UTAMA
// =====================================================================
public class TiketPesawat extends JFrame {

    // ---------- MODUL 1 : variabel, tipe data, array ----------
    static final String ASAL = "Semarang";
    static final String[] KOTA = {"Jakarta", "Bali", "Surabaya", "Yogyakarta", "Medan", "Makassar"};
    static final int[] HARGA_DASAR = {650000, 1100000, 550000, 400000, 1500000, 1350000};
    static final String[] DESKRIPSI = {
        "Ibu kota Indonesia: Monas, Kota Tua, dan pusat belanja modern.",
        "Pulau Dewata: pantai Kuta, pura Uluwatu, dan sawah Ubud.",
        "Kota Pahlawan: Tugu Pahlawan, Jembatan Suramadu, kuliner rawon.",
        "Kota budaya: Keraton, Malioboro, dan Candi Prambanan.",
        "Gerbang Sumatera: Istana Maimun, Danau Toba, durian Medan.",
        "Gerbang Indonesia Timur: Pantai Losari, Fort Rotterdam, coto Makassar."
    };
    static final Color[] WARNA = {
        new Color(0x3a7bd5), new Color(0x1fa2a6), new Color(0xd9822b),
        new Color(0x8e5ac8), new Color(0x2e8b57), new Color(0xc0392b)
    };
    static final String[] HARI = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};
    static final String[] BULAN = {"Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des"};
    static final String[] JAM = {"06:30", "11:15", "16:45"};
    static final String[] MASKAPAI = {"Garuda", "Citilink", "Batik Air"};

    // ---------- MODUL 4 : function & method ----------
    static String formatRupiah(int angka) {
        return "Rp " + String.format("%,d", angka).replace(',', '.');
    }

    static String namaHari(LocalDate d) {
        return HARI[d.getDayOfWeek().getValue() - 1];
    }

    // mencari nama maskapai dari 2 huruf awal kode penerbangan
    static String maskapaiDariKode(String kode) {
        for (String m : MASKAPAI) {                       // MODUL 3
            if (kode.startsWith(m.substring(0, 2).toUpperCase())) return m;
        }
        return "-";
    }

    // MODUL 2: pengkondisian pada harga (akhir pekan lebih mahal)
    static int hitungHargaDasar(int idxTujuan, LocalDate tgl) {
        int harga = HARGA_DASAR[idxTujuan];
        int hari = tgl.getDayOfWeek().getValue();
        if (hari == 6 || hari == 7) {
            harga = (int) (harga * 1.2);
        } else if (hari == 5) {
            harga = (int) (harga * 1.1);
        }
        return harga;
    }

    // MODUL 2: switch untuk menentukan kelas kursi
    static String kelasKursi(int baris) {
        switch (baris) {
            case 0:
            case 1:
                return "Bisnis";
            default:
                return "Ekonomi";
        }
    }

    // ---------- helper pembuat komponen ----------
    private static JLabel label(String teks, int style, int size, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(Tema.font(style, size));
        l.setForeground(warna);
        return l;
    }

    private static Icon ikonWarna(final Color isi, final Color tepi) {
        return new Icon() {
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                Tema.halus(g2);
                g2.setColor(isi);
                g2.fill(new RoundRectangle2D.Double(x, y, 16, 16, 6, 6));
                g2.setColor(tepi);
                g2.draw(new RoundRectangle2D.Double(x, y, 15, 15, 6, 6));
                g2.dispose();
            }
            @Override public int getIconWidth() { return 16; }
            @Override public int getIconHeight() { return 16; }
        };
    }

    private static JTextArea areaTeks(String isi) {
        JTextArea a = new JTextArea(isi);
        a.setEditable(false);
        a.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        a.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        return a;
    }

    // ---------- state aplikasi ----------
    private final CardLayout cl = new CardLayout();
    private final JPanel root = new JPanel(cl);
    private final Stack<String> riwayat = new Stack<>();     // MODUL 7: Stack
    private final Queue<Tiket> antrian = new LinkedList<>(); // MODUL 7: Queue
    private final List<Penerbangan> semua = new ArrayList<>();
    private String layarAktif = "home";

    private JComboBox<String> cbTujuan;
    private JLabel lblAntrian;
    private JPanel daftarTiket;
    private JLabel lblJudulTiket, lblSubTiket;
    private Penerbangan dipilih;
    private KursiButton[][] tombolKursi;
    private String kursiDipilih = null;
    private int barisDipilih = -1, kolomDipilih = -1;
    private JLabel lblKursi, lblInfo, lblSubInfo, lblDeskripsi, lblDetail;
    private PanelDestinasi panelDest;

    public TiketPesawat() {
        super("Terbang.id - Pemesanan Tiket Pesawat");
        buatData();
        root.setBackground(Tema.LATAR);
        root.add(buatHome(), "home");
        root.add(buatLayarTiket(), "tiket");
        root.add(buatLayarKursi(), "kursi");
        add(root);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(940, 700);
        setMinimumSize(new Dimension(820, 620));
        setLocationRelativeTo(null);
    }

    // MODUL 3: perulangan membuat data penerbangan 7 hari ke depan
    private void buatData() {
        Random rnd = new Random(42);
        int no = 100;
        for (int t = 0; t < KOTA.length; t++) {
            for (int d = 1; d <= 7; d += 2) {
                LocalDate tgl = LocalDate.now().plusDays(d + t % 2);
                int j = (d + t) % JAM.length;
                String kode = MASKAPAI[j].substring(0, 2).toUpperCase() + (no++);
                semua.add(new Penerbangan(kode, t, tgl, JAM[j], hitungHargaDasar(t, tgl), rnd));
            }
        }
    }

    // ---------- navigasi memakai Stack ----------
    private void pindah(String nama) {
        riwayat.push(layarAktif);
        layarAktif = nama;
        cl.show(root, nama);
    }

    private void kembali() {
        if (!riwayat.isEmpty()) {
            layarAktif = riwayat.pop();
            cl.show(root, layarAktif);
        }
    }

    // ---------- header biru dengan tombol kembali (dipakai 2 layar) ----------
    private JPanel buatHeader(JLabel judul, JLabel sub) {
        JPanel h = new JPanel(new BorderLayout(14, 0)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ((Graphics2D) g).setPaint(new GradientPaint(0, 0, Tema.BIRU_TUA, getWidth(), 0, Tema.BIRU));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        h.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        TombolBulat back = new TombolBulat("\u2190 Kembali", new Color(255, 255, 255, 40));
        back.setFont(Tema.font(Font.BOLD, 13));
        back.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        back.addActionListener(e -> kembali());
        JPanel kiri = new JPanel(new GridBagLayout());
        kiri.setOpaque(false);
        kiri.add(back);

        judul.setFont(Tema.font(Font.BOLD, 20));
        judul.setForeground(Color.WHITE);
        sub.setFont(Tema.font(Font.PLAIN, 13));
        sub.setForeground(new Color(0xCFE3FF));
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.add(judul);
        teks.add(Box.createVerticalStrut(2));
        teks.add(sub);

        h.add(kiri, BorderLayout.WEST);
        h.add(teks, BorderLayout.CENTER);
        return h;
    }

    // ---------- tampilan awal ----------
    private JPanel buatHome() {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                Tema.halus(g2);
                int w = getWidth(), h = getHeight();
                g2.setPaint(new GradientPaint(0, 0, Tema.BIRU_TUA, 0, h, Tema.BIRU_MUDA));
                g2.fillRect(0, 0, w, h);
                Tema.awan(g2, w * 0.08, h * 0.12, 1.3);
                Tema.awan(g2, w * 0.74, h * 0.22, 1.0);
                Tema.awan(g2, w * 0.12, h * 0.72, 1.6);
                Tema.awan(g2, w * 0.68, h * 0.80, 1.2);
            }
        };
        JPanel tengah = new JPanel();
        tengah.setOpaque(false);
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        tengah.setBorder(BorderFactory.createEmptyBorder(40, 80, 30, 80));

        JLabel judul = label("Terbang.id", Font.BOLD, 48, Color.WHITE);
        JLabel sub = label("Pesan tiket pesawat dengan mudah dari " + ASAL, Font.PLAIN, 16, new Color(0xE3F0FF));
        judul.setAlignmentX(Component.CENTER_ALIGNMENT);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        PanelPesawat pesawat = new PanelPesawat();
        pesawat.setMaximumSize(new Dimension(400, 120));
        pesawat.setAlignmentX(Component.CENTER_ALIGNMENT);

        // kartu form pencarian
        PanelBulat form = new PanelBulat(26, Color.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(22, 26, 26, 26));
        form.setMaximumSize(new Dimension(560, 220));
        form.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel isian = new JPanel(new GridLayout(2, 2, 14, 4));
        isian.setOpaque(false);
        isian.add(label("Dari", Font.BOLD, 12, Tema.ABU));
        isian.add(label("Pergi ke", Font.BOLD, 12, Tema.ABU));
        JTextField tfAsal = new JTextField(ASAL);
        tfAsal.setEditable(false);
        tfAsal.setFont(Tema.font(Font.PLAIN, 14));
        isian.add(tfAsal);
        cbTujuan = new JComboBox<>();
        cbTujuan.setFont(Tema.font(Font.PLAIN, 14));
        cbTujuan.addItem("Semua tujuan");
        for (String k : KOTA) cbTujuan.addItem(k);   // MODUL 3
        isian.add(cbTujuan);
        isian.setAlignmentX(Component.LEFT_ALIGNMENT);
        isian.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));

        TombolBulat cari = new TombolBulat("Cari Tiket", Tema.ORANYE);
        cari.addActionListener(e -> {
            tampilkanTiket(cbTujuan.getSelectedIndex() - 1);
            pindah("tiket");
        });
        TombolBulat proses = new TombolBulat("Proses Pembayaran Berikutnya", Tema.BIRU);
        proses.setFont(Tema.font(Font.BOLD, 13));
        proses.addActionListener(e -> prosesAntrian());
        JPanel tombol = new JPanel(new GridLayout(1, 2, 12, 0));
        tombol.setOpaque(false);
        tombol.add(proses);
        tombol.add(cari);
        tombol.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        form.add(isian);
        form.add(Box.createVerticalStrut(16));
        form.add(tombol);

        // lencana jumlah antrian
        PanelBulat pil = new PanelBulat(30, new Color(18, 60, 122, 200)).bayangan(false);
        pil.garis = new Color(255, 255, 255, 60);
        pil.setBorder(BorderFactory.createEmptyBorder(7, 20, 7, 20));
        pil.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblAntrian = label("Antrian pembayaran: 0", Font.BOLD, 13, Color.WHITE);
        pil.add(lblAntrian);
        pil.setMaximumSize(new Dimension(300, 40));

        tengah.add(judul);
        tengah.add(Box.createVerticalStrut(4));
        tengah.add(sub);
        tengah.add(Box.createVerticalStrut(10));
        tengah.add(pesawat);
        tengah.add(Box.createVerticalStrut(18));
        tengah.add(form);
        tengah.add(Box.createVerticalStrut(18));
        tengah.add(pil);
        p.add(tengah, BorderLayout.CENTER);
        return p;
    }

    // MODUL 7: Queue (FIFO) - poll() mengambil pesanan paling awal
    private void prosesAntrian() {
        Tiket t = antrian.poll();
        if (t == null) {
            JOptionPane.showMessageDialog(this, "Tidak ada pesanan dalam antrian.",
                    "Antrian Kosong", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, areaTeks("PEMBAYARAN DIPROSES\n\n" + t.ringkasan()),
                    "E-Tiket", JOptionPane.INFORMATION_MESSAGE);
        }
        lblAntrian.setText("Antrian pembayaran: " + antrian.size());
    }

    // ---------- layar daftar tiket ----------
    private JPanel buatLayarTiket() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Tema.LATAR);
        lblJudulTiket = new JLabel("Pilih Tiket Anda");
        lblSubTiket = new JLabel(" ");
        p.add(buatHeader(lblJudulTiket, lblSubTiket), BorderLayout.NORTH);

        daftarTiket = new JPanel();
        daftarTiket.setLayout(new BoxLayout(daftarTiket, BoxLayout.Y_AXIS));
        daftarTiket.setBackground(Tema.LATAR);
        daftarTiket.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JScrollPane sp = new JScrollPane(daftarTiket);
        sp.setBorder(null);
        sp.getViewport().setBackground(Tema.LATAR);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    private void tampilkanTiket(int idxTujuan) {
        daftarTiket.removeAll();
        int jumlah = 0;
        for (Penerbangan f : semua) {                 // MODUL 3
            if (idxTujuan >= 0 && f.getIdxTujuan() != idxTujuan) continue; // MODUL 2
            daftarTiket.add(buatKartu(f));
            daftarTiket.add(Box.createVerticalStrut(10));
            jumlah++;
        }
        lblJudulTiket.setText("Pilih Tiket Anda");
        String tujuan = idxTujuan >= 0 ? ASAL + " \u2192 " + KOTA[idxTujuan] : ASAL + " \u2192 Semua tujuan";
        lblSubTiket.setText(tujuan + "  \u2022  " + jumlah + " penerbangan tersedia");
        daftarTiket.revalidate();
        daftarTiket.repaint();
    }

    private JPanel buatKartu(Penerbangan f) {
        final PanelBulat kartu = new PanelBulat(18, Color.WHITE);
        kartu.setLayout(new BorderLayout(16, 0));
        kartu.setBorder(BorderFactory.createEmptyBorder(12, 12, 16, 16));
        kartu.setPreferredSize(new Dimension(100, 118));
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // blok tanggal berwarna
        PanelBulat tgl = new PanelBulat(14, WARNA[f.getIdxTujuan()]).bayangan(false);
        tgl.garis = WARNA[f.getIdxTujuan()];
        tgl.setLayout(new BoxLayout(tgl, BoxLayout.Y_AXIS));
        tgl.setPreferredSize(new Dimension(92, 80));
        JLabel hari = label(namaHari(f.getTanggal()), Font.BOLD, 13, Color.WHITE);
        JLabel angka = label(String.valueOf(f.getTanggal().getDayOfMonth()), Font.BOLD, 30, Color.WHITE);
        JLabel bulan = label(BULAN[f.getTanggal().getMonthValue() - 1] + " " + f.getTanggal().getYear(),
                Font.PLAIN, 12, new Color(255, 255, 255, 220));
        hari.setAlignmentX(Component.CENTER_ALIGNMENT);
        angka.setAlignmentX(Component.CENTER_ALIGNMENT);
        bulan.setAlignmentX(Component.CENTER_ALIGNMENT);
        tgl.add(Box.createVerticalGlue());
        tgl.add(hari);
        tgl.add(angka);
        tgl.add(bulan);
        tgl.add(Box.createVerticalGlue());

        // info rute
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel rute = label(ASAL + " \u2192 " + KOTA[f.getIdxTujuan()], Font.BOLD, 17, Tema.TEKS);
        JLabel detail = label(f.getJam() + " WIB  \u2022  " + maskapaiDariKode(f.getKode()) + "  \u2022  " + f.getKode(),
                Font.PLAIN, 13, Tema.ABU);
        int sisa = f.sisaKursi();
        Color warnaSisa = sisa <= 8 ? new Color(0xD84315) : new Color(0x2E7D32);   // MODUL 2
        JLabel lblSisa = label(sisa + " kursi tersedia", Font.BOLD, 12, warnaSisa);
        info.add(Box.createVerticalGlue());
        info.add(rute);
        info.add(Box.createVerticalStrut(4));
        info.add(detail);
        info.add(Box.createVerticalStrut(4));
        info.add(lblSisa);
        info.add(Box.createVerticalGlue());

        PanelPesawat gambar = new PanelPesawat();
        gambar.setPreferredSize(new Dimension(130, 70));
        JPanel gambarWrap = new JPanel(new GridBagLayout());
        gambarWrap.setOpaque(false);
        gambarWrap.add(gambar);

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setOpaque(false);
        tengah.add(info, BorderLayout.CENTER);
        tengah.add(gambarWrap, BorderLayout.EAST);

        // harga + tombol
        JPanel kanan = new JPanel();
        kanan.setOpaque(false);
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.Y_AXIS));
        JLabel mulai = label("Harga mulai", Font.PLAIN, 11, Tema.ABU);
        JLabel harga = label(formatRupiah(f.getHarga()), Font.BOLD, 20, Tema.ORANYE);
        TombolBulat pilih = new TombolBulat("Pilih Kursi", Tema.BIRU);
        pilih.setFont(Tema.font(Font.BOLD, 13));
        pilih.setBorder(BorderFactory.createEmptyBorder(7, 18, 7, 18));
        pilih.addActionListener(e -> bukaKursi(f));
        mulai.setAlignmentX(Component.RIGHT_ALIGNMENT);
        harga.setAlignmentX(Component.RIGHT_ALIGNMENT);
        pilih.setAlignmentX(Component.RIGHT_ALIGNMENT);
        kanan.add(Box.createVerticalGlue());
        kanan.add(mulai);
        kanan.add(harga);
        kanan.add(Box.createVerticalStrut(8));
        kanan.add(pilih);
        kanan.add(Box.createVerticalGlue());

        kartu.add(tgl, BorderLayout.WEST);
        kartu.add(tengah, BorderLayout.CENTER);
        kartu.add(kanan, BorderLayout.EAST);

        kartu.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                bukaKursi(f);
            }
            @Override public void mouseEntered(MouseEvent e) {
                kartu.sorot = true;
                kartu.repaint();
            }
            @Override public void mouseExited(MouseEvent e) {
                if (!kartu.contains(e.getPoint())) {
                    kartu.sorot = false;
                    kartu.repaint();
                }
            }
        });
        return kartu;
    }

    // ---------- layar pilih kursi + destinasi ----------
    private JPanel buatLayarKursi() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Tema.LATAR);
        lblInfo = new JLabel("Pilih kursi");
        lblSubInfo = new JLabel(" ");
        p.add(buatHeader(lblInfo, lblSubInfo), BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(16, 0));
        isi.setOpaque(false);
        isi.setBorder(BorderFactory.createEmptyBorder(16, 18, 8, 18));

        // ===== kiri: denah kursi =====
        PanelBulat kiri = new PanelBulat(24, Color.WHITE);
        kiri.setLayout(new BorderLayout(0, 10));
        kiri.setBorder(BorderFactory.createEmptyBorder(16, 18, 20, 18));

        JLabel judulKiri = label("Denah Kursi", Font.BOLD, 17, Tema.TEKS);
        JPanel legenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        legenda.setOpaque(false);
        JLabel lg1 = label("Ekonomi", Font.PLAIN, 12, Tema.ABU);
        lg1.setIcon(ikonWarna(new Color(0xC8E6C9), new Color(0x7FBF86)));
        JLabel lg2 = label("Bisnis", Font.PLAIN, 12, Tema.ABU);
        lg2.setIcon(ikonWarna(new Color(0xFFE082), new Color(0xE0B83A)));
        JLabel lg3 = label("Terisi", Font.PLAIN, 12, Tema.ABU);
        lg3.setIcon(ikonWarna(new Color(0xD5DBE5), new Color(0xC2CAD6)));
        JLabel lg4 = label("Dipilih", Font.PLAIN, 12, Tema.ABU);
        lg4.setIcon(ikonWarna(Tema.BIRU, Tema.BIRU_TUA));
        for (JLabel l : new JLabel[]{lg1, lg2, lg3, lg4}) {
            l.setIconTextGap(6);
            legenda.add(l);
        }
        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        judulKiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        legenda.setAlignmentX(Component.LEFT_ALIGNMENT);
        atas.add(judulKiri);
        atas.add(Box.createVerticalStrut(6));
        atas.add(legenda);
        kiri.add(atas, BorderLayout.NORTH);

        // badan pesawat (bentuk kapsul) berisi kursi
        PanelBulat badan = new PanelBulat(80, new Color(0xEEF3FA)).bayangan(false);
        badan.setLayout(new BorderLayout(0, 6));
        badan.setBorder(BorderFactory.createEmptyBorder(28, 36, 20, 36));

        char[] huruf = {'A', 'B', 'C', 'D'};
        JPanel header = new JPanel(new GridLayout(1, 5, 6, 6));
        header.setOpaque(false);
        String[] judulKolom = {"A", "B", "", "C", "D"};
        for (String s : judulKolom) {
            JLabel l = label(s, Font.BOLD, 13, Tema.ABU);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            header.add(l);
        }

        JPanel grid = new JPanel(new GridLayout(8, 5, 6, 6));
        grid.setOpaque(false);
        tombolKursi = new KursiButton[8][4];
        // MODUL 3: for bersarang membuat tombol kursi
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 4; c++) {
                if (c == 2) {                                   // lorong: tampilkan nomor baris
                    JLabel no = label(String.valueOf(r + 1), Font.PLAIN, 11, Tema.ABU);
                    no.setHorizontalAlignment(SwingConstants.CENTER);
                    grid.add(no);
                }
                KursiButton b = new KursiButton((r + 1) + "" + huruf[c]);
                b.setBisnis(kelasKursi(r).equals("Bisnis"));
                final int rr = r, cc = c;
                b.addActionListener(e -> pilihKursi(rr, cc));
                tombolKursi[r][c] = b;
                grid.add(b);
            }
        }
        badan.add(header, BorderLayout.NORTH);
        badan.add(grid, BorderLayout.CENTER);
        kiri.add(badan, BorderLayout.CENTER);

        // ===== kanan: foto destinasi + pesawat =====
        PanelBulat kanan = new PanelBulat(24, Color.WHITE);
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.Y_AXIS));
        kanan.setBorder(BorderFactory.createEmptyBorder(14, 14, 18, 14));
        kanan.setPreferredSize(new Dimension(340, 100));

        panelDest = new PanelDestinasi();
        panelDest.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));
        panelDest.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblDeskripsi = label(" ", Font.PLAIN, 13, Tema.TEKS);
        lblDeskripsi.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4));
        lblDeskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblDetail = label(" ", Font.PLAIN, 13, Tema.ABU);
        lblDetail.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        lblDetail.setAlignmentX(Component.LEFT_ALIGNMENT);
        PanelPesawat pp = new PanelPesawat();
        pp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        pp.setAlignmentX(Component.LEFT_ALIGNMENT);

        kanan.add(panelDest);
        kanan.add(lblDeskripsi);
        kanan.add(lblDetail);
        kanan.add(Box.createVerticalGlue());
        kanan.add(pp);

        isi.add(kiri, BorderLayout.CENTER);
        isi.add(kanan, BorderLayout.EAST);
        p.add(isi, BorderLayout.CENTER);

        // ===== bawah: ringkasan pilihan + tombol beli =====
        lblKursi = label("Belum ada kursi dipilih", Font.BOLD, 15, Tema.TEKS);
        TombolBulat beli = new TombolBulat("Beli Tiket", Tema.ORANYE);
        beli.setFont(Tema.font(Font.BOLD, 15));
        beli.setBorder(BorderFactory.createEmptyBorder(11, 30, 11, 30));
        beli.addActionListener(e -> beliTiket());
        PanelBulat bawah = new PanelBulat(20, Color.WHITE);
        bawah.setLayout(new BorderLayout(12, 0));
        bawah.setBorder(BorderFactory.createEmptyBorder(10, 20, 14, 14));
        bawah.add(lblKursi, BorderLayout.CENTER);
        bawah.add(beli, BorderLayout.EAST);
        JPanel bawahWrap = new JPanel(new BorderLayout());
        bawahWrap.setOpaque(false);
        bawahWrap.setBorder(BorderFactory.createEmptyBorder(4, 18, 14, 18));
        bawahWrap.add(bawah, BorderLayout.CENTER);
        p.add(bawahWrap, BorderLayout.SOUTH);
        return p;
    }

    private void bukaKursi(Penerbangan f) {
        dipilih = f;
        kursiDipilih = null;
        barisDipilih = kolomDipilih = -1;
        lblKursi.setText("Belum ada kursi dipilih");
        lblKursi.setForeground(Tema.TEKS);
        lblInfo.setText(ASAL + " \u2192 " + KOTA[f.getIdxTujuan()]);
        lblSubInfo.setText(namaHari(f.getTanggal()) + ", " + f.getTanggal() + "  \u2022  " + f.getJam()
                + " WIB  \u2022  " + maskapaiDariKode(f.getKode()) + " " + f.getKode());
        panelDest.setIdx(f.getIdxTujuan());
        lblDeskripsi.setText("<html><div style='width:270px'>" + DESKRIPSI[f.getIdxTujuan()] + "</div></html>");
        lblDetail.setText("<html>Kursi tersedia: <b>" + f.sisaKursi() + " dari 32</b></html>");
        segarkanKursi();
        pindah("kursi");
    }

    private void segarkanKursi() {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 4; c++) {
                KursiButton b = tombolKursi[r][c];
                if (dipilih.isTerisi(r, c)) {           // MODUL 2
                    b.setEnabled(false);
                    b.setStatus(1);
                } else {
                    b.setEnabled(true);
                    b.setStatus(0);
                }
            }
        }
    }

    private void pilihKursi(int r, int c) {
        segarkanKursi();
        tombolKursi[r][c].setStatus(2);
        barisDipilih = r;
        kolomDipilih = c;
        kursiDipilih = tombolKursi[r][c].getText();
        Tiket t = buatTiket(r);
        lblKursi.setText("Kursi " + kursiDipilih + " (" + t.kelas() + ")  \u2022  " + formatRupiah(t.hitungHarga()));
        lblKursi.setForeground(Tema.BIRU);
    }

    // MODUL 6: polymorphism - variabel Tiket bisa berisi TiketBisnis / TiketEkonomi
    private Tiket buatTiket(int baris) {
        if (kelasKursi(baris).equals("Bisnis")) {
            return new TiketBisnis(dipilih, tombolKursi[baris][kolomDipilih < 0 ? 0 : kolomDipilih].getText());
        }
        return new TiketEkonomi(dipilih, tombolKursi[baris][kolomDipilih < 0 ? 0 : kolomDipilih].getText());
    }

    private void beliTiket() {
        if (kursiDipilih == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih kursi terlebih dahulu.",
                    "Belum Memilih Kursi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Tiket t = buatTiket(barisDipilih);
        int ok = JOptionPane.showConfirmDialog(this,
                areaTeks(t.ringkasan() + "\n\nLanjutkan pembelian?"),
                "Konfirmasi Pesanan", JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            dipilih.isiKursi(barisDipilih, kolomDipilih);
            antrian.offer(t); // MODUL 7: masuk antrian
            lblAntrian.setText("Antrian pembayaran: " + antrian.size());
            JOptionPane.showMessageDialog(this, "Pesanan berhasil!\nNomor antrian Anda: " + antrian.size(),
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            riwayat.clear();
            layarAktif = "home";
            cl.show(root, "home");
        }
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // kalau Nimbus tidak ada, pakai tampilan bawaan
        }
        SwingUtilities.invokeLater(() -> new TiketPesawat().setVisible(true));
    }
}
