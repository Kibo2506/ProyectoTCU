package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SecurityViewController {

    @GetMapping("/acceso-denegado")
    public String accesoDenegado(Model model) {
        model.addAttribute("mensaje", "Su rol no tiene permiso para acceder a esta sección del sistema.");
        return "error-acceso";
    }
}