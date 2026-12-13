package de.htwberlin.dbtech.aufgaben.ue03.domain;

import java.time.LocalDate;

/**
 * Domain-Objekt für einen Datensatz der Tabelle Vertrag.
 */
public class Vertrag {

    private Integer id;
    private Integer produktFk;
    private Integer kundeFk;
    private LocalDate versicherungsbeginn;
    private LocalDate versicherungsende;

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

    public Integer getKundeFk() {
        return kundeFk;
    }

    public void setKundeFk(Integer kundeFk) {
        this.kundeFk = kundeFk;
    }

    public LocalDate getVersicherungsbeginn() {
        return versicherungsbeginn;
    }

    public void setVersicherungsbeginn(LocalDate versicherungsbeginn) {
        this.versicherungsbeginn = versicherungsbeginn;
    }

    public LocalDate getVersicherungsende() {
        return versicherungsende;
    }

    public void setVersicherungsende(LocalDate versicherungsende) {
        this.versicherungsende = versicherungsende;
    }

}
