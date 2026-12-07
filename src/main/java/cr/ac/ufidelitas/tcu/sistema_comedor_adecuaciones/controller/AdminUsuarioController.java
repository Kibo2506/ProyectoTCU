package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.controller;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.service.UsuarioAdminService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/usuarios")
public class AdminUsuarioController {

    private final UsuarioAdminService service;

    public AdminUsuarioController(UsuarioAdminService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", service.listar());
        model.addAttribute("roles", service.roles());
        return "admin-usuarios";
    }

    @PostMapping("/crear")
    public String crear(@RequestParam String nombre, @RequestParam String username,
                        @RequestParam String password, @RequestParam Long rolId,
                        RedirectAttributes redirect) {
        return responder(service.crear(nombre, username, password, rolId), redirect, "/admin/usuarios");
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("usuario", service.obtener(id));
        model.addAttribute("roles", service.roles());
        return "admin-usuario-editar";
    }

    @PostMapping("/{id}/actualizar")
    public String actualizar(@PathVariable Long id, @RequestParam String nombre, @RequestParam Long rolId,
                             @RequestParam(required = false) String nuevaPassword,
                             Authentication authentication, RedirectAttributes redirect) {
        UsuarioAdminService.Resultado r =
                service.actualizar(id, nombre, rolId, nuevaPassword, authentication.getName());
        return responder(r, redirect, r.ok() ? "/admin/usuarios" : "/admin/usuarios/" + id + "/editar");
    }

    @PostMapping("/{id}/activo")
    public String activo(@PathVariable Long id, @RequestParam boolean activo,
                         Authentication authentication, RedirectAttributes redirect) {
        return responder(service.cambiarActivo(id, activo, authentication.getName()), redirect, "/admin/usuarios");
    }

    private String responder(UsuarioAdminService.Resultado r, RedirectAttributes redirect, String destino) {
        redirect.addFlashAttribute("tipo", r.ok() ? "ok" : "error");
        redirect.addFlashAttribute("mensaje", r.mensaje());
        return "redirect:" + destino;
    }
}