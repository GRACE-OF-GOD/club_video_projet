import java.sql.*;

public class LocationDAO {

    // =========================
    // Vérifier si abonné existe
    // =========================
    public static boolean abonneExiste(int idAbonne) throws Exception {

        String sql = "SELECT 1 FROM ABONNE WHERE id_abonne = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAbonne);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }

    // =========================
    // Nombre de locations actives
    // =========================
    public static int nombreLocationsActives(int idAbonne) throws Exception {

        String sql = "SELECT COUNT(*) FROM LOCATION WHERE id_abonne = ? AND date_retour IS NULL";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAbonne);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    // =========================
    // Vérifier si cassette louée
    // =========================
    public static boolean cassetteEstLoue(int idCassette) throws Exception {

        String sql = "SELECT 1 FROM LOCATION WHERE id_cassette = ? AND date_retour IS NULL";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCassette);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }

    // =========================
    // Louer cassette
    // =========================
    public static String louerCassette(int idAbonne, int idCassette) {

        try {

            if (!abonneExiste(idAbonne))
                return "Abonné inexistant.";

            if (nombreLocationsActives(idAbonne) >= 3)
                return "Maximum 3 locations autorisées.";

            if (cassetteEstLoue(idCassette))
                return "Cassette déjà louée.";

            String sql = "INSERT INTO LOCATION(date_location, id_abonne, id_cassette) VALUES (CURDATE(), ?, ?)";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, idAbonne);
                ps.setInt(2, idCassette);
                ps.executeUpdate();
            }

            return "Location enregistrée avec succès.";

        } catch (Exception e) {
            e.printStackTrace();
            return "Erreur lors de la location.";
        }
    }

    // =========================
    // Retour cassette
    // =========================
    public static String retournerCassette(int idLocation) {

        String sql = "UPDATE LOCATION SET date_retour = CURDATE() WHERE id_location = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idLocation);
            int rows = ps.executeUpdate();

            if (rows > 0)
                return "Cassette retournée avec succès.";
            else
                return "Location introuvable.";

        } catch (Exception e) {
            e.printStackTrace();
            return "Erreur lors du retour.";
        }
    }
}