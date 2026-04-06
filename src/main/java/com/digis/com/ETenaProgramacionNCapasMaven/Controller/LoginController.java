package com.digis.com.ETenaProgramacionNCapasMaven.Controller;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

@Controller
public class LoginController {

    private final String rutaBase = "http://localhost:8080";

    @GetMapping("/login")
    public String showLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {

        try {
            RestTemplate restTemplate = new RestTemplate();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> loginRequest = new HashMap<>();
            loginRequest.put("username", username);
            loginRequest.put("password", password);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(loginRequest, headers);

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    rutaBase + "/auth/login",
                    HttpMethod.POST,
                    entity,
                    new ParameterizedTypeReference<Map<String, Object>>() {}
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {

                String token = (String) response.getBody().get("Token");
                String rol = (String) response.getBody().get("Rol");
                String destino = (String) response.getBody().get("Destino");
                Number idUsuarioNumber = (Number) response.getBody().get("IdUsuario");

                Integer idUsuario = null;
                if (idUsuarioNumber != null) {
                    idUsuario = idUsuarioNumber.intValue();
                }

                if (token != null && !token.isEmpty()) {
                    session.setAttribute("jwt_token", token);
                    session.setAttribute("rol", rol);
                    session.setAttribute("idUsuario", idUsuario);

                    return "redirect:" + destino;
                }
            }

            model.addAttribute("error", "Usuario o contraseña incorrectos");
            return "login";

        } catch (Exception ex) {
            model.addAttribute("error", "Error al iniciar sesión: " + ex.getMessage());
            return "login";
        }
    }
}