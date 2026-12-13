package de.htwberlin.dbtech.aufgaben.ue03.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import de.htwberlin.dbtech.exceptions.DataException;

/**
 * Implementierung des DeckungspreisDao auf Basis von JDBC.
 */
public class DeckungspreisDaoImpl implements DeckungspreisDao {

    private final Connection connection;

    public DeckungspreisDaoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public boolean existiertGueltigerPreis(Integer vertragsId, Integer deckungsartId, BigDecimal deckungsbetrag) {
        String sql = "SELECT COUNT(p.id) AS Anzahl FROM deckungspreis p JOIN deckungsbetrag b ON p.deckungsbetrag_fk = b.id "
                + "WHERE b.deckungsart_fk = ? AND b.deckungsbetrag = ? "
                + "AND ( SELECT versicherungsbeginn FROM vertrag WHERE id = ? ) BETWEEN p.gueltig_von AND p.gueltig_bis";
        boolean existiert = false;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            statement = connection.prepareStatement(sql);
            statement.setInt(1, deckungsartId);
            statement.setBigDecimal(2, deckungsbetrag);
            statement.setInt(3, vertragsId);
            resultSet = statement.executeQuery();
            if (resultSet.next()) {
                existiert = resultSet.getInt("Anzahl") > 0;
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
        return existiert;
    }

}
