package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.service;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.AsistenciaComedor;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Estudiante;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository.AsistenciaComedorRepository;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository.EstudianteRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ReporteComedorService {

    public record FilaResumen(Long id, String nombre, String identificacion, String seccion,
                              long asistidos, long justificadas, long sinJustificar, boolean alerta) {}

    public record Resumen(List<FilaResumen> filas, int diasServicio, long totalAsistencias, long alertas) {}

    private final AsistenciaComedorRepository asistenciaRepository;
    private final EstudianteRepository estudianteRepository;

    public ReporteComedorService(AsistenciaComedorRepository asistenciaRepository,
                                 EstudianteRepository estudianteRepository) {
        this.asistenciaRepository = asistenciaRepository;
        this.estudianteRepository = estudianteRepository;
    }

    public List<AsistenciaComedor> historial(Long estudianteId, LocalDate desde, LocalDate hasta) {
        LocalDate inicio = desde != null ? desde : LocalDate.of(2000, 1, 1);
        LocalDate fin = hasta != null ? hasta : LocalDate.now();
        return asistenciaRepository.findByEstudianteIdAndFechaBetweenOrderByFechaDesc(estudianteId, inicio, fin);
    }

    public Resumen generar(LocalDate desde, LocalDate hasta, int umbral) {
        List<AsistenciaComedor> registros = asistenciaRepository.findByFechaBetween(desde, hasta);

        Set<LocalDate> diasServicio = registros.stream()
                .filter(AsistenciaComedor::isAsistio)
                .map(AsistenciaComedor::getFecha)
                .collect(Collectors.toSet());

        Map<Long, List<AsistenciaComedor>> porEstudiante = registros.stream()
                .collect(Collectors.groupingBy(a -> a.getEstudiante().getId()));

        long totalAsistencias = registros.stream()
                .filter(AsistenciaComedor::isAsistio)
                .map(a -> a.getEstudiante().getId() + "|" + a.getFecha())
                .distinct()
                .count();

        List<FilaResumen> filas = new ArrayList<>();
        long alertas = 0;

        for (Estudiante e : estudianteRepository.findByEstadoAndBecadoTrue("activo")) {
            List<AsistenciaComedor> propios = porEstudiante.getOrDefault(e.getId(), List.of());

            Set<LocalDate> asistio = propios.stream()
                    .filter(AsistenciaComedor::isAsistio)
                    .map(AsistenciaComedor::getFecha)
                    .collect(Collectors.toSet());

            Set<LocalDate> justificados = propios.stream()
                    .filter(a -> !a.isAsistio() && a.getJustificacion() != null && !a.getJustificacion().isBlank())
                    .map(AsistenciaComedor::getFecha)
                    .collect(Collectors.toSet());

            long sinJustificar = diasServicio.stream()
                    .filter(d -> !asistio.contains(d) && !justificados.contains(d))
                    .count();

            boolean alerta = umbral > 0 && sinJustificar >= umbral;
            if (alerta) {
                alertas++;
            }
            filas.add(new FilaResumen(e.getId(), e.getNombre(), e.getIdentificacion(), e.getSeccion(),
                    asistio.size(), justificados.size(), sinJustificar, alerta));
        }

        filas.sort((a, b) -> {
            if (a.alerta() != b.alerta()) {
                return a.alerta() ? -1 : 1;
            }
            int c = Long.compare(b.sinJustificar(), a.sinJustificar());
            if (c != 0) {
                return c;
            }
            return Objects.toString(a.nombre(), "").compareToIgnoreCase(Objects.toString(b.nombre(), ""));
        });

        return new Resumen(filas, diasServicio.size(), totalAsistencias, alertas);
    }
}