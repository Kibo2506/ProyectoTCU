package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.ProfesorEstudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProfesorEstudianteRepository extends JpaRepository<ProfesorEstudiante, Long> {
    boolean existsByProfesorIdAndEstudianteId(Long profesorId, Long estudianteId);
    List<ProfesorEstudiante> findByProfesorId(Long profesorId);
}