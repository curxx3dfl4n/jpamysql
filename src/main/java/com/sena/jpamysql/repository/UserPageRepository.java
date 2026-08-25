// Paquete del repositorio
package com.sena.jpamysql.repository;

// Importa la entidad User
import com.sena.jpamysql.entity.User;

// JpaRepository extiende PagingAndSortingRepository, lo que incluye
// soporte nativo para paginación mediante el objeto Pageable.
import org.springframework.data.jpa.repository.JpaRepository;

// Este repositorio es EXCLUSIVO para operaciones de paginación.
// Coexiste con UserRepository sin modificarlo.
public interface UserPageRepository extends JpaRepository<User, Integer> {
    // JpaRepository ya provee automáticamente:
    //   findAll(Pageable pageable) → Page<User>
    // No es necesario declarar ningún método adicional.
}
