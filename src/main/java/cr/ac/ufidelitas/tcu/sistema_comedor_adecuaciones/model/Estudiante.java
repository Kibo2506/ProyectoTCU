package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "estudiante")
public class Estudiante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String identificacion;
    private String fechaNacimiento;
    private String seccion;
    private String domicilioFisico;
    private String condicion;       // regular, condicionado, repitente...
    private String nacionalidad;
    private String genero;
    private String foto;            // ruta o URL de la imagen
    private String correoElectronico;
    private boolean becado;
    private String estado;          // activo / inactivo — controla las pestañas de la UI
    private String codigoCarnet;

    public String getCodigoCarnet() {
        return codigoCarnet;
    }

    public void setCodigoCarnet(String codigoCarnet) {
        this.codigoCarnet = codigoCarnet;
    }

    @OneToMany(mappedBy = "estudiante", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Encargado> encargados;

    @OneToMany(mappedBy = "estudiante", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Adecuacion> adecuaciones;

    // Getters y setters (Alt+Insert en IntelliJ)

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public void setIdentificacion(String identificacion) {
        this.identificacion = identificacion;
    }

    public String getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(String fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getSeccion() {
        return seccion;
    }

    public void setSeccion(String seccion) {
        this.seccion = seccion;
    }

    public String getDomicilioFisico() {
        return domicilioFisico;
    }

    public void setDomicilioFisico(String domicilioFisico) {
        this.domicilioFisico = domicilioFisico;
    }

    public String getCondicion() {
        return condicion;
    }

    public void setCondicion(String condicion) {
        this.condicion = condicion;
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    public void setNacionalidad(String nacionalidad) {
        this.nacionalidad = nacionalidad;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public void setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
    }

    public boolean isBecado() {
        return becado;
    }

    public void setBecado(boolean becado) {
        this.becado = becado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public List<Encargado> getEncargados() {
        return encargados;
    }

    public void setEncargados(List<Encargado> encargados) {
        this.encargados = encargados;
    }

    public List<Adecuacion> getAdecuaciones() {
        return adecuaciones;
    }

    public void setAdecuaciones(List<Adecuacion> adecuaciones) {
        this.adecuaciones = adecuaciones;
    }
}