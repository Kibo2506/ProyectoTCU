package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.controller;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Estudiante;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.service.EstudianteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/carnets")
public class CarnetController {

    private final EstudianteService estudianteService;

    public CarnetController(EstudianteService estudianteService) {
        this.estudianteService = estudianteService;
    }

    @GetMapping
    public String listar(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("q", q);
        model.addAttribute("estudiantes", estudianteService.buscarActivos(q.trim()));
        return "carnets";
    }

    @GetMapping("/siguiente")
    public String siguiente(@RequestParam(defaultValue = "0") Long despues, RedirectAttributes redirect) {
        Optional<Estudiante> sig = estudianteService.siguienteSinCarnet(despues);
        if (sig.isEmpty()) {
            redirect.addFlashAttribute("tipo", "ok");
            redirect.addFlashAttribute("mensaje", "No quedan más estudiantes sin carnet en la secuencia.");
            return "redirect:/carnets";
        }
        return "redirect:/carnets/" + sig.get().getId() + "/asignar?secuencial=true";
    }

    @GetMapping("/{id}/asignar")
    public String mostrarAsignar(@PathVariable Long id,
                                 @RequestParam(defaultValue = "false") boolean secuencial,
                                 Model model) {
        model.addAttribute("estudiante", estudianteService.obtenerPorId(id));
        model.addAttribute("secuencial", secuencial);
        return "carnet-asignar";
    }

    @PostMapping("/{id}/asignar")
    public String asignar(@PathVariable Long id,
                          @RequestParam String codigo,
                          @RequestParam(defaultValue = "false") boolean secuencial,
                          RedirectAttributes redirect) {
        EstudianteService.ResultadoAsignacion r = estudianteService.asignarCarnet(id, codigo);
        redirect.addFlashAttribute("tipo", r.ok() ? "ok" : "error");
        redirect.addFlashAttribute("mensaje", r.mensaje());

        if (!r.ok()) {
            return "redirect:/carnets/" + id + "/asignar?secuencial=" + secuencial;
        }
        if (secuencial) {
            Optional<Estudiante> sig = estudianteService.siguienteSinCarnet(id);
            if (sig.isPresent()) {
                return "redirect:/carnets/" + sig.get().getId() + "/asignar?secuencial=true";
            }
            redirect.addFlashAttribute("mensaje", r.mensaje() + " Fin de la secuencia.");
        }
        return "redirect:/carnets";
    }
    @PostMapping("/{id}/quitar")
    public String quitar(@PathVariable Long id, RedirectAttributes redirect) {
        Estudiante e = estudianteService.obtenerPorId(id);
        estudianteService.quitarCarnet(id);
        redirect.addFlashAttribute("tipo", "ok");
        redirect.addFlashAttribute("mensaje", "Carnet quitado a " + e.getNombre() + ".");
        return "redirect:/carnets";
    }
}