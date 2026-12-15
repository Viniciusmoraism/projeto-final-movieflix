package com.ada.movieflix.service;

import com.ada.movieflix.dto.UsuarioRequestDto;
import com.ada.movieflix.dto.UsuarioResponseDto;
import com.ada.movieflix.entity.Usuario;
import com.ada.movieflix.exception.ResourceNotFoundException;
import com.ada.movieflix.repository.UsuarioRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public UsuarioResponseDto criar(UsuarioRequestDto request) {
        Usuario usuario = new Usuario();
        usuario.setNome(request.getNome());
        usuario.setIdade(request.getIdade());
        usuario.setPais(request.getPais());

        Usuario salvo = usuarioRepository.save(usuario);
        return toResponse(salvo);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDto> listar() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Usuario buscarEntidadePorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario não encontrado para id " + id));
    }

    private UsuarioResponseDto toResponse(Usuario usuario) {
        return new UsuarioResponseDto(
                usuario.getId(),
                usuario.getNome(),
                usuario.getIdade(),
                usuario.getPais()
        );
    }
}
