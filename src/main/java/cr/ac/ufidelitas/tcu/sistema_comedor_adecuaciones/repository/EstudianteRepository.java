package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {
    List<Estudiante> findByEstado(String estado);

    List<Estudiante> findByEstadoAndBecadoTrue(String estado);

    boolean existsByIdentificacion(String identificacion);

    boolean existsByIdentificacionAndIdNot(String identificacion, Long id);

    Optional<Estudiante> findByCodigoCarnet(String codigoCarnet);

    Optional<Estudiante> findFirstByEstadoAndCodigoCarnetIsNullAndIdGreaterThanOrderByIdAsc(String estado, Long id);

    @Query("SELECT e FROM Estudiante e WHERE e.estado = 'activo' AND (LOWER(e.nombre) LIKE LOWER(CONCAT('%', :q, '%')) OR e.identificacion LIKE CONCAT('%', :q, '%')) ORDER BY e.nombre")
    List<Estudiante> buscarActivos(@Param("q") String q);
}