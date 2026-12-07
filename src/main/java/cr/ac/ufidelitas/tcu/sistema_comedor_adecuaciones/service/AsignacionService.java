package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.service;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Estudiante;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.ProfesorEstudiante;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Usuario;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository.EstudianteRepository;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository.ProfesorEstudianteRepository;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AsignacionService {

    public record Resultado(boolean ok, String mensaje) {}

    private final ProfesorEstudianteRepository profesorEstudianteRepository;
    private final UsuarioRepository usuarioRepository;
    private final EstudianteRepository estudianteRepository;

    public AsignacionService(ProfesorEstudianteRepository profesorEstudianteRepository,
                             UsuarioRepository usuarioRepository,
                             EstudianteRepository estudianteRepository) {
        this.profesorEstudianteRepository = profesorEstudianteRepository;
        this.usuarioRepository = usuarioRepository;
        this.estudianteRepository = estudianteRepository;
    }

    public List<ProfesorEstudiante> listar() {
        return profesorEstudianteRepository.findAll();
    }

    public List<Usuario> docentes() {
        return usuarioRepository.findByRolNombreOrderByNombre("docente_apoyo").stream()
                .filter(Usuario::estaActivo)
                .toList();
    }

    public List<Estudiante> estudiantes() {
        return estudianteRepository.findByEstado("activo");
    }

    public Resultado asignar(Long profesorId, Long estudianteId) {
        if (profesorEstudianteRepository.existsByProfesorIdAndEstudianteId(profesorId, estudianteId)) {
            return new Resultado(false, "Ese docente ya está asignado a ese estudiante.");
        }
        Usuario profesor = usuarioRepository.findById(profesorId).orElse(null);
        Estudiante estudiante = estudianteRepository.findById(estudianteId).orElse(null);
        if (profesor == null || estudiante == null) {
            return new Resultado(false, "Docente o estudiante no encontrado.");
        }
        ProfesorEstudiante pe = new ProfesorEstudiante();
        pe.setProfesor(profesor);
        pe.setEstudiante(estudiante);
        profesorEstudianteRepository.save(pe);
        return new Resultado(true, profesor.getNombre() + " asignado a " + estudiante.getNombre() + ".");
    }

    public void quitar(Long id) {
        profesorEstudianteRepository.deleteById(id);
    }
}