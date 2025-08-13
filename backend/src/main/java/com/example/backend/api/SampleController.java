package com.example.backend.api;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Base64;
import java.util.Date;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/housing")
public class SampleController {
    private static final String ROLE_STAFF = "ROLE_staff_access";
    private static final Map<Long, Housing> houses = createHouses();
    
    @Value("${keycloak.auth-server-url}")
    private String keycloakUrl;
    
    @Value("${keycloak.realm}")
    private String realm;
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static Map<Long, Housing> createHouses() {
        Map<Long, Housing> houses = new HashMap<>();
        houses.put(1L, new Housing(1L, "Basic Housing", "123 Main St", false));
        houses.put(2L, new Housing(2L, "Staff Housing", "456 Main St", true));
        return Collections.unmodifiableMap(houses);
    }

    @GetMapping("/basic")
    //@PreAuthorize("hasAnyRole('basic_access', 'staff_access')")
    public ResponseEntity<String> getBasicHousing(HttpServletRequest request, HttpServletResponse response) {
        // トークンチェックとリフレッシュ
        if (!checkAndRefreshTokenIfNeeded(request, response)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("{\"error\": \"認証が必要です\"}");
        }
        
        // Cookieからトークンを読み取ってコンソールに出力
        printCookies(request);
        
        return ResponseEntity.ok("{\"housing\": \"Basic Housing\"}");
    }

    @GetMapping("/staff")
    //@PreAuthorize("hasRole('staff_access')")
    public ResponseEntity<String> getStaffHousing(HttpServletRequest request, HttpServletResponse response) {
        // トークンチェックとリフレッシュ
        if (!checkAndRefreshTokenIfNeeded(request, response)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("{\"error\": \"認証が必要です\"}");
        }
        
        // Cookieからトークンを読み取ってコンソールに出力
        printCookies(request);
        
        return ResponseEntity.ok("{\"housing\": \"Staff Housing\"}");
    }

    @GetMapping("/all/{id}")
    //@PreAuthorize("hasAnyRole('basic_access', 'staff_access')")
    public ResponseEntity<?> getHousingById(@PathVariable Long id, Authentication authentication, HttpServletRequest request, HttpServletResponse response) {
        // トークンチェックとリフレッシュ
        if (!checkAndRefreshTokenIfNeeded(request, response)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("{\"error\": \"認証が必要です\"}");
        }
        
        // Cookieからトークンを読み取ってコンソールに出力
        printCookies(request);
        if (!houses.containsKey(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Housing not found");
        }

        Housing housing = houses.get(id);
        if (housing.isStaff()) {
            boolean isStaffUser = authentication.getAuthorities().contains(new SimpleGrantedAuthority(ROLE_STAFF));
            if (isStaffUser) {
                return ResponseEntity.ok(housing);
            } else {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("This housing is only available for staff members.");
            }
        } else {
            return ResponseEntity.ok(housing);
        }
    }
    
    private void printCookies(HttpServletRequest request) {
        System.out.println("=== Cookie情報 ===");
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                System.out.println("Cookie名: " + cookie.getName());
                if ("access_token".equals(cookie.getName()) || "refresh_token".equals(cookie.getName())) {
                    String tokenValue = cookie.getValue();
                    if (tokenValue != null && tokenValue.length() > 50) {
                        System.out.println("トークン値: " + tokenValue.substring(0, 50) + "...");
                        // JWTトークンの有効期限を解析
                        printTokenExpiration(tokenValue, cookie.getName());
                    } else {
                        System.out.println("トークン値: " + tokenValue);
                    }
                } else {
                    System.out.println("値: " + cookie.getValue());
                }
                System.out.println("---");
            }
        } else {
            System.out.println("Cookieが見つかりません");
        }
        System.out.println("=================");
    }
    
    private void printTokenExpiration(String token, String tokenType) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length == 3) {
                String payload = new String(Base64.getUrlDecoder().decode(parts[1]));
                ObjectMapper mapper = new ObjectMapper();
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> claims = mapper.readValue(payload, java.util.Map.class);
                
                Object expObj = claims.get("exp");
                if (expObj != null) {
                    long expTimestamp = ((Number) expObj).longValue();
                    Date expirationDate = new Date(expTimestamp * 1000); // Unix timestamp to Date
                    Date now = new Date();
                    long remainingTime = expTimestamp * 1000 - now.getTime();
                    
                    System.out.println(tokenType + " 有効期限: " + expirationDate);
                    System.out.println(tokenType + " 残り時間: " + formatRemainingTime(remainingTime));
                    
                    if (remainingTime <= 0) {
                        System.out.println("⚠️  " + tokenType + " は期限切れです！");
                    }
                } else {
                    System.out.println(tokenType + " 有効期限情報が見つかりません");
                }
            }
        } catch (Exception e) {
            System.out.println(tokenType + " 有効期限の解析に失敗: " + e.getMessage());
        }
    }
    
    private String formatRemainingTime(long milliseconds) {
        if (milliseconds <= 0) {
            return "期限切れ";
        }
        
        long seconds = milliseconds / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;
        
        if (days > 0) {
            return days + "日 " + (hours % 24) + "時間 " + (minutes % 60) + "分";
        } else if (hours > 0) {
            return hours + "時間 " + (minutes % 60) + "分";
        } else if (minutes > 0) {
            return minutes + "分 " + (seconds % 60) + "秒";
        } else {
            return seconds + "秒";
        }
    }
    
    private String getCookieValue(HttpServletRequest request, String cookieName) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookieName.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
    
    private long getTokenExpirationTime(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length == 3) {
                String payload = new String(Base64.getUrlDecoder().decode(parts[1]));
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> claims = objectMapper.readValue(payload, java.util.Map.class);
                
                Object expObj = claims.get("exp");
                if (expObj != null) {
                    return ((Number) expObj).longValue() * 1000; // Convert to milliseconds
                }
            }
        } catch (Exception e) {
            System.err.println("トークン有効期限の解析に失敗: " + e.getMessage());
        }
        return 0;
    }
    
    private boolean isTokenExpiredOrExpiringSoon(String token, long thresholdSeconds) {
        long expirationTime = getTokenExpirationTime(token);
        if (expirationTime == 0) {
            return true; // 解析できない場合は期限切れとみなす
        }
        
        long currentTime = System.currentTimeMillis();
        long remainingTime = expirationTime - currentTime;
        
        return remainingTime <= (thresholdSeconds * 1000);
    }
    
    private String refreshAccessToken(String refreshToken) {
        try {
            String tokenUrl = "http://[::1]:8080/realms/" + realm + "/protocol/openid-connect/token";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            String body = String.format(
                "grant_type=refresh_token&client_id=sample_client&refresh_token=%s",
                refreshToken
            );
            
            HttpEntity<String> request = new HttpEntity<>(body, headers);
            
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> response = restTemplate.postForObject(tokenUrl, request, java.util.Map.class);
            
            if (response != null && response.containsKey("access_token")) {
                System.out.println("アクセストークンのリフレッシュに成功しました");
                return (String) response.get("access_token");
            } else {
                System.err.println("アクセストークンのリフレッシュに失敗しました");
                return null;
            }
            
        } catch (Exception e) {
            System.err.println("アクセストークンのリフレッシュ中にエラーが発生: " + e.getMessage());
            return null;
        }
    }
    
    private void setAccessTokenCookie(HttpServletResponse response, String accessToken) {
        Cookie accessTokenCookie = new Cookie("access_token", accessToken);
        accessTokenCookie.setHttpOnly(true);
        accessTokenCookie.setSecure(false); // 開発環境ではfalse
        accessTokenCookie.setPath("/");
        accessTokenCookie.setMaxAge(3600); // 1時間
        response.addCookie(accessTokenCookie);
        System.out.println("新しいアクセストークンをCookieに設定しました");
    }
    
    private boolean checkAndRefreshTokenIfNeeded(HttpServletRequest request, HttpServletResponse response) {
        String accessToken = getCookieValue(request, "access_token");
        String refreshToken = getCookieValue(request, "refresh_token");
        
        if (accessToken == null) {
            System.err.println("アクセストークンが見つかりません");
            return false;
        }
        
        // アクセストークンが30秒以内に期限切れになるかチェック
        if (isTokenExpiredOrExpiringSoon(accessToken, 30)) {
            System.out.println("アクセストークンが30秒以内に期限切れになります。リフレッシュを試行します。");
            
            if (refreshToken == null) {
                System.err.println("リフレッシュトークンが見つかりません");
                return false;
            }
            
            // リフレッシュトークンの有効期限をチェック
            if (isTokenExpiredOrExpiringSoon(refreshToken, 0)) {
                System.err.println("リフレッシュトークンが期限切れです");
                return false;
            }
            
            // アクセストークンをリフレッシュ
            String newAccessToken = refreshAccessToken(refreshToken);
            if (newAccessToken != null) {
                setAccessTokenCookie(response, newAccessToken);
                return true;
            } else {
                System.err.println("アクセストークンのリフレッシュに失敗しました");
                return false;
            }
        }
        
        return true;
    }
}
