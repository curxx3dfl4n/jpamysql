// Indica el paquete al que pertenece esta clase
package com.sena.jpamysql.controller;

// Importa la entidad User, que representa la tabla de usuarios en la base de datos
import com.sena.jpamysql.entity.User;

// Importa el repositorio que permitirá realizar operaciones CRUD sobre la entidad User
import com.sena.jpamysql.repository.UserRepository;

// Permite que Spring inyecte automáticamente dependencias
import org.springframework.beans.factory.annotation.Autowired;

// Marca esta clase como un controlador de Spring MVC
import org.springframework.stereotype.Controller;

// Permite devolver una respuesta HTTP completa (con código de estado y cuerpo)
import org.springframework.http.ResponseEntity;

// Anotaciones para manejar solicitudes HTTP
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

// Permite capturar el resultado de la validación
import org.springframework.validation.BindingResult;

// Activa las validaciones declaradas con anotaciones en la entidad
import jakarta.validation.Valid;

import java.util.Optional;
import java.util.stream.Collectors;

// Permite definir una ruta base para todos los métodos del controlador
import org.springframework.web.bind.annotation.RequestMapping;

// Obtiene parámetros enviados desde la URL o desde un formulario
import org.springframework.web.bind.annotation.RequestParam;

// Indica que el valor retornado será enviado directamente al cliente
// en lugar de buscar una vista HTML
import org.springframework.web.bind.annotation.ResponseBody;

// Convierte esta clase en un controlador administrado por Spring
@Controller

// Todas las rutas de este controlador comenzarán con "/demo"
@RequestMapping(path="/demo")
public class MainController {

    // Inyección automática del repositorio UserRepository.
    // Spring crea el objeto automáticamente y lo asigna a esta variable.
    @Autowired
    private UserRepository userRepository;

    // Atiende únicamente solicitudes HTTP POST.
    // La ruta completa será: /demo/add
    @PostMapping(path="/add")
    public ResponseEntity<String> addNewUser(
            // @RequestParam recibe los parámetros del formulario
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String direccion,
            @RequestParam String celular,
            @RequestParam String cargo) {

        // Construimos el objeto User con los valores recibidos
        User n = new User();
        n.setName(name);
        n.setEmail(email);
        n.setDireccion(direccion);
        n.setCelular(celular);
        n.setCargo(cargo);

        // Validamos manualmente usando el validador de Jakarta Validation
        jakarta.validation.Validator validator = jakarta.validation.Validation
                .buildDefaultValidatorFactory()
                .getValidator();

        var violations = validator.validate(n);

        // Si hay errores de validación, recopilamos los mensajes y devolvemos 400
        if (!violations.isEmpty()) {
            String errors = violations.stream()
                    .map(v -> "• " + v.getMessage())
                    .collect(Collectors.joining("\n"));
            return ResponseEntity.badRequest().body(errors);
        }

        // Si no hay errores, guardamos el usuario en la base de datos
        userRepository.save(n);
        return ResponseEntity.ok("Saved");
    }

    // Atiende solicitudes HTTP GET.
    // La ruta completa será: /demo/all
    @GetMapping(path="/all")

    // Devuelve directamente el resultado como JSON o XML
    public @ResponseBody Iterable<User> getAllUsers() {

        // Obtiene todos los usuarios almacenados en la base de datos.
        // findAll() es un método heredado de CrudRepository/JpaRepository.
        return userRepository.findAll();
    }

    // Actualizar un usuario existente
    @PutMapping(path="/update")
    public ResponseEntity<String> updateUser(
            @RequestParam Integer id,
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String direccion,
            @RequestParam String celular,
            @RequestParam String cargo) {

        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            user.setName(name);
            user.setEmail(email);
            user.setDireccion(direccion);
            user.setCelular(celular);
            user.setCargo(cargo);

            // Validamos el objeto actualizado antes de guardar
            jakarta.validation.Validator validator = jakarta.validation.Validation
                    .buildDefaultValidatorFactory()
                    .getValidator();

            var violations = validator.validate(user);

            // Si hay errores de validación, devolvemos 400 con los mensajes
            if (!violations.isEmpty()) {
                String errors = violations.stream()
                        .map(v -> "• " + v.getMessage())
                        .collect(Collectors.joining("\n"));
                return ResponseEntity.badRequest().body(errors);
            }

            userRepository.save(user);
            return ResponseEntity.ok("Updated");
        }
        return ResponseEntity.badRequest().body("Usuario no encontrado");
    }

    // Eliminar un usuario
    @DeleteMapping(path="/delete")
    public @ResponseBody String deleteUser(@RequestParam Integer id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return "Deleted";
        }
        return "User not found";
    }

    // Buscar por id
    @GetMapping(path="/find/id")
    public @ResponseBody Optional<User> getUserById(@RequestParam Integer id) {
        return userRepository.findById(id);
    }

    // Buscar por email
    @GetMapping(path="/find/email")
    public @ResponseBody Iterable<User> getUserByEmail(@RequestParam String email) {
        return userRepository.findByEmail(email);
    }

    // Búsqueda por 2 campos (AND)
    @GetMapping(path="/find/nameAndCargo")
    public @ResponseBody Iterable<User> getUserByNameAndCargo(
            @RequestParam String name, 
            @RequestParam String cargo) {
        return userRepository.findByNameAndCargo(name, cargo);
    }

    // Búsqueda por 3 campos (OR)
    @GetMapping(path="/find/nameOrEmailOrCargo")
    public @ResponseBody Iterable<User> getUserByNameOrEmailOrCargo(
            @RequestParam String name, 
            @RequestParam String email, 
            @RequestParam String cargo) {
        return userRepository.findByNameOrEmailOrCargo(name, email, cargo);
    }

}