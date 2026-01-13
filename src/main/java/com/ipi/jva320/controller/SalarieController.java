package com.ipi.jva320.controller;

import com.ipi.jva320.model.SalarieAideADomicile;
import com.ipi.jva320.service.SalarieAideADomicileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class SalarieController {

    @Autowired
    private SalarieAideADomicileService salarieService;

    @GetMapping("/salaries/{id}")
    public String detailSalarie(@PathVariable Long id, Model model) {

        SalarieAideADomicile salarie = salarieService.getSalarie(id);

        if (salarie == null) {
            // plus tard tu pourras renvoyer une page 404
            throw new RuntimeException("Salarié introuvable");
        }

        model.addAttribute("salarie", salarie);
        return "detail_Salarie"; // correspond à detail_Salarie.html
    }
}
