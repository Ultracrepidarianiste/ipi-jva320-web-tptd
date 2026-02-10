package com.ipi.jva320.controller;

import com.ipi.jva320.exception.SalarieException;
import com.ipi.jva320.model.SalarieAideADomicile;
import com.ipi.jva320.service.SalarieAideADomicileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Controller
public class SalarieController {

    @Autowired
    private SalarieAideADomicileService salarieService;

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

    @GetMapping("/salaries/{id}")
    public String detailSalarie(@PathVariable Long id, Model model) {

        SalarieAideADomicile salarie = salarieService.getSalarie(id);

        if (salarie == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Salarié introuvable avec l'id " + id
            );
        }

        model.addAttribute("salarie", salarie);
        return "detail_Salarie";
    }

    @PostMapping("/salaries/{id}")
    public String updateSalarie(
            @PathVariable Long id,
            @ModelAttribute SalarieAideADomicile salarie,
            Model model) {

        try {
            // sécurité : on force l'id venant de l'URL
            salarie.setId(id);
            salarieService.updateSalarieAideADomicile(salarie);
        } catch (SalarieException e) {
            model.addAttribute("globalError", e.getMessage());
            model.addAttribute("salarie", salarie);
            return "detail_Salarie";
        }

        return "redirect:/salaries/" + id;
    }

    @GetMapping("/salaries/aide/new")
    public String newSalarie(Model model) {
        model.addAttribute("salarie", new SalarieAideADomicile());
        return "detail_Salarie";
    }

    @PostMapping("/salaries/save")
    public String saveSalarie(
            @ModelAttribute SalarieAideADomicile salarie,
            Model model) {

        try {
            salarieService.creerSalarieAideADomicile(salarie);
        } catch (SalarieException e) {
            model.addAttribute("globalError", e.getMessage());
            model.addAttribute("salarie", salarie);
            return "detail_Salarie";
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

        Sort sort = sortDirection.equalsIgnoreCase("ASC")
                ? Sort.by(sortProperty).ascending()
                : Sort.by(sortProperty).descending();

        Pageable pageable = PageRequest.of(page, size, sort);


        if (nom != null && !nom.isBlank()) {

            List<SalarieAideADomicile> resultats =
                    salarieService.getSalaries(nom);

            model.addAttribute("dynamic", true);
            model.addAttribute("recherche", nom);

            if (resultats.isEmpty()) {
                model.addAttribute("salaries", List.of());
                model.addAttribute("errorMessage",
                        "Aucun salarié trouvé pour : " + nom);
                return "list";
            }

            model.addAttribute("salaries", resultats);
            return "list";
        }


        Page<SalarieAideADomicile> salariesPage =
                salarieService.getSalaries(pageable);

        model.addAttribute("salaries", salariesPage.getContent());
        model.addAttribute("salariesPage", salariesPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("size", size);
        model.addAttribute("sortDirection", sortDirection);
        model.addAttribute("sortProperty", sortProperty);

        return "list";
    }

    @GetMapping("/salaries/{id}/delete")
    public String deleteSalarie(@PathVariable Long id, Model model) {

        try {
            salarieService.deleteSalarieAideADomicile(id);
        } catch (SalarieException e) {
            model.addAttribute("globalError", e.getMessage());
            model.addAttribute("salarie", salarieService.getSalarie(id));
            return "detail_Salarie";
        }

        return "redirect:/salaries";
    }
}
