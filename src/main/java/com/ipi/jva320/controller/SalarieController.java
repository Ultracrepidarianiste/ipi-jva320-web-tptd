package com.ipi.jva320.controller;

import com.ipi.jva320.model.SalarieAideADomicile;
import com.ipi.jva320.service.SalarieAideADomicileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Controller
public class SalarieController {

    @GetMapping("/salaries/test")
    public String detailSalarieTest(Model model) {

        SalarieAideADomicile aide = new SalarieAideADomicile(
                "Jeannette Dupontelle",
                LocalDate.of(2021, 7, 1),
                LocalDate.now(),
                0, 0,
                10, 1, 0
        );

        model.addAttribute("salarie", aide);
        return "detail_Salarie";
    }


    @Autowired
    private SalarieAideADomicileService salarieService;

    @GetMapping("/salaries/{id}")
    public String detailSalarie(@PathVariable Long id, Model model) {

        SalarieAideADomicile salarie = salarieService.getSalarie(id);

        if (salarie == null) {
            throw new RuntimeException("Salarié introuvable");
        }

        model.addAttribute("salarie", salarie);
        return "detail_Salarie";
    }
    @PostMapping("/salaries/{id}")
    public String updateSalarie(@PathVariable Long id, SalarieAideADomicile salarie) {
        try {
            salarieService.updateSalarieAideADomicile(salarie);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return "redirect:/salaries/" + id;
    }

    @GetMapping("/salaries/aide/new")
    public String newSalarie(Model model) {
        model.addAttribute("salarie", new SalarieAideADomicile());
        return "detail_Salarie";
    }


    @PostMapping("/salaries/save")
    public String saveSalarie(SalarieAideADomicile salarie) {
        try {
            salarieService.creerSalarieAideADomicile(salarie);
        } catch (Exception e) {
            // plus tard tu pourras afficher une erreur dans la vue
            throw new RuntimeException(e);
        }

        return "redirect:/salaries/" + salarie.getId();
    }

    @GetMapping("/salaries")
    public String listSalaries(
            @RequestParam(required = false) String nom,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "ASC") String sortDirection,
            @RequestParam(defaultValue = "nom") String sortProperty,
            Model model) {

        // TRI
        Sort sort = sortDirection.equalsIgnoreCase("ASC")
                ? Sort.by(sortProperty).ascending()
                : Sort.by(sortProperty).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        // 🔍 CAS 1 : recherche simple (nom fourni, pas de pagination)
        if (nom != null && !nom.isBlank() && page == 0) {
            List<SalarieAideADomicile> resultats = salarieService.getSalaries(nom);

            if (resultats.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Aucun salarié trouvé pour : " + nom);
            }

            model.addAttribute("salaries", resultats);
            model.addAttribute("recherche", nom);
            return "list";
        }

        // 🔍 CAS 2 : recherche + pagination
        if (nom != null && !nom.isBlank()) {
            List<SalarieAideADomicile> resultats = salarieService.getSalaries(nom, pageable);

            if (resultats.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Aucun salarié trouvé pour : " + nom);
            }

            model.addAttribute("salaries", resultats);
            model.addAttribute("recherche", nom);
            return "list";
        }

        // 🔍 CAS 3 : liste normale paginée
        Page<SalarieAideADomicile> salariesPage = salarieService.getSalaries(pageable);

        model.addAttribute("salariesPage", salariesPage);
        model.addAttribute("salaries", salariesPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("size", size);
        model.addAttribute("sortDirection", sortDirection);
        model.addAttribute("sortProperty", sortProperty);
        model.addAttribute("nextSortDirection",
                sortDirection.equalsIgnoreCase("ASC") ? "DESC" : "ASC");

        return "list";
    }

    @GetMapping("/salaries/{id}/delete")
    public String deleteSalarie(@PathVariable Long id, Model model) {

        try {
            salarieService.deleteSalarieAideADomicile(id);
        } catch (Exception e) {
            // On renvoie vers la page de détail avec une erreur globale
            model.addAttribute("globalError", e.getMessage());
            model.addAttribute("salarie", salarieService.getSalarie(id));
            return "detail_Salarie";
        }

        return "redirect:/salaries?page=0&size=10&sortProperty=nom&sortDirection=ASC";
    }


}
