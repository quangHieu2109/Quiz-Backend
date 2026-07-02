package com.github.quanghieu2109.quizbackend.service;

import com.github.quanghieu2109.quizbackend.component.MessageProvider;
import com.github.quanghieu2109.quizbackend.dto.request.ChangePasswordRequest;
import com.github.quanghieu2109.quizbackend.dto.request.LoginRequest;
import com.github.quanghieu2109.quizbackend.dto.request.RefreshTokenRequest;
import com.github.quanghieu2109.quizbackend.dto.response.ApiResponse;
import com.github.quanghieu2109.quizbackend.dto.response.LoginResponse;
import com.github.quanghieu2109.quizbackend.dto.response.RefreshTokenResponse;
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
import jakarta.annotation.Nullable;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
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
        String refreshToken = generateRefreshToken(user, null);
        LoginResponse  response = new LoginResponse(user);
        response.setAccess_token(accessToken);
        response.setRefresh_token(refreshToken);
        return new ApiResponse(response);
    }
    public ApiResponse refreshToken(RefreshTokenRequest request){
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow( () -> new AppException(messageProvider, ErrorCode.EMAIL_NOT_EXISTS));
        RefreshToken refreshToken = refreshTokenRepo.findByToken(request.getRefresh_token()).orElseThrow(() -> new AppException(messageProvider, ErrorCode.REFRESH_TOKEN_INVALID));
        if(refreshToken.getUser().getId() != user.getId()) throw new AppException(messageProvider, ErrorCode.REFRESH_TOKEN_INVALID);
        if(refreshToken.getExpireAt().isBefore(Instant.now())) throw new AppException(messageProvider, ErrorCode.REFRESH_TOKEN_EXPIRED);
        String access_token = generateAccessToken(user);
        String refresh_token = generateRefreshToken(user, refreshToken);
        RefreshTokenResponse response =  new RefreshTokenResponse(access_token, refresh_token);
        return new ApiResponse(response, 0, "Get Refresh Token succeed");
    }

    private String generateRefreshToken(User user,@Nullable RefreshToken  refreshToken){
        String token =  UUID.randomUUID().toString();
        RefreshToken newRefreshToken = refreshToken;
        if(newRefreshToken == null) {
            newRefreshToken = new RefreshToken();
            newRefreshToken.setUser(user);
            newRefreshToken.setCreatedAt(Instant.now());
        }
        newRefreshToken.setToken(token);
        newRefreshToken.setExpireAt(Instant.now().plus(REFRESH_DURATION, ChronoUnit.MINUTES));
        try {
            refreshTokenRepo.save(newRefreshToken);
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
//    public long getUserId(String token) {
//        try {
//            return getClaimsSet(token).getLongClaim("userId");
//        } catch (Exception e) {
//            //Parse exception
//            throw new AppException(messageProvider, ErrorCode.SERVER_ERROR);
//        }
//    }
    public long getUserId() {
        try {
            return (long)getJwtDetails().getClaims().get("userId");
        } catch (Exception e) {
            //Parse exception
            throw new AppException(messageProvider, ErrorCode.SERVER_ERROR);
        }
    }
    public User getCurrentUser() {
        return userRepository.findById(getUserId()).get();
    }

//    public boolean verifyToken(String token) {
//        try {
//            var claimsSet = getClaimsSet(token);
//            //check expirationTime
//            if (claimsSet.getExpirationTime().before(new Date(Instant.now().toEpochMilli()))) {
//                return false;
//            }
//            //check logout
////            if (logoutRepo.findByTokenId(claimsSet.getJWTID()).isPresent()) {
////                return false;
////            }
//            return true;
//        } catch (Exception e) {
//            return false;
//        }
//    }

    public Jwt getJwtDetails() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuthenticationToken) {
            Jwt jwtDetails = jwtAuthenticationToken.getToken();
            return jwtDetails;
        } else {
            throw new AppException(messageProvider, ErrorCode.TOKEN_INVALID);

        }
    }
    public void processQuizLogic() {
        // 1. Lấy đối tượng Authentication hiện tại từ SecurityContext
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        // 2. Kiểm tra nếu user đã xác thực và đối tượng đúng là kiểu token của OAuth2
        if (authentication instanceof JwtAuthenticationToken jwtAuthenticationToken) {

            // Cách A: Lấy CHUỖI TOKEN GỐC (Bearer token dạng String ban đầu client gửi lên)
            String rawToken = jwtAuthenticationToken.getToken().getTokenValue();
            System.out.println("Bearer Token chuỗi: " + rawToken);

            // Cách B: Lấy các thông tin (Claims) đã được giải mã nằm phía trong Token
            Jwt jwtDetails = jwtAuthenticationToken.getToken();
//            String userId = jwtDetails.getSubject(); // Lấy sub (thường là username/id)
            long userId = (long)jwtDetails.getClaims().get("userId");
            String issuer = jwtDetails.getClaimAsString("iss"); // Lấy nhà phát hành nếu có

            // Cách C: Xem danh sách quyền (Đã được Converter của bạn thêm chữ ROLE_ phía trước)
            var roles = jwtAuthenticationToken.getAuthorities();
            System.out.println("Danh sách quyền của User này: " + roles);

        } else {
            throw new AppException(messageProvider, ErrorCode.TOKEN_INVALID);
        }
    }
    public String getCurrentToken() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        // 2. Kiểm tra nếu user đã xác thực và đối tượng đúng là kiểu token của OAuth2
        if (authentication instanceof JwtAuthenticationToken jwtAuthenticationToken) {
            // Cách A: Lấy CHUỖI TOKEN GỐC (Bearer token dạng String ban đầu client gửi lên)
            String rawToken = jwtAuthenticationToken.getToken().getTokenValue();
            return rawToken;
        }else{
            throw new AppException(messageProvider, ErrorCode.TOKEN_INVALID);

        }
    }


}
