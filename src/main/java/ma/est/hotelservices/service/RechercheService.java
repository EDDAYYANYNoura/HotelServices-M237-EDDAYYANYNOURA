package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.List;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Recherche les chambres qui satisfont une demande. */
public class RechercheService {

    public List<Chambre> rechercher(List<Chambre> chambres,
                                    Demande demande,
                                    List<Reservation> reservations,
                                    DisponibiliteService disponibiliteService) {

        List<Chambre> resultat = new ArrayList<>();

        if (!parametresValides(chambres, demande, disponibiliteService)) {
            return resultat;
        }

        for (Chambre chambre : chambres) {
            if (disponibiliteService.disponible(
                    chambre, demande, reservations)) {
                resultat.add(chambre);
            }
        }

        return resultat;
    }

    private boolean parametresValides(
            List<Chambre> chambres,
            Demande demande,
            DisponibiliteService disponibiliteService) {

        return chambres != null
                && demande != null
                && demande.datesValides()
                && disponibiliteService != null;
    }

    public int convertirCapacite(String texte) {
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return 0;
        }
    }
}