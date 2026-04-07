package com.proyecto.AccesoUsuarios.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.proyecto.AccesoUsuarios.model.Usuario;
import com.proyecto.AccesoUsuarios.repository.ConvocatoriaRepository;
import com.proyecto.AccesoUsuarios.repository.UsuarioRepository;

@Controller
@RequestMapping("/institucion") // <--- Esto define el prefijo de la URL
public class InstitucionController {

    @Autowired private UsuarioRepository usuarioRepo;
    @Autowired private ConvocatoriaRepository convocatoriaRepo;

    // Esta es la ruta que tu navegador está buscando: /institucion/mis-convocatorias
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
}