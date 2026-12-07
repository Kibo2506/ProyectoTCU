package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Adecuacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AdecuacionRepository extends JpaRepository<Adecuacion, Long> {
    List<Adecuacion> findByEstudianteId(Long estudianteId);
}