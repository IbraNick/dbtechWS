package de.htwberlin.dbtech.aufgaben.ue03.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import de.htwberlin.dbtech.exceptions.DataException;

/**
 * Implementierung des DeckungsbetragDao auf Basis von JDBC.
 */
public class DeckungsbetragDaoImpl implements DeckungsbetragDao {

    private final Connection connection;

    public DeckungsbetragDaoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public boolean existiertZulaessigerBetrag(Integer deckungsartId, BigDecimal deckungsbetrag) {
        String sql = "SELECT count(id) AS Anzahl FROM deckungsbetrag WHERE deckungsart_fk = ? AND deckungsbetrag = ?";
        boolean existiert = false;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            statement = connection.prepareStatement(sql);
            statement.setInt(1, deckungsartId);
            statement.setBigDecimal(2, deckungsbetrag);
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
