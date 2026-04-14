package com.proyecto.AccesoUsuarios.controller;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.lowagie.text.DocumentException;
import com.proyecto.AccesoUsuarios.model.Usuario;
import com.proyecto.AccesoUsuarios.services.UsuarioService;
import com.proyecto.AccesoUsuarios.Utils.UsuarioExporterPDF;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;


    public UsuarioController(UsuarioService usuarioService, PasswordEncoder passwordEncoder) {
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------------------------------------------------------
    // 1. NAVEGACIÓN PRINCIPAL
    // ---------------------------------------------------------

    @GetMapping("/")
    public String index() {
        return "index"; 
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/home")
    public String home() {
        return "home";
    }

    // ---------------------------------------------------------
    // 2. REGISTRO Y GESTIÓN
    // ---------------------------------------------------------

    @GetMapping("/registro")
    public String registroForm(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "form"; 
    }

    // --- NUEVO MÉTODO PARA EL BOTÓN "NUEVO USUARIO" DEL ADMIN ---
    @GetMapping("/usuarios/nuevo")
    public String crearUsuarioAdmin(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "form"; // Reutilizamos el formulario "form.html"
    }
    // ------------------------------------------------------------

    @PostMapping("/guardarUsuario")
    public String guardarUsuario(@ModelAttribute Usuario usuario, Authentication auth) {
        
        // LOGICA DE CONTRASEÑA
        if (usuario.getId() != null) {
            Usuario usuarioExistente = usuarioService.obtenerPorId(usuario.getId());
            if (usuario.getPassword() == null || usuario.getPassword().isEmpty()) {
                usuario.setPassword(usuarioExistente.getPassword());
            } else {
                usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
            }
        } else {
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        }

        usuario.setHabilitado(true); 
        
        // SEGURIDAD DE ROLES
        if ("ADMIN".equals(usuario.getRol())) {
            if (auth == null || !auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
                usuario.setRol("USER");
            }
        }

        if (usuario.getRol() == null || usuario.getRol().isEmpty()) {
             usuario.setRol("USER");
        }

        usuarioService.save(usuario);
        
        // Redirección inteligente
        if (auth != null && auth.isAuthenticated()) {
            return "redirect:/usuarios";
        }
        
        return "redirect:/login?registrado";
    }

    // ---------------------------------------------------------
    // 3. GESTIÓN DE USUARIOS (ADMIN) - CON FILTROS
    // ---------------------------------------------------------

    @GetMapping("/usuarios")
    public String listarUsuarios(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "rol", required = false) String rol,
            Model model
    ) {
        List<Usuario> listaUsuarios = usuarioService.filtrarUsuarios(keyword, rol);
        
        model.addAttribute("usuarios", listaUsuarios);
        model.addAttribute("keyword", keyword);
        model.addAttribute("rol", rol);
        
        return "usuarios"; // Asegúrate que tu archivo HTML se llame vista_usuarios.html
    }

    @GetMapping("/usuarios/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable("id") Long id, Model model) {
        Usuario usuario = usuarioService.obtenerPorId(id);
        // Limpiar password para no mostrar hash en la vista
        usuario.setPassword(""); 
        model.addAttribute("usuario", usuario);
        return "form"; 
    }

    @GetMapping("/usuarios/eliminar/{id}")
    public String eliminarUsuario(@PathVariable("id") Long id) {
        // En lugar de borrar, cambiamos el estado a false
        Usuario u = usuarioService.obtenerPorId(id);
        u.setHabilitado(false);
        usuarioService.save(u);
        return "redirect:/usuarios";
    }

    // ESTE ES EL MÉTODO QUE CONECTA CON TU NUEVO BOTÓN
    @PostMapping("/usuarios/estado/{id}")
    public String cambiarEstadoUsuario(@PathVariable Long id) {
        Usuario usuario = usuarioService.obtenerPorId(id);
        
        // Usamos setHabilitado porque así se llama en tu clase Model Usuario
        usuario.setHabilitado(!usuario.isHabilitado()); 
        
        usuarioService.save(usuario);
        // Redirigimos a /usuarios que es tu ruta de listado
        return "redirect:/usuarios"; 
    }

    // ---------------------------------------------------------
    // 4. EXPORTAR A PDF
    // ---------------------------------------------------------

    @GetMapping("/usuarios/exportarPDF")
    public void exportarListadoDeUsuariosEnPDF(HttpServletResponse response) throws IOException, DocumentException {
        response.setContentType("application/pdf");
        
        DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
        String currentDateTime = dateFormatter.format(new Date());
        
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=usuarios_" + currentDateTime + ".pdf";
        response.setHeader(headerKey, headerValue);

        List<Usuario> listaUsuarios = usuarioService.listarUsuarios();

        UsuarioExporterPDF exporter = new UsuarioExporterPDF(listaUsuarios);
        exporter.exportar(response);
    }
}