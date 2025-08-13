package com.example.backend.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.core.ParameterizedTypeReference;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    @Value("${keycloak.auth-server-url}")
    private String keycloakUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @PostMapping("/token")
    public ResponseEntity<Map<String, Object>> getToken(@RequestBody Map<String, String> credentials, HttpServletResponse response) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            
            // IPv6アドレスを使用してKeycloakにアクセス
            String tokenUrl = "http://[::1]:8080/realms/" + realm + "/protocol/openid-connect/token";
            //String tokenUrl = keycloakUrl + "/realms/" + realm + "/protocol/openid-connect/token";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            String body = String.format(
                "grant_type=password&client_id=sample_client&username=%s&password=%s",
                credentials.get("username"),
                credentials.get("password")
            );
            
            /*
            System.out.println("=== トークン取得リクエスト ===");
            System.out.println("URL: " + tokenUrl);
            System.out.println("ユーザー名: " + credentials.get("username"));
            System.out.println("リクエストボディ: " + body);
            System.out.println("=============================");
            */
            
            HttpEntity<String> request = new HttpEntity<>(body, headers);
            
            ResponseEntity<Map<String, Object>> tokenResponse = restTemplate.exchange(
                tokenUrl, 
                HttpMethod.POST, 
                request, 
                new ParameterizedTypeReference<Map<String, Object>>() {}
            );
            
            if (tokenResponse.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> tokenData = tokenResponse.getBody();
                
                // トークン情報をコンソールに出力
                //System.out.println("=== トークン取得成功 ===");
                if (tokenData != null) {
                    /*
                    System.out.println("アクセストークン: " + tokenData.get("access_token"));
                    System.out.println("リフレッシュトークン: " + tokenData.get("refresh_token"));
                    System.out.println("トークンタイプ: " + tokenData.get("token_type"));
                    System.out.println("有効期限: " + tokenData.get("expires_in") + "秒");
                    System.out.println("スコープ: " + tokenData.get("scope"));
                    */
                    
                    // Cookieにトークンを設定
                    if (tokenData.get("access_token") != null) {
                        Cookie accessTokenCookie = new Cookie("access_token", (String) tokenData.get("access_token"));
                        accessTokenCookie.setHttpOnly(true);
                        accessTokenCookie.setSecure(false); // 開発環境ではfalse
                        accessTokenCookie.setPath("/");
                        accessTokenCookie.setMaxAge(3600); // 1時間
                        response.addCookie(accessTokenCookie);
                    }
                    
                    if (tokenData.get("refresh_token") != null) {
                        Cookie refreshTokenCookie = new Cookie("refresh_token", (String) tokenData.get("refresh_token"));
                        refreshTokenCookie.setHttpOnly(true);
                        refreshTokenCookie.setSecure(false); // 開発環境ではfalse
                        refreshTokenCookie.setPath("/");
                        refreshTokenCookie.setMaxAge(86400); // 24時間
                        response.addCookie(refreshTokenCookie);
                    }
                }
                System.out.println("=====================");
                
                return ResponseEntity.ok(tokenData);
            } else {
                return ResponseEntity.status(tokenResponse.getStatusCode()).body(tokenResponse.getBody());
            }
            
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            System.err.println("HTTPエラー: " + e.getStatusCode() + " - " + e.getStatusText());
            System.err.println("レスポンスボディ: " + e.getResponseBodyAsString());
            return ResponseEntity.status(e.getStatusCode())
                .body(Map.of("error", "認証エラー: " + e.getStatusText(), "details", e.getResponseBodyAsString()));
        } catch (Exception e) {
            System.err.println("トークン取得エラー: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "トークン取得に失敗しました: " + e.getMessage()));
        }
    }
}
