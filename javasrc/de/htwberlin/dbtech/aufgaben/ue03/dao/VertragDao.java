package de.htwberlin.dbtech.aufgaben.ue03.dao;

import de.htwberlin.dbtech.aufgaben.ue03.domain.Vertrag;

/**
 * DAO für den Zugriff auf die Tabelle Vertrag.
 */
public interface VertragDao {

    /**
     * Liefert den Vertrag mit der gegebenen ID.
     *
     * @param vertragsId Primärschlüssel des Vertrags
     * @return der Vertrag oder null, wenn kein Vertrag mit der ID existiert
     */
    Vertrag getVertragById(Integer vertragsId);

}
