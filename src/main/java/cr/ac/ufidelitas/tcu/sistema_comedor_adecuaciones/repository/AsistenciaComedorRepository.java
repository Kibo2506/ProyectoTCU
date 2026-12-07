package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.AsistenciaComedor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface AsistenciaComedorRepository extends JpaRepository<AsistenciaComedor, Long> {
    List<AsistenciaComedor> findByEstudianteId(Long estudianteId);

    List<AsistenciaComedor> findByFecha(LocalDate fecha);

    boolean existsByEstudianteIdAndFecha(Long estudianteId, LocalDate fecha);

    long countByFechaAndAsistioTrue(LocalDate fecha);

    List<AsistenciaComedor> findByFechaBetween(LocalDate desde, LocalDate hasta);

    List<AsistenciaComedor> findByEstudianteIdAndFechaBetweenOrderByFechaDesc(
            Long estudianteId, LocalDate desde, LocalDate hasta);
}