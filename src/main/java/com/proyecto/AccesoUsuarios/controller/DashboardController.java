package com.proyecto.AccesoUsuarios.controller;


import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.proyecto.AccesoUsuarios.model.Notificacion;
import com.proyecto.AccesoUsuarios.model.Usuario;
import com.proyecto.AccesoUsuarios.repository.ConvocatoriaRepository;
import com.proyecto.AccesoUsuarios.repository.InscripcionRepository;
import com.proyecto.AccesoUsuarios.repository.NotificacionRepository;
import com.proyecto.AccesoUsuarios.repository.UsuarioRepository;

@Controller
public class DashboardController {

    @Autowired private NotificacionRepository notificacionRepo;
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
        // Dentro de DashboardController.java
            else if ("INSTITUCION".equals(usuario.getRol()) || auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_INSTITUCION"))) {
                // Redirigimos a la ruta que SÍ tiene la lógica de Python
                return "redirect:/institucion/dashboard"; 
            }

        // -----------------------------------------------------------
        // 3. LÓGICA PARA EL ESTUDIANTE (USUARIO)
        // -----------------------------------------------------------
        else {
            List<Notificacion> notificaciones = notificacionRepo.findByUsuarioAndLeidaFalse(usuario);
            
            // 3. PÁSALAS AL MODELO (Asegúrate que los nombres coincidan con tu HTML)
            model.addAttribute("notificaciones", notificaciones);
            model.addAttribute("notificacionesNoLeidas", notificaciones.size());


            model.addAttribute("misInscripciones", inscripcionRepo.findByUsuario(usuario));
            model.addAttribute("convocatoriasDisponibles", convocatoriaRepo.findAll());
            model.addAttribute("nombreUsuario", usuario.getUserName());

            // Redirige al archivo: src/main/resources/templates/home.html
            // (IMPORTANTE: Mantenlo como "home", no "dashboard/home" si tu archivo está en la raíz templates)
            return "home"; 
        }
    }
}