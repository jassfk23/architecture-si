package tn.esprim.gestionfoyer.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import tn.esprim.gestionfoyer.entities.Bloc;
import tn.esprim.gestionfoyer.service.BlocServiceImpl;

import java.util.List;


@Tag(name = "Gestion de blocs")
@AllArgsConstructor
@RestController
@RequestMapping("/bloc")
public class BlocRestController {

    @Autowired
    private BlocServiceImpl blocService;

    @Operation(description = "Recuperer tous les blocs")
    @GetMapping("/retrieve-all-blocs")
    public List<Bloc> getBlocs() {
        List<Bloc> listBlocs = blocService.retrieveAllBlocs();
        return listBlocs;
    }

    @GetMapping("/retrieve-bloc/{blocId}")
    public Bloc retrieveBloc(@PathVariable Long blocId) {
        Bloc bloc = blocService.retrieveBloc(blocId);
        return bloc;
    }

    @PostMapping("/add-bloc")
    public Bloc addBloc(@RequestBody Bloc b) {
        Bloc bloc = blocService.addBloc(b);
        return bloc;
    }

    @DeleteMapping("/remove-bloc/{blocId}")
    public void removeBloc(@PathVariable Long blocId) {
        blocService.removeBloc(blocId);
    }

    @PutMapping("/modify-bloc")
    public Bloc modifyBloc(@RequestBody Bloc bloc) {
        return blocService.modifyBloc(bloc);
    }

    @PutMapping("/affecterChambres/{blocId}")
    public Bloc affecterChambresABloc(@PathVariable("blocId") Long idBloc,
                                      @RequestBody List<Long> numChambre){
        return blocService.affecterChambresABloc(numChambre,idBloc);
    }
}