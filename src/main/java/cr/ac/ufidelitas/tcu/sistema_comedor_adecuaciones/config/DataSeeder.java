package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.config;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.*;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final EstudianteRepository estudianteRepository;
    private final ProfesorEstudianteRepository profesorEstudianteRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(RolRepository rolRepository, UsuarioRepository usuarioRepository,
                      EstudianteRepository estudianteRepository,
                      ProfesorEstudianteRepository profesorEstudianteRepository,
                      PasswordEncoder passwordEncoder) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.estudianteRepository = estudianteRepository;
        this.profesorEstudianteRepository = profesorEstudianteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (rolRepository.count() == 0) {
            rolRepository.save(crearRol("administrativo"));
            rolRepository.save(crearRol("comedor"));
            rolRepository.save(crearRol("docente_apoyo"));
            rolRepository.save(crearRol("direccion"));
            rolRepository.save(crearRol("subdireccion"));
            System.out.println(">>> Roles de prueba creados");
        }

        if (estudianteRepository.count() == 0) {
            Estudiante e = new Estudiante();
            e.setNombre("Estudiante de Prueba");
            e.setIdentificacion("1-2345-6789");
            e.setEstado("activo");
            e.setBecado(true);
            estudianteRepository.save(e);
            System.out.println(">>> Estudiante de prueba creado");
        }

        if (usuarioRepository.count() == 0) {
            Usuario profesor = crearUsuario("Profesor de Prueba", "profesor1", "profesor123", "docente_apoyo");
            crearUsuario("Administrativo de Prueba", "admin1", "admin123", "administrativo");
            crearUsuario("Encargado de Comedor", "comedor1", "comedor123", "comedor");
            crearUsuario("Directora", "direccion1", "direccion123", "direccion");
            crearUsuario("Subdirector", "subdireccion1", "subdireccion123", "subdireccion");

            Estudiante estudiante = estudianteRepository.findAll().get(0);
            ProfesorEstudiante rel = new ProfesorEstudiante();
            rel.setProfesor(profesor);
            rel.setEstudiante(estudiante);
            profesorEstudianteRepository.save(rel);

            System.out.println(">>> Usuarios de prueba creados (uno por rol) y profesor asociado al estudiante");
        }
    }

    private Usuario crearUsuario(String nombre, String username, String passwordPlano, String nombreRol) {
        Rol rol = rolRepository.findByNombre(nombreRol).orElseThrow();
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setUsuario(username);
        u.setContrasenaHash(passwordEncoder.encode(passwordPlano));
        u.setRol(rol);
        return usuarioRepository.save(u);
    }

    private Rol crearRol(String nombre) {
        Rol r = new Rol();
        r.setNombre(nombre);
        return r;
    }
}