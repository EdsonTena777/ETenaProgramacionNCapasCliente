
package com.digis.com.ETenaProgramacionNCapasMaven.Controller;


import com.digis.com.ETenaProgramacionNCapasMaven.ML.Direccion;
import com.digis.com.ETenaProgramacionNCapasMaven.ML.Result;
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
    public String getById(@PathVariable int idDireccion, Model model) {

        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<Direccion> responseEntity = restTemplate.exchange(rutaBase + "/api/usuario/" +idDireccion,
                HttpMethod.GET,
                HttpEntity.EMPTY,
                new ParameterizedTypeReference<Direccion>(){},
                idDireccion);
        if(responseEntity.getStatusCode().value() == 200){
            Direccion direccion = responseEntity.getBody();
            model.addAttribute("direccion", direccion);
        }
        return "DireccionGetById";
    }    
    
    @GetMapping("/getbyid")
    @ResponseBody
    public Result<Direccion> getByIdAjax(@RequestParam int idDireccion) {
        RestTemplate restTemplate = new RestTemplate();
        
        ResponseEntity<Result<Direccion>> responseEntity = restTemplate.exchange(rutaBase + "/api/direccion/getbyid?idDireccion=" + idDireccion, 
                HttpMethod.GET,
                HttpEntity.EMPTY,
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
    
    @PutMapping("/update")
    @ResponseBody
    public Result<Direccion> update(@RequestBody Direccion direccion) {
        RestTemplate restTemplate = new RestTemplate();
        
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<Direccion> requestEntity = new HttpEntity<>(direccion, httpHeaders);
        
        ResponseEntity<Result<Direccion>> responseEntity = restTemplate.exchange(rutaBase + "/api/direccion/" + direccion.getIdDireccion(), 
                HttpMethod.PUT,
                requestEntity,
                new ParameterizedTypeReference<Result<Direccion>>(){}
        );
        
        if(responseEntity.getStatusCode().value() == 200){
            return responseEntity.getBody();
        } 
        return null;
    }
    
    @PostMapping("/add")
    @ResponseBody
    public Result<Direccion> add(@RequestParam int idUsuario, @RequestBody Direccion direccion) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders httpHeaders = new HttpHeaders();
        
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<Direccion> requestEntity = new HttpEntity <>(direccion, httpHeaders);
        
        ResponseEntity<Result<Direccion>> responseEntity = restTemplate.exchange(rutaBase +"/api/direccion/" +idUsuario+ "/direccion", 
                HttpMethod.POST,
                requestEntity,
                new ParameterizedTypeReference<Result<Direccion>>(){}
        );
        
        if(responseEntity.getStatusCode().value() == 200){
            return responseEntity.getBody();
        }
    return null;    
    }
    @DeleteMapping("/delete/{idDireccion}")
    @ResponseBody
    public Result<Direccion> delete(@PathVariable int idDireccion){
        Result<Direccion> result = new Result<>();
        RestTemplate restTemplate = new RestTemplate();

        try{
            ResponseEntity<Result<Direccion>> responseEntity = restTemplate.exchange(
                    rutaBase + "/api/direccion/" + idDireccion,
                    HttpMethod.DELETE,
                    HttpEntity.EMPTY,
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
