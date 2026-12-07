package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SecurityException.class)
    public String manejarAccesoNoAutorizado(SecurityException ex, Model model) {
        model.addAttribute("mensaje", ex.getMessage());
        return "error-acceso";
    }
}