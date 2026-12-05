package fr.epsi.donjon_marchand.Service;

import fr.epsi.donjon_marchand.Repository.ObjetRepository;
import fr.epsi.donjon_marchand.dtos.ObjetDto;
import fr.epsi.donjon_marchand.models.Objet;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ObjetService {

    private final ObjetRepository objetRepository;

    public ObjetService(ObjetRepository objetRepository) {
        this.objetRepository = objetRepository;
    }

    public List<ObjetDto> listerObjets() {
        List<Objet> objets = objetRepository.findAll();

        List<ObjetDto> resultat = new ArrayList<>();
        for (Objet objet : objets) {
            resultat.add(versDto(objet));
        }
        return resultat;
    }

    public ObjetDto creerObjet(ObjetDto dto) {
        Objet unObjet = new Objet();
        unObjet.setNom(dto.nom());
        unObjet.setDescription(dto.description());
        unObjet.setPrix(dto.prix());
        unObjet.setQuantiteStock(dto.quantiteStock());

        Objet savedObjet = objetRepository.save(unObjet);
        return versDto(savedObjet);
    }

    private ObjetDto versDto(Objet objet) {
        return new ObjetDto(
                objet.getId(),
                objet.getNom(),
                objet.getDescription(),
                objet.getPrix(),
                objet.getQuantiteStock()
        );
    }
}


