package com.cloudegale.singin.controller;

import com.dropbox.core.DbxRequestConfig;
import com.dropbox.core.v2.DbxClientV2;
//import com.dropbox.core.v2.team.Team;
//import com.dropbox.core.v2.team.GetLicenseInfoResult;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.Map;

@Controller
public class dropboxController {

    @Value("${dropbox.client.id}")
    private String clientId;

    @Value("${dropbox.client.secret}")
    private String clientSecret;

    @Value("${dropbox.redirect.uri}")
    private String redirectUri;

    private String accessToken; // Store as per your session or DB in production

    // Step 1. Redirect user to Dropbox OAuth 2 authorization URL
    @GetMapping("/dropbox/auth")
    public String authorize() {
        String url = "https://www.dropbox.com/oauth2/authorize?response_type=code"
                + "&client_id=" + clientId
                + "&redirect_uri=" + redirectUri
                + "&token_access_type=offline"
                + "&scope=team_info.read team_data.read members.read signins.read";
        return "redirect:" + url;
    }

    // Step 2. OAuth2 Callback to receive authorization code
    @GetMapping("/dropbox/callback")
    @ResponseBody
    public String callback(@RequestParam("code") String code) {
        // Exchange authorization code for access token
        RestTemplate restTemplate = new RestTemplate();

        String tokenUrl = "https://api.dropboxapi.com/oauth2/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> map= new LinkedMultiValueMap<>();
        map.add("code", code);
        map.add("grant_type", "authorization_code");
        map.add("client_id", clientId);
        map.add("client_secret", clientSecret);
        map.add("redirect_uri", redirectUri);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(tokenUrl, request, Map.class);

        if (response.getStatusCode() == HttpStatus.OK) {
            Map body = response.getBody();
            accessToken = (String) body.get("access_token");
            return "Access Token Generated: " + accessToken + 
                "<br/><a href='/dropbox/team-info'>Get Team Info</a>" +
                "<br/><a href='/dropbox/team-license'>Get Team License</a>";
        } else {
            return "Failed to get access token, status: " + response.getStatusCode();
        }
    }

    private DbxClientV2 getDbxClient() {
        DbxRequestConfig config = DbxRequestConfig.newBuilder("dropbox/java-tutorial").build();
        return new DbxClientV2(config, accessToken);
    }

    // Step 3. Fetch Team Info API
    @GetMapping("/dropbox/team-info")
    @ResponseBody
    public String getTeamInfo() throws Exception {
//    public Team getTeamInfo() throws Exception {
//        DbxClientV2 client = getDbxClient();
        return "team";
    }

    // Step 4. Fetch Team License API
    @GetMapping("/dropbox/team-license")
    @ResponseBody
    public String getLicenseInfo() throws Exception {
//    public GetLicenseInfoResult getLicenseInfo() throws Exception {
//        DbxClientV2 client = getDbxClient();
    	return "li";
//        return client.team().getLicense();
    }
}
