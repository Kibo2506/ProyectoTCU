package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.service;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Encargado;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Estudiante;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository.EncargadoRepository;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository.EstudianteRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EstudianteService {

    public record ResultadoAsignacion(boolean ok, String mensaje) {}

    private final EstudianteRepository estudianteRepository;
    private final EncargadoRepository encargadoRepository;

    public EstudianteService(EstudianteRepository estudianteRepository,
                             EncargadoRepository encargadoRepository) {
        this.estudianteRepository = estudianteRepository;
        this.encargadoRepository = encargadoRepository;
    }

    // ---- Consulta ----

    public List<Estudiante> obtenerActivos() { return obtenerActivos(null); }

    public List<Estudiante> obtenerInactivos() { return obtenerInactivos(null); }

    public List<Estudiante> obtenerActivos(String q) {
        return filtrar(estudianteRepository.findByEstado("activo"), q);
    }

    public List<Estudiante> obtenerInactivos(String q) {
        return filtrar(estudianteRepository.findByEstado("inactivo"), q);
    }

    public Estudiante obtenerPorId(Long id) {
        return estudianteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));
    }

    private List<Estudiante> filtrar(List<Estudiante> lista, String q) {
        String t = q == null ? "" : q.trim().toLowerCase();
        List<Estudiante> resultado = new ArrayList<>();
        for (Estudiante e : lista) {
            if (t.isEmpty() || contiene(e.getNombre(), t)
                    || contiene(e.getIdentificacion(), t) || contiene(e.getSeccion(), t)) {
                resultado.add(e);
            }
        }
        resultado.sort((a, b) -> String.valueOf(a.getNombre()).compareToIgnoreCase(String.valueOf(b.getNombre())));
        return resultado;
    }

    private boolean contiene(String valor, String texto) {
        return valor != null && valor.toLowerCase().contains(texto);
    }

    private String limpiar(String s) {
        return s == null ? "" : s.trim();
    }

    // ---- Alta / edición ----

    public Estudiante guardar(Estudiante estudiante, Encargado encargado) {
        String ident = limpiar(estudiante.getIdentificacion());
        if (ident.isEmpty()) {
            throw new IllegalArgumentException("La identificación es obligatoria.");
        }
        if (estudianteRepository.existsByIdentificacion(ident)) {
            throw new IllegalArgumentException("Ya existe un estudiante con la identificación " + ident + ".");
        }
        estudiante.setIdentificacion(ident);
        if (encargado != null && encargado.getNombre() != null && !encargado.getNombre().isBlank()) {
            encargado.setEstudiante(estudiante);
            estudiante.setEncargados(new ArrayList<>(List.of(encargado)));
        }
        return estudianteRepository.save(estudiante);
    }

    public Estudiante actualizar(Long id, Estudiante datosNuevos) {
        Estudiante e = obtenerPorId(id);
        String ident = limpiar(datosNuevos.getIdentificacion());
        if (ident.isEmpty()) {
            throw new IllegalArgumentException("La identificación es obligatoria.");
        }
        if (estudianteRepository.existsByIdentificacionAndIdNot(ident, id)) {
            throw new IllegalArgumentException("Ya existe otro estudiante con la identificación " + ident + ".");
        }
        e.setNombre(datosNuevos.getNombre());
        e.setIdentificacion(ident);
        e.setFechaNacimiento(datosNuevos.getFechaNacimiento());
        e.setSeccion(datosNuevos.getSeccion());
        e.setDomicilioFisico(datosNuevos.getDomicilioFisico());
        e.setCondicion(datosNuevos.getCondicion());
        e.setNacionalidad(datosNuevos.getNacionalidad());
        e.setGenero(datosNuevos.getGenero());
        e.setCorreoElectronico(datosNuevos.getCorreoElectronico());
        e.setBecado(datosNuevos.isBecado());
        return estudianteRepository.save(e);
    }

    public void cambiarEstado(Long id, String nuevoEstado) {
        Estudiante e = obtenerPorId(id);
        e.setEstado(nuevoEstado);
        estudianteRepository.save(e);
    }

    // ---- Encargados ----

    public void agregarEncargado(Long estudianteId, Encargado encargado) {
        if (encargado.getNombre() == null || encargado.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del encargado es obligatorio.");
        }
        Estudiante e = obtenerPorId(estudianteId);
        encargado.setEstudiante(e);
        encargadoRepository.save(encargado);
    }

    public void quitarEncargado(Long estudianteId, Long encargadoId) {
        Encargado enc = encargadoRepository.findById(encargadoId)
                .orElseThrow(() -> new IllegalArgumentException("Encargado no encontrado."));
        if (enc.getEstudiante() == null || !enc.getEstudiante().getId().equals(estudianteId)) {
            throw new IllegalArgumentException("El encargado no pertenece a este estudiante.");
        }
        encargadoRepository.delete(enc);
    }

    // ---- Carnets ----

    public List<Estudiante> buscarActivos(String q) {
        return estudianteRepository.buscarActivos(q);
    }

    public Optional<Estudiante> siguienteSinCarnet(Long despuesDeId) {
        return estudianteRepository
                .findFirstByEstadoAndCodigoCarnetIsNullAndIdGreaterThanOrderByIdAsc("activo", despuesDeId);
    }

    public ResultadoAsignacion asignarCarnet(Long estudianteId, String codigo) {
        String limpio = limpiar(codigo);
        if (limpio.isEmpty()) {
            return new ResultadoAsignacion(false, "El código está vacío.");
        }
        Estudiante e = obtenerPorId(estudianteId);
        Optional<Estudiante> dueno = estudianteRepository.findByCodigoCarnet(limpio);
        if (dueno.isPresent() && !dueno.get().getId().equals(estudianteId)) {
            return new ResultadoAsignacion(false,
                    "Este carnet ya está asignado a " + dueno.get().getNombre() + ".");
        }
        e.setCodigoCarnet(limpio);
        estudianteRepository.save(e);
        return new ResultadoAsignacion(true, "Carnet asignado a " + e.getNombre() + ".");
    }

    public void quitarCarnet(Long id) {
        Estudiante e = obtenerPorId(id);
        e.setCodigoCarnet(null);
        estudianteRepository.save(e);
    }
}