package ma.uca.code212;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ServiceReservationsTest {
    private final ServiceReservations service = new ServiceReservations();
    private final LocalDateTime debut = LocalDateTime.of(2026, 12, 15, 9, 0);

    @Test
    void reservationValideApparaitDansLaListe() {
        var reservation = service.reserver("CAM-01", "Equipe A", debut, debut.plusHours(1));
        assertEquals(1, service.lister().size());
        assertEquals(reservation, service.lister().get(0));
    }

    @Test
    void chevauchementPourLeMemeMaterielEstRefuse() {
        service.reserver("CAM-01", "Equipe A", debut, debut.plusHours(1));
        assertThrows(IllegalStateException.class, () ->
                service.reserver("CAM-01", "Equipe B", debut.plusMinutes(30), debut.plusHours(2)));
    }

    @Test
    void creneauxAdjacentsSontAutorises() {
        service.reserver("CAM-01", "Equipe A", debut, debut.plusHours(1));
        service.reserver("CAM-01", "Equipe B", debut.plusHours(1), debut.plusHours(2));
        assertEquals(2, service.lister().size());
    }

    @Test
    void materielsDistinctsPeuventEtreReservesEnMemeTemps() {
        service.reserver("CAM-01", "Equipe A", debut, debut.plusHours(1));
        service.reserver("VR-01", "Equipe B", debut, debut.plusHours(1));
        assertEquals(2, service.lister().size());
    }

    @Test
    void annulerLibereLeCreneau() {
        var reservation = service.reserver("CAM-01", "Equipe A", debut, debut.plusHours(1));
        assertTrue(service.annuler(reservation.id()));
        assertFalse(service.annuler(reservation.id()));
        assertDoesNotThrow(() -> service.reserver("CAM-01", "Equipe B", debut, debut.plusHours(1)));
    }

    @Test
    void refuseUnMaterielInconnu() {
        assertThrows(IllegalArgumentException.class, () ->
                service.reserver("INCONNU", "Equipe A", debut, debut.plusHours(1)));
    }

    @Test
    void refuseUnCreneauSansDuree() {
        assertThrows(IllegalArgumentException.class, () ->
                service.reserver("CAM-01", "Equipe A", debut, debut));
    }

    @Test
    void refuseUnDemandeurVide() {
        assertThrows(IllegalArgumentException.class, () ->
                service.reserver("CAM-01", " ", debut, debut.plusHours(1)));
    }

    @Test
    void listerParMaterielRetourneUniquementLesReservationsDuMateriel() {
        service.reserver("CAM-01", "Equipe A", debut, debut.plusHours(1));
        service.reserver("VR-01", "Equipe B", debut, debut.plusHours(1));

        var resultat = service.listerParMateriel("CAM-01");

        assertEquals(1, resultat.size());
        assertEquals("CAM-01", resultat.get(0).materiel());
    }

    @Test
    void listerParMaterielRetourneListeVideSiAucuneReservation() {
        var resultat = service.listerParMateriel("3D-01");

        assertTrue(resultat.isEmpty());
    }

    @Test
    void statistiquesDureeParMaterielCalculeLesMinutes() {
        var s = new ServiceReservations();
        var t = LocalDateTime.of(2026, 1, 10, 9, 0);
        s.reserver("CAM-01", "Ali", t, t.plusMinutes(60));
        s.reserver("CAM-01", "Sara", t.plusHours(2), t.plusHours(2).plusMinutes(30));
        s.reserver("VR-01", "Omar", t, t.plusMinutes(45));

        var stats = s.statistiquesDureeParMateriel();

        assertEquals(90L, stats.get("CAM-01"));
        assertEquals(45L, stats.get("VR-01"));
        assertFalse(stats.containsKey("3D-01"));
    }

    @Test
    void statistiquesVidesSansReservation() {
        assertTrue(new ServiceReservations().statistiquesDureeParMateriel().isEmpty());
    }

    @Test
    void materielLePlusReserveRetourneLeMax() {
        var s = new ServiceReservations();
        var t = LocalDateTime.of(2026, 1, 10, 9, 0);
        s.reserver("CAM-01", "Ali", t, t.plusMinutes(30));
        s.reserver("VR-01", "Omar", t, t.plusMinutes(120));

        assertEquals("VR-01", s.materielLePlusReserve());
    }

    @Test
    void materielLePlusReserveNullSiAucuneReservation() {
        assertNull(new ServiceReservations().materielLePlusReserve());
    }

    @Test
    void egaliteDeDureeChoisitLeCodeAlphabetiquementPremier() {
        var s = new ServiceReservations();
        var t = LocalDateTime.of(2026, 1, 10, 9, 0);
        s.reserver("VR-01", "Omar", t, t.plusMinutes(60));
        s.reserver("CAM-01", "Ali", t, t.plusMinutes(60));

        assertEquals("CAM-01", s.materielLePlusReserve());
    }

    @Test
    void materielsSansReservationListeLesLibres() {
        var s = new ServiceReservations();
        var t = LocalDateTime.of(2026, 1, 10, 9, 0);
        s.reserver("CAM-01", "Ali", t, t.plusMinutes(60));

        assertEquals(List.of("3D-01", "VR-01"), s.materielsSansReservation());
    }

    @Test
    void materielsSansReservationVideSiToutEstReserve() {
        var s = new ServiceReservations();
        var t = LocalDateTime.of(2026, 1, 10, 9, 0);
        s.reserver("CAM-01", "Ali", t, t.plusMinutes(60));
        s.reserver("VR-01", "Sara", t, t.plusMinutes(60));
        s.reserver("3D-01", "Omar", t, t.plusMinutes(60));

        assertTrue(s.materielsSansReservation().isEmpty());
    }

    @Test
    void dureeTotaleMinutesAdditionneLesReservationsDuMateriel() {
        var s = new ServiceReservations();
        var t = LocalDateTime.of(2026, 1, 10, 9, 0);
        s.reserver("CAM-01", "Ali", t, t.plusMinutes(60));
        s.reserver("CAM-01", "Sara", t.plusHours(3), t.plusHours(3).plusMinutes(15));
        s.reserver("VR-01", "Omar", t, t.plusMinutes(200));

        assertEquals(75L, s.dureeTotaleMinutes("CAM-01"));
        assertEquals(0L, s.dureeTotaleMinutes("3D-01"));
    }
}