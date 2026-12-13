package de.htwberlin.dbtech.aufgaben.ue03.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import de.htwberlin.dbtech.aufgaben.ue03.domain.Deckung;
import de.htwberlin.dbtech.exceptions.DataException;

/**
 * Implementierung des DeckungDao auf Basis von JDBC.
 */
public class DeckungDaoImpl implements DeckungDao {

    private final Connection connection;

    public DeckungDaoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void insertDeckung(Deckung deckung) {
        String sql = "INSERT INTO deckung (vertrag_fk, deckungsart_fk, deckungsbetrag) VALUES (?, ?, ?)";
        PreparedStatement statement = null;

        try {
            statement = connection.prepareStatement(sql);
            statement.setInt(1, deckung.getVertragFk());
            statement.setInt(2, deckung.getDeckungsartFk());
            statement.setBigDecimal(3, deckung.getDeckungsbetrag());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

}
