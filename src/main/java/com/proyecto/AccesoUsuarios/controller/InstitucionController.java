package com.proyecto.AccesoUsuarios.controller;

import java.util.Map;
import java.util.HashMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.client.RestTemplate;

import com.proyecto.AccesoUsuarios.model.Convocatoria;
import com.proyecto.AccesoUsuarios.model.Usuario;
import com.proyecto.AccesoUsuarios.repository.ConvocatoriaRepository;
import com.proyecto.AccesoUsuarios.repository.UsuarioRepository;
import com.proyecto.AccesoUsuarios.repository.InscripcionRepository;

@Controller
@RequestMapping("/institucion")
public class InstitucionController {

    @Autowired private UsuarioRepository usuarioRepo;
    @Autowired private ConvocatoriaRepository convocatoriaRepo;
    @Autowired private InscripcionRepository inscripcionRepo;

    @GetMapping("/dashboard")
    public String dashboardInstitucion(Authentication auth, Model model) {
        try {
            // 1. Identificación dinámica del usuario
            String username = auth.getName();
            Usuario institucion = usuarioRepo.findByUserName(username)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            
            Long idDinamico = institucion.getId();
            System.out.println("========== DASHBOARD START ==========");
            System.out.println(">>> Usuario: " + username + " | ID: " + idDinamico);

            // 2. Datos locales (Java)
            model.addAttribute("nombreUsuario", username);
            model.addAttribute("misConvocatoriasCount", convocatoriaRepo.countByCreador(institucion));
            model.addAttribute("misInscritosCount", inscripcionRepo.countByConvocatoria_Creador(institucion));
            model.addAttribute("ultimosInscritos", inscripcionRepo.findByConvocatoria_Creador(institucion));

            // 3. Llamada al Microservicio (Python)
            String urlPython = "http://localhost:5000/api/stats/institucion/" + idDinamico;
            System.out.println(">>> Llamando a Python: " + urlPython);

            try {
                RestTemplate restTemplate = new RestTemplate();
                // Usamos una pausa corta (timeout) para que Java no se quede colgado si Python no responde
                Map stats = restTemplate.getForObject(urlPython, Map.class);
                
                if (stats != null && !stats.isEmpty()) {
                    System.out.println(">>> STATS RECIBIDAS: " + stats);
                    model.addAttribute("stats", stats);
                } else {
                    System.out.println(">>> ADVERTENCIA: Python devolvió datos vacíos.");
                    model.addAttribute("stats", new HashMap<String, Object>());
                }
            } catch (Exception e) {
                System.out.println(">>> ERROR PYTHON: " + e.getMessage());
                model.addAttribute("error", "Servicio analítico no disponible");
                model.addAttribute("stats", null);
            }
            
            System.out.println("========== DASHBOARD END ==========");

        } catch (Exception e) {
            System.err.println(">>> ERROR GENERAL EN DASHBOARD: " + e.getMessage());
            e.printStackTrace();
        }

        return "dashboard/institucion";
    }

        @GetMapping("/mis-convocatorias") 
            public String listarMisConvocatorias(Model model, Authentication auth) {
                String username = auth.getName();
                Usuario institucion = usuarioRepo.findByUserName(username).orElseThrow();
                
                // Buscamos las convocatorias creadas por esta institución
                // (Asegúrate de haber agregado findByCreador en tu repositorio como vimos antes)
                model.addAttribute("convocatorias", convocatoriaRepo.findByCreador(institucion));
                model.addAttribute("nombreUsuario", institucion.getUserName());
                
                // Busca el archivo en templates/institucion/mis_convocatorias.html
                return "institucion/mis_convocatorias";
            }

        @PostMapping("/convocatorias/toggle/{id}")
            public String toggleEstadoConvocatoria(@PathVariable Long id, Authentication auth) {
                String username = auth.getName();
                Usuario institucion = usuarioRepo.findByUserName(username).orElseThrow();
                
                // 1. Buscamos la convocatoria asegurándonos de que sea de esta institución
                // Usamos el repositorio de convocatorias
                Convocatoria conv = convocatoriaRepo.findById(id)
                        .filter(c -> c.getCreador().getId().equals(institucion.getId()))
                        .orElseThrow(() -> new RuntimeException("No autorizado"));

                // 2. Solo permitimos cambiar si no está ANULADA por el administrador
                if (!"ANULADA".equals(conv.getEstado())) {
                    if ("ACTIVA".equals(conv.getEstado())) {
                        conv.setEstado("INACTIVA");
                        conv.setActiva(false);
                    } else {
                        conv.setEstado("ACTIVA");
                        conv.setActiva(true);
                    }
                    convocatoriaRepo.save(conv);
                }

                return "redirect:/institucion/mis-convocatorias";
}
 
}