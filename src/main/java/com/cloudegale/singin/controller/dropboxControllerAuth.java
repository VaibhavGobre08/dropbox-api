package com.cloudegale.singin.controller;
                                                                                                                                 
                                                                                                                                       
import org.springframework.beans.factory.annotation.Value;                                                 
import org.springframework.http.*;                                                                         
import org.springframework.util.LinkedMultiValueMap;                                                       
import org.springframework.util.MultiValueMap;                                                             
import org.springframework.web.bind.annotation.*;                                                          
import org.springframework.web.client.RestTemplate;                                                        
                                                                                                           
@RestController                                                                                            
public class dropboxControllerAuth {                                                                       
                                                                                                           
    @Value("${dropbox.appKey}")                                                                            
    private String DROPBOX_APP_KEY;                                                                        
                                                                                                           
    @Value("${dropbox.appSecret}")                                                                         
    private String DROPBOX_APP_SECRET;                                                                     
                                                                                                           
    @Value("${dropbox.redirectUri}")                                                                       
    private String DROPBOX_REDIRECT_URI;                                                                   
                                                                                            
    @PostMapping("/dropbox/token")                                                          
    public ResponseEntity<String> getAccessToken(@RequestParam("code") String code) {       
        HttpHeaders headers = new HttpHeaders();                                            
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);                      
                                                                                            
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();                   
        body.add("code", code);                                                             
        body.add("grant_type", "authorization_code");                                       
        body.add("client_id", DROPBOX_APP_KEY);                                             
        body.add("client_secret", DROPBOX_APP_SECRET);                                      
        body.add("redirect_uri", DROPBOX_REDIRECT_URI);                                     
                                                                                            
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
        RestTemplate restTemplate = new RestTemplate();                                     
                                                                                            
        ResponseEntity<String> response = restTemplate.postForEntity(                       
            "https://api.dropboxapi.com/oauth2/token", request, String.class                               
        );                                                                                                 
                                                                                                           
                       return ResponseEntity.ok(response.getBody());                                       
    }                                                                                       
}                                                                                           
                                                                                            