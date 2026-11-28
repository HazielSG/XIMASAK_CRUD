package com.ximasak.ximasak_backend.dto;

public record LoginResponse(String token, String username, String rol, Integer idTecnico) {
}