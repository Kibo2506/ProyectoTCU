package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.controller;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.AsistenciaComedor;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Estudiante;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository.EstudianteRepository;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.service.ComedorService;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.service.ReporteComedorService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/estudiantes/{estudianteId}/comedor")
public class ComedorController {

    private final ComedorService comedorService;
    private final ReporteComedorService reporteService;
    private final EstudianteRepository estudianteRepository;

    public ComedorController(ComedorService comedorService,
                             ReporteComedorService reporteService,
                             EstudianteRepository estudianteRepository) {
        this.comedorService = comedorService;
        this.reporteService = reporteService;
        this.estudianteRepository = estudianteRepository;
    }

    @GetMapping
    public String listar(@PathVariable Long estudianteId,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                         Model model) {
        Estudiante estudiante = estudianteRepository.findById(estudianteId)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));
        model.addAttribute("estudiante", estudiante);
        model.addAttribute("estudianteId", estudianteId);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("asistencias", reporteService.historial(estudianteId, desde, hasta));
        return "comedor";
    }

    @PostMapping("/registrar")
    public String registrar(@PathVariable Long estudianteId,
                            @RequestParam(defaultValue = "true") boolean asistio,
                            @RequestParam(required = false) String justificacion) {
        Estudiante estudiante = estudianteRepository.findById(estudianteId)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));

        AsistenciaComedor a = new AsistenciaComedor();
        a.setEstudiante(estudiante);
        a.setFecha(LocalDate.now());
        a.setAsistio(asistio);
        a.setJustificacion(justificacion);

        comedorService.registrar(a);
        return "redirect:/estudiantes/" + estudianteId + "/comedor";
    }
}