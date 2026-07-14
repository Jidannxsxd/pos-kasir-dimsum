package dimsumbondout;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DimsumBondout {
    protected static final List<Product> databaseProduk = new ArrayList<>();
    protected static final List<Transaction> historyTransaksi = new ArrayList<>();
    
    public static void main(String[] args) {
        // Data Awal Produk
        databaseProduk.add(new Product("P001", "Dimsum Original", 15000, 100));
        databaseProduk.add(new Product("P002", "Dimsum Mentai", 18000, 50));
        databaseProduk.add(new Product("P003", "Dimsum Mozarella", 20000, 40));
        databaseProduk.add(new Product("P004", "Dimsum Cake", 25000, 20));
        databaseProduk.add(new Product("P005", "Dimsum Mix", 22000, 30));
        databaseProduk.add(new Product("P006", "Kripik Pisang Lumer", 15000, 120));

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new LoginWindow().setVisible(true);
        });
    }
}

// ==========================================
// WINDOW LOGIN
// ==========================================
class LoginWindow extends JFrame {
    private final JTextField txtUser;
    private final JPasswordField txtPass;

    public LoginWindow() {
        setTitle("Akses Masuk POS - Boundout Dimsum");
        setSize(380, 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("LOGIN KASIR", JLabel.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        mainPanel.add(lblTitle, c);

        c.gridwidth = 1;
        c.gridy = 1; c.gridx = 0;
        mainPanel.add(new JLabel("Username :"), c);
        c.gridx = 1;
        txtUser = new JTextField(15);
        mainPanel.add(txtUser, c);

        c.gridy = 2; c.gridx = 0;
        mainPanel.add(new JLabel("Password :"), c);
        c.gridx = 1;
        txtPass = new JPasswordField(15);
        mainPanel.add(txtPass, c);

        c.gridy = 3; c.gridx = 0; c.gridwidth = 2;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.CENTER;
        JButton btnLogin = new JButton("Masuk Sistem");
        btnLogin.setPreferredSize(new Dimension(120, 30));
        mainPanel.add(btnLogin, c);

        add(mainPanel);

        btnLogin.addActionListener(e -> {
            if (txtUser.getText().equals("admin") && new String(txtPass.getPassword()).equals("admin")) {
                this.dispose();
                new CashierDashboard().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Kredensial salah!", "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}

// ==========================================
// WINDOW DASHBOARD UTAMA
// ==========================================
class CashierDashboard extends JFrame {
    private JTable tableMenu, tableCart;
    private DefaultTableModel modelMenu, modelCart;
    private final List<CartItem> listBelanja = new ArrayList<>();
    private JLabel lblSubtotal, lblPajak, lblGrandTotal, lblKembalian;
    private JTextField txtBayar, txtDiskonVal;
    private JComboBox<String> comboDiskonType, comboMetodeBayar;

    private JTable tableCrud;
    private DefaultTableModel modelCrud;
    private JTextField txtCrudId, txtCrudName, txtCrudPrice, txtCrudStock;

    private JTable tableLaporan;
    private DefaultTableModel modelLaporan;
    private JLabel lblTotalOmset;

    private double subtotal = 0;
    private double diskon = 0;
    private double pajak = 0;
    private double grandTotal = 0;

    public CashierDashboard() {
        setTitle("Sistem Kasir Boundout Dimsum - Premium POS v2.0");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panelHeader = new JPanel(new BorderLayout(10, 10));
        panelHeader.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        panelHeader.setBackground(new Color(245, 245, 245));

        JLabel lblWelcome = new JLabel("Premium POS - Aktif Sebagai: Admin (STT Wastukancana)", JLabel.LEFT);
        lblWelcome.setFont(new Font("SansSerif", Font.BOLD, 13));
        
        JButton btnLogout = new JButton("Logout Admin");
        btnLogout.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnLogout.setForeground(Color.BLACK);
        btnLogout.setBackground(new Color(231, 76, 60));

        panelHeader.add(lblWelcome, BorderLayout.WEST);
        panelHeader.add(btnLogout, BorderLayout.EAST);
        add(panelHeader, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 12));
        tabbedPane.addTab("🛒 Transaksi Kasir", buatPanelTransaksi());
        tabbedPane.addTab("📦 Kelola Produk (CRUD)", buatPanelCRUD());
        tabbedPane.addTab("📈 Riwayat & Laporan Penjualan", buatPanelLaporan());

        add(tabbedPane, BorderLayout.CENTER);

        btnLogout.addActionListener(e -> {
            int konfirmasi = JOptionPane.showConfirmDialog(this, 
                    "Apakah Anda yakin ingin keluar dari sistem kasir?", 
                    "Konfirmasi Logout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            
            if (konfirmasi == JOptionPane.YES_OPTION) {
                this.dispose();
                new LoginWindow().setVisible(true);
            }
        });
    }

    private JPanel buatPanelTransaksi() {
        JPanel mainPosPanel = new JPanel(new BorderLayout());

        JPanel panelKiri = new JPanel(new BorderLayout(8, 8));
        panelKiri.setBorder(BorderFactory.createTitledBorder("Katalog Produk Tersedia"));

        String[] headerMenu = {"Kode", "Nama Item", "Harga", "Stok"};
        modelMenu = new DefaultTableModel(headerMenu, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableMenu = new JTable(modelMenu);
        tableMenu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        loadDataKatalog();
        panelKiri.add(new JScrollPane(tableMenu), BorderLayout.CENTER);

        JButton btnAddCart = new JButton("Tambah ke Keranjang");
        btnAddCart.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnAddCart.setBackground(new Color(46, 204, 113));
        btnAddCart.setForeground(Color.BLACK);
        btnAddCart.setPreferredSize(new Dimension(0, 40));
        panelKiri.add(btnAddCart, BorderLayout.SOUTH);

        JPanel panelKanan = new JPanel(new BorderLayout(8, 8));
        panelKanan.setBorder(BorderFactory.createTitledBorder("Item Transaksi Aktif"));

        String[] headerCart = {"Nama Produk", "Harga", "Qty", "Total"};
        modelCart = new DefaultTableModel(headerCart, 0);
        tableCart = new JTable(modelCart);
        panelKanan.add(new JScrollPane(tableCart), BorderLayout.CENTER);

        JPanel panelAksiCart = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRemoveCart = new JButton("Hapus Item");
        panelAksiCart.add(btnRemoveCart);
        panelKanan.add(panelAksiCart, BorderLayout.NORTH);

        JPanel panelHitung = new JPanel(new GridLayout(8, 2, 5, 5));
        panelHitung.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panelHitung.add(new JLabel("Subtotal:"));
        lblSubtotal = new JLabel("Rp 0", SwingConstants.RIGHT);
        panelHitung.add(lblSubtotal);

        panelHitung.add(new JLabel("Diskon / Voucher:"));
        JPanel panelDiskonInput = new JPanel(new BorderLayout(5, 0));
        comboDiskonType = new JComboBox<>(new String[]{"Tidak Ada", "Nominal (Rp)", "Persen (%)"});
        txtDiskonVal = new JTextField("0");
        txtDiskonVal.setHorizontalAlignment(JTextField.RIGHT);
        panelDiskonInput.add(comboDiskonType, BorderLayout.WEST);
        panelDiskonInput.add(txtDiskonVal, BorderLayout.CENTER);
        panelHitung.add(panelDiskonInput);

        panelHitung.add(new JLabel("PPN (11%):"));
        lblPajak = new JLabel("Rp 0", SwingConstants.RIGHT);
        panelHitung.add(lblPajak);

        panelHitung.add(new JLabel("GRAND TOTAL:"));
        lblGrandTotal = new JLabel("Rp 0", SwingConstants.RIGHT);
        lblGrandTotal.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblGrandTotal.setForeground(new Color(192, 57, 43));
        panelHitung.add(lblGrandTotal);

        panelHitung.add(new JLabel("Metode Pembayaran:"));
        comboMetodeBayar = new JComboBox<>(new String[]{"Cash", "QRIS", "Debit"});
        panelHitung.add(comboMetodeBayar);

        panelHitung.add(new JLabel("Tunai / Bayar (Rp):"));
        txtBayar = new JTextField();
        txtBayar.setHorizontalAlignment(JTextField.RIGHT);
        panelHitung.add(txtBayar);

        panelHitung.add(new JLabel("Kembalian:"));
        lblKembalian = new JLabel("Rp 0", SwingConstants.RIGHT);
        lblKembalian.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblKembalian.setForeground(new Color(41, 128, 185));
        panelHitung.add(lblKembalian);

        JButton btnCheckout = new JButton("PROSES PEMBAYARAN");
        btnCheckout.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnCheckout.setBackground(new Color(41, 128, 185));
        btnCheckout.setForeground(Color.BLACK);
        panelHitung.add(new JLabel(""));
        panelHitung.add(btnCheckout);

        panelKanan.add(panelHitung, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelKiri, panelKanan);
        splitPane.setDividerLocation(450);
        mainPosPanel.add(splitPane, BorderLayout.CENTER);

        DocumentListener recalculateListener = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { hitungUangTransaksi(); }
            public void removeUpdate(DocumentEvent e) { hitungUangTransaksi(); }
            public void changedUpdate(DocumentEvent e) { hitungUangTransaksi(); }
        };
        txtDiskonVal.getDocument().addDocumentListener(recalculateListener);
        comboDiskonType.addActionListener(e -> hitungUangTransaksi());

        comboMetodeBayar.addActionListener(e -> {
            String selected = (String) comboMetodeBayar.getSelectedItem();
            if ("QRIS".equals(selected) || "Debit".equals(selected)) {
                txtBayar.setText(String.format("%.0f", grandTotal));
                txtBayar.setEditable(false);
            } else {
                txtBayar.setText("");
                txtBayar.setEditable(true);
            }
            hitungUangTransaksi();
        });

        btnAddCart.addActionListener(e -> {
            int selectedRow = tableMenu.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Pilih item dari katalog terlebih dahulu!");
                return;
            }

            Product p = DimsumBondout.databaseProduk.get(selectedRow);
            String qtyStr = JOptionPane.showInputDialog(this, "Masukkan Jumlah Porsi untuk " + p.getName() + ":", "Kuantitas", JOptionPane.QUESTION_MESSAGE);
            
            if (qtyStr == null || qtyStr.trim().isEmpty()) return;

            try {
                int qty = Integer.parseInt(qtyStr.trim());
                if (qty <= 0) {
                    JOptionPane.showMessageDialog(this, "Jumlah harus lebih besar dari 0!");
                    return;
                }
                if (qty > p.getStock()) {
                    JOptionPane.showMessageDialog(this, "Stok tidak mencukupi! Sisa stok: " + p.getStock());
                    return;
                }

                tambahItemKeCart(p, qty);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Kuantitas input harus berupa angka barat!");
            }
        });

        btnRemoveCart.addActionListener(e -> {
            int selectedRow = tableCart.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Pilih item di keranjang yang ingin dihapus!");
                return;
            }
            listBelanja.remove(selectedRow);
            hitungUangTransaksi();
        });

        btnCheckout.addActionListener(e -> {
            if (listBelanja.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Keranjang belanja masih kosong!");
                return;
            }

            try {
                double uangBayar = 0;
                String metode = (String) comboMetodeBayar.getSelectedItem();

                if ("Cash".equals(metode)) {
                    String bayarInputCleaned = txtBayar.getText().trim()
                            .replace(".", "")
                            .replace(",", "")
                            .replace("Rp", "")
                            .replace(" ", "");

                    if (bayarInputCleaned.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Masukkan nominal pembayaran terlebih dahulu!");
                        return;
                    }

                    uangBayar = Double.parseDouble(bayarInputCleaned);
                    if (uangBayar < grandTotal) {
                        JOptionPane.showMessageDialog(this, "Uang pembayaran kurang!", "Gagal Pembayaran", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                } else if ("Debit".equals(metode)) {
                    DebitPaymentDialog debitDialog = new DebitPaymentDialog(this, grandTotal);
                    debitDialog.setVisible(true);
                    if (!debitDialog.isPaymentSuccessful()) {
                        return;
                    }
                    uangBayar = grandTotal;
                } else if ("QRIS".equals(metode)) {
                    QRISPaymentDialog qrisDialog = new QRISPaymentDialog(this, grandTotal);
                    qrisDialog.setVisible(true);
                    if (!qrisDialog.isPaymentSuccessful()) {
                        return;
                    }
                    uangBayar = grandTotal;
                }

                double kembalian = uangBayar - grandTotal;
                lblKembalian.setText(String.format("Rp %,.0f", kembalian));

                // 1. Potong Stok Produk di database
                for (CartItem item : listBelanja) {
                    item.getProduct().deductStock(item.getQuantity());
                }

                // 2. Buat & Simpan Data Transaksi Baru
                String idTrans = "TX-" + System.currentTimeMillis() % 100000;
                String waktuTrans = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                StringBuilder detailItem = new StringBuilder();
                for (CartItem item : listBelanja) {
                    detailItem.append(item.getProduct().getName()).append(" (x").append(item.getQuantity()).append("), ");
                }
                
                Transaction t = new Transaction(idTrans, waktuTrans, detailItem.toString(), grandTotal, metode);
                DimsumBondout.historyTransaksi.add(t);

                // 3. Salin parameter struk sebelum listBelanja dikosongkan
                List<CartItem> itemSelesai = new ArrayList<>(listBelanja);
                double subtotalSelesai = subtotal;
                double diskonSelesai = diskon;
                double pajakSelesai = pajak;
                double grandTotalSelesai = grandTotal;

                // 4. RESET & UPDATE TABEL SEBELUM DIALOG STRUK MUNCUL
                listBelanja.clear();
                txtBayar.setText("");
                txtDiskonVal.setText("0");
                comboDiskonType.setSelectedIndex(0);
                comboMetodeBayar.setSelectedIndex(0);
                hitungUangTransaksi();
                loadDataKatalog();
                loadDataCRUDTable();
                loadDataLaporan();

                // 5. TAMPILKAN STRUK BELANJA DIGITAL DI LAYAR (MODAL)
                tampilkanNotaStruk(uangBayar, kembalian, t.metode, itemSelesai, subtotalSelesai, diskonSelesai, pajakSelesai, grandTotalSelesai);

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Gagal memproses transaksi: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return mainPosPanel;
    }

    private JPanel buatPanelCRUD() {
        JPanel mainCrudPanel = new JPanel(new BorderLayout(10, 10));
        mainCrudPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder("Form Detail Produk"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0;
        panelForm.add(new JLabel("Kode Produk:"), c);
        c.gridx = 1;
        txtCrudId = new JTextField(15);
        panelForm.add(txtCrudId, c);

        c.gridx = 0; c.gridy = 1;
        panelForm.add(new JLabel("Nama Produk:"), c);
        c.gridx = 1;
        txtCrudName = new JTextField(15);
        panelForm.add(txtCrudName, c);

        c.gridx = 0; c.gridy = 2;
        panelForm.add(new JLabel("Harga (Rp):"), c);
        c.gridx = 1;
        txtCrudPrice = new JTextField(15);
        panelForm.add(txtCrudPrice, c);

        c.gridx = 0; c.gridy = 3;
        panelForm.add(new JLabel("Jumlah Stok:"), c);
        c.gridx = 1;
        txtCrudStock = new JTextField(15);
        panelForm.add(txtCrudStock, c);

        JPanel panelTombol = new JPanel(new GridLayout(2, 2, 5, 5));
        JButton btnCreate = new JButton("Tambah");
        JButton btnUpdate = new JButton("Ubah");
        JButton btnDelete = new JButton("Hapus");
        JButton btnClear = new JButton("Bersihkan");

        btnCreate.setForeground(Color.BLACK);
        btnUpdate.setForeground(Color.BLACK);
        btnDelete.setForeground(Color.BLACK);
        btnClear.setForeground(Color.BLACK);

        panelTombol.add(btnCreate);
        panelTombol.add(btnUpdate);
        panelTombol.add(btnDelete);
        panelTombol.add(btnClear);

        c.gridx = 0; c.gridy = 4; c.gridwidth = 2;
        panelForm.add(panelTombol, c);

        JPanel panelTabel = new JPanel(new BorderLayout());
        panelTabel.setBorder(BorderFactory.createTitledBorder("Daftar Inventaris Produk"));
        String[] headerCrud = {"Kode", "Nama Produk", "Harga", "Stok"};
        modelCrud = new DefaultTableModel(headerCrud, 0){
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableCrud = new JTable(modelCrud);
        loadDataCRUDTable();
        panelTabel.add(new JScrollPane(tableCrud), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelForm, panelTabel);
        splitPane.setDividerLocation(350);
        mainCrudPanel.add(splitPane, BorderLayout.CENTER);

        tableCrud.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = tableCrud.getSelectedRow();
            if (selectedRow != -1) {
                Product p = DimsumBondout.databaseProduk.get(selectedRow);
                txtCrudId.setText(p.getId());
                txtCrudId.setEditable(false);
                txtCrudName.setText(p.getName());
                txtCrudPrice.setText(String.format("%.0f", p.getPrice()));
                txtCrudStock.setText(String.valueOf(p.getStock()));
            }
        });

        btnCreate.addActionListener(e -> {
            String id = txtCrudId.getText().trim();
            String nama = txtCrudName.getText().trim();
            String hargaStr = txtCrudPrice.getText().trim();
            String stokStr = txtCrudStock.getText().trim();

            if (id.isEmpty() || nama.isEmpty() || hargaStr.isEmpty() || stokStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Semua data isian form wajib dilengkapi!");
                return;
            }

            for (Product p : DimsumBondout.databaseProduk) {
                if (p.getId().equalsIgnoreCase(id)) {
                    JOptionPane.showMessageDialog(this, "Kode Produk '" + id + "' sudah terdaftar di sistem!");
                    return;
                }
            }

            try {
                double harga = Double.parseDouble(hargaStr);
                int stok = Integer.parseInt(stokStr);
                DimsumBondout.databaseProduk.add(new Product(id, nama, harga, stok));
                JOptionPane.showMessageDialog(this, "Produk baru berhasil didaftarkan!");
                bersihkanFormCRUD();
                refreshSemuaData();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Harga dan Stok wajib berupa angka!");
            }
        });

        btnUpdate.addActionListener(e -> {
            int row = tableCrud.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih baris produk pada tabel yang ingin diubah!");
                return;
            }

            try {
                double harga = Double.parseDouble(txtCrudPrice.getText().trim());
                int stok = Integer.parseInt(txtCrudStock.getText().trim());
                String nama = txtCrudName.getText().trim();

                Product p = DimsumBondout.databaseProduk.get(row);
                p.setName(nama);
                p.setPrice(harga);
                p.setStock(stok);

                JOptionPane.showMessageDialog(this, "Perubahan data produk sukses disimpan!");
                bersihkanFormCRUD();
                refreshSemuaData();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Harga dan Stok harus angka!");
            }
        });

        btnDelete.addActionListener(e -> {
            int row = tableCrud.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih baris produk yang mau dihapus!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Yakin hapus produk ini?", "Hapus", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                DimsumBondout.databaseProduk.remove(row);
                JOptionPane.showMessageDialog(this, "Produk berhasil didelete dari database!");
                bersihkanFormCRUD();
                refreshSemuaData();
            }
        });

        btnClear.addActionListener(e -> bersihkanFormCRUD());

        return mainCrudPanel;
    }

    private void bersihkanFormCRUD() {
        txtCrudId.setText("");
        txtCrudId.setEditable(true);
        txtCrudName.setText("");
        txtCrudPrice.setText("");
        txtCrudStock.setText("");
        tableCrud.clearSelection();
    }

    private JPanel buatPanelLaporan() {
        JPanel mainLaporanPanel = new JPanel(new BorderLayout(10, 10));
        mainLaporanPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] headerLaporan = {"ID Transaksi", "Tanggal & Waktu", "Item Terjual", "Total Bayar", "Metode"};
        modelLaporan = new DefaultTableModel(headerLaporan, 0){
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableLaporan = new JTable(modelLaporan);
        mainLaporanPanel.add(new JScrollPane(tableLaporan), BorderLayout.CENTER);

        JPanel panelOmset = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelOmset.setBackground(new Color(230, 242, 250));
        JLabel lblLabelOmset = new JLabel("TOTAL OMSET PENJUALAN: ");
        lblLabelOmset.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTotalOmset = new JLabel("Rp 0");
        lblTotalOmset.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTotalOmset.setForeground(new Color(39, 174, 96));

        panelOmset.add(lblLabelOmset);
        panelOmset.add(lblTotalOmset);
        mainLaporanPanel.add(panelOmset, BorderLayout.SOUTH);

        loadDataLaporan();
        return mainLaporanPanel;
    }

    private void hitungUangTransaksi() {
        modelCart.setRowCount(0);
        subtotal = 0;

        for (CartItem item : listBelanja) {
            double totalHargaItem = item.getProduct().getPrice() * item.getQuantity();
            subtotal += totalHargaItem;
            modelCart.addRow(new Object[]{
                item.getProduct().getName(),
                String.format("Rp %,.0f", item.getProduct().getPrice()),
                item.getQuantity(),
                String.format("Rp %,.0f", totalHargaItem)
            });
        }

        diskon = 0;
        String diskonType = (String) comboDiskonType.getSelectedItem();
        String valStr = txtDiskonVal.getText().trim();
        if (!valStr.isEmpty() && !"Tidak Ada".equals(diskonType)) {
            try {
                double val = Double.parseDouble(valStr);
                if ("Nominal (Rp)".equals(diskonType)) {
                    diskon = val;
                } else if ("Persen (%)".equals(diskonType)) {
                    diskon = subtotal * (val / 100.0);
                }
            } catch (NumberFormatException ignored) {}
        }

        double subtotalSetelahDiskon = Math.max(0, subtotal - diskon);
        pajak = subtotalSetelahDiskon * 0.11;
        grandTotal = subtotalSetelahDiskon + pajak;

        lblSubtotal.setText(String.format("Rp %,.0f", subtotal));
        lblPajak.setText(String.format("Rp %,.0f", pajak));
        lblGrandTotal.setText(String.format("Rp %,.0f", grandTotal));

        String metode = (String) comboMetodeBayar.getSelectedItem();
        if ("QRIS".equals(metode) || "Debit".equals(metode)) {
            txtBayar.setText(String.format("%.0f", grandTotal));
        }
    }

    private void tambahItemKeCart(Product p, int qty) {
        boolean adaDiCart = false;
        for (CartItem item : listBelanja) {
            if (item.getProduct().getId().equals(p.getId())) {
                if ((item.getQuantity() + qty) > p.getStock()) {
                    JOptionPane.showMessageDialog(this, "Total pesanan melebihi batas stok!");
                    return;
                }
                item.setQuantity(item.getQuantity() + qty);
                adaDiCart = true;
                break;
            }
        }
        if (!adaDiCart) {
            listBelanja.add(new CartItem(p, qty));
        }
        hitungUangTransaksi();
    }

    private void refreshSemuaData() {
        loadDataKatalog();
        loadDataCRUDTable();
    }

    private void loadDataKatalog() {
        modelMenu.setRowCount(0);
        for (Product p : DimsumBondout.databaseProduk) {
            modelMenu.addRow(new Object[]{p.getId(), p.getName(), String.format("Rp %,.0f", p.getPrice()), p.getStock()});
        }
    }

    private void loadDataCRUDTable() {
        if (modelCrud != null) {
            modelCrud.setRowCount(0);
            for (Product p : DimsumBondout.databaseProduk) {
                modelCrud.addRow(new Object[]{p.getId(), p.getName(), String.format("Rp %,.0f", p.getPrice()), p.getStock()});
            }
        }
    }

    private void loadDataLaporan() {
        if (modelLaporan != null) {
            modelLaporan.setRowCount(0);
            double totalOmset = 0;
            for (Transaction t : DimsumBondout.historyTransaksi) {
                modelLaporan.addRow(new Object[]{t.id, t.time, t.items, String.format("Rp %,.0f", t.grandTotal), t.metode});
                totalOmset += t.grandTotal;
            }
            lblTotalOmset.setText(String.format("Rp %,.0f", totalOmset));
        }
    }

    private void tampilkanNotaStruk(double bayar, double kembali, String metode, List<CartItem> itemsSelesai, double subtotalVal, double diskonVal, double pajakVal, double grandTotalVal) {
        JDialog dialogNota = new JDialog(this, "Struk Pembayaran", true);
        dialogNota.setSize(380, 600);
        dialogNota.setLocationRelativeTo(this);
        dialogNota.setResizable(false);
        
        JPanel panelBackground = new JPanel(new BorderLayout(10, 10));
        panelBackground.setBackground(new Color(220, 220, 220)); 
        panelBackground.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JTextArea txtNota = new JTextArea();
        txtNota.setFont(new Font("Consolas", Font.PLAIN, 12)); 
        txtNota.setEditable(false);
        txtNota.setBackground(Color.WHITE);
        txtNota.setForeground(new Color(40, 40, 40)); 
        
        txtNota.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180), 1), 
            BorderFactory.createEmptyBorder(20, 20, 20, 20)             
        ));

        StringBuilder sb = new StringBuilder();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        sb.append("=================================\n");
        sb.append("        BOUNDOUT DIMSUM          \n");
        sb.append("     STT WASTUKANCANA AREA       \n");
        sb.append("=================================\n");
        sb.append("Waktu : ").append(dtf.format(LocalDateTime.now())).append("\n");
        sb.append("Kasir : Admin\n");
        sb.append("Metode: ").append(metode).append("\n");
        sb.append("---------------------------------\n");
        
        for (CartItem item : itemsSelesai) {
            double total = item.getProduct().getPrice() * item.getQuantity();
            String nama = item.getProduct().getName();
            if (nama.length() > 14) nama = nama.substring(0, 11) + "..."; 
            sb.append(String.format("%-14s x%d  Rp%,8.0f\n", 
                nama, item.getQuantity(), total));
        }
        
        sb.append("---------------------------------\n");
        sb.append(String.format("Subtotal       : Rp%,10.0f\n", subtotalVal));
        if (diskonVal > 0) {
            sb.append(String.format("Diskon Potongan: Rp%,10.0f\n", diskonVal));
        }
        // Diperbaiki: Menggunakan double percent (%%) agar tidak terbaca sebagai format conversion
        sb.append(String.format("PPN (11%%)      : Rp%,10.0f\n", pajakVal));
        sb.append(String.format("TOTAL TAGIHAN  : Rp%,10.0f\n", grandTotalVal));
        sb.append(String.format("Bayar          : Rp%,10.0f\n", bayar));
        sb.append(String.format("Kembalian      : Rp%,10.0f\n", kembali));
        sb.append("---------------------------------\n");
        sb.append("  Terima Kasih Atas Kunjungan  \n");
        sb.append("      Layanan POS Premium        \n");
        sb.append("=================================\n");

        txtNota.setText(sb.toString());
        
        JScrollPane scrollPane = new JScrollPane(txtNota);
        scrollPane.setBorder(null);
        panelBackground.add(scrollPane, BorderLayout.CENTER);

        JButton btnPrintAction = new JButton("Cetak Fisik (Printer)");
        btnPrintAction.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnPrintAction.setPreferredSize(new Dimension(0, 40));
        btnPrintAction.setForeground(Color.BLACK);
        
        btnPrintAction.addActionListener(e -> {
            try {
                boolean complete = txtNota.print();
                if (complete) {
                    JOptionPane.showMessageDialog(dialogNota, "Struk berhasil dikirim ke printer!");
                    dialogNota.dispose();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialogNota, "Gagal mencetak: " + ex.getMessage());
            }
        });

        dialogNota.add(panelBackground, BorderLayout.CENTER);
        dialogNota.add(btnPrintAction, BorderLayout.SOUTH);
        dialogNota.setVisible(true);
    }
}

// ==========================================
// PORTAL PEMBAYARAN QRIS
// ==========================================
class QRISPaymentDialog extends JDialog {
    private boolean paymentSuccessful = false;

    public QRISPaymentDialog(Frame parent, double total) {
        super(parent, "Gerbang Pembayaran QRIS Nasional", true);
        setSize(320, 440);
        setLocationRelativeTo(parent);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        JPanel panelHeader = new JPanel(new GridLayout(2, 1));
        JLabel lblTitle = new JLabel("STANDARISASI QR CODE INDONESIA (QRIS)", JLabel.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
        
        JLabel lblMerchant = new JLabel("Boundout Dimsum - GPN", JLabel.CENTER);
        lblMerchant.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblMerchant.setForeground(new Color(41, 128, 185));

        panelHeader.add(lblTitle);
        panelHeader.add(lblMerchant);
        add(panelHeader, BorderLayout.NORTH);

        JPanel panelQR = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(4));
                g2.drawRect(40, 20, 140, 140);

                g2.fillRect(50, 30, 35, 35);
                g2.fillRect(135, 30, 35, 35);
                g2.fillRect(50, 115, 35, 35);

                g2.setColor(Color.WHITE);
                g2.fillRect(58, 38, 19, 19);
                g2.fillRect(143, 38, 19, 19);
                g2.fillRect(58, 123, 19, 19);

                g2.setColor(Color.BLACK);
                g2.fillRect(63, 43, 9, 9);
                g2.fillRect(148, 43, 9, 9);
                g2.fillRect(63, 123, 9, 9);

                g2.fillRect(95, 35, 10, 30);
                g2.fillRect(110, 50, 15, 15);
                g2.fillRect(95, 85, 30, 25);
                g2.fillRect(140, 75, 25, 30);
                g2.fillRect(55, 75, 25, 20);
                g2.fillRect(95, 120, 30, 15);
                g2.fillRect(135, 120, 15, 20);

                g2.setColor(new Color(231, 76, 60)); 
                g2.fillRect(85, 75, 50, 18);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 10));
                g2.drawString("QRIS", 97, 88);
            }
        };
        panelQR.setPreferredSize(new Dimension(220, 180));
        add(panelQR, BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 15, 4, 15);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0;
        JLabel lblHarga = new JLabel(String.format("TOTAL TAGIHAN: Rp %,.0f", total), JLabel.CENTER);
        lblHarga.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblHarga.setForeground(new Color(192, 57, 43));
        panelBawah.add(lblHarga, c);

        c.gridy = 1;
        JLabel lblInstructions = new JLabel("<html><center>Silakan scan menggunakan aplikasi GoPay, OVO, Dana, LinkAja, atau Mobile Banking Anda.</center></html>", JLabel.CENTER);
        lblInstructions.setFont(new Font("SansSerif", Font.PLAIN, 10));
        panelBawah.add(lblInstructions, c);

        c.gridy = 2;
        c.insets = new Insets(10, 15, 5, 15);
        JButton btnSukses = new JButton("Verifikasi Status Pembayaran");
        btnSukses.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnSukses.setForeground(Color.BLACK);
        panelBawah.add(btnSukses, c);

        c.gridy = 3;
        c.insets = new Insets(0, 15, 10, 15);
        JButton btnBatal = new JButton("Batalkan");
        btnBatal.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnBatal.setForeground(Color.BLACK);
        panelBawah.add(btnBatal, c);

        add(panelBawah, BorderLayout.SOUTH);

        btnSukses.addActionListener(e -> {
            btnSukses.setEnabled(false);
            btnBatal.setEnabled(false);
            lblMerchant.setText("MENGECEK MUTASI QRIS...");
            
            Timer timer = new Timer(1500, ev -> {
                paymentSuccessful = true;
                JOptionPane.showMessageDialog(this, "Dana QRIS Terverifikasi Masuk Ke Rekening Merchant!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                this.dispose();
            });
            timer.setRepeats(false);
            timer.start();
        });

        btnBatal.addActionListener(e -> {
            paymentSuccessful = false;
            this.dispose();
        });
    }

    public boolean isPaymentSuccessful() {
        return paymentSuccessful;
    }
}

// ==========================================
// TERMINAL EDC DEBIT INTERAKTIF
// ==========================================
class DebitPaymentDialog extends JDialog {
    private boolean paymentSuccessful = false;
    private final JTextField txtCardNumber;
    private final JPasswordField txtPIN;

    public DebitPaymentDialog(Frame parent, double total) {
        super(parent, "Terminal EDC BCA/Mandiri - Boundout Dimsum", true);
        setSize(360, 260);
        setLocationRelativeTo(parent);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        JPanel panelHeader = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JLabel lblTitle = new JLabel("TRANSAKSI KARTU DEBIT / KREDIT", JLabel.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        panelHeader.add(lblTitle);
        add(panelHeader, BorderLayout.NORTH);

        JPanel panelForm = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0;
        panelForm.add(new JLabel("Total Tagihan:"), c);
        c.gridx = 1;
        JLabel lblTotal = new JLabel(String.format("Rp %,.0f", total));
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTotal.setForeground(Color.RED);
        panelForm.add(lblTotal, c);

        c.gridx = 0; c.gridy = 1;
        panelForm.add(new JLabel("Nomor Kartu (16 Digit):"), c);
        c.gridx = 1;
        txtCardNumber = new JTextField(16);
        panelForm.add(txtCardNumber, c);

        c.gridx = 0; c.gridy = 2;
        panelForm.add(new JLabel("PIN Kartu (6 Digit):"), c);
        c.gridx = 1;
        txtPIN = new JPasswordField(6);
        panelForm.add(txtPIN, c);

        add(panelForm, BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnBayar = new JButton("Proses Otorisasi Bank");
        btnBayar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnBayar.setForeground(Color.BLACK);
        
        JButton btnBatal = new JButton("Batalkan");
        btnBatal.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnBatal.setForeground(Color.BLACK);

        panelBawah.add(btnBayar);
        panelBawah.add(btnBatal);
        add(panelBawah, BorderLayout.SOUTH);

        btnBayar.addActionListener(e -> {
            String cardNum = txtCardNumber.getText().trim();
            String pin = new String(txtPIN.getPassword()).trim();

            if (cardNum.length() != 16 || !cardNum.matches("\\d+")) {
                JOptionPane.showMessageDialog(this, "Nomor kartu debit harus terdiri dari 16 digit angka!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (pin.length() != 6 || !pin.matches("\\d+")) {
                JOptionPane.showMessageDialog(this, "PIN kartu harus terdiri dari 6 digit angka!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            btnBayar.setEnabled(false);
            btnBatal.setEnabled(false);
            lblTitle.setText("MENGHUBUNGKAN KE SERVER BANK...");
            
            Timer timer = new Timer(1500, ev -> {
                lblTitle.setText("OTORISASI SUKSES!");
                paymentSuccessful = true;
                JOptionPane.showMessageDialog(this, "Transaksi Debit Berhasil Diotorisasi!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                this.dispose();
            });
            timer.setRepeats(false);
            timer.start();
        });

        btnBatal.addActionListener(e -> {
            paymentSuccessful = false;
            this.dispose();
        });
    }

    public boolean isPaymentSuccessful() {
        return paymentSuccessful;
    }
}

// ==========================================
// DATA MODELS
// ==========================================
class Product {
    private final String id;
    private String name;
    private double price;
    private int stock;

    public Product(String id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public void deductStock(int amount) {
        if (this.stock >= amount) {
            this.stock -= amount;
        }
    }
}

class CartItem {
    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}

class Transaction {
    String id;
    String time;
    String items;
    double grandTotal;
    String metode;

    public Transaction(String id, String time, String items, double grandTotal, String metode) {
        this.id = id;
        this.time = time;
        this.items = items;
        this.grandTotal = grandTotal;
        this.metode = metode;
    }
}