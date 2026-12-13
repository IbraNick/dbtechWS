package de.htwberlin.dbtech.aufgaben.ue03.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import de.htwberlin.dbtech.aufgaben.ue03.domain.Deckungsart;
import de.htwberlin.dbtech.exceptions.DataException;

/**
 * Implementierung des DeckungsartDao auf Basis von JDBC.
 */
public class DeckungsartDaoImpl implements DeckungsartDao {

    private final Connection connection;

    public DeckungsartDaoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Deckungsart getDeckungsartById(Integer deckungsartId) {
        String sql = "SELECT ID, PRODUKT_FK, KURZBEZ, BEZ FROM deckungsart WHERE ID = ?";
        Deckungsart deckungsart = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            statement = connection.prepareStatement(sql);
            statement.setInt(1, deckungsartId);
            resultSet = statement.executeQuery();
            if (resultSet.next()) {
                deckungsart = new Deckungsart();
                deckungsart.setId(resultSet.getInt("ID"));
                deckungsart.setProduktFk(resultSet.getInt("PRODUKT_FK"));
                deckungsart.setKurzBez(resultSet.getString("KURZBEZ"));
                deckungsart.setBez(resultSet.getString("BEZ"));
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
        return deckungsart;
    }

}
