package com.proyecto.AccesoUsuarios.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository; // Buena práctica añadir esto

import com.proyecto.AccesoUsuarios.model.Convocatoria;
import com.proyecto.AccesoUsuarios.model.Usuario;

@Repository
public interface ConvocatoriaRepository extends JpaRepository<Convocatoria, Long> {
    
    // 1. Para el estudiante: Ver solo las que dicen "ACTIVA"
    List<Convocatoria> findByEstado(String estado);

    // 2. Para el Dashboard Institución: Contar cuántas han creado (KPI)
    long countByCreador(Usuario creador);

    // 3. ¡ESTE FALTABA! Para la lista "Mis Convocatorias"
    // Busca todas las convocatorias creadas por una institución específica
    List<Convocatoria> findByCreador(Usuario creador);
    
    // 4. (Opcional) Si tu Dashboard Admin usa este conteo general
    long countByActivaTrue();
}