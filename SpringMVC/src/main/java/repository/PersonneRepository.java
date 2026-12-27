package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Personne;
import utils.Database;

//? TOUT LE SQL DE LA TABLE personne
//! PAS DE CONNECTION EN ATTRIBUT | l'objet est partage par tous les visiteurs
public class PersonneRepository {
    public List<Personne> findAll() throws SQLException {
        String sql = "SELECT id, nom, prenom FROM personne ORDER BY id";
        List<Personne> personnes = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                personnes.add(toPersonne(result));
            }
        }
        return personnes;
    }

    // null si l'id n'existe pas
    public Personne findById(int id) throws SQLException {
        String sql = "SELECT id, nom, prenom FROM personne WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? toPersonne(result) : null;
            }
        }
    }

    //! TOUJOURS DES ? POUR LES VALEURS DU CLIENT | sinon injection SQL
    public void save(Personne personne) throws SQLException {
        String sql = "INSERT INTO personne (nom, prenom) VALUES (?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, personne.getNom());
            statement.setString(2, personne.getPrenom());
            statement.executeUpdate();
        }
    }

    // ligne SQL -> objet
    private Personne toPersonne(ResultSet result) throws SQLException {
        Personne personne = new Personne(result.getString("nom"), result.getString("prenom"));
        personne.setId(result.getInt("id"));
        return personne;
    }
}
