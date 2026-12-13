package de.htwberlin.dbtech.aufgaben.ue03.dao;

import de.htwberlin.dbtech.aufgaben.ue03.domain.Deckung;

/**
 * DAO für den Zugriff auf die Tabelle Deckung.
 */
public interface DeckungDao {

    /**
     * Speichert die Deckung in der Datenbank.
     *
     * @param deckung die zu speichernde Deckung
     */
    void insertDeckung(Deckung deckung);

}
