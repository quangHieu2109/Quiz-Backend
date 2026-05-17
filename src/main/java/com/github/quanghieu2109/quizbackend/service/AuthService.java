package com.github.quanghieu2109.quizbackend.service;

import com.github.quanghieu2109.quizbackend.component.MessageProvider;
import com.github.quanghieu2109.quizbackend.dto.request.LoginRequest;
import com.github.quanghieu2109.quizbackend.dto.response.ApiResponse;
import com.github.quanghieu2109.quizbackend.dto.response.LoginResponse;
import com.github.quanghieu2109.quizbackend.entity.RefreshToken;
import com.github.quanghieu2109.quizbackend.entity.User;
import com.github.quanghieu2109.quizbackend.exception.AppException;
import com.github.quanghieu2109.quizbackend.exception.ErrorCode;
import com.github.quanghieu2109.quizbackend.repository.RefreshTokenRepo;
import com.github.quanghieu2109.quizbackend.repository.UserRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,  makeFinal = true)
@Service
public class AuthService {
    MessageProvider messageProvider;
    UserRepository userRepository;
    PasswordEncoder passwordEncoder;
    RefreshTokenRepo  refreshTokenRepo;
    @NonFinal
    @Value("${jwt.valid-duration}")
    int VALID_DURATION;
    @NonFinal
    @Value("${jwt.refreshable-duration}")
    int REFRESH_DURATION;
    @NonFinal
    @Value("${jwt.signerKey}")
    String SIGNER_KEY;
    public ApiResponse login(LoginRequest request){
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow(
                () ->new AppException(messageProvider, ErrorCode.EMAIL_NOT_EXISTS));
        if(!passwordEncoder.matches(request.getPassword(), user.getPassword()))
            throw new AppException(messageProvider, ErrorCode.PASSWORD_INCORRECT);
        String accessToken = generateAccessToken(user);
        String refreshToken = generateRefreshToken(user);
        LoginResponse  response = new LoginResponse(user);
        response.setAccess_token(accessToken);
        response.setRefresh_token(refreshToken);
        return new ApiResponse(response);
    }
    private String generateRefreshToken(User user){
        String token =  UUID.randomUUID().toString();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(token);
        refreshToken.setUser(user);
        refreshToken.setCreatedAt(Instant.now());
        refreshToken.setExpireAt(Instant.now().plus(REFRESH_DURATION, ChronoUnit.MINUTES));
        try {
            refreshTokenRepo.save(refreshToken);
            return token;
        } catch (Exception e) {
            throw new AppException(messageProvider, ErrorCode.SERVER_ERROR);
        }
    }

    public String generateAccessToken(User user) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);
        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(user.getUsername())// đại diện cho người dùng đang đăng nhập
                .issuer("quangHiu.com")// người cấp token
                .issueTime(new Date(Instant.now().toEpochMilli())) // thời gian phát hành token này
                .expirationTime(new Date(
                        Instant.now().plus(VALID_DURATION, ChronoUnit.SECONDS).toEpochMilli())) // thời gian hết hạn của token
                // thep nguyên tắc của oauth2 thì role có name là scope
                .claim("scope", user.getRole()) // thêm claim tự do
                .claim("userId", user.getId())
                .jwtID(UUID.randomUUID().toString())
                .build();
        Payload payload = new Payload(jwtClaimsSet.toJSONObject());
        JWSObject jwsObject = new JWSObject(header, payload);
        try {
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            throw new RuntimeException(e);
        }

    }
    public long getUserId(String token) {
        try {
            return getClaimsSet(token).getLongClaim("userId");
        } catch (Exception e) {
            //Parse exception
            throw new AppException(messageProvider, ErrorCode.SERVER_ERROR);
        }
    }
    public long getUserId() {
        try {
            return getClaimsSet(getCurrentToken()).getLongClaim("userId");
        } catch (Exception e) {
            //Parse exception
            throw new AppException(messageProvider, ErrorCode.SERVER_ERROR);
        }
    }

    public boolean verifyToken(String token) {
        try {
            var claimsSet = getClaimsSet(token);
            //check expirationTime
            if (claimsSet.getExpirationTime().before(new Date(Instant.now().toEpochMilli()))) {
                return false;
            }
            //check logout
//            if (logoutRepo.findByTokenId(claimsSet.getJWTID()).isPresent()) {
//                return false;
//            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public JWTClaimsSet getClaimsSet(String token) {
        try {
            token = token.replace("Bearer ", "");
            JWSObject jwsObject = JWSObject.parse(token);
            MACVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes());
            if (jwsObject.verify(verifier)) {
                // Lấy claims từ token
                JWTClaimsSet claims = JWTClaimsSet.parse(jwsObject.getPayload().toJSONObject());
                return claims;
            } else {
                throw new AppException(messageProvider, ErrorCode.ACCESS_TOKEN_INVALID);
            }

        } catch (Exception e) {
            throw new AppException(messageProvider, ErrorCode.ACCESS_TOKEN_INVALID);
        }
    }
    public String getCurrentToken() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getCredentials() instanceof String)) {
            throw new AppException(messageProvider, ErrorCode.TOKEN_INVALID);
        }
        return (String) auth.getCredentials();
    }

}
