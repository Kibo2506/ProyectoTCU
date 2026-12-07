package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.service;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Adecuacion;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository.AdecuacionRepository;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository.ProfesorEstudianteRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AdecuacionService {

    private final AdecuacionRepository adecuacionRepository;
    private final ProfesorEstudianteRepository profesorEstudianteRepository;

    public AdecuacionService(AdecuacionRepository adecuacionRepository,
                             ProfesorEstudianteRepository profesorEstudianteRepository) {
        this.adecuacionRepository = adecuacionRepository;
        this.profesorEstudianteRepository = profesorEstudianteRepository;
    }

    // Regla del director: solo el profesor asociado al estudiante puede ver sus adecuaciones
    public List<Adecuacion> obtenerPorEstudiante(Long estudianteId, Long profesorId) {
        boolean autorizado = profesorEstudianteRepository
                .existsByProfesorIdAndEstudianteId(profesorId, estudianteId);
        if (!autorizado) {
            throw new SecurityException("No tiene permiso para ver las adecuaciones de este estudiante.");
        }
        return adecuacionRepository.findByEstudianteId(estudianteId);
    }

    public Adecuacion guardar(Adecuacion adecuacion, Long profesorId) {
        boolean autorizado = profesorEstudianteRepository
                .existsByProfesorIdAndEstudianteId(profesorId, adecuacion.getEstudiante().getId());
        if (!autorizado) {
            throw new SecurityException("No tiene permiso para editar las adecuaciones de este estudiante.");
        }
        return adecuacionRepository.save(adecuacion);
    }

    // Para Dirección/Subdirección: consulta sin la restricción de "profesor asociado"
    public List<Adecuacion> obtenerPorEstudianteConsulta(Long estudianteId) {
        return adecuacionRepository.findByEstudianteId(estudianteId);
    }

    public List<Adecuacion> obtenerReporteDetallado(Long estudianteId, Long usuarioId, boolean esConsulta) {
        if (esConsulta) {
            return adecuacionRepository.findByEstudianteId(estudianteId);
        }
        return obtenerPorEstudiante(estudianteId, usuarioId);
    }
}