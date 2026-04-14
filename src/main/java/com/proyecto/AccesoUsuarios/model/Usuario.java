package com.proyecto.AccesoUsuarios.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "usuarios")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String userName;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String rol; // ROLE_ADMIN, ROLE_USER

    // CAMBIO 1: Cambiamos 'false' por 'true'
    // Así el usuario ya entra habilitado y puede hacer login de inmediato.
    // En tu clase Usuario.java

    @Column(name="habilitado")
    private boolean habilitado = true; // Por defecto activo para nuevos registros

    // Método útil para la interfaz administrativa
    public String getEstadoTexto() {
        return this.habilitado ? "Activo" : "Inactivo";
    }

    // CAMBIO 2: Nuevos campos para coincidir con el formulario
    @Column(name = "email")
    private String email;

    @Column(name = "telefono")
    private String telefono;
    //añadimos campo para token de recuperación de contraseña para que la base de datos recuerde que el usuario solicito un cambio de clave mediante identificador unico token
    @Column(name = "token_recuperacion")
    private String tokenRecuperacion;
    
}