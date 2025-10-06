package com.examly.springapp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SpringappApplicationTests {

    private String usertoken;
    private String admintoken;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper; // To parse JSON responses

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }


    @Test
    @Order(1)
    void backend_testRegisterAdmin() {
        String requestBody = "{\"userId\": 1,\"email\": \"demoadmin@gmail.com\", \"password\": \"admin@1234\", \"username\": \"admin123\", \"userRole\": \"Admin\", \"mobileNumber\": \"9876543210\"}";
        ResponseEntity<String> response = restTemplate.postForEntity("/api/register",
                new HttpEntity<>(requestBody, createHeaders()), String.class);

        Assertions.assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    @Order(2)
    void backend_testRegisterUser() {
        String requestBody = "{\"userId\": 2,\"email\": \"demouser@gmail.com\", \"password\": \"user@1234\", \"username\": \"user123\", \"userRole\": \"User\", \"mobileNumber\": \"1122334455\"}";
        ResponseEntity<String> response = restTemplate.postForEntity("/api/register",
                new HttpEntity<>(requestBody, createHeaders()), String.class);

        Assertions.assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    @Order(3)
    void backend_testLoginAdmin() throws Exception {
        String requestBody = "{\"email\": \"demoadmin@gmail.com\", \"password\": \"admin@1234\"}";

        ResponseEntity<String> response = restTemplate.postForEntity("/api/login",
                new HttpEntity<>(requestBody, createHeaders()), String.class);

        // Check if response body is null
        Assertions.assertNotNull(response.getBody(), "Response body is null!");

        JsonNode responseBody = objectMapper.readTree(response.getBody());
        String token = responseBody.get("token").asText();
        admintoken = token;

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertNotNull(token);
    }

    @Test
    @Order(4)
    void backend_testLoginUser() throws Exception {
        String requestBody = "{\"email\": \"demouser@gmail.com\", \"password\": \"user@1234\"}";

        ResponseEntity<String> response = restTemplate.postForEntity("/api/login",
                new HttpEntity<>(requestBody, createHeaders()), String.class);

        JsonNode responseBody = objectMapper.readTree(response.getBody());
        String token = responseBody.get("token").asText();
        usertoken = token;

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertNotNull(token);
    }


	@Test
@Order(5)
void backend_testAddMaterialWithRoleValidation() throws Exception {
    // Ensure tokens are available
    Assertions.assertNotNull(admintoken, "Admin token should not be null");
    Assertions.assertNotNull(usertoken, "User token should not be null");

    // Construct the Request Body for Material
    String requestBody = "{"
            + "\"materialName\": \"High-Grade Cement\","
            + "\"description\": \"Premium quality cement for construction\","
            + "\"category\": \"Cement\","
            + "\"pricePerUnit\": 450.00,"
            + "\"unitType\": \"kg\","
            + "\"availabilityStatus\": \"In Stock\""
            + "}";

    // Test with Admin Token (Expecting 201 Created)
    HttpHeaders adminHeaders = createHeaders();
    adminHeaders.set("Authorization", "Bearer " + admintoken);
    HttpEntity<String> adminRequest = new HttpEntity<>(requestBody, adminHeaders);

    ResponseEntity<String> adminResponse = restTemplate.exchange("/api/material", HttpMethod.POST, adminRequest, String.class);

    // Verify Response Status for Admin
    System.out.println(adminResponse.getStatusCode() + " Status code for Admin adding Material");
    Assertions.assertEquals(HttpStatus.CREATED, adminResponse.getStatusCode());

    JsonNode responseBody = objectMapper.readTree(adminResponse.getBody());

    // Validate fields
    Assertions.assertEquals("High-Grade Cement", responseBody.get("materialName").asText());
    Assertions.assertEquals("Premium quality cement for construction", responseBody.get("description").asText());
    Assertions.assertEquals("Cement", responseBody.get("category").asText());
    Assertions.assertEquals(450.00, responseBody.get("pricePerUnit").asDouble());
    Assertions.assertEquals("kg", responseBody.get("unitType").asText());
    Assertions.assertEquals("In Stock", responseBody.get("availabilityStatus").asText());

    // Test with User Token (Expecting 403 Forbidden)
    HttpHeaders userHeaders = createHeaders();
    userHeaders.set("Authorization", "Bearer " + usertoken);
    HttpEntity<String> userRequest = new HttpEntity<>(requestBody, userHeaders);

    ResponseEntity<String> userResponse = restTemplate.exchange("/api/material", HttpMethod.POST, userRequest, String.class);

    System.out.println(userResponse.getStatusCode() + " Status code for User trying to add Material");
    Assertions.assertEquals(HttpStatus.FORBIDDEN, userResponse.getStatusCode());
}


    

@Test
@Order(6)
void backend_testGetMaterialByIdWithRoleValidation() throws Exception {
    // Ensure tokens are available
    Assertions.assertNotNull(admintoken, "Admin token should not be null");
    Assertions.assertNotNull(usertoken, "User token should not be null");

    // Assume a Material with ID 1 already exists in the database.
    Long materialId = 1L;

    // Admin access: should succeed
    HttpHeaders adminHeaders = createHeaders();
    adminHeaders.set("Authorization", "Bearer " + admintoken);
    HttpEntity<Void> adminRequest = new HttpEntity<>(adminHeaders);

    ResponseEntity<String> adminResponse = restTemplate.exchange(
            "/api/material/" + materialId,
            HttpMethod.GET,
            adminRequest,
            String.class);

    System.out.println(adminResponse.getStatusCode() + " Status code for Admin fetching Material by ID");
    Assertions.assertEquals(HttpStatus.OK, adminResponse.getStatusCode());

    JsonNode responseBody = objectMapper.readTree(adminResponse.getBody());

    // Basic field validation
    Assertions.assertEquals(materialId.longValue(), responseBody.get("materialId").asLong());
    Assertions.assertNotNull(responseBody.get("materialName").asText());
    Assertions.assertNotNull(responseBody.get("availabilityStatus").asText());

    // User access: should be forbidden
    HttpHeaders userHeaders = createHeaders();
    userHeaders.set("Authorization", "Bearer " + usertoken);
    HttpEntity<Void> userRequest = new HttpEntity<>(userHeaders);

    ResponseEntity<String> userResponse = restTemplate.exchange(
            "/api/material/" + materialId,
            HttpMethod.GET,
            userRequest,
            String.class);

    System.out.println(userResponse.getStatusCode() + " Status code for User trying to access Material by ID");
    Assertions.assertEquals(HttpStatus.FORBIDDEN, userResponse.getStatusCode());
}



@Test
@Order(7)
void backend_testGetAllMaterialsWithRoleValidation() throws Exception {
    // Ensure tokens are available
    Assertions.assertNotNull(admintoken, "Admin token should not be null");
    Assertions.assertNotNull(usertoken, "User token should not be null");

    // --- Admin Role Access ---
    HttpHeaders adminHeaders = createHeaders();
    adminHeaders.set("Authorization", "Bearer " + admintoken);
    HttpEntity<Void> adminRequest = new HttpEntity<>(adminHeaders);

    ResponseEntity<String> adminResponse = restTemplate.exchange(
            "/api/material",
            HttpMethod.GET,
            adminRequest,
            String.class
    );

    System.out.println("Admin Status Code: " + adminResponse.getStatusCode());
    Assertions.assertEquals(HttpStatus.OK, adminResponse.getStatusCode());

    JsonNode adminJson = objectMapper.readTree(adminResponse.getBody());
    Assertions.assertTrue(adminJson.isArray(), "Admin response should be an array");

    // --- User Role Access ---
    HttpHeaders userHeaders = createHeaders();
    userHeaders.set("Authorization", "Bearer " + usertoken);
    HttpEntity<Void> userRequest = new HttpEntity<>(userHeaders);

    ResponseEntity<String> userResponse = restTemplate.exchange(
            "/api/material",
            HttpMethod.GET,
            userRequest,
            String.class
    );

    System.out.println("User Status Code: " + userResponse.getStatusCode());
    Assertions.assertEquals(HttpStatus.OK, userResponse.getStatusCode());

    JsonNode userJson = objectMapper.readTree(userResponse.getBody());
    Assertions.assertTrue(userJson.isArray(), "User response should be an array");
}



@Test
@Order(8)
void backend_testUpdateMaterialWithRoleValidation() throws Exception {
    // Ensure tokens are available
    Assertions.assertNotNull(admintoken, "Admin token should not be null");
    Assertions.assertNotNull(usertoken, "User token should not be null");

    Long materialId = 1L; // Ensure this ID exists in the database

    String requestBody = "{"
            + "\"materialName\": \"Updated Material Name\","
            + "\"description\": \"Updated description\","
            + "\"category\": \"Metal\","
            + "\"pricePerUnit\": 150.0,"
            + "\"unitType\": \"kg\","
            + "\"availabilityStatus\": \"In Stock\""
            + "}";

    HttpHeaders headers = createHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);

    // ❌ User tries to update — should be forbidden
    headers.set("Authorization", "Bearer " + usertoken);
    HttpEntity<String> userRequest = new HttpEntity<>(requestBody, headers);
    ResponseEntity<String> userResponse = restTemplate.exchange(
            "/api/material/" + materialId,
            HttpMethod.PUT,
            userRequest,
            String.class
    );
    Assertions.assertEquals(HttpStatus.FORBIDDEN, userResponse.getStatusCode());

    // ✅ Admin updates successfully — should be OK
    headers.set("Authorization", "Bearer " + admintoken);
    HttpEntity<String> adminRequest = new HttpEntity<>(requestBody, headers);
    ResponseEntity<String> adminResponse = restTemplate.exchange(
            "/api/material/" + materialId,
            HttpMethod.PUT,
            adminRequest,
            String.class
    );
    Assertions.assertEquals(HttpStatus.OK, adminResponse.getStatusCode());

    // Optional: Validate response body
    JsonNode responseBody = objectMapper.readTree(adminResponse.getBody());
    Assertions.assertEquals("Updated Material Name", responseBody.get("materialName").asText());
    Assertions.assertEquals("Updated description", responseBody.get("description").asText());
    Assertions.assertEquals("Metal", responseBody.get("category").asText());
    Assertions.assertEquals(150.0, responseBody.get("pricePerUnit").asDouble());
    Assertions.assertEquals("kg", responseBody.get("unitType").asText());
    Assertions.assertEquals("In Stock", responseBody.get("availabilityStatus").asText());
}


@Test
@Order(9)
void backend_testCreateMaterialRequestWithRoleValidation() throws Exception {
    // Ensure tokens are available
    Assertions.assertNotNull(usertoken, "User token should not be null");
    Assertions.assertNotNull(admintoken, "Admin token should not be null");

    // Construct the request body for MaterialRequest
    String requestBody = "{"
            + "\"user\": {\"userId\": 2},"
            + "\"material\": {\"materialId\": 1},"
            + "\"quantity\": 50.0,"
            + "\"urgencyLevel\": \"High\","
            + "\"requestDate\": \"2025-05-09\","
            + "\"preferredDeliveryDate\": \"2025-05-15\","
            + "\"timeSlot\": \"Morning\","
            + "\"status\": \"Pending\","
            + "\"deliveryAddress\": \"123 Industrial Area, Sector 5, Gurugram\","
            + "\"contactNumber\": \"9876543210\","
            + "\"comments\": \"Please expedite the delivery.\""
            + "}";

    // ✅ Test with User Token (Expecting 201 Created)
    HttpHeaders userHeaders = createHeaders();
    userHeaders.set("Authorization", "Bearer " + usertoken);
    HttpEntity<String> userRequest = new HttpEntity<>(requestBody, userHeaders);

    ResponseEntity<String> userResponse = restTemplate.exchange(
            "/api/materialRequest",
            HttpMethod.POST,
            userRequest,
            String.class);

    Assertions.assertEquals(HttpStatus.CREATED, userResponse.getStatusCode());

    JsonNode userResponseBody = objectMapper.readTree(userResponse.getBody());
    Assertions.assertEquals("Pending", userResponseBody.get("status").asText());
    Assertions.assertEquals("High", userResponseBody.get("urgencyLevel").asText());
    Assertions.assertEquals("123 Industrial Area, Sector 5, Gurugram", userResponseBody.get("deliveryAddress").asText());

    // ❌ Test with Admin Token (Expecting 403 Forbidden)
    HttpHeaders adminHeaders = createHeaders();
    adminHeaders.set("Authorization", "Bearer " + admintoken);
    HttpEntity<String> adminRequest = new HttpEntity<>(requestBody, adminHeaders);

    ResponseEntity<String> adminResponse = restTemplate.exchange(
            "/api/materialRequest",
            HttpMethod.POST,
            adminRequest,
            String.class);

    Assertions.assertEquals(HttpStatus.FORBIDDEN, adminResponse.getStatusCode());
}



@Test
@Order(10)
void backend_testGetMaterialRequestByIdWithRoleValidation() throws Exception {
    // Ensure tokens are available
    Assertions.assertNotNull(admintoken, "Admin token should not be null");
    Assertions.assertNotNull(usertoken, "User token should not be null");

    // Assume a MaterialRequest with ID 1 already exists in the database.
    Long materialRequestId = 1L;

    // ----- Admin Role Access -----
    HttpHeaders adminHeaders = createHeaders();
    adminHeaders.set("Authorization", "Bearer " + admintoken);
    HttpEntity<Void> adminRequest = new HttpEntity<>(adminHeaders);

    ResponseEntity<String> adminResponse = restTemplate.exchange(
            "/api/materialRequest/" + materialRequestId,
            HttpMethod.GET,
            adminRequest,
            String.class
    );

    System.out.println("Admin GET Status: " + adminResponse.getStatusCode());
    Assertions.assertEquals(HttpStatus.OK, adminResponse.getStatusCode());

    JsonNode adminResponseBody = objectMapper.readTree(adminResponse.getBody());
    Assertions.assertEquals(materialRequestId.longValue(), adminResponseBody.get("materialRequestId").asLong());

    // ----- User Role Access -----
    HttpHeaders userHeaders = createHeaders();
    userHeaders.set("Authorization", "Bearer " + usertoken);
    HttpEntity<Void> userRequest = new HttpEntity<>(userHeaders);

    ResponseEntity<String> userResponse = restTemplate.exchange(
            "/api/materialRequest/" + materialRequestId,
            HttpMethod.GET,
            userRequest,
            String.class
    );

    System.out.println("User GET Status: " + userResponse.getStatusCode());
    Assertions.assertEquals(HttpStatus.OK, userResponse.getStatusCode());

    JsonNode userResponseBody = objectMapper.readTree(userResponse.getBody());
    Assertions.assertEquals(materialRequestId.longValue(), userResponseBody.get("materialRequestId").asLong());
}



@Test
@Order(11)
void backend_testUpdateMaterialRequestRoleValidation() throws Exception {
    Assertions.assertNotNull(admintoken, "Admin token should not be null");
    Assertions.assertNotNull(usertoken, "User token should not be null");

    Long materialRequestId = 1L; // Ensure this ID exists in the database

    String requestBody = "{"
            + "\"user\": {\"userId\": 2},"
            + "\"material\": {\"materialId\": 1},"
            + "\"quantity\": 15.0,"
            + "\"urgencyLevel\": \"Medium\","
            + "\"requestDate\": \"2025-05-09\","
            + "\"preferredDeliveryDate\": \"2025-05-20\","
            + "\"timeSlot\": \"Afternoon\","
            + "\"status\": \"Approved\","
            + "\"deliveryAddress\": \"456 Park Street, Gurugram\","
            + "\"contactNumber\": \"9876543210\","
            + "\"comments\": \"Updated request details\""
            + "}";

    HttpHeaders headers = createHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);

    // User Attempt - Should be Forbidden
    headers.set("Authorization", "Bearer " + usertoken);
    HttpEntity<String> userRequest = new HttpEntity<>(requestBody, headers);
    ResponseEntity<String> userResponse = restTemplate.exchange(
            "/api/materialRequest/" + materialRequestId,
            HttpMethod.PUT,
            userRequest,
            String.class
    );
    Assertions.assertEquals(HttpStatus.FORBIDDEN, userResponse.getStatusCode());

    // Admin Attempt - Should be OK
    headers.set("Authorization", "Bearer " + admintoken);
    HttpEntity<String> adminRequest = new HttpEntity<>(requestBody, headers);
    ResponseEntity<String> adminResponse = restTemplate.exchange(
            "/api/materialRequest/" + materialRequestId,
            HttpMethod.PUT,
            adminRequest,
            String.class
    );
    Assertions.assertEquals(HttpStatus.OK, adminResponse.getStatusCode());

    JsonNode responseBody = objectMapper.readTree(adminResponse.getBody());
    Assertions.assertEquals("Approved", responseBody.get("status").asText());
    Assertions.assertEquals("Medium", responseBody.get("urgencyLevel").asText());
    Assertions.assertEquals("456 Park Street, Gurugram", responseBody.get("deliveryAddress").asText());
}


@Test
@Order(12)
void backend_testGetMaterialRequestsByUserId_UserOnlyAccess() throws Exception {
    // Ensure tokens are available
    Assertions.assertNotNull(usertoken, "User token should not be null");
    Assertions.assertNotNull(admintoken, "Admin token should not be null");

    // Assume userId corresponds to the authenticated user
    Long userId = 2L;

    // ----- USER access (should be allowed) -----
    HttpHeaders userHeaders = createHeaders();
    userHeaders.set("Authorization", "Bearer " + usertoken);
    HttpEntity<Void> userRequest = new HttpEntity<>(userHeaders);

    ResponseEntity<String> userResponse = restTemplate.exchange(
            "/api/materialRequest/user/" + userId,
            HttpMethod.GET,
            userRequest,
            String.class
    );

    System.out.println("User GET by UserId Status: " + userResponse.getStatusCode());
    Assertions.assertEquals(HttpStatus.OK, userResponse.getStatusCode());

    JsonNode responseJson = objectMapper.readTree(userResponse.getBody());
    Assertions.assertTrue(responseJson.isArray(), "Response should be an array");

    // ----- ADMIN access (should be denied) -----
    HttpHeaders adminHeaders = createHeaders();
    adminHeaders.set("Authorization", "Bearer " + admintoken);
    HttpEntity<Void> adminRequest = new HttpEntity<>(adminHeaders);

    ResponseEntity<String> adminResponse = restTemplate.exchange(
            "/api/materialRequest/user/" + userId,
            HttpMethod.GET,
            adminRequest,
            String.class
    );

    System.out.println("Admin GET by UserId Status: " + adminResponse.getStatusCode());
    Assertions.assertEquals(HttpStatus.FORBIDDEN, adminResponse.getStatusCode());
}



@Test
@Order(13)
void backend_testGetAllMaterialRequests_AdminOnlyAccess() throws Exception {
    // Ensure tokens are available
    Assertions.assertNotNull(admintoken, "Admin token should not be null");
    Assertions.assertNotNull(usertoken, "User token should not be null");

    // ----- Admin Role Access -----
    HttpHeaders adminHeaders = createHeaders();
    adminHeaders.set("Authorization", "Bearer " + admintoken);
    HttpEntity<Void> adminRequest = new HttpEntity<>(adminHeaders);

    ResponseEntity<String> adminResponse = restTemplate.exchange(
            "/api/materialRequest",
            HttpMethod.GET,
            adminRequest,
            String.class
    );

    System.out.println("Admin GET Status: " + adminResponse.getStatusCode());
    Assertions.assertEquals(HttpStatus.OK, adminResponse.getStatusCode());

    JsonNode adminResponseBody = objectMapper.readTree(adminResponse.getBody());
    Assertions.assertTrue(adminResponseBody.isArray(), "Admin response should be an array");

    // ----- User Role Access -----
    HttpHeaders userHeaders = createHeaders();
    userHeaders.set("Authorization", "Bearer " + usertoken);
    HttpEntity<Void> userRequest = new HttpEntity<>(userHeaders);

    ResponseEntity<String> userResponse = restTemplate.exchange(
            "/api/materialRequest",
            HttpMethod.GET,
            userRequest,
            String.class
    );

    System.out.println("User GET Status: " + userResponse.getStatusCode());
    Assertions.assertEquals(HttpStatus.FORBIDDEN, userResponse.getStatusCode());
}

@Test
@Order(14)
void backend_testAddFeedback() throws Exception {
    Assertions.assertNotNull(usertoken, "User token should not be null");
    Assertions.assertNotNull(admintoken, "Admin token should not be null");

    String requestBody = "{"
        + "\"feedbackText\": \"Great service!\","
        + "\"date\": \"2025-05-08\","
        + "\"user\": {\"userId\": 2},"
        + "\"material\": {\"materialId\": 1},"
        + "\"category\": \"Service\""
        + "}";

    // ✅ User should be able to add feedback
    HttpHeaders userHeaders = createHeaders();
    userHeaders.set("Authorization", "Bearer " + usertoken);
    HttpEntity<String> userRequest = new HttpEntity<>(requestBody, userHeaders);
    ResponseEntity<String> userResponse = restTemplate.exchange(
        "/api/feedback",
        HttpMethod.POST,
        userRequest,
        String.class
    );
    Assertions.assertEquals(HttpStatus.CREATED, userResponse.getStatusCode());

    // ❌ Admin should NOT be able to add feedback
    HttpHeaders adminHeaders = createHeaders();
    adminHeaders.set("Authorization", "Bearer " + admintoken);
    HttpEntity<String> adminRequest = new HttpEntity<>(requestBody, adminHeaders);
    ResponseEntity<String> adminResponse = restTemplate.exchange(
        "/api/feedback",
        HttpMethod.POST,
        adminRequest,
        String.class
    );
    Assertions.assertEquals(HttpStatus.FORBIDDEN, adminResponse.getStatusCode());
}





@Test
@Order(15)
void backend_testGetAllFeedback() throws Exception {
    Assertions.assertNotNull(usertoken, "User token should not be null");
    Assertions.assertNotNull(admintoken, "Admin token should not be null");

    //  Admin should be able to get all feedback
    HttpHeaders adminHeaders = createHeaders();
    adminHeaders.set("Authorization", "Bearer " + admintoken);
    HttpEntity<Void> adminRequest = new HttpEntity<>(adminHeaders);
    ResponseEntity<String> adminResponse = restTemplate.exchange("/api/feedback", HttpMethod.GET, adminRequest, String.class);
    Assertions.assertEquals(HttpStatus.OK, adminResponse.getStatusCode());

    //  User should NOT be able to get all feedback
    HttpHeaders userHeaders = createHeaders();
    userHeaders.set("Authorization", "Bearer " + usertoken);
    HttpEntity<Void> userRequest = new HttpEntity<>(userHeaders);
    ResponseEntity<String> userResponse = restTemplate.exchange("/api/feedback", HttpMethod.GET, userRequest, String.class);
    Assertions.assertEquals(HttpStatus.FORBIDDEN, userResponse.getStatusCode());
}


}