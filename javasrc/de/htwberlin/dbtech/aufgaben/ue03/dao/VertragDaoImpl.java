package de.htwberlin.dbtech.aufgaben.ue03.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import de.htwberlin.dbtech.aufgaben.ue03.domain.Vertrag;
import de.htwberlin.dbtech.exceptions.DataException;
import de.htwberlin.dbtech.utils.DateUtils;

/**
 * Implementierung des VertragDao auf Basis von JDBC.
 */
public class VertragDaoImpl implements VertragDao {

    private final Connection connection;

    public VertragDaoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Vertrag getVertragById(Integer vertragsId) {
        String sql = "SELECT ID, PRODUKT_FK, KUNDE_FK, VERSICHERUNGSBEGINN, VERSICHERUNGSENDE FROM vertrag WHERE ID = ?";
        Vertrag vertrag = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            statement = connection.prepareStatement(sql);
            statement.setInt(1, vertragsId);
            resultSet = statement.executeQuery();
            if (resultSet.next()) {
                vertrag = new Vertrag();
                vertrag.setId(resultSet.getInt("ID"));
                vertrag.setProduktFk(resultSet.getInt("PRODUKT_FK"));
                vertrag.setKundeFk(resultSet.getInt("KUNDE_FK"));
                vertrag.setVersicherungsbeginn(DateUtils.sqlDate2LocalDate(resultSet.getDate("VERSICHERUNGSBEGINN")));
                vertrag.setVersicherungsende(DateUtils.sqlDate2LocalDate(resultSet.getDate("VERSICHERUNGSENDE")));
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
        return vertrag;
    }

}
