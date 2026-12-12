package com.alejandro.huespedes.entity;


import com.ossiel.commons.enums.TipoDocumento;
import com.ossiel.commons.enums.EstadoRegistro;
import com.ossiel.commons.exceptions.ConflictoException;
import com.ossiel.commons.exceptions.DatoInvalidoException;
import com.ossiel.commons.utils.StringCustomUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "HUESPEDES")
@AllArgsConstructor
@NoArgsConstructor
@Builder @Getter
public class Huesped {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_HUESPED")
    private Long id;

    @Column(name = "NOMBRE", length = 50, nullable = false)
    private String nombre;

    @Column(name = "APELLIDO", length = 50, nullable = false)
    private String apellido;

    @Column(name = "EMAIL", length = 100, nullable = false)
    private String email;

    @Column(name = "TELEFONO", length = 10, nullable = false)
    private String telefono;

    @Enumerated(EnumType.STRING)
    @Column(name = "TIPO_DOCUMENTO", length = 30, nullable = false)
    private TipoDocumento tipoDocumento;

    @Column(name = "NUMERO_DOCUMENTO", length =20, nullable = false)
    private String numeroDocumento;

    @Column(name = "NACIONALIDAD", length = 100, nullable = false)
    private String nacionalidad;

    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO_REGISTRO", length =20, nullable = false)
    private EstadoRegistro estadoRegistro;


    public String obtenerNombreCompleto() {
        return String.join(" ",
                this.getNombre(),
                this.getApellido());
    }



    public static void validarDatos(
            String nombre, String apellido, String email,
            String telefono,
            String nacionalidad){

        StringCustomUtils.validarTamanio(nombre, 2, 50,
                "El nombre es requerido y debe contener entre 2 y 50 caracteres");

        StringCustomUtils.validarTamanio(apellido, 2, 50,
                "El apellido es requerido y debe contener entre 2 y 50 caracteres");

        StringCustomUtils.validarTamanio(email, 2, 100,
                "El email es requerido y debe contener entre 2 y 100 caracteres");


        StringCustomUtils.validarTamanio(telefono, 10, 10,
                "El telefono es requerido y debe contener exactamente 10 digitos");

        StringCustomUtils.validarTamanio(nacionalidad, 2, 100,
                "La nacionalidad es requerido y debe contener entre 2 y 100 caracteres");
    }



    private static void validarDocumento(TipoDocumento tipoDocumento,
                                         String numeroDocumento) {

        if (tipoDocumento == null)
            throw new DatoInvalidoException(
                    "El tipo de documento es requerido");

        StringCustomUtils.validarTamanio(numeroDocumento, 8, 20,
                "El número de documento es requerido y debe contener entre 8 y 20 caracteres");
    }


    private void actualizarDocumento(TipoDocumento tipoDocumento,
                                     String numeroDocumento) {

        validarDocumento(tipoDocumento, numeroDocumento);

        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = numeroDocumento.trim();
    }


    public void actualizar(String nombre, String apellido,
                           String email, String telefono,
                           TipoDocumento tipoDocumento,
                           String numeroDocumento, String nacionalidad) {

        validarNoEliminado();

        validarDatos(nombre, apellido, email, telefono, nacionalidad);

        actualizarDocumento(tipoDocumento, numeroDocumento);

        this.nombre = nombre.trim();
        this.apellido = apellido.trim();
        this.email = email.trim().toLowerCase();
        this.telefono = telefono.trim();
        this.nacionalidad = nacionalidad.trim();
    }



    public static Huesped crear(String nombre, String apellido, String email,
                                String telefono, TipoDocumento tipoDocumento,
                                String numeroDocumento, String nacionalidad
    ){

        validarDatos(nombre, apellido, email, telefono, nacionalidad);
        validarDocumento(tipoDocumento, numeroDocumento);

        return Huesped.builder()
                .nombre(nombre.trim())
                .apellido(apellido.trim())
                .email(email.trim().toLowerCase())
                .telefono(telefono.trim())
                .tipoDocumento(tipoDocumento)
                .numeroDocumento(numeroDocumento.trim())
                .nacionalidad(nacionalidad.trim())
                .estadoRegistro(EstadoRegistro.ACTIVO)
                .build();
    }


    public void eliminar() {
        validarNoEliminado();
        this.estadoRegistro = EstadoRegistro.ELIMINADO;
    }

    private void validarNoEliminado() {
        if (this.estadoRegistro == EstadoRegistro.ELIMINADO)
            throw new ConflictoException("El huésped ya está eliminado");
    }

}



