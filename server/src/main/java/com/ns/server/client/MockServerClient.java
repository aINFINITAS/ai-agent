package com.ns.server.client;

import com.ns.server.dto.CommentDTO;
import com.ns.server.dto.PostDTO;
import com.ns.server.dto.ProductDTO;
import com.ns.server.dto.UserDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

/**
 * Client to interact with the mock server
 * Handles all HTTP communication with localhost:18083
 */
@Component
public class MockServerClient {
    
    private static final Logger logger = LoggerFactory.getLogger(MockServerClient.class);
    
    private final RestTemplate restTemplate;
    private final String baseUrl;
    
    public MockServerClient(RestTemplate restTemplate,
                           @Value("${mock.server.url:http://localhost:18083}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }
    
    /**
     * Get user by ID from mock server
     */
    public UserDTO getUser(Long userId) {
        String url = baseUrl + "/users/" + userId;
        return restTemplate.getForObject(url, UserDTO.class);
    }
    
    /**
     * Get all users from mock server
     */
    public List<UserDTO> getAllUsers() {
        String url = baseUrl + "/users";
        ResponseEntity<List<UserDTO>> response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<List<UserDTO>>() {}
        );
        return response.getBody();
    }
    
    /**
     * Get product by ID from mock server
     */
    public ProductDTO getProduct(Long productId) {
        String url = baseUrl + "/products/" + productId;
        return restTemplate.getForObject(url, ProductDTO.class);
    }
    
    /**
     * Get all products from mock server
     */
    public List<ProductDTO> getAllProducts() {
        String url = baseUrl + "/products";
        ResponseEntity<List<ProductDTO>> response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<List<ProductDTO>>() {}
        );
        return response.getBody();
    }
    
    /**
     * Get products by category from mock server
     */
    public List<ProductDTO> getProductsByCategory(String category) {
        String url = baseUrl + "/products?category=" + category;
        ResponseEntity<List<ProductDTO>> response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<List<ProductDTO>>() {}
        );
        return response.getBody();
    }
    
    /**
     * Get all posts from mock server
     */
    public List<PostDTO> getAllPosts() {
        String url = baseUrl + "/posts";
        ResponseEntity<List<PostDTO>> response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<List<PostDTO>>() {}
        );
        return response.getBody();
    }
    
    /**
     * Get posts by user ID from mock server
     */
    public List<PostDTO> getPostsByUserId(Long userId) {
        String url = baseUrl + "/posts?userId=" + userId;
        ResponseEntity<List<PostDTO>> response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<List<PostDTO>>() {}
        );
        return response.getBody();
    }
    
    /**
     * Get comments by post ID from mock server
     */
    public List<CommentDTO> getCommentsByPostId(Long postId) {
        String url = baseUrl + "/comments?postId=" + postId;
        ResponseEntity<List<CommentDTO>> response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<List<CommentDTO>>() {}
        );
        return response.getBody();
    }
    
    /**
     * Get all comments from mock server
     */
    public List<CommentDTO> getAllComments() {
        String url = baseUrl + "/comments";
        ResponseEntity<List<CommentDTO>> response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<List<CommentDTO>>() {}
        );
        return response.getBody();
    }
    
    /**
     * Health check for mock server
     */
    public boolean isServerHealthy() {
        try {
            String url = baseUrl + "/healthcheck";
            logger.info("Checking mock server health at: {}", url);
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            logger.info("Mock server health check successful. Status: {}", response.getStatusCode());
            return true;
        } catch (Exception e) {
            logger.error("Mock server health check failed: {}", e.getMessage(), e);
            return false;
        }
    }
}
