import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KoneksiDB {

    private static Connection connect;

    public static Connection getConnection() {

        try {

            if (connect == null || connect.isClosed()) {

                String url =
                    "jdbc:mysql://localhost:3306/db_minimarket";

                String user = "root";
                String password = "";

                connect = DriverManager.getConnection(
                    url, user, password
                );

                System.out.println(
                    "Koneksi database berhasil!"
                );
            }

            return connect;

        } catch (SQLException e) {

            System.out.println(
                "Koneksi database gagal: " + e.getMessage()
            );

            return null;
        }
    }
}
