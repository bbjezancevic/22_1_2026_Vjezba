import com.microsoft.sqlserver.jdbc.SQLServerDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Main {
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        DataSource dataSource = createDataSource();
        int odabir;

        do {
            System.out.println("++++++++++++++++++++++++++++++++");
            System.out.printf("Unesite broj 1-5 za odabir radnje:\n1 - Unesi novu drzavu\n2 - Izmjeni postojecu drzavu\n" +
                    "3 - Obrisi postojecu drzavu\n4 - Prikazi sve drzave sortirane po nazivu\n5 - Izadi iz izbornika\n");
            odabir = Integer.parseInt(sc.nextLine());

            switch (odabir) {
                case 1:
                    unesiDrzavu(dataSource);
                    break;
                case 2:
                    izmjeniDrzavu(dataSource);
                    break;
                case 3:
                    obrisiDrzavu(dataSource);
                    break;
                case 4:
                    prikaziDrzave(dataSource);
                    break;
                case 5:
                    System.out.println("Izlazim iz izbornika!");
                    break;
                default:
                    System.out.println("Krivo unesen odabir!");
                    break;
            }
        } while (odabir != 5);

        sc.close();
    }

    private static void unesiDrzavu(DataSource dataSource) {
        try (Connection connection = dataSource.getConnection()){
            Statement stmt = connection.createStatement();
            System.out.println("Unesite naziv drzave koju zelite unijeti:");
            String nazivDrzave = sc.nextLine();

            String sql = String.format("INSERT INTO Drzava(Naziv) VALUES('%s')", nazivDrzave);
            int rowsAffected = stmt.executeUpdate(sql);
            if (rowsAffected > 0) {
                System.out.printf("Drzava '%s' uspjesno unesena!\n", nazivDrzave);
            } else {
                System.out.printf("Drzava '%s' nije umetnuta u bazu!\n", nazivDrzave);
            }
            stmt.close();

        } catch (SQLException e) {
            System.err.println("Greska u povezivanju na bazu!");
            e.printStackTrace();
        }
    }

    private static void izmjeniDrzavu(DataSource dataSource) {
        try (Connection connection = dataSource.getConnection()){
            Statement stmt = connection.createStatement();
            System.out.println("Unesite ID drzave koju zelite izmjeniti:");
            int idDrzave = Integer.parseInt(sc.nextLine());
            System.out.println("Unesite novi naziv drzave:");
            String nazivDrzave = sc.nextLine();

            String sql = String.format("UPDATE Drzava SET Naziv='%s' WHERE IDDrzava=%d", nazivDrzave, idDrzave);
            int rowsAffected = stmt.executeUpdate(sql);
            if (rowsAffected > 0) {
                System.out.printf("Naziv drzave s ID-em %d uspjesno promjenjen!\n", idDrzave);
            } else {
                System.out.printf("Naziv drzave s ID-em %d nije promjenjen\n", idDrzave);
            }
            stmt.close();

        } catch (SQLException e) {
            System.err.println("Greska u povezivanju na bazu!");
            e.printStackTrace();
        }
    }

    private static void obrisiDrzavu(DataSource dataSource) {
        try (Connection connection = dataSource.getConnection()){
            Statement stmt = connection.createStatement();
            System.out.println("Unesite ID drzave koju zelite izbrisati:");
            int idDrzave = Integer.parseInt(sc.nextLine());

            String sql = String.format("DELETE FROM Drzava WHERE IDDrzava=%d", idDrzave);
            int rowsAffected = stmt.executeUpdate(sql);
            if (rowsAffected > 0) {
                System.out.printf("Drzava s ID-em %d uspjesno obrisana!\n", idDrzave);
            } else {
                System.out.printf("Drzava s ID-em %d nije obrisana\n", idDrzave);
            }
            stmt.close();

        } catch (SQLException e) {
            System.err.println("Greska u povezivanju na bazu!");
            e.printStackTrace();
        }
    }

    private static void prikaziDrzave(DataSource dataSource) {
        try (Connection connection = dataSource.getConnection()){
            Statement stmt = connection.createStatement();
            String sql = "SELECT * FROM Drzava ORDER BY Naziv";
            ResultSet resultSet =stmt.executeQuery(sql);

            while (resultSet.next()) {
                System.out.printf("%d %s\n", resultSet.getInt("IDDrzava"), resultSet.getString("Naziv"));
            }
            resultSet.close();
            stmt.close();

        } catch (SQLException e) {
            System.err.println("Greska u povezivanju na bazu!");
            e.printStackTrace();
        }
    }

    private static DataSource createDataSource() {
        SQLServerDataSource ds = new SQLServerDataSource();
        ds.setServerName("localhost");
        ds.setDatabaseName("AdventureWorksOBP");
        ds.setUser("sa");
        ds.setPassword("SQL");
        ds.setEncrypt(false);
        return ds;
    }
}
