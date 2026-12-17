package ma.uca.code212;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.time.Duration;
import java.util.Comparator;

public final class ServiceReservations {
    private final Map<String, String> catalogue = Map.of(
        "CAM-01", "Caméra", "VR-01", "Casque VR", "3D-01", "Imprimante 3D"
    );
    private final List<Reservation> reservations = new ArrayList<>();
    private long prochainId = 1;

    public Map<String, String> catalogue() {
        return catalogue;
    }

    public synchronized Reservation reserver(String code, String demandeur,
                                              LocalDateTime debut, LocalDateTime fin) {
        if (code == null || !catalogue.containsKey(code)) {
            throw new IllegalArgumentException("Matériel inconnu");
        }

        var nouvelle = new Reservation(prochainId, code, demandeur, debut, fin);
        if (reservations.stream().anyMatch(nouvelle::chevauche)) {
            throw new IllegalStateException("Créneau déjà occupé");
        }

        reservations.add(nouvelle);
        prochainId++;
        return nouvelle;
    }

    public synchronized boolean annuler(long id) {
        return reservations.removeIf(reservation -> reservation.id() == id);
    }

    public synchronized List<Reservation> lister() {
        return List.copyOf(reservations);
    }
    public synchronized List<Reservation> listerParMateriel(String materiel) {
        return reservations.stream()
                .filter(reservation -> reservation.materiel().equals(materiel))
                .toList();
    }

    public synchronized Map<String, Long> statistiquesDureeParMateriel() {
        Map<String, Long> resultat = new HashMap<>();
        for (Reservation r : reservations) {
            long minutes = Duration.between(r.debut(), r.fin()).toMinutes();
            resultat.merge(r.materiel(), minutes, Long::sum);
        }
        return resultat;
    }

    public synchronized String materielLePlusReserve() {
        return statistiquesDureeParMateriel().entrySet().stream()
                .max(Map.Entry.<String, Long>comparingByValue()
                        .thenComparing(Map.Entry.comparingByKey(Comparator.reverseOrder())))
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    public synchronized List<String> materielsSansReservation() {
        return catalogue.keySet().stream()
                .filter(code -> reservations.stream().noneMatch(r -> r.materiel().equals(code)))
                .sorted()
                .toList();
    }

    public synchronized long dureeTotaleMinutes(String materiel) {
        return reservations.stream()
                .filter(r -> r.materiel().equals(materiel))
                .mapToLong(r -> Duration.between(r.debut(), r.fin()).toMinutes())
                .sum();
    }

}
