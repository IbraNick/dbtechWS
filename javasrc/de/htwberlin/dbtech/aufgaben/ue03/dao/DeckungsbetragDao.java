package de.htwberlin.dbtech.aufgaben.ue03.dao;

import java.math.BigDecimal;

/**
 * DAO für den Zugriff auf die Tabelle Deckungsbetrag.
 */
public interface DeckungsbetragDao {

    /**
     * Prüft, ob für die Deckungsart ein Deckungsbetrag mit dem gegebenen
     * Wert in der Tabelle Deckungsbetrag hinterlegt ist.
     *
     * @param deckungsartId    Primärschlüssel der Deckungsart
     * @param deckungsbetrag   der zu prüfende Deckungsbetrag
     * @return true, wenn der Betrag für die Deckungsart existiert
     */
    boolean existiertZulaessigerBetrag(Integer deckungsartId, BigDecimal deckungsbetrag);

}
