package de.htwberlin.dbtech.aufgaben.ue03.dao;

import java.math.BigDecimal;

/**
 * DAO für den Zugriff auf die Tabelle Ablehnungsregel.
 */
public interface AblehnungsregelDao {

    /**
     * Zählt die Ablehnungsregeln der Deckungsart, die für den Kunden des
     * Vertrags (Alter) und den Deckungsbetrag zutreffen.
     *
     * @param vertragsId     Primärschlüssel des Vertrags
     * @param deckungsartId  Primärschlüssel der Deckungsart
     * @param deckungsbetrag der zu prüfende Deckungsbetrag
     * @return Anzahl der zutreffenden Ablehnungsregeln
     */
    int countRegelverletzungen(Integer vertragsId, Integer deckungsartId, BigDecimal deckungsbetrag);

}
