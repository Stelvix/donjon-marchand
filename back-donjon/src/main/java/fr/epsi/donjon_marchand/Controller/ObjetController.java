package fr.epsi.donjon_marchand.Controller;

import fr.epsi.donjon_marchand.Service.ObjetService;
import fr.epsi.donjon_marchand.dtos.ObjetDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/objets")
public class ObjetController {

    private final ObjetService objetService;

    public ObjetController(ObjetService objetService) {
        this.objetService = objetService;
    }

    @GetMapping
    public List<ObjetDto> listerObjets() {
        return objetService.listerObjets();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ObjetDto creerObjet(@Valid @RequestBody ObjetDto objet) {
        return objetService.creerObjet(objet);
    }
}
