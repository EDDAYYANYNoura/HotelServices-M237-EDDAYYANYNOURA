
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RechercheServiceTestIsole {

    @Mock
    private DisponibiliteService mockDispo;

    private final RechercheService service = new RechercheService();

    @Test
    void seuleLaChambreSansConflitEstRetournee() {

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);

        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);

        when(mockDispo.disponible(eq(ch101), eq(demande), anyList()))
                .thenReturn(false);

        when(mockDispo.disponible(eq(ch102), eq(demande), anyList()))
                .thenReturn(true);

        List<Chambre> resultat = service.rechercher(
                List.of(ch101, ch102), demande, List.of(), mockDispo);

        assertEquals(1, resultat.size());
        assertEquals("CH102", resultat.get(0).getNumero());
    }

    @Test
    void aucuneChambreDisponible_verifieAppelsSurToutesLesChambres() {

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 2);
        Chambre ch103 = new Chambre("CH103", 2);

        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);

        when(mockDispo.disponible(any(Chambre.class),
                eq(demande), anyList())).thenReturn(false);

        List<Chambre> resultat = service.rechercher(
                List.of(ch101, ch102, ch103),
                demande, List.of(), mockDispo);

        assertTrue(resultat.isEmpty());

        verify(mockDispo, times(3))
                .disponible(any(Chambre.class), eq(demande), anyList());
    }

    @Test
    void demandeInvalide_neSollicitePasDisponibiliteService() {

        Chambre ch101 = new Chambre("CH101", 2);

        Demande demandeInvalide = new Demande(
                LocalDate.of(2027, 6, 15),
                LocalDate.of(2027, 6, 10), 2);

        List<Chambre> resultat = service.rechercher(
                List.of(ch101), demandeInvalide, List.of(), mockDispo);

        assertTrue(resultat.isEmpty());

        verifyNoInteractions(mockDispo);
    }
}
