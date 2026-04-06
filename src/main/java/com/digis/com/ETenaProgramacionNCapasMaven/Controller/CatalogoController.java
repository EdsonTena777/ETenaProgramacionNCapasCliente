//
//package com.digis.com.ETenaProgramacionNCapasMaven.Controller;
//
//
//import com.digis.com.ETenaProgramacionNCapasMaven.ML.Colonia;
//import com.digis.com.ETenaProgramacionNCapasMaven.ML.Estado;
//import com.digis.com.ETenaProgramacionNCapasMaven.ML.Municipio;
//import com.digis.com.ETenaProgramacionNCapasMaven.ML.Pais;
//import com.digis.com.ETenaProgramacionNCapasMaven.ML.Result;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.core.ParameterizedTypeReference;
//import org.springframework.http.HttpEntity;
//import org.springframework.http.HttpMethod;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.client.RestTemplate;
//
//
//@RestController 
//@RequestMapping("/catalogo")
//public class CatalogoController {
//    
//    private static String rutaBase = "http://192.167.1.33:8080";
//
//    @GetMapping("/pais/getall")
//    public Result<Pais> paisGetAll() {
//        RestTemplate restTemplate = new RestTemplate();
//        ResponseEntity<Result<Pais>> responseEntity = restTemplate.exchange(rutaBase +  "/pais/getall",
//                HttpMethod.GET,
//                HttpEntity.EMPTY,
//                new ParameterizedTypeReference<Result<Pais>>(){});
//        if(responseEntity.getStatusCode().value() == 200){
//            return responseEntity.getBody();
//        } else {
//            Result<Pais> result = new Result<>();
//            result.correct = false;
//            result.errorMessage = "No se pudieron obtener los países";
//            return result;
//        }
//    }
//
//
//    @GetMapping("/estado/getbyidpais")
//    public Result<Estado> getByIdPais(@RequestParam int idPais) {        
//        RestTemplate restTemplate = new RestTemplate();
//        ResponseEntity<Result<Estado>> responseEntity = restTemplate.exchange(rutaBase + "/estado/getbyidpais" + idPais,
//                HttpMethod.GET,
//                HttpEntity.EMPTY,
//                new ParameterizedTypeReference<Result<Estado>>(){});
//        if(responseEntity.getStatusCode().value() == 200){
//            return responseEntity.getBody();
//        } else {
//            Result<Estado> result = new Result<>();
//            result.correct = false;
//            result.errorMessage = "no se obtuvo los estados";
//            return result;
//        }
//    }
//
//
//    @GetMapping("/municipio/getbyidestado")
//    public Result<Municipio> getByIdEstado(@RequestParam int idEstado) { 
//        RestTemplate restTemplate = new RestTemplate();
//        ResponseEntity<Result<Municipio>> responseEntity = restTemplate.exchange(rutaBase + "/municipio/getbyidestado" + idEstado, 
//                HttpMethod.GET,
//                HttpEntity.EMPTY,
//                new ParameterizedTypeReference<Result<Municipio>>(){});
//        if(responseEntity.getStatusCode().value() == 200){
//            return responseEntity.getBody();
//        } else {
//            Result<Municipio> result = new Result<>();
//            result.correct = false;
//            result.errorMessage = "No se encontraron Municipios";
//            return result;
//        }
//    }
//
//    @GetMapping("/colonia/getbyidmunicipio")
//    public Result<Colonia> GetByIdMunicipio(@RequestParam int idMunicipio) {
//        RestTemplate restTemplate = new RestTemplate();
//        ResponseEntity<Result<Colonia>> responseEntity = restTemplate.exchange(rutaBase + "/colonia/getbyidmunicipio" + idMunicipio, 
//                HttpMethod.GET,
//                HttpEntity.EMPTY,
//                new ParameterizedTypeReference<Result<Colonia>>(){});
//        return null;
//    }
//}
//
