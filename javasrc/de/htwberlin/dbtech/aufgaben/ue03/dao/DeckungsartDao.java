package de.htwberlin.dbtech.aufgaben.ue03.dao;

import de.htwberlin.dbtech.aufgaben.ue03.domain.Deckungsart;

/**
 * DAO für den Zugriff auf die Tabelle Deckungsart.
 */
public interface DeckungsartDao {

    /**
     * Liefert die Deckungsart mit der gegebenen ID.
     *
     * @param deckungsartId Primärschlüssel der Deckungsart
     * @return die Deckungsart oder null, wenn keine Deckungsart mit der ID existiert
     */
    Deckungsart getDeckungsartById(Integer deckungsartId);

}
