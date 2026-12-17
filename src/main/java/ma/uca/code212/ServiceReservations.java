package ma.uca.code212;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.time.Duration;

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
            if (minutes <= 0) {
                continue;
            }
            String cle = r.materiel();
            if (resultat.containsKey(cle)) {
                resultat.put(cle, resultat.get(cle) + minutes);
            } else {
                resultat.put(cle, minutes);
            }
        }
        return resultat;
    }

    public synchronized String materielLePlusReserve() {
        Map<String, Long> stats = statistiquesDureeParMateriel();
        String meilleur = null;
        long max = -1;
        for (Map.Entry<String, Long> e : stats.entrySet()) {
            if (e.getValue() > max) {
                max = e.getValue();
                meilleur = e.getKey();
            } else if (e.getValue() == max && meilleur != null
                    && e.getKey().compareTo(meilleur) < 0) {
                meilleur = e.getKey();
            }
        }
        return meilleur;
    }

    public synchronized List<String> materielsSansReservation() {
        List<String> libres = new ArrayList<>();
        for (String code : catalogue.keySet()) {
            boolean trouve = false;
            for (Reservation r : reservations) {
                if (r.materiel().equals(code)) {
                    trouve = true;
                    break;
                }
            }
            if (!trouve) {
                libres.add(code);
            }
        }
        if (libres.isEmpty()) {
            return List.of();
        }
        libres.sort(String::compareTo);
        return libres;
    }

    public synchronized long dureeTotaleMinutes(String materiel) {
        long total = 0;
        for (Reservation r : reservations) {
            if (r.materiel().equals(materiel)) {
                long minutes = Duration.between(r.debut(), r.fin()).toMinutes();
                if (minutes > 0) {
                    total += minutes;
                }
            }
        }
        return total;
    }

}
