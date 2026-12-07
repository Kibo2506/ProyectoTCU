package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.security;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model.Usuario;
import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByUsuario(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        String rol = "ROLE_" + usuario.getRol().getNombre().toUpperCase();

        return org.springframework.security.core.userdetails.User.builder()
                .username(usuario.getUsuario())
                .password(usuario.getContrasenaHash())
                .authorities(List.of(new SimpleGrantedAuthority(rol)))
                .build();
    }
}