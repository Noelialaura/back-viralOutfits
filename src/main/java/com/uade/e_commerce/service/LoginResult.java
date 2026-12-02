
package com.uade.e_commerce.service;

import com.uade.e_commerce.DTO.Usuario.UsuarioResponseDTO;

public record LoginResult(
        String token,
        UsuarioResponseDTO usuario
) {
}
