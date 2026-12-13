package de.htwberlin.dbtech.aufgaben.ue03.dao;

import java.math.BigDecimal;

/**
 * DAO für den Zugriff auf die Tabelle Deckungspreis.
 */
public interface DeckungspreisDao {

    /**
     * Prüft, ob für den Deckungsbetrag der Deckungsart zum
     * Versicherungsbeginn des Vertrags ein gültiger Preis existiert.
     *
     * @param vertragsId      Primärschlüssel des Vertrags
     * @param deckungsartId   Primärschlüssel der Deckungsart
     * @param deckungsbetrag  der zu prüfende Deckungsbetrag
     * @return true, wenn ein gültiger Deckungspreis existiert
     */
    boolean existiertGueltigerPreis(Integer vertragsId, Integer deckungsartId, BigDecimal deckungsbetrag);

}
