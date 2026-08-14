package com.gaudaga.its.issueservice.client;

import com.gaudaga.its.issueservice.client.dto.UserClientResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Defines the contract for UserServiceClient.
 */
@FeignClient(name = "user-service")
public interface UserServiceClient {

    @GetMapping("/api/users/{userId}")
    UserClientResponseDTO getUserById(@PathVariable("userId") Long userId);
}
