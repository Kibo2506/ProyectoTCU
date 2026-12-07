package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.service;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.AsistenciaComedor;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Estudiante;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository.AsistenciaComedorRepository;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository.EstudianteRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ComedorService {

    public record ResultadoEscaneo(String tipo, String mensaje) {
    }

    private final AsistenciaComedorRepository asistenciaComedorRepository;
    private final EstudianteRepository estudianteRepository;

    public ComedorService(AsistenciaComedorRepository asistenciaComedorRepository,
                          EstudianteRepository estudianteRepository) {
        this.asistenciaComedorRepository = asistenciaComedorRepository;
        this.estudianteRepository = estudianteRepository;
    }

    public List<AsistenciaComedor> obtenerPorEstudiante(Long estudianteId) {
        return asistenciaComedorRepository.findByEstudianteId(estudianteId);
    }

    public AsistenciaComedor registrar(AsistenciaComedor asistencia) {
        return asistenciaComedorRepository.save(asistencia);
    }

    public ResultadoEscaneo registrarPorCodigoCarnet(String codigo) {
        Optional<Estudiante> opt = estudianteRepository.findByCodigoCarnet(codigo.trim());
        if (opt.isEmpty()) {
            return new ResultadoEscaneo("error", "Carnet no reconocido: " + codigo);
        }
        Estudiante e = opt.get();
        if (!"activo".equals(e.getEstado())) {
            return new ResultadoEscaneo("error", e.getNombre() + " está inactivo.");
        }
        if (!e.isBecado()) {
            return new ResultadoEscaneo("error", e.getNombre() + " no es beneficiario del comedor.");
        }
        if (asistenciaComedorRepository.existsByEstudianteIdAndFecha(e.getId(), LocalDate.now())) {
            return new ResultadoEscaneo("aviso", e.getNombre() + " ya registró asistencia hoy.");
        }
        AsistenciaComedor a = new AsistenciaComedor();
        a.setEstudiante(e);
        a.setFecha(LocalDate.now());
        a.setAsistio(true);
        asistenciaComedorRepository.save(a);
        return new ResultadoEscaneo("ok", "Asistencia registrada: " + e.getNombre());
    }

    public long totalHoy() {
        return asistenciaComedorRepository.countByFechaAndAsistioTrue(LocalDate.now());
    }
}