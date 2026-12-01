package com.apiwatch.controller;

import com.apiwatch.service.ApiTagService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/monitored-apis/{apiId}/tags/{tagId}")
public class ApiTagMappingController {

    private final ApiTagService tagService;

    public ApiTagMappingController(ApiTagService tagService) {
        this.tagService = tagService;
    }

    @PostMapping
    public ResponseEntity<Void> assignTag(
            @PathVariable Long apiId,
            @PathVariable Long tagId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        tagService.assignTag(apiId, tagId, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> removeTag(
            @PathVariable Long apiId,
            @PathVariable Long tagId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        tagService.removeTag(apiId, tagId, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
