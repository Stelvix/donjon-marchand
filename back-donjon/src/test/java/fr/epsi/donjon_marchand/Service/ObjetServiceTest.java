package fr.epsi.donjon_marchand.Service;

import fr.epsi.donjon_marchand.Exception.ObjetNotFoundException;
import fr.epsi.donjon_marchand.Repository.ObjetRepository;
import fr.epsi.donjon_marchand.dtos.ObjetDto;
import fr.epsi.donjon_marchand.models.Objet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

// mock du repo
@ExtendWith(MockitoExtension.class)
class ObjetServiceTest {

    @Mock
    private ObjetRepository objetRepository;

    @InjectMocks
    private ObjetService objetService;

    // on crée un objet
    @Test
    void creerObjet() {
        ObjetDto dto = new ObjetDto(null, "Potion", "Donne 50 PV", new BigDecimal("12.50"), 10);
        when(objetRepository.save(any(Objet.class))).thenAnswer(appel -> appel.getArgument(0));

        ObjetDto resultat = objetService.creerObjet(dto);

        assertEquals("Potion", resultat.nom());
        assertEquals(new BigDecimal("12.50"), resultat.prix());
    }

    // si il y aucun objet dans la bdd
    @Test
    void listerObjets_listeVide() {
        when(objetRepository.findAll()).thenReturn(List.of());

        assertTrue(objetService.listerObjets().isEmpty());
    }

    // objet inexistant
    @Test
    void trouverObjet_inexistant() {
        when(objetRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ObjetNotFoundException.class, () -> objetService.trouverObjet(99L));
    }
}
