package de.htwberlin.dbtech.aufgaben.ue03;

/*
  @author Ibrahim Nickel
  @author Dennis Habekost
  @author Theo Brunner
 */

import java.math.BigDecimal;
import java.sql.Connection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.htwberlin.dbtech.aufgaben.ue03.dao.AblehnungsregelDao;
import de.htwberlin.dbtech.aufgaben.ue03.dao.AblehnungsregelDaoImpl;
import de.htwberlin.dbtech.aufgaben.ue03.dao.DeckungDao;
import de.htwberlin.dbtech.aufgaben.ue03.dao.DeckungDaoImpl;
import de.htwberlin.dbtech.aufgaben.ue03.dao.DeckungsartDao;
import de.htwberlin.dbtech.aufgaben.ue03.dao.DeckungsartDaoImpl;
import de.htwberlin.dbtech.aufgaben.ue03.dao.DeckungsbetragDao;
import de.htwberlin.dbtech.aufgaben.ue03.dao.DeckungsbetragDaoImpl;
import de.htwberlin.dbtech.aufgaben.ue03.dao.DeckungspreisDao;
import de.htwberlin.dbtech.aufgaben.ue03.dao.DeckungspreisDaoImpl;
import de.htwberlin.dbtech.aufgaben.ue03.dao.VertragDao;
import de.htwberlin.dbtech.aufgaben.ue03.dao.VertragDaoImpl;
import de.htwberlin.dbtech.aufgaben.ue03.domain.Deckung;
import de.htwberlin.dbtech.aufgaben.ue03.domain.Deckungsart;
import de.htwberlin.dbtech.aufgaben.ue03.domain.Vertrag;
import de.htwberlin.dbtech.exceptions.DataException;
import de.htwberlin.dbtech.exceptions.DeckungsartExistiertNichtException;
import de.htwberlin.dbtech.exceptions.DeckungsartNichtRegelkonformException;
import de.htwberlin.dbtech.exceptions.DeckungsartPasstNichtZuProduktException;
import de.htwberlin.dbtech.exceptions.DeckungspreisNichtVorhandenException;
import de.htwberlin.dbtech.exceptions.UngueltigerDeckungsbetragException;
import de.htwberlin.dbtech.exceptions.VertragExistiertNichtException;

/**
 * VersicherungService
 *
 * Aufbau nach dem DAO Pattern (Data Access Object):
 * Der Service enthält nur die Geschäftslogik. Der gesamte Datenbankzugriff
 * liegt in den DAOs (Paket dao), die mit Domain-Objekten (Paket domain)
 * arbeiten. Der Service trifft die fachlichen Entscheidungen, die DAOs
 * beantworten Datenfragen.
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

    @Override
    public void createDeckung(Integer vertragsId, Integer deckungsartId, BigDecimal deckungsbetrag) {
        L.info("vertragsId: " + vertragsId);
        L.info("deckungsartId: " + deckungsartId);
        L.info("deckungsbetrag: " + deckungsbetrag);

        // DAOs erstellen
        VertragDao vertragDao = new VertragDaoImpl(useConnection());
        DeckungsartDao deckungsartDao = new DeckungsartDaoImpl(useConnection());
        DeckungsbetragDao deckungsbetragDao = new DeckungsbetragDaoImpl(useConnection());
        DeckungspreisDao deckungspreisDao = new DeckungspreisDaoImpl(useConnection());
        AblehnungsregelDao ablehnungsregelDao = new AblehnungsregelDaoImpl(useConnection());
        DeckungDao deckungDao = new DeckungDaoImpl(useConnection());

        // Domain-Objekte laden
        Vertrag vertrag = vertragDao.getVertragById(vertragsId);
        if (vertrag == null) {
            throw new VertragExistiertNichtException(vertragsId);
        }

        Deckungsart deckungsart = deckungsartDao.getDeckungsartById(deckungsartId);
        if (deckungsart == null) {
            throw new DeckungsartExistiertNichtException(deckungsartId);
        }

        // Geschäftslogik: Deckungsart muss zum Produkt des Vertrags passen
        if (!deckungsart.getProduktFk().equals(vertrag.getProduktFk())) {
            throw new DeckungsartPasstNichtZuProduktException(vertragsId, deckungsartId);
        }

        // Datenfragen an die DAOs, Entscheidungen bleiben im Service
        if (!deckungsbetragDao.existiertZulaessigerBetrag(deckungsartId, deckungsbetrag)) {
            throw new UngueltigerDeckungsbetragException(deckungsbetrag);
        }
        if (!deckungspreisDao.existiertGueltigerPreis(vertragsId, deckungsartId, deckungsbetrag)) {
            throw new DeckungspreisNichtVorhandenException(deckungsbetrag);
        }
        if (ablehnungsregelDao.countRegelverletzungen(vertragsId, deckungsartId, deckungsbetrag) > 0) {
            throw new DeckungsartNichtRegelkonformException(deckungsartId);
        }

        deckungDao.insertDeckung(new Deckung(vertragsId, deckungsartId, deckungsbetrag));

        L.info("ende");
    }

}
