package fr.epsi.donjon_marchand.Service;

import fr.epsi.donjon_marchand.Exception.CommandeNotFoundException;
import fr.epsi.donjon_marchand.Exception.ObjetNotFoundException;
import fr.epsi.donjon_marchand.Repository.CommandeRepository;
import fr.epsi.donjon_marchand.Repository.ObjetRepository;
import fr.epsi.donjon_marchand.dtos.CommandeDtos;
import fr.epsi.donjon_marchand.dtos.CreationCommandeDto;
import fr.epsi.donjon_marchand.dtos.CreationCommandeDto.LigneCreation;
import fr.epsi.donjon_marchand.models.Commande;
import fr.epsi.donjon_marchand.models.Objet;
import fr.epsi.donjon_marchand.models.StatutCommande;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommandeServiceTest {

    @Mock
    private CommandeRepository commandeRepository;

    @Mock
    private ObjetRepository objetRepository;

    @InjectMocks
    private CommandeService commandeService;

    private Objet creerObjet(Long id, String nom, String prix) {
        Objet objet = new Objet();
        objet.setId(id);
        objet.setNom(nom);
        objet.setPrix(prix == null ? null : new BigDecimal(prix));
        return objet;
    }

    // cas nominal

    @Test
    void creerCommandeCalculeLeTotalEtSauvegarde() {
        // given
        when(objetRepository.findById(1L)).thenReturn(Optional.of(creerObjet(1L, "Epee de Dragan", "10.00")));
        when(objetRepository.findById(2L)).thenReturn(Optional.of(creerObjet(2L, "Potion", "2.50")));
        // le mock renvoie la commande qu'on lui donne
        when(commandeRepository.save(any(Commande.class))).thenAnswer(appel -> appel.getArgument(0));

        CreationCommandeDto dto = new CreationCommandeDto(List.of(
                new LigneCreation(1L, 2),
                new LigneCreation(2L, 4)
        ));

        // when
        CommandeDtos resultat = commandeService.creatCommande(dto);

        // then : 2 x 10.00 + 4 x 2.50 = 30.00
        assertEquals(0, new BigDecimal("30.00").compareTo(resultat.prix));
        assertEquals(StatutCommande.EN_ATTENTE, resultat.statut);
        assertEquals(2, resultat.lignes.size());
        verify(commandeRepository).save(any(Commande.class));
    }

    @Test
    void creerCommandeGardeLePrixUnitaireDeLObjet() {
        when(objetRepository.findById(1L)).thenReturn(Optional.of(creerObjet(1L, "Bouclier", "15.00")));
        when(commandeRepository.save(any(Commande.class))).thenAnswer(appel -> appel.getArgument(0));

        CommandeDtos resultat = commandeService.creatCommande(
                new CreationCommandeDto(List.of(new LigneCreation(1L, 3))));

        assertEquals("Bouclier", resultat.lignes.get(0).nomObjet);
        assertEquals(0, new BigDecimal("15.00").compareTo(resultat.lignes.get(0).prixUnitaire));
    }

    @Test
    void trouverCommandeParIdRenvoieLaCommande() {
        Commande commande = new Commande();
        commande.setId_Commande(1L);
        commande.setStatut(StatutCommande.EN_ATTENTE);
        when(commandeRepository.findById(1L)).thenReturn(Optional.of(commande));

        CommandeDtos resultat = commandeService.getCommandeById(1L);

        assertEquals(1L, resultat.id);
        assertEquals(StatutCommande.EN_ATTENTE, resultat.statut);
    }

    @Test
    void listerLesCommandesLesRenvoieToutes() {
        when(commandeRepository.findAll()).thenReturn(List.of(new Commande(), new Commande()));

        List<CommandeDtos> resultat = commandeService.getAllCommandes();

        assertEquals(2, resultat.size());
    }

    @Test
    void modifierStatutChangeLeStatut() {
        Commande commande = new Commande();
        commande.setStatut(StatutCommande.EN_ATTENTE);
        when(commandeRepository.findById(1L)).thenReturn(Optional.of(commande));
        when(commandeRepository.save(commande)).thenReturn(commande);

        CommandeDtos resultat = commandeService.modifierStatut(1L, StatutCommande.VALIDEE);

        assertEquals(StatutCommande.VALIDEE, resultat.statut);
    }

    // cas limites

    @Test
    void creerCommandeAvecUnObjetGratuitDonneUnTotalAZero() {
        when(objetRepository.findById(1L)).thenReturn(Optional.of(creerObjet(1L, "Caillou", "0")));
        when(commandeRepository.save(any(Commande.class))).thenAnswer(appel -> appel.getArgument(0));

        CommandeDtos resultat = commandeService.creatCommande(
                new CreationCommandeDto(List.of(new LigneCreation(1L, 5))));

        assertEquals(0, BigDecimal.ZERO.compareTo(resultat.prix));
    }

    @Test
    void listerLesCommandesSansCommandeRenvoieUneListeVide() {
        when(commandeRepository.findAll()).thenReturn(List.of());

        assertTrue(commandeService.getAllCommandes().isEmpty());
    }

    // scénarios d'erreur

    @Test
    void creerCommandeAvecUnObjetInexistantEchoue() {
        when(objetRepository.findById(99L)).thenReturn(Optional.empty());

        CreationCommandeDto dto = new CreationCommandeDto(List.of(new LigneCreation(99L, 1)));

        assertThrows(ObjetNotFoundException.class, () -> commandeService.creatCommande(dto));
        verify(commandeRepository, never()).save(any());
    }

    @Test
    void creerCommandeAvecUnObjetSansPrixEchoue() {
        when(objetRepository.findById(1L)).thenReturn(Optional.of(creerObjet(1L, "Objet mystere", null)));

        CreationCommandeDto dto = new CreationCommandeDto(List.of(new LigneCreation(1L, 1)));

        assertThrows(IllegalArgumentException.class, () -> commandeService.creatCommande(dto));
        verify(commandeRepository, never()).save(any());
    }

    @Test
    void trouverUneCommandeInexistanteEchoue() {
        when(commandeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CommandeNotFoundException.class, () -> commandeService.getCommandeById(99L));
    }


    @Test
    void modifierLeStatutDUneCommandeInexistanteEchoue() {
        when(commandeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CommandeNotFoundException.class,
                () -> commandeService.modifierStatut(99L, StatutCommande.ANNULEE));
        verify(commandeRepository, never()).save(any());
    }
}
