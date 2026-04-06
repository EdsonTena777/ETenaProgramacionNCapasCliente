
package com.digis.com.ETenaProgramacionNCapasMaven.Controller;

import com.digis.com.ETenaProgramacionNCapasMaven.ML.Colonia;
import com.digis.com.ETenaProgramacionNCapasMaven.ML.Direccion;
import com.digis.com.ETenaProgramacionNCapasMaven.ML.ErroresArchivo;
import com.digis.com.ETenaProgramacionNCapasMaven.ML.Estado;
import com.digis.com.ETenaProgramacionNCapasMaven.ML.Municipio;
import com.digis.com.ETenaProgramacionNCapasMaven.ML.Pais;
import com.digis.com.ETenaProgramacionNCapasMaven.ML.Result;
import com.digis.com.ETenaProgramacionNCapasMaven.ML.Rol;
import com.digis.com.ETenaProgramacionNCapasMaven.ML.Usuario;
import com.digis.com.ETenaProgramacionNCapasMaven.ML.UsuarioDireccionAddDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.digis.com.ETenaProgramacionNCapasMaven.Util.MultipartInputStreamFileResource;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

@Controller
@RequestMapping
public class UsuarioController {
    
    private static String rutaBase = "http://localhost:8080";
    
    @GetMapping("/usuario")
    public String index(HttpSession session, Model model) {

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

            ResponseEntity<Result<Usuario>> responseEntity = restTemplate.exchange(
                    rutaBase + "/api/usuario",
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<Result<Usuario>>() {}
            );

            if (responseEntity.getStatusCode().is2xxSuccessful() && responseEntity.getBody() != null) {
                Result<Usuario> result = responseEntity.getBody();
                model.addAttribute("usuarios", result.objects);
                return "GetAll";
            }

            session.removeAttribute("jwt_token");
            return "redirect:/login";

        } catch (Exception ex) {
            session.removeAttribute("jwt_token");
            return "redirect:/login";
        }
    }

    @GetMapping("/buscar")
    public String buscar( @RequestParam(required = false) String nombre, @RequestParam(required = false) String apellidoPaterno, @RequestParam(required = false) String apellidoMaterno, @RequestParam(required = false) String rol,HttpSession session, Model model) {
        
        String token = (String) session.getAttribute("jwt_token");

        if (token == null || token.isEmpty()) {
            return "redirect:/login";
        }
        
        RestTemplate restTemplate = new RestTemplate();
        
        HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(headers);
        
        String url = UriComponentsBuilder.fromUriString(rutaBase)
            .path("/api/usuario/getAllDinamico")
            .queryParam("nombre", nombre)
            .queryParam("apellidoPaterno", apellidoPaterno)
            .queryParam("apellidoMaterno", apellidoMaterno)
            .queryParam("rol", rol)
            .build().toUriString();
        ResponseEntity<Result<Usuario>> response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            entity,
            new ParameterizedTypeReference<Result<Usuario>>() {}
        );
        model.addAttribute("usuarios", response.getBody().objects);
        return "GetAll"; 
    }
    
    @GetMapping("/GetById")
    public String GetById(@RequestParam int idUsuario,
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

            ResponseEntity<Usuario> responseEntity = restTemplate.exchange(
                    rutaBase + "/api/usuario/" + idUsuario,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<Usuario>() {}
            );

            if (responseEntity.getStatusCode().is2xxSuccessful() && responseEntity.getBody() != null) {
                Usuario usuario = responseEntity.getBody();
                model.addAttribute("usuario", usuario);
            }

            return "GetById";

        } catch (Exception ex) {
            model.addAttribute("error", "No se pudo obtener el usuario: " + ex.getMessage());
            return "GetById";
        }
    }
    
    @GetMapping("/UsuarioDetail")
    public String UsuarioDetail(@RequestParam(required = false) Integer idUsuario,
                                HttpSession session,
                                Model model) {

        String token = (String) session.getAttribute("jwt_token");
        String rol = (String) session.getAttribute("rol");
        Integer idSesion = (Integer) session.getAttribute("idUsuario");

        if (token == null || token.isEmpty()) {
            return "redirect:/login";
        }

        if (!"ROLE_Admin".equals(rol)) {
            idUsuario = idSesion;
        }

        try {
            RestTemplate restTemplate = new RestTemplate();

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<Usuario> resUsuario = restTemplate.exchange(
                    rutaBase + "/api/usuario/" + idUsuario,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<Usuario>() {}
            );

            ResponseEntity<Result<Rol>> resRoles = restTemplate.exchange(
                    rutaBase + "/api/usuario/rolGetAll",
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<Result<Rol>>() {}
            );

            ResponseEntity<Result<Pais>> resPaises = restTemplate.exchange(
                    rutaBase + "/api/usuario/paisGetAll",
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<Result<Pais>>() {}
            );

            ResponseEntity<Result<Estado>> resEstados = restTemplate.exchange(
                    rutaBase + "/api/usuario/estadoGetAll",
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<Result<Estado>>() {}
            );

            model.addAttribute("usuario", resUsuario.getBody());
            model.addAttribute("roles", resRoles.getBody().objects);
            model.addAttribute("paises", resPaises.getBody().objects);
            model.addAttribute("estados", resEstados.getBody().objects);

            return "UsuarioDetail";

        } catch (Exception ex) {
            model.addAttribute("error", "Error al cargar datos: " + ex.getMessage());
            return "UsuarioDetail";
        }
    }
    
    @GetMapping("/form")
    public String form(Model model, HttpSession session){
        String token = (String) session.getAttribute("jwt_token");
                    System.out.println("Token: " + token);

        if (token == null || token.isEmpty()) {
            return "redirect:/login";
        }
        Usuario usuario = new Usuario();
        Direccion direccion = new Direccion();

        direccion.setColonia(new Colonia());
        usuario.setRoles(new Rol());
        usuario.setDirecciones(new ArrayList<>());
        usuario.getDirecciones().add(direccion);

        RestTemplate restTemplate = new RestTemplate();
        
        HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(headers);
        
        ResponseEntity<Result<Pais>> responsePaises = restTemplate.exchange(
                rutaBase + "/catalogo/pais/getall",
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<Result<Pais>>() {}
        );

        ResponseEntity<Result<Rol>> responseRoles = restTemplate.exchange(
                rutaBase + "/api/usuario/rolGetAll",
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<Result<Rol>>() {}
        );

        model.addAttribute("paises",
                responsePaises.getStatusCode().is2xxSuccessful() && responsePaises.getBody() != null
                        ? responsePaises.getBody().objects
                        : new ArrayList<>());

        model.addAttribute("roles",
                responseRoles.getStatusCode().is2xxSuccessful() && responseRoles.getBody() != null
                        ? responseRoles.getBody().objects
                        : new ArrayList<>());

        model.addAttribute("usuario", usuario);

        return "Formulario";
    }
    
    @PostMapping("/form")
    public String form(@Valid @ModelAttribute("usuario") Usuario usuario,
                       BindingResult bindingResult,
                       @RequestParam("imagenFile") MultipartFile imagenFile,
                       HttpSession session,
                       Model model) {

        String token = (String) session.getAttribute("jwt_token");
        RestTemplate restTemplate = new RestTemplate();
        ObjectMapper objectMapper = new ObjectMapper();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.setBearerAuth(token);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        try {

            UsuarioDireccionAddDTO dto = new UsuarioDireccionAddDTO();
            dto.setUsername(usuario.getUsername());
            dto.setNombre(usuario.getNombre());
            dto.setApellidoPaterno(usuario.getApellidoPaterno());
            dto.setApellidoMaterno(usuario.getApellidoMaterno());
            dto.setEmail(usuario.getEmail());
            dto.setPassword(usuario.getPassword());
            dto.setFechaNacimiento(usuario.getFechaNacimiento());
            dto.setSexo(usuario.getSexo());
            dto.setTelefono(usuario.getTelefono());
            dto.setCelular(usuario.getCelular());
            dto.setCurp(usuario.getCURP());

            if (usuario.getRoles() != null) {
                dto.setIdRol(usuario.getRoles().getIdRol());
            }

            if (usuario.getDirecciones() != null && !usuario.getDirecciones().isEmpty()) {
                Direccion direccion = usuario.getDirecciones().get(0);

                dto.setCalle(direccion.getCalle());
                dto.setNumeroExterior(direccion.getNumeroExterior());
                dto.setNumeroInterior(direccion.getNumeroInterior());

                if (direccion.getColonia() != null) {
                    dto.setIdColonia(direccion.getColonia().getIdColonia());
                }
            }

            String dtoJson = objectMapper.writeValueAsString(dto);
            body.add("datos", dtoJson);

            if (imagenFile != null && !imagenFile.isEmpty()) {
                body.add("imagen", new MultipartInputStreamFileResource(
                        imagenFile.getInputStream(),
                        imagenFile.getOriginalFilename()
                ));
            }

            HttpEntity<MultiValueMap<String, Object>> requestEntity =
                    new HttpEntity<>(body, headers);

            ResponseEntity<Result<Usuario>> responseEntity = restTemplate.exchange(
                    rutaBase + "/api/usuario",
                    HttpMethod.POST,
                    requestEntity,
                    new ParameterizedTypeReference<Result<Usuario>>() {}
            );

            if (responseEntity.getStatusCode().is2xxSuccessful() && responseEntity.getBody() != null) {
                Result<Usuario> result = responseEntity.getBody();

                if (result.correct) {
                    return "redirect:/usuario";
                } else {
                    model.addAttribute("errorMessage", result.errorMessage);
                }
            } else {
                model.addAttribute("errorMessage", "No se pudo guardar el usuario");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            model.addAttribute("errorMessage", ex.getMessage());
        }

        return "Formulario";
    }
    @PutMapping("/usuario/updateStatus/{idUsuario}")
    @ResponseBody
    public Object updateStatus(@PathVariable int idUsuario,
                               @RequestParam int status,
                               HttpSession session) {

        String token = (String) session.getAttribute("jwt_token");

        if (token == null || token.isEmpty()) {
            Result<Usuario> result = new Result<>();
            result.correct = false;
            result.errorMessage = "Sesión expirada";
            return result;
        }

        try {
            RestTemplate restTemplate = new RestTemplate();

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> requestEntity = new HttpEntity<>(headers);

            ResponseEntity<Object> responseEntity = restTemplate.exchange(
                    rutaBase + "/api/usuario/updateStatus/" + idUsuario + "?status=" + status,
                    HttpMethod.PUT,
                    requestEntity,
                    Object.class
            );

            return responseEntity.getBody();

        } catch (Exception ex) {
            Result<Usuario> result = new Result<>();
            result.correct = false;
            result.errorMessage = ex.getMessage();
            return result;
        }
    }
    @DeleteMapping("/usuario/delete")
    @ResponseBody
    public Result<Usuario> delete(@RequestBody Usuario usuario, HttpSession session){
        String token = (String) session.getAttribute("jwt_token");
        
        if (token == null || token.isEmpty()) {
            Result<Usuario> result = new Result<>();
            result.correct = false;
            result.errorMessage = "Sesión expirada";
            return result;
        }
        
        try {
            RestTemplate restTemplate = new RestTemplate();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<Result<Usuario>> responseEntity = restTemplate.exchange(
                    rutaBase + "/api/usuario/" + usuario.getIdUsuario(),
                    HttpMethod.DELETE,
                    entity,
                    new ParameterizedTypeReference<Result<Usuario>>() {}
            );

            if(responseEntity.getStatusCode().is2xxSuccessful() && responseEntity.getBody() != null){
                return responseEntity.getBody();
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }

        Result<Usuario> result = new Result<>();
        result.correct = false;
        result.errorMessage = "No se pudo eliminar el usuario.";
        result.ex = null;
        return result;
    }
    @PutMapping("/usuario/updateImagen/{idUsuario}")
    @ResponseBody
    public Object updateImagen(@PathVariable int idUsuario,
                               @RequestBody Map<String, Object> payload,
                               HttpSession session) {

        String token = (String) session.getAttribute("jwt_token");

        if (token == null || token.isEmpty()) {
            Result<Usuario> result = new Result<>();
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
                    rutaBase + "/api/usuario/updateImagen/" + idUsuario,
                    HttpMethod.PUT,
                    requestEntity,
                    Object.class
            );

            return responseEntity.getBody();

        } catch (Exception ex) {
            Result<Usuario> result = new Result<>();
            result.correct = false;
            result.errorMessage = ex.getMessage();
            return result;
        }
    }
    
    @PutMapping("/usuario/update/{idUsuario}")
    @ResponseBody
    public Object update(@PathVariable int idUsuario,
                         @RequestBody Map<String, Object> payload,
                         HttpSession session) {

        String token = (String) session.getAttribute("jwt_token");

        if (token == null || token.isEmpty()) {
            Result<Usuario> result = new Result<>();
            result.correct = false;
            result.errorMessage = "Sesión expirada";
            return result;
        }

        try {
            RestTemplate restTemplate = new RestTemplate();

            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.setBearerAuth(token);
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(payload, httpHeaders);

            ResponseEntity<Object> responseEntity = restTemplate.exchange(
                    rutaBase + "/api/usuario/" + idUsuario,
                    HttpMethod.PUT,
                    requestEntity,
                    Object.class
            );

            return responseEntity.getBody();

        } catch (Exception ex) {
            Result<Usuario> result = new Result<>();
            result.correct = false;
            result.errorMessage = ex.getMessage();
            return result;
        }
        
    }

}   
