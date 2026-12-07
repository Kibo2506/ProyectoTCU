package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.controller;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Adecuacion;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Estudiante;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Usuario;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository.EstudianteRepository;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository.UsuarioRepository;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.service.AdecuacionService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/estudiantes/{estudianteId}/adecuaciones")
public class AdecuacionController {

    private final AdecuacionService adecuacionService;
    private final EstudianteRepository estudianteRepository;
    private final UsuarioRepository usuarioRepository;

    public AdecuacionController(AdecuacionService adecuacionService,
                                EstudianteRepository estudianteRepository,
                                UsuarioRepository usuarioRepository) {
        this.adecuacionService = adecuacionService;
        this.estudianteRepository = estudianteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    private Long obtenerUsuarioId(Authentication authentication) {
        return usuarioRepository.findByUsuario(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"))
                .getId();
    }

    private boolean esConsulta(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_DIRECCION")
                        || a.getAuthority().equals("ROLE_SUBDIRECCION"));
    }

    @GetMapping
    public String listar(@PathVariable Long estudianteId, Model model, Authentication authentication) {
        model.addAttribute("estudianteId", estudianteId);

        List<Adecuacion> adecuaciones = esConsulta(authentication)
                ? adecuacionService.obtenerPorEstudianteConsulta(estudianteId)
                : adecuacionService.obtenerPorEstudiante(estudianteId, obtenerUsuarioId(authentication));

        model.addAttribute("adecuaciones", adecuaciones);
        return "adecuaciones";
    }

    @GetMapping("/reporte")
    public String reporte(@PathVariable Long estudianteId, Model model, Authentication authentication) {
        Estudiante estudiante = estudianteRepository.findById(estudianteId)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));

        model.addAttribute("estudiante", estudiante);
        model.addAttribute("adecuaciones",
                adecuacionService.obtenerReporteDetallado(
                        estudianteId, obtenerUsuarioId(authentication), esConsulta(authentication)));
        return "reporte-adecuaciones";
    }

    @GetMapping("/nueva")
    public String mostrarFormulario(@PathVariable Long estudianteId, Model model) {
        model.addAttribute("estudianteId", estudianteId);
        return "adecuacion-form";
    }

    @PostMapping("/guardar")
    public String guardar(@PathVariable Long estudianteId,
                          @RequestParam String tipo,
                          @RequestParam String descripcion,
                          @RequestParam(required = false) String area,
                          @RequestParam(required = false) String fechaRevision,
                          Authentication authentication) {
        Estudiante estudiante = estudianteRepository.findById(estudianteId)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));

        Usuario docente = usuarioRepository.findByUsuario(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Adecuacion a = new Adecuacion();
        a.setEstudiante(estudiante);
        a.setDocenteResponsable(docente);
        a.setTipo(tipo);
        a.setDescripcion(descripcion);
        a.setArea(area);
        a.setFechaInicio(LocalDate.now());
        if (fechaRevision != null && !fechaRevision.isBlank()) {
            a.setFechaRevision(LocalDate.parse(fechaRevision));
        }
        a.setEstado("activa");

        adecuacionService.guardar(a, docente.getId());
        return "redirect:/estudiantes/" + estudianteId + "/adecuaciones";
    }
}