package com.proyecto.AccesoUsuarios.controller;

import java.io.IOException;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors; // IMPORTANTE: Necesario para filtrar los IDs


import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes; // Para mensajes de éxito

import com.lowagie.text.DocumentException;
import com.proyecto.AccesoUsuarios.Utils.ComprobanteExporterPDF;
import com.proyecto.AccesoUsuarios.model.Convocatoria;
import com.proyecto.AccesoUsuarios.model.FiltroEstudiante;
import com.proyecto.AccesoUsuarios.model.Inscripcion;
import com.proyecto.AccesoUsuarios.model.Notificacion;
import com.proyecto.AccesoUsuarios.model.Usuario;
import com.proyecto.AccesoUsuarios.repository.ConvocatoriaRepository;
import com.proyecto.AccesoUsuarios.repository.FiltroEstudianteRepository;
import com.proyecto.AccesoUsuarios.repository.InscripcionRepository;
import com.proyecto.AccesoUsuarios.repository.NotificacionRepository;
import com.proyecto.AccesoUsuarios.repository.UsuarioRepository;
import com.proyecto.AccesoUsuarios.services.ConvocatoriaService;


import jakarta.servlet.http.HttpServletResponse;

@Controller
@RequestMapping("/convocatorias")
public class ConvocatoriaController {

    @Autowired private ConvocatoriaRepository convocatoriaRepo;
    @Autowired private InscripcionRepository inscripcionRepo;
    @Autowired private UsuarioRepository usuarioRepo;
    @Autowired private ConvocatoriaService convocatoriaService;
    @Autowired private FiltroEstudianteRepository filtroRepo;
    @Autowired private NotificacionRepository notificacionRepo;

    public ConvocatoriaController(ConvocatoriaService convocatoriaService) {
        this.convocatoriaService = convocatoriaService;
    }

    // --- SECCION ADMIN ---
    @GetMapping("/nueva")
    public String nuevaConvocatoria(Model model) {
        model.addAttribute("convocatoria", new Convocatoria());
        return "convocatorias/form_admin"; 
    }

    @PostMapping("/guardar") // Esta es la ruta que tienes en el HTML
    public String guardarConvocatoriaUnificada(@ModelAttribute Convocatoria convocatoria, Authentication auth) {
        try {
            // 1. OBTENER EL CREADOR (Institución o Admin)
            String username = auth.getName();
            Usuario creador = usuarioRepo.findByUserName(username).orElseThrow();
            
            // 2. CONFIGURAR DATOS INICIALES
            convocatoria.setCreador(creador);
            convocatoria.setActiva(true); 
            convocatoria.setEstado("ACTIVA");

            // 3. GUARDAR LA CONVOCATORIA PRIMERO
            convocatoriaRepo.save(convocatoria);
            System.out.println(">>> Convocatoria guardada por: " + creador.getUserName());

            // 4. LÓGICA DE NOTIFICACIONES (El Match)
            List<FiltroEstudiante> filtros = filtroRepo.findAll();
            String tituloNormalizado = normalizarTexto(convocatoria.getTitulo());

            for (FiltroEstudiante filtro : filtros) {
                // Verificamos si la categoría coincide
                if (convocatoria.getCategoria() != null && 
                    convocatoria.getCategoria().equalsIgnoreCase(filtro.getCategoria())) {
                    
                    String palabrasFiltro = normalizarTexto(filtro.getPalabraClave());
                    
                    // Verificamos si el título contiene la palabra clave
                    if (tituloNormalizado.contains(palabrasFiltro)) {
                        Notificacion n = new Notificacion();
                        n.setMensaje("¡Nueva oportunidad para ti! " + convocatoria.getTitulo());
                        n.setUsuario(filtro.getUsuario());
                        n.setConvocatoria(convocatoria);
                        n.setLeida(false);
                        n.setFechaCreacion(LocalDateTime.now());
                        
                        notificacionRepo.save(n);
                        System.out.println(">>> NOTIFICACIÓN CREADA para: " + filtro.getUsuario().getUserName());
                    }
                }
            }

            // 5. REDIRECCIÓN SEGÚN ROL
            if ("INSTITUCION".equals(creador.getRol())) {
                return "redirect:/institucion/mis-convocatorias";
            }
            return "redirect:/dashboard";

        } catch (Exception e) {
            System.err.println(">>> ERROR: " + e.getMessage());
            return "redirect:/dashboard?error";
        }
    }

    @GetMapping("/notificaciones/leer/{id}")
    public String marcarComoLeida(@PathVariable Long id) {
        Notificacion noti = notificacionRepo.findById(id).orElseThrow();
        noti.setLeida(true); // Cambiamos el estado
        notificacionRepo.save(noti); // Guardamos el cambio en MySQL
        
        // Redirigimos a la página de convocatorias para que el usuario vea el detalle
        return "redirect:/convocatorias/disponibles";
    }

    // --- SECCION USUARIO ---

    // 1. LISTAR DISPONIBLES (Con lógica de verificación)
    @GetMapping("/disponibles")
    public String listarDisponibles(Model model, Authentication auth) {
        // CAMBIO: En lugar de findAll(), usamos findByEstado("ACTIVA")
        // Así el estudiante solo ve las aprobadas.
        List<Convocatoria> convocatorias = convocatoriaRepo.findByEstado("ACTIVA");
        
        // ... (El resto del código de inscripcionesIds sigue igual) ...
        String username = auth.getName();
        Usuario usuario = usuarioRepo.findByUserName(username).orElseThrow();
        List<Long> inscripcionesIds = inscripcionRepo.findByUsuario(usuario).stream()
                .map(i -> i.getConvocatoria().getId())
                .collect(Collectors.toList());

        model.addAttribute("convocatorias", convocatorias);
        model.addAttribute("inscripcionesIds", inscripcionesIds);
        
        return "convocatorias/lista_usuario";
    }

    // 2. INSCRIBIRSE (Con mensajes de confirmación)
    @PostMapping("/inscribirse/{id}")
    public String inscribirse(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttrs) {
        String username = auth.getName();
        Usuario usuario = usuarioRepo.findByUserName(username).orElseThrow();
        Convocatoria conv = convocatoriaRepo.findById(id).orElseThrow();

        // Validamos si ya existe para evitar duplicados
        if (!inscripcionRepo.existsByUsuarioAndConvocatoria(usuario, conv)) {
            Inscripcion ins = new Inscripcion();
            ins.setUsuario(usuario);
            ins.setConvocatoria(conv);
            ins.setFechaInscripcion(LocalDateTime.now());
            inscripcionRepo.save(ins);
            
            // Mensaje de éxito
            redirectAttrs.addFlashAttribute("mensaje", "¡Inscripción exitosa!");
        } else {
            redirectAttrs.addFlashAttribute("error", "Ya estabas inscrito en esta convocatoria.");
        }
        
        // Redirigimos a "Mis Inscripciones" para que vea el resultado
        return "redirect:/convocatorias/mis-inscripciones"; 
    }
    
    @GetMapping("/mis-inscripciones")
    public String misInscripciones(Model model, Authentication auth) {
        String username = auth.getName();
        Usuario usuario = usuarioRepo.findByUserName(username).orElseThrow();
        model.addAttribute("inscripciones", inscripcionRepo.findByUsuario(usuario));
        return "convocatorias/mis_inscripciones";
    }

    @GetMapping("/oportunidades")
    public String verOportunidades(@RequestParam(name = "keyword", required = false) String keyword, Model model) {
        List<Convocatoria> lista = convocatoriaService.listarParaEstudiante(keyword);
        
        model.addAttribute("convocatorias", lista);
        model.addAttribute("keyword", keyword);
        
        // AÑADE ESTA LÍNEA para evitar el error de "null object"
        model.addAttribute("inscripcionesIds", new java.util.ArrayList<Long>()); 
        
        return "convocatorias/lista_usuario"; 
    }

    @GetMapping("/comprobante/{id}")
    public void descargarComprobante(@PathVariable Long id, HttpServletResponse response) throws IOException, DocumentException {
        Inscripcion inscripcion = inscripcionRepo.findById(id).orElseThrow();
        
        response.setContentType("application/pdf");
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=comprobante_" + id + ".pdf";
        response.setHeader(headerKey, headerValue);

        ComprobanteExporterPDF exporter = new ComprobanteExporterPDF(inscripcion);
        exporter.exportar(response);
    }

    private String normalizarTexto(String texto) {
        if (texto == null) return "";
        String normalized = Normalizer.normalize(texto, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        return pattern.matcher(normalized).replaceAll("").toLowerCase();
    }
}
