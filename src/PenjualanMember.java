
public class PenjualanMember implements Transaksi {

    @Override
    public void prosesTransaksi() {

        System.out.println("\n=== PENJUALAN MEMBER ===");

        // Proses penjualan khusus member
        System.out.println("Pelanggan mendapatkan diskon 10%.");

    }
}
