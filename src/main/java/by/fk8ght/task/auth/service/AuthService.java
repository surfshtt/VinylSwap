package by.fk8ght.task.auth.service;

import by.fk8ght.task.auth.model.dto.CredentialsRequestDTO;
import by.fk8ght.task.auth.model.dto.TokenResponseDTO;

public interface AuthService {
    TokenResponseDTO register(CredentialsRequestDTO request);
    TokenResponseDTO login(CredentialsRequestDTO request);
}
