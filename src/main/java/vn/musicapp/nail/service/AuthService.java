package vn.musicapp.nail.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import vn.musicapp.nail.dto.request.LoginRequest;
import vn.musicapp.nail.dto.request.RefreshRequest;
import vn.musicapp.nail.dto.response.LoginResponse;
import vn.musicapp.nail.exception.ApiException;
import vn.musicapp.nail.exception.ErrorCode;
import vn.musicapp.nail.util.JwtUtil;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final JwtUtil jwtUtil;

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.password}")
    private String adminPassword;

    public LoginResponse login(LoginRequest request) {
        if (!adminUsername.equals(request.getUsername()) ||
            !adminPassword.equals(request.getPassword())) {
            throw new ApiException(ErrorCode.INVALID_CREDENTIALS);
        }
        return LoginResponse.builder()
                .accessToken(jwtUtil.generateAccessToken(adminUsername))
                .refreshToken(jwtUtil.generateRefreshToken(adminUsername))
                .build();
    }

    public LoginResponse refresh(RefreshRequest request) {
        try {
            Jwt jwt = jwtUtil.decode(request.getRefreshToken());
            if (!jwtUtil.isRefreshToken(jwt)) {
                throw new ApiException(ErrorCode.TOKEN_NOT_REFRESH);
            }
            return LoginResponse.builder()
                    .accessToken(jwtUtil.generateAccessToken(jwt.getSubject()))
                    .refreshToken(jwtUtil.generateRefreshToken(jwt.getSubject()))
                    .build();
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(ErrorCode.INVALID_TOKEN);
        }
    }
}
