
import java.sql.*;
import java.util.Scanner;

public class Main {

    static Scanner input = new Scanner(System.in);

    // Menu input barang
    public static void inputBarang() {

        Connection conn = KoneksiDB.getConnection();

        if (conn == null) return;

        try {
            System.out.println("\n=== INPUT BARANG ===");

            System.out.print("ID Barang: ");
            String id = input.nextLine();

            System.out.print("Nama Barang: ");
            String nama = input.nextLine();

            System.out.print("Harga: ");
            double harga = input.nextDouble();

            System.out.print("Stok: ");
            int stok = input.nextInt();
            input.nextLine();

            if (harga <= 0 || stok < 0) {
                System.out.println("Harga atau stok tidak valid!");
                return;
            }

            String sql = "INSERT INTO barang VALUES (?, ?, ?, ?)";

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, id);
            ps.setString(2, nama);
            ps.setDouble(3, harga);
            ps.setInt(4, stok);

            ps.executeUpdate();

            System.out.println("Barang berhasil ditambahkan!");

            ps.close();

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Proses penjualan
    public static void transaksi(boolean isMember) {

        Connection conn = KoneksiDB.getConnection();

        if (conn == null) return;

        try {
            System.out.println("\n=== TRANSAKSI PENJUALAN ===");

            System.out.print("ID Barang: ");
            String id = input.nextLine();

            System.out.print("Jumlah: ");
            int jumlah = input.nextInt();
            input.nextLine();

            if (jumlah <= 0) {
                System.out.println("Jumlah tidak valid!");
                return;
            }

            conn.setAutoCommit(false);

            String cek = "SELECT harga, stok FROM barang " +
                         "WHERE id_barang = ? FOR UPDATE";

            PreparedStatement ps = conn.prepareStatement(cek);
            ps.setString(1, id);

            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                System.out.println("Barang tidak ditemukan!");
                conn.rollback();
                return;
            }

            double harga = rs.getDouble("harga");
            int stok = rs.getInt("stok");

            if (stok < jumlah) {
                System.out.println("Stok tidak mencukupi!");
                conn.rollback();
                return;
            }

            double total = harga * jumlah;
            double diskon = isMember ? total * 0.10 : 0;
            double bayar = total - diskon;

            System.out.print("Metode pembayaran: ");
            String metode = input.nextLine();

            String kode = "TRX" + System.currentTimeMillis();

            // Simpan transaksi
            String sql = "INSERT INTO transaksi " +
                "(kode_transaksi, total, diskon, total_bayar, " +
                "metode_pembayaran, status_member) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

            PreparedStatement simpan = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS
            );

            simpan.setString(1, kode);
            simpan.setDouble(2, total);
            simpan.setDouble(3, diskon);
            simpan.setDouble(4, bayar);
            simpan.setString(5, metode);
            simpan.setString(6, isMember ? "MEMBER" : "NON-MEMBER");

            simpan.executeUpdate();

            ResultSet key = simpan.getGeneratedKeys();
            key.next();

            int idTransaksi = key.getInt(1);

            // Simpan detail transaksi
            String detail = "INSERT INTO detail_transaksi " +
                "(id_transaksi, id_barang, jumlah, harga, subtotal) " +
                "VALUES (?, ?, ?, ?, ?)";

            PreparedStatement psDetail =
                conn.prepareStatement(detail);

            psDetail.setInt(1, idTransaksi);
            psDetail.setString(2, id);
            psDetail.setInt(3, jumlah);
            psDetail.setDouble(4, harga);
            psDetail.setDouble(5, total);

            psDetail.executeUpdate();

            // Kurangi stok
            String update = "UPDATE barang SET stok = stok - ? " +
                            "WHERE id_barang = ?";

            PreparedStatement psUpdate =
                conn.prepareStatement(update);

            psUpdate.setInt(1, jumlah);
            psUpdate.setString(2, id);
            psUpdate.executeUpdate();

            conn.commit();

            System.out.println("\n===== STRUK PEMBELIAN =====");
            System.out.println("Kode Transaksi: " + kode);
            System.out.println("Nama Barang: " + id);
            System.out.println("Jumlah: " + jumlah);
            System.out.println("Total: Rp " + total);
            System.out.println("Diskon: Rp " + diskon);
            System.out.println("Total Bayar: Rp " + bayar);
            System.out.println("Pembayaran: " + metode);
            System.out.println("===========================");
            System.out.println("Transaksi berhasil!");

            key.close();
            rs.close();
            ps.close();
            simpan.close();
            psDetail.close();
            psUpdate.close();

            conn.setAutoCommit(true);

        } catch (Exception e) {

            try {
                conn.rollback();
                conn.setAutoCommit(true);
            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }

            System.out.println("Transaksi gagal: " + e.getMessage());
        }
    }

    public static void main(String[] args) {

        int pilihan;

        do {
            System.out.println("\n==========================");
            System.out.println("   SISTEM MINIMARKET");
            System.out.println("==========================");
            System.out.println("1. Input Data Barang");
            System.out.println("2. Penjualan Reguler");
            System.out.println("3. Penjualan Member");
            System.out.println("0. Keluar");
            System.out.print("Pilih menu: ");

            pilihan = input.nextInt();
            input.nextLine();

            switch (pilihan) {

                case 1:
                    inputBarang();
                    break;

                case 2:
                    Transaksi reguler = new PenjualanReguler();
                    reguler.prosesTransaksi();
                    transaksi(false);
                    break;

                case 3:
                    Transaksi member = new PenjualanMember();
                    member.prosesTransaksi();
                    transaksi(true);
                    break;

                case 0:
                    System.out.println("Terima kasih!");
                    break;

                default:
                    System.out.println("Pilihan tidak tersedia!");
            }

        } while (pilihan != 0);

        input.close();
    }
}
