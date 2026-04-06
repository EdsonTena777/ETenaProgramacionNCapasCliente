
package com.digis.com.ETenaProgramacionNCapasMaven.Controller;


import com.digis.com.ETenaProgramacionNCapasMaven.ML.Direccion;
import com.digis.com.ETenaProgramacionNCapasMaven.ML.Result;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;

@Controller
@RequestMapping("/direccion")
public class DireccionController {
    
    private static String rutaBase = "http://localhost:8080";
    
    @GetMapping("/getbyid/{idDireccion}")
    public String getById(@PathVariable int idDireccion,
                          HttpSession session,
                          Model model) {

        String token = (String) session.getAttribute("jwt_token");

        if (token == null || token.isEmpty()) {
            return "redirect:/login";
        }

        try {
            RestTemplate restTemplate = new RestTemplate();

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<Direccion> responseEntity = restTemplate.exchange(
                    rutaBase + "/api/direccion/" + idDireccion,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<Direccion>() {}
            );

            if (responseEntity.getStatusCode().is2xxSuccessful() && responseEntity.getBody() != null) {
                Direccion direccion = responseEntity.getBody();
                model.addAttribute("direccion", direccion);
            }

            return "DireccionGetById";

        } catch (Exception ex) {
            model.addAttribute("error", "No se pudo obtener la dirección: " + ex.getMessage());
            return "DireccionGetById";
        }
    }
    
    @GetMapping("/getbyid")
    @ResponseBody
    public Result<Direccion> getByIdAjax(@RequestParam int idDireccion, HttpSession session) {
        
        String token = (String) session.getAttribute("jwt_token");

        if (token == null || token.isEmpty()) {
        }
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(headers);
        ResponseEntity<Result<Direccion>> responseEntity = restTemplate.exchange(rutaBase + "/api/direccion/getbyid?idDireccion=" + idDireccion, 
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<Result<Direccion>>(){});
        if(responseEntity.getStatusCode().value() == 200){
            return responseEntity.getBody();
        } else {
            Result<Direccion> result = new Result<>();
            result.correct = false;
            result.errorMessage = "No se pudo obtener la dirección";
            return result;
        }
    }
    
    @PutMapping("/update/{idDireccion}")
    @ResponseBody
    public Object update(@PathVariable int idDireccion,
                         @RequestBody Map<String, Object> payload,
                         HttpSession session) {

        String token = (String) session.getAttribute("jwt_token");

        if (token == null || token.isEmpty()) {
            Result<Direccion> result = new Result<>();
            result.correct = false;
            result.errorMessage = "Sesión expirada";
            return result;
        }

        try {
            RestTemplate restTemplate = new RestTemplate();

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(payload, headers);

            ResponseEntity<Object> responseEntity = restTemplate.exchange(
                    rutaBase + "/api/direccion/" + idDireccion,
                    HttpMethod.PUT,
                    requestEntity,
                    Object.class
            );

            return responseEntity.getBody();

        } catch (Exception ex) {
            Result<Direccion> result = new Result<>();
            result.correct = false;
            result.errorMessage = ex.getMessage();
            return result;
        }
    }
    @PostMapping("/add")
    @ResponseBody
    public Result<Direccion> add(@RequestParam int idUsuario, @RequestBody Map<String, Object> payload, HttpSession session) {
        Result<Direccion> result = new Result<>();
        
        try {
            RestTemplate restTemplate = new RestTemplate();
            String token = (String) session.getAttribute("jwt_token");
            System.out.println("Payload recibido: " + payload); 
            if (token == null || token.isEmpty()) {
                result.correct = false;
                result.errorMessage = "Sesión expirada";
                return result;
            }
            HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(token);
                headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
            ResponseEntity<Result<Direccion>> responseEntity = restTemplate.exchange(rutaBase +"/api/direccion/" +idUsuario+ "/direccion", 
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<Result<Direccion>>(){}
        );

            if (responseEntity.getBody() != null) {
                return responseEntity.getBody();
            }
        } catch (Exception e) {
            result.correct = false;
            result.errorMessage = e.getMessage();
            return result;
        }

        result.correct = false;
        result.errorMessage = "Error desconocido al procesar la respuesta";
        return result; 
    }
    @DeleteMapping("/delete/{idDireccion}")
    @ResponseBody
    public Result<Direccion> delete(@PathVariable int idDireccion, HttpSession session){
        Result<Direccion> result = new Result<>();
        String token = (String) session.getAttribute("jwt_token");
        
        if (token == null || token.isEmpty()) {
            result.correct = false;
            result.errorMessage = "Sesión expirada";
            return result;
        }
            RestTemplate restTemplate = new RestTemplate();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(headers);


        try{
            ResponseEntity<Result<Direccion>> responseEntity = restTemplate.exchange(
                    rutaBase + "/api/direccion/" + idDireccion,
                    HttpMethod.DELETE,
                    entity,
                    new ParameterizedTypeReference<Result<Direccion>>() {}
            );

            return responseEntity.getBody();

        }catch(Exception ex){
            result.correct = false;
            result.errorMessage = ex.getMessage();
            result.ex = null;
            return result;
        }
    }

    
}
