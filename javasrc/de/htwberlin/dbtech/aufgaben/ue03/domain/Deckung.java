package de.htwberlin.dbtech.aufgaben.ue03.domain;

import java.math.BigDecimal;

/**
 * Domain-Objekt für einen Datensatz der Tabelle Deckung.
 */
public class Deckung {

    private final Integer vertragFk;
    private final Integer deckungsartFk;
    private final BigDecimal deckungsbetrag;

    public Deckung(Integer vertragFk, Integer deckungsartFk, BigDecimal deckungsbetrag) {
        this.vertragFk = vertragFk;
        this.deckungsartFk = deckungsartFk;
        this.deckungsbetrag = deckungsbetrag;
    }

    public Integer getVertragFk() {
        return vertragFk;
    }

    public Integer getDeckungsartFk() {
        return deckungsartFk;
    }

    public BigDecimal getDeckungsbetrag() {
        return deckungsbetrag;
    }

}
