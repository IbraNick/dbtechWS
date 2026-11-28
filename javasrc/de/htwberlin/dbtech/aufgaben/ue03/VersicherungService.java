package de.htwberlin.dbtech.aufgaben.ue03;

/*
  @author Ibrahim Nickel
 */

import de.htwberlin.dbtech.exceptions.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

/**
 * VersicherungJdbc
 */
public class VersicherungService implements IVersicherungService {
    private static final Logger L = LoggerFactory.getLogger(VersicherungService.class);
    private Connection connection;

    @Override
    public void setConnection(Connection connection) {
        this.connection = connection;
    }

    private Connection useConnection() {
        if (connection == null) {
            throw new DataException("Connection not set");
        }
        return connection;
    }

    //Erlaubte tabellen
    private static final Set<String> ALLOWED_TABLES = Set.of("vertrag", "deckungsart");

    @Override
    public void createDeckung(Integer vertragsId, Integer deckungsartId, BigDecimal deckungsbetrag) {

        if (!idExistingIn(vertragsId, "vertrag")) {
            throw new VertragExistiertNichtException(vertragsId);
        }
        if (!idExistingIn(deckungsartId, "deckungsart")) {
            throw new DeckungsartExistiertNichtException(deckungsartId);
        }
        if (!deckungsartPasstZumVertrag(vertragsId, deckungsartId)) {
            throw new DeckungsartPasstNichtZuProduktException(vertragsId, deckungsartId);
        }
        if (ungueltigerDeckungsbetrag(deckungsartId, deckungsbetrag)) {
            throw new UngueltigerDeckungsbetragException(deckungsbetrag);
        }
        if (deckungspreisNichtVorhanden(vertragsId, deckungsartId, deckungsbetrag)) {
            throw new DeckungspreisNichtVorhandenException(deckungsbetrag);
        }
        if (deckungsartNichtRegelkonform(vertragsId, deckungsartId, deckungsbetrag)) {
            throw new DeckungsartNichtRegelkonformException(deckungsartId);
        }

        String sql = "INSERT INTO deckung (vertrag_fk, deckungsart_fk, deckungsbetrag) VALUES (?, ?, ?)";
        PreparedStatement statement = null;

        try{
            statement = useConnection().prepareStatement(sql);
            statement.setInt(1, vertragsId);
            statement.setInt(2, deckungsartId);
            statement.setBigDecimal(3, deckungsbetrag);

            int rowsInserted = statement.executeUpdate();
            System.out.println("rowsInserted = " + rowsInserted);
        } catch (SQLException e) {
            throw new DataException(e.getMessage());
        }
    }

    /**
     * prüft, ob die id in der Tabelle existiert
     *
     * @param id eine id von der wir die anwesenheit prüfen
     * @param table die Tabelle in der sich die id befinden soll
     * @return true = id existiert || false = id existiert nicht
     */
    public boolean idExistingIn(Integer id, String table){
        if (!ALLOWED_TABLES.contains(table)) {
            throw new IllegalArgumentException("Ungültiger Tabellenname: " + table);
        }

        String sql = "SELECT count(id) as Anzahl FROM " + table + " where ID = ?";
        boolean check = false;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try{
            statement = useConnection().prepareStatement(sql);
            statement.setInt(1, id);
            resultSet = statement.executeQuery();
            if(resultSet.next()){
                check = resultSet.getBoolean("Anzahl");
            }
        } catch (SQLException e){
            throw new DataException(e.getMessage());
        }
        return check;
    }

    public boolean deckungsartPasstZumVertrag(Integer vertragsId,Integer deckungsartId){
        String sql = "SELECT count(d.id) as Anzahl FROM deckungsart d join produkt p on d.produkt_fk=p.id join vertrag v on p.id=v.produkt_fk WHERE d.id=? and v.id=?";
        boolean check = false;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try{
            statement = useConnection().prepareStatement(sql);
            statement.setInt(1, deckungsartId);
            statement.setInt(2, vertragsId);
            resultSet = statement.executeQuery();
            if(resultSet.next()){
                check = resultSet.getBoolean("Anzahl");
            }
        } catch (SQLException e){
            throw new DataException(e.getMessage());
        }
        return check;
    }

    public boolean ungueltigerDeckungsbetrag(Integer deckungsartId, BigDecimal deckungsbetrag) {
        String sql = "Select count(id) as Anzahl From deckungsbetrag where deckungsart_fk=? and deckungsbetrag=?";
        boolean ungueltig = false;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try{
            statement = useConnection().prepareStatement(sql);
            statement.setInt(1, deckungsartId);
            statement.setBigDecimal(2, deckungsbetrag);
            resultSet = statement.executeQuery();
            if(resultSet.next()) {
                if(resultSet.getInt("Anzahl") == 0){
                    ungueltig = true;
                }
            }
        } catch (SQLException e) {
            throw new DataException(e.getMessage());
        }
        return ungueltig;
    }

    public boolean deckungspreisNichtVorhanden(Integer vertragsId, Integer deckungsartId, BigDecimal deckungsbetrag) {
        String sql = "SELECT COUNT(p.id) AS Anzahl FROM deckungspreis p JOIN deckungsbetrag b ON p.deckungsbetrag_fk = b.id WHERE b.deckungsart_fk = ? AND b.deckungsbetrag = ? AND ( SELECT versicherungsbeginn FROM vertrag WHERE id = ? ) BETWEEN p.gueltig_von AND p.gueltig_bis;";
        boolean nichtVorhanden = false;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try{
            statement = useConnection().prepareStatement(sql);
            statement.setInt(1, deckungsartId);
            statement.setBigDecimal(2, deckungsbetrag);
            statement.setInt(3, vertragsId);
            resultSet = statement.executeQuery();
            if(resultSet.next()){
                if (resultSet.getInt("Anzahl") == 0){
                    nichtVorhanden = true;
                }
            }
        } catch (SQLException e) {
            throw new DataException(e.getMessage());
        }
        return nichtVorhanden;
    }

    public boolean deckungsartNichtRegelkonform(Integer vertragsId, Integer deckungsartId, BigDecimal deckungsbetrag) {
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
                "  END = 1;";
        boolean nichtRegelkonform = false;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            statement = useConnection().prepareStatement(sql);
            statement.setBigDecimal(1, deckungsbetrag);
            statement.setInt(2, vertragsId);
            statement.setInt(3, deckungsartId);
            resultSet = statement.executeQuery();
            if(resultSet.next()){
                if (resultSet.getInt("Anzahl") != 0){
                    nichtRegelkonform = true;
                }
            }
        }catch (SQLException e){
            throw new DataException(e.getMessage());
        }
        return nichtRegelkonform;
    }



}