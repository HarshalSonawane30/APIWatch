package com.apiwatch.controller;

import com.apiwatch.dto.ApiTagRequest;
import com.apiwatch.dto.ApiTagResponse;
import com.apiwatch.service.ApiTagService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class ApiTagController {

    private final ApiTagService tagService;

    public ApiTagController(ApiTagService tagService) {
        this.tagService = tagService;
    }

    @PostMapping
    public ResponseEntity<ApiTagResponse> createTag(
            @Valid @RequestBody ApiTagRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                tagService.createTag(userDetails.getUsername(), request)
        );
    }

    @GetMapping
    public ResponseEntity<List<ApiTagResponse>> getMyTags(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(tagService.getMyTags(userDetails.getUsername()));
    }

    @PutMapping("/{tagId}")
    public ResponseEntity<ApiTagResponse> renameTag(
            @PathVariable Long tagId,
            @Valid @RequestBody ApiTagRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(tagService.renameTag(
                tagId,
                userDetails.getUsername(),
                request
        ));
    }

    @DeleteMapping("/{tagId}")
    public ResponseEntity<Void> deleteTag(
            @PathVariable Long tagId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        tagService.deleteTag(tagId, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
