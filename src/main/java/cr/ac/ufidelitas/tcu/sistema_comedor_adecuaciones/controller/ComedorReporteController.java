package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.controller;

import cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.service.ReporteComedorService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@Controller
@RequestMapping("/comedor/reportes")
public class ComedorReporteController {

    private final ReporteComedorService service;

    public ComedorReporteController(ReporteComedorService service) {
        this.service = service;
    }

    @GetMapping
    public String ver(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "3") int umbral,
            Model model) {
        LocalDate[] rango = resolverRango(desde, hasta);
        model.addAttribute("desde", rango[0]);
        model.addAttribute("hasta", rango[1]);
        model.addAttribute("umbral", umbral);
        model.addAttribute("resumen", service.generar(rango[0], rango[1], umbral));
        return "comedor-reportes";
    }

    @GetMapping("/csv")
    public ResponseEntity<byte[]> csv(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "3") int umbral) {
        LocalDate[] rango = resolverRango(desde, hasta);
        ReporteComedorService.Resumen resumen = service.generar(rango[0], rango[1], umbral);

        StringBuilder sb = new StringBuilder("\uFEFF");
        sb.append("Nombre;Identificación;Sección;Días asistidos;Ausencias justificadas;Ausencias sin justificar;Alerta\r\n");
        for (ReporteComedorService.FilaResumen f : resumen.filas()) {
            sb.append(celda(f.nombre())).append(';')
                    .append(celda(f.identificacion())).append(';')
                    .append(celda(f.seccion())).append(';')
                    .append(f.asistidos()).append(';')
                    .append(f.justificadas()).append(';')
                    .append(f.sinJustificar()).append(';')
                    .append(f.alerta() ? "Sí" : "No").append("\r\n");
        }

        String archivo = "asistencia-comedor-" + rango[0] + "-a-" + rango[1] + ".csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + archivo + "\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    private LocalDate[] resolverRango(LocalDate desde, LocalDate hasta) {
        LocalDate fin = hasta != null ? hasta : LocalDate.now();
        LocalDate inicio = desde != null ? desde : fin.withDayOfMonth(1);
        if (inicio.isAfter(fin)) {
            LocalDate t = inicio;
            inicio = fin;
            fin = t;
        }
        return new LocalDate[]{inicio, fin};
    }

    // Protege contra fórmulas al abrir el CSV en Excel y escapa separadores
    private String celda(String valor) {
        String s = valor == null ? "" : valor;
        if (!s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0) {
            s = "'" + s;
        }
        if (s.contains(";") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            s = "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}