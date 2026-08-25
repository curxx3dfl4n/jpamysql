// Indica el paquete donde se encuentra la clase
package com.sena.jpamysql.entity;

// Importa la anotación @Nullable para indicar que un atributo puede contener un valor nulo
import org.jspecify.annotations.Nullable;

// Importaciones de JPA (Jakarta Persistence)
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// Importaciones de Jakarta Validation (Bean Validation / JSR-380)
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Indica que esta clase es una entidad JPA.
// Hibernate la convertirá automáticamente en una tabla de la base de datos.
@Entity
public class User {

    // Indica que este atributo será la clave primaria (Primary Key) de la tabla.
    @Id

    // Especifica que el valor del ID será generado automáticamente.
    // GenerationType.AUTO permite que Hibernate elija la mejor estrategia
    // según la base de datos utilizada.
    @GeneratedValue(strategy = GenerationType.AUTO)

    // El identificador puede ser nulo antes de guardar el objeto en la base de datos.
    // Una vez guardado, Hibernate asignará un valor automáticamente.
    private @Nullable Integer id;

    // @NotBlank: no permite nulo ni cadena vacía/espacios
    // @Size: limita la longitud del nombre entre 2 y 100 caracteres
    @NotBlank(message = "El nombre no puede estar vacío")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String name;

    // @NotBlank: no permite nulo ni cadena vacía/espacios
    // @Email: valida que el formato sea un correo electrónico válido
    @NotBlank(message = "El correo electrónico no puede estar vacío")
    @Email(message = "El correo electrónico no tiene un formato válido")
    private String email;

    // @NotBlank: no permite nulo ni cadena vacía/espacios
    // @Size: limita la longitud máxima de la dirección
    @NotBlank(message = "La dirección no puede estar vacía")
    @Size(max = 150, message = "La dirección no puede superar los 150 caracteres")
    private String direccion;

    // @NotBlank: no permite nulo ni cadena vacía/espacios
    // @Pattern: valida que el celular contenga sólo entre 7 y 15 dígitos
    @NotBlank(message = "El celular no puede estar vacío")
    @Pattern(regexp = "^[0-9]{7,15}$", message = "El celular debe contener entre 7 y 15 dígitos numéricos")
    private String celular;

    // @NotBlank: no permite nulo ni cadena vacía/espacios
    // @Size: limita la longitud del cargo entre 2 y 50 caracteres
    @NotBlank(message = "El cargo no puede estar vacío")
    @Size(min = 2, max = 50, message = "El cargo debe tener entre 2 y 50 caracteres")
    private String cargo;

    // ==========================
    // MÉTODOS GETTERS Y SETTERS
    // ==========================

    // Devuelve el valor del ID
    public Integer getId() {
        return id;
    }

    // Modifica el valor del ID.
    // Normalmente no se utiliza porque Hibernate lo genera automáticamente.
    public void setId(Integer id) {
        this.id = id;
    }

    // Devuelve el nombre del usuario
    public String getName() {
        return name;
    }

    // Asigna un nuevo nombre al usuario
    public void setName(String name) {
        this.name = name;
    }

    // Devuelve el correo electrónico del usuario
    public String getEmail() {
        return email;
    }

    // Asigna un nuevo correo electrónico al usuario
    public void setEmail(String email) {
        this.email = email;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        this.celular = celular;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }
}