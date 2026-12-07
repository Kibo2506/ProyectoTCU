package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.controller;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Encargado;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Estudiante;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.service.EstudianteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/estudiantes")
public class EstudianteController {

    private final EstudianteService estudianteService;

    public EstudianteController(EstudianteService estudianteService) {
        this.estudianteService = estudianteService;
    }

    @GetMapping
    public String listar(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("q", q);
        model.addAttribute("activos", estudianteService.obtenerActivos(q));
        model.addAttribute("inactivos", estudianteService.obtenerInactivos(q));
        return "estudiantes";
    }

    @GetMapping("/nuevo")
    public String mostrarFormulario(Model model) {
        model.addAttribute("estudiante", new Estudiante());
        return "estudiante-form";
    }

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam String nombre,
            @RequestParam String identificacion,
            @RequestParam(required = false) String fechaNacimiento,
            @RequestParam(required = false) String seccion,
            @RequestParam(required = false) String domicilioFisico,
            @RequestParam(required = false) String condicion,
            @RequestParam(required = false) String nacionalidad,
            @RequestParam(required = false) String genero,
            @RequestParam(required = false) String correoElectronico,
            @RequestParam(defaultValue = "false") boolean becado,
            @RequestParam(defaultValue = "activo") String estado,
            @RequestParam(required = false) String encargadoNombre,
            @RequestParam(required = false) String encargadoCedula,
            @RequestParam(required = false) String encargadoTelefono,
            @RequestParam(required = false) String encargadoNacionalidad,
            @RequestParam(required = false) String encargadoCorreo,
            RedirectAttributes redirect
    ) {
        Estudiante e = new Estudiante();
        e.setNombre(nombre);
        e.setIdentificacion(identificacion);
        e.setFechaNacimiento(fechaNacimiento);
        e.setSeccion(seccion);
        e.setDomicilioFisico(domicilioFisico);
        e.setCondicion(condicion);
        e.setNacionalidad(nacionalidad);
        e.setGenero(genero);
        e.setCorreoElectronico(correoElectronico);
        e.setBecado(becado);
        e.setEstado(estado);

        Encargado enc = new Encargado();
        enc.setNombre(encargadoNombre);
        enc.setCedula(encargadoCedula);
        enc.setTelefonoPrincipal(encargadoTelefono);
        enc.setNacionalidad(encargadoNacionalidad);
        enc.setCorreoElectronico(encargadoCorreo);

        try {
            estudianteService.guardar(e, enc);
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("tipo", "error");
            redirect.addFlashAttribute("mensaje", ex.getMessage());
            return "redirect:/estudiantes/nuevo";
        }
        redirect.addFlashAttribute("tipo", "ok");
        redirect.addFlashAttribute("mensaje", "Estudiante registrado: " + nombre + ".");
        return "redirect:/estudiantes";
    }

    @GetMapping("/{id}")
    public String ficha(@PathVariable Long id, Model model) {
        model.addAttribute("estudiante", estudianteService.obtenerPorId(id));
        return "estudiante-ficha";
    }

    @GetMapping("/{id}/editar")
    public String mostrarEdicion(@PathVariable Long id, Model model) {
        model.addAttribute("estudiante", estudianteService.obtenerPorId(id));
        return "estudiante-editar";
    }

    @PostMapping("/{id}/actualizar")
    public String actualizar(@PathVariable Long id,
                             @RequestParam String nombre,
                             @RequestParam String identificacion,
                             @RequestParam(required = false) String fechaNacimiento,
                             @RequestParam(required = false) String seccion,
                             @RequestParam(required = false) String domicilioFisico,
                             @RequestParam(required = false) String condicion,
                             @RequestParam(required = false) String nacionalidad,
                             @RequestParam(required = false) String genero,
                             @RequestParam(required = false) String correoElectronico,
                             @RequestParam(defaultValue = "false") boolean becado,
                             RedirectAttributes redirect) {

        Estudiante datos = new Estudiante();
        datos.setNombre(nombre);
        datos.setIdentificacion(identificacion);
        datos.setFechaNacimiento(fechaNacimiento);
        datos.setSeccion(seccion);
        datos.setDomicilioFisico(domicilioFisico);
        datos.setCondicion(condicion);
        datos.setNacionalidad(nacionalidad);
        datos.setGenero(genero);
        datos.setCorreoElectronico(correoElectronico);
        datos.setBecado(becado);

        try {
            estudianteService.actualizar(id, datos);
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("tipo", "error");
            redirect.addFlashAttribute("mensaje", ex.getMessage());
            return "redirect:/estudiantes/" + id + "/editar";
        }
        redirect.addFlashAttribute("tipo", "ok");
        redirect.addFlashAttribute("mensaje", "Datos de " + nombre + " actualizados.");
        return "redirect:/estudiantes";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam String estado) {
        estudianteService.cambiarEstado(id, estado);
        return "redirect:/estudiantes";
    }

    @PostMapping("/{id}/encargados")
    public String agregarEncargado(@PathVariable Long id,
                                   @RequestParam String nombre,
                                   @RequestParam(required = false) String cedula,
                                   @RequestParam(required = false) String telefonoPrincipal,
                                   @RequestParam(required = false) String telefonoSecundario,
                                   @RequestParam(required = false) String nacionalidad,
                                   @RequestParam(required = false) String correoElectronico,
                                   RedirectAttributes redirect) {
        Encargado enc = new Encargado();
        enc.setNombre(nombre);
        enc.setCedula(cedula);
        enc.setTelefonoPrincipal(telefonoPrincipal);
        enc.setTelefonoSecundario(telefonoSecundario);
        enc.setNacionalidad(nacionalidad);
        enc.setCorreoElectronico(correoElectronico);
        try {
            estudianteService.agregarEncargado(id, enc);
            redirect.addFlashAttribute("tipo", "ok");
            redirect.addFlashAttribute("mensaje", "Encargado agregado.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("tipo", "error");
            redirect.addFlashAttribute("mensaje", ex.getMessage());
        }
        return "redirect:/estudiantes/" + id;
    }

    @PostMapping("/{id}/encargados/{encargadoId}/quitar")
    public String quitarEncargado(@PathVariable Long id, @PathVariable Long encargadoId,
                                  RedirectAttributes redirect) {
        try {
            estudianteService.quitarEncargado(id, encargadoId);
            redirect.addFlashAttribute("tipo", "ok");
            redirect.addFlashAttribute("mensaje", "Encargado eliminado.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("tipo", "error");
            redirect.addFlashAttribute("mensaje", ex.getMessage());
        }
        return "redirect:/estudiantes/" + id;
    }
}