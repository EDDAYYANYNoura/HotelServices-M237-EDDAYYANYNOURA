
package ma.est.hotelservices.service;

import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Vérifie si une chambre peut accepter une demande. */
public class DisponibiliteService {

    public boolean disponible(Chambre chambre, Demande demande,
                              List<Reservation> reservations) {

        if (!parametresValides(chambre, demande)) {
            return false;
        }

        if (!capaciteValide(chambre, demande)) {
            return false;
        }

        return !conflitExiste(chambre, demande, reservations);
    }

    private boolean parametresValides(
            Chambre chambre, Demande demande) {
        return chambre != null
                && demande != null
                && demande.datesValides();
    }

    private boolean capaciteValide(
            Chambre chambre, Demande demande) {
        return demande.getNombrePersonnes() > 0
                && demande.getNombrePersonnes() <= chambre.getCapacite();
    }

    private boolean conflitExiste(
            Chambre chambre,
            Demande demande,
            List<Reservation> reservations) {

        if (reservations == null) {
            return false;
        }

        for (Reservation reservation : reservations) {
            if (reservation.estEnConflit(chambre, demande)) {
                return true;
            }
        }

        return false;
    }
}