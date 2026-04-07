package com.proyecto.AccesoUsuarios.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.proyecto.AccesoUsuarios.model.Usuario;
import com.proyecto.AccesoUsuarios.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository repo;

    public UsuarioService(UsuarioRepository repo) {
        this.repo = repo;
    }

    // --- MÉTODOS REQUERIDOS POR EL CONTROLADOR ---

    // 1. Guardar usuario (Sirve para crear y actualizar)
    public Usuario save(Usuario usuario) {
        return repo.save(usuario);
    }

    // 2. Listar todos (Usado en el panel Admin y PDF)
    public List<Usuario> listarUsuarios() {
        return repo.findAll();
    }

    // 3. Obtener un usuario por su ID (Usado para editar)
    public Usuario obtenerPorId(Long id) {
        return repo.findById(id).orElse(null); // Devuelve null si no existe
    }

    // 4. Eliminar usuario
    public void eliminar(Long id) {
        repo.deleteById(id);
    }

    // --- TU MÉTODO DE FILTRADO (ADAPTADO) ---
    /* NOTA: He comentado las partes de fechaRegistro y getNombre 
       porque en tu Entidad Usuario tienes 'userName' y quizás no tengas 'fechaRegistro'.
       Si agregas esos campos a la entidad, puedes descomentar esto.
    */
    
    public List<Usuario> filtrarUsuarios(String nombre, String rol) {
        List<Usuario> todos = repo.findAll();

        return todos.stream()
                // Usamos 'userName' porque es lo que tienes en tu Entidad
                .filter(c -> nombre == null || c.getUserName().toLowerCase().contains(nombre.toLowerCase()))
                .collect(Collectors.toList());
    }



}

