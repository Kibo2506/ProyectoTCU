package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsuario(String usuario);
    boolean existsByUsuario(String usuario);
    List<Usuario> findByRolNombreOrderByNombre(String nombre);
}