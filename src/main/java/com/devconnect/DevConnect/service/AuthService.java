package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.auth.AuthResponseDTO;
import com.devconnect.DevConnect.dto.auth.LoginRequestDTO;
import com.devconnect.DevConnect.dto.auth.RegisterRequestDTO;

public interface AuthService {

    public AuthResponseDTO registerUser(RegisterRequestDTO registerRequest);

    public AuthResponseDTO login(LoginRequestDTO loginRequest);

}
