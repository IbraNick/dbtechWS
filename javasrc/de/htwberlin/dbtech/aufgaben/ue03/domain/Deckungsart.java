package de.htwberlin.dbtech.aufgaben.ue03.domain;

/**
 * Domain-Objekt für einen Datensatz der Tabelle Deckungsart.
 */
public class Deckungsart {

    private Integer id;
    private Integer produktFk;
    private String kurzBez;
    private String bez;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getProduktFk() {
        return produktFk;
    }

    public void setProduktFk(Integer produktFk) {
        this.produktFk = produktFk;
    }

    public String getKurzBez() {
        return kurzBez;
    }

    public void setKurzBez(String kurzBez) {
        this.kurzBez = kurzBez;
    }

    public String getBez() {
        return bez;
    }

    public void setBez(String bez) {
        this.bez = bez;
    }

}
