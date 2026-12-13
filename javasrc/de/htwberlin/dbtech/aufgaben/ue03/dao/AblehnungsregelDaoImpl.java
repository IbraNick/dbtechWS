package de.htwberlin.dbtech.aufgaben.ue03.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import de.htwberlin.dbtech.exceptions.DataException;

/**
 * Implementierung des AblehnungsregelDao auf Basis von JDBC.
 * <p>
 * Die Auswertung der Regeln (Alter des Kunden, Deckungsbetrag) erfolgt
 * vollständig in der Datenbank, siehe countRegelverletzungen.
 */
public class AblehnungsregelDaoImpl implements AblehnungsregelDao {

    private final Connection connection;

    public AblehnungsregelDaoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public int countRegelverletzungen(Integer vertragsId, Integer deckungsartId, BigDecimal deckungsbetrag) {
        String sql = "WITH params AS (\n" +
                "    SELECT ? AS betrag_param FROM DUAL\n" +
                "),\n" +
                "schwellenwert AS (\n" +
                "    SELECT TRUNC(MONTHS_BETWEEN(v.versicherungsbeginn, k.geburtsdatum) / 12) AS alter_v\n" +
                "    FROM kunde k\n" +
                "    JOIN vertrag v ON k.id = v.kunde_fk\n" +
                "    WHERE v.id = ?\n" +
                "),\n" +
                "-- 1. SCHRITT: Nur Zeilen suchen, die beim ALTER matchen\n" +
                "alter_treffer AS (\n" +
                "    SELECT a.*\n" +
                "    FROM ablehnungsregel a\n" +
                "    CROSS JOIN schwellenwert s\n" +
                "    WHERE a.deckungsart_fk = ?\n" +
                "      AND CASE \n" +
                "        WHEN a.r_alter LIKE '<=%' AND s.alter_v <= TO_NUMBER(SUBSTR(a.r_alter, 3)) THEN 1\n" +
                "        WHEN a.r_alter LIKE '>=%' AND s.alter_v >= TO_NUMBER(SUBSTR(a.r_alter, 3)) THEN 1\n" +
                "        WHEN a.r_alter LIKE '<>%' AND s.alter_v <> TO_NUMBER(SUBSTR(a.r_alter, 3)) THEN 1\n" +
                "        WHEN a.r_alter LIKE '!=%' AND s.alter_v != TO_NUMBER(SUBSTR(a.r_alter, 3)) THEN 1\n" +
                "        \n" +
                "        WHEN a.r_alter LIKE '<%' AND a.r_alter NOT LIKE '<=%' AND a.r_alter NOT LIKE '<>%' AND s.alter_v < TO_NUMBER(SUBSTR(a.r_alter, 2)) THEN 1\n" +
                "        WHEN a.r_alter LIKE '>%' AND a.r_alter NOT LIKE '>=%' AND s.alter_v > TO_NUMBER(SUBSTR(a.r_alter, 2)) THEN 1\n" +
                "        WHEN a.r_alter LIKE '=%' AND s.alter_v = TO_NUMBER(SUBSTR(a.r_alter, 2)) THEN 1\n" +
                "        \n" +
                "        ELSE 0\n" +
                "      END = 1\n" +
                ")\n" +
                "-- 2. SCHRITT: Nur auf den Treffern aus Schritt 1 den BETRAG prüfen\n" +
                "SELECT COUNT(lfdnr) AS Anzahl\n" +
                "FROM alter_treffer t\n" +
                "CROSS JOIN params p\n" +
                "WHERE \n" +
                "  CASE \n" +
                "    WHEN t.r_betrag LIKE '<=%' AND p.betrag_param <= TO_NUMBER(SUBSTR(t.r_betrag, 3)) THEN 1\n" +
                "    WHEN t.r_betrag LIKE '>=%' AND p.betrag_param >= TO_NUMBER(SUBSTR(t.r_betrag, 3)) THEN 1\n" +
                "    WHEN t.r_betrag LIKE '<>%' AND p.betrag_param <> TO_NUMBER(SUBSTR(t.r_betrag, 3)) THEN 1\n" +
                "    WHEN t.r_betrag LIKE '!=%' AND p.betrag_param != TO_NUMBER(SUBSTR(t.r_betrag, 3)) THEN 1\n" +
                "    \n" +
                "    WHEN t.r_betrag LIKE '<%' AND t.r_betrag NOT LIKE '<=%' AND t.r_betrag NOT LIKE '<>%' AND p.betrag_param < TO_NUMBER(SUBSTR(t.r_betrag, 2)) THEN 1\n" +
                "    WHEN t.r_betrag LIKE '>%' AND t.r_betrag NOT LIKE '>=%' AND p.betrag_param > TO_NUMBER(SUBSTR(t.r_betrag, 2)) THEN 1\n" +
                "    WHEN t.r_betrag LIKE '=%' AND p.betrag_param = TO_NUMBER(SUBSTR(t.r_betrag, 2)) THEN 1\n" +
                "    \n" +
                "    -- Kein Operator beim Betrag (z. B. \"- -\") -> Treffer aus Schritt 1 übernehmen\n" +
                "    WHEN t.r_betrag IS NULL OR NOT REGEXP_LIKE(TRIM(t.r_betrag), '^(<=|>=|<>|!=|<|>|=)') THEN 1\n" +
                "    \n" +
                "    ELSE 0\n" +
                "  END = 1";
        int anzahl = 0;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            statement = connection.prepareStatement(sql);
            statement.setBigDecimal(1, deckungsbetrag);
            statement.setInt(2, vertragsId);
            statement.setInt(3, deckungsartId);
            resultSet = statement.executeQuery();
            if (resultSet.next()) {
                anzahl = resultSet.getInt("Anzahl");
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
        return anzahl;
    }

}
