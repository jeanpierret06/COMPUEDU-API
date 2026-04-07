package com.proyecto.AccesoUsuarios.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.proyecto.AccesoUsuarios.model.Inscripcion;
import com.proyecto.AccesoUsuarios.model.Usuario;
import com.proyecto.AccesoUsuarios.repository.ConvocatoriaRepository;
import com.proyecto.AccesoUsuarios.repository.InscripcionRepository;
import com.proyecto.AccesoUsuarios.repository.UsuarioRepository;

@Controller
public class DashboardController {

    @Autowired private UsuarioRepository usuarioRepo;
    @Autowired private ConvocatoriaRepository convocatoriaRepo;
    @Autowired private InscripcionRepository inscripcionRepo;

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        String username = auth.getName();
        Usuario usuario = usuarioRepo.findByUserName(username).orElseThrow(); 

        // -----------------------------------------------------------
        // 1. LÓGICA PARA EL ADMINISTRADOR
        // -----------------------------------------------------------
        if ("ADMIN".equals(usuario.getRol()) || auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            
            model.addAttribute("totalUsuarios", usuarioRepo.count());
            model.addAttribute("usuariosPendientes", 0); // Placeholder
            model.addAttribute("convocatoriasActivas", convocatoriaRepo.count());
            model.addAttribute("totalInscripciones", inscripcionRepo.count());
            
            return "dashboard/admin"; 
        }
        
        // -----------------------------------------------------------
        // 2. LÓGICA PARA LA INSTITUCIÓN (NUEVO)
        // -----------------------------------------------------------
        // 2. LÓGICA INSTITUCIÓN
        else if ("INSTITUCION".equals(usuario.getRol()) || auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_INSTITUCION"))) {
            
            model.addAttribute("nombreUsuario", usuario.getUserName());
            
            // KPI 1: Total de mis convocatorias
            long misConvocatorias = convocatoriaRepo.countByCreador(usuario);
            model.addAttribute("misConvocatoriasCount", misConvocatorias); 
            
            // KPI 2: Total de estudiantes inscritos a MIS convocatorias
            long misInscritos = inscripcionRepo.countByConvocatoria_Creador(usuario);
            model.addAttribute("misInscritosCount", misInscritos);

            // TABLA: Traemos las últimas 5 inscripciones (o todas) para mostrarlas en el dashboard
            List<Inscripcion> ultimosInscritos = inscripcionRepo.findByConvocatoria_Creador(usuario);
            model.addAttribute("ultimosInscritos", ultimosInscritos);
            
            return "dashboard/institucion"; 
        }

        // -----------------------------------------------------------
        // 3. LÓGICA PARA EL ESTUDIANTE (USUARIO)
        // -----------------------------------------------------------
        else {
            model.addAttribute("misInscripciones", inscripcionRepo.findByUsuario(usuario));
            model.addAttribute("convocatoriasDisponibles", convocatoriaRepo.findAll());
            model.addAttribute("nombreUsuario", usuario.getUserName());

            // Redirige al archivo: src/main/resources/templates/home.html
            // (IMPORTANTE: Mantenlo como "home", no "dashboard/home" si tu archivo está en la raíz templates)
            return "home"; 
        }
    }
}