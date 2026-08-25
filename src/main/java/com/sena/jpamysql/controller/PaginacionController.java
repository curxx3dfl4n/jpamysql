// Paquete del controlador
package com.sena.jpamysql.controller;

import com.sena.jpamysql.entity.User;
import com.sena.jpamysql.repository.UserPageRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.Map;

// Controlador EXCLUSIVO para paginación.
// Usa la ruta base /pagina para no interferir con /demo (MainController).
@Controller
@RequestMapping(path = "/pagina")
public class PaginacionController {

    // Inyección del repositorio de paginación
    @Autowired
    private UserPageRepository userPageRepository;

    // GET /pagina/usuarios?page=0&size=5&sort=name
    // Devuelve una página de usuarios en formato JSON con metadatos de paginación.
    @GetMapping(path = "/usuarios")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getUsuariosPaginados(
            // Número de página (empieza en 0)
            @RequestParam(defaultValue = "0") int page,
            // Cantidad de registros por página
            @RequestParam(defaultValue = "5") int size,
            // Campo por el que se ordena
            @RequestParam(defaultValue = "id") String sort) {

        // Construye el objeto Pageable con página, tamaño y ordenamiento
        Pageable pageable = PageRequest.of(page, size, Sort.by(sort).ascending());

        // Consulta la base de datos con paginación
        Page<User> pageResult = userPageRepository.findAll(pageable);

        // Construimos la respuesta con los datos y metadatos de paginación
        Map<String, Object> response = new HashMap<>();
        response.put("usuarios",       pageResult.getContent());        // Lista de usuarios de esta página
        response.put("paginaActual",   pageResult.getNumber());         // Número de página actual (base 0)
        response.put("totalPaginas",   pageResult.getTotalPages());     // Total de páginas disponibles
        response.put("totalRegistros", pageResult.getTotalElements());  // Total de registros en la BD
        response.put("tamañoPagina",   pageResult.getSize());           // Registros por página
        response.put("esPrimera",      pageResult.isFirst());           // ¿Es la primera página?
        response.put("esUltima",       pageResult.isLast());            // ¿Es la última página?

        return ResponseEntity.ok(response);
    }
}
