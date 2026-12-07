package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.service;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Rol;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Usuario;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository.RolRepository;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioAdminService {

    public record Resultado(boolean ok, String mensaje) {}

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioAdminService(UsuarioRepository usuarioRepository, RolRepository rolRepository,
                               PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    public List<Rol> roles() {
        return rolRepository.findAll();
    }

    public Usuario obtener(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    public Resultado crear(String nombre, String username, String password, Long rolId) {
        if (nombre == null || nombre.isBlank() || username == null || username.isBlank()) {
            return new Resultado(false, "El nombre y el usuario son obligatorios.");
        }
        String login = username.trim();
        if (usuarioRepository.existsByUsuario(login)) {
            return new Resultado(false, "Ya existe un usuario llamado \"" + login + "\".");
        }
        if (password == null || password.length() < 8) {
            return new Resultado(false, "La contraseña debe tener al menos 8 caracteres.");
        }
        Rol rol = rolRepository.findById(rolId).orElse(null);
        if (rol == null) {
            return new Resultado(false, "Rol no válido.");
        }
        Usuario u = new Usuario();
        u.setNombre(nombre.trim());
        u.setUsuario(login);
        u.setContrasenaHash(passwordEncoder.encode(password));
        u.setRol(rol);
        u.setActivo(true);
        usuarioRepository.save(u);
        return new Resultado(true, "Usuario \"" + login + "\" creado.");
    }

    public Resultado actualizar(Long id, String nombre, Long rolId, String nuevaPassword, String usuarioActual) {
        Usuario u = obtener(id);
        if (nombre == null || nombre.isBlank()) {
            return new Resultado(false, "El nombre es obligatorio.");
        }
        Rol rol = rolRepository.findById(rolId).orElse(null);
        if (rol == null) {
            return new Resultado(false, "Rol no válido.");
        }
        boolean esAdmin = rol.getNombre().equals("direccion") || rol.getNombre().equals("subdireccion");
        if (u.getUsuario().equals(usuarioActual) && !esAdmin) {
            return new Resultado(false, "No puede quitarse a sí mismo el acceso a Administración.");
        }
        if (nuevaPassword != null && !nuevaPassword.isBlank()) {
            if (nuevaPassword.length() < 8) {
                return new Resultado(false, "La contraseña debe tener al menos 8 caracteres.");
            }
            u.setContrasenaHash(passwordEncoder.encode(nuevaPassword));
        }
        u.setNombre(nombre.trim());
        u.setRol(rol);
        usuarioRepository.save(u);
        return new Resultado(true, "Usuario actualizado.");
    }

    public Resultado cambiarActivo(Long id, boolean activo, String usuarioActual) {
        Usuario u = obtener(id);
        if (!activo && u.getUsuario().equals(usuarioActual)) {
            return new Resultado(false, "No puede desactivar su propia cuenta.");
        }
        u.setActivo(activo);
        usuarioRepository.save(u);
        return new Resultado(true, "Usuario " + (activo ? "activado." : "desactivado."));
    }
}