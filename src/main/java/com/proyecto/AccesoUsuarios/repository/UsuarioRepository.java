package com.proyecto.AccesoUsuarios.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.proyecto.AccesoUsuarios.model.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // 1. SOLUCIÓN AL ERROR: findByUserName
    // Spring buscará automáticamente por el campo 'userName'
    Optional<Usuario> findByUserName(String userName);

    // 2. SOLUCIÓN AL ERROR: findByHabilitadoFalse
    // Busca usuarios donde habilitado = false
    List<Usuario> findByHabilitadoFalse();

    // 3. SOLUCIÓN AL ERROR: countByHabilitadoFalse
    // Cuenta cuántos usuarios hay inactivos (para el dashboard)
    long countByHabilitadoFalse();
    
    // (Opcional) Método útil si necesitas validar registro por email
    Optional<Usuario> findByEmail(String email);
    
    // (Opcional) Para verificar si existe antes de guardar
    boolean existsByUserName(String userName);

    // Para buscar al usuario cuando hace clic en el link del correo
    Optional<Usuario> findByTokenRecuperacion(String tokenRecuperacion);
    //poder buscar usuarios en la base de datos usando su correo o el token que llega desde el link del email
}