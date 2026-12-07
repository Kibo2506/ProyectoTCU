package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.controller;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.service.ComedorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/comedor/escaner")
public class ComedorEscanerController {

    public record RespuestaEscaneo(String tipo, String mensaje, long totalHoy) {}

    private final ComedorService comedorService;

    public ComedorEscanerController(ComedorService comedorService) {
        this.comedorService = comedorService;
    }

    @GetMapping
    public String mostrar(Model model) {
        model.addAttribute("totalHoy", comedorService.totalHoy());
        return "escaner";
    }

    @PostMapping("/registrar")
    @ResponseBody
    public RespuestaEscaneo registrar(@RequestParam String codigo) {
        ComedorService.ResultadoEscaneo r = comedorService.registrarPorCodigoCarnet(codigo);
        return new RespuestaEscaneo(r.tipo(), r.mensaje(), comedorService.totalHoy());
    }
}