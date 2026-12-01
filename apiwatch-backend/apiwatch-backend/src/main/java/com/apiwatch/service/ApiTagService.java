package com.apiwatch.service;

import com.apiwatch.dto.ApiTagRequest;
import com.apiwatch.dto.ApiTagResponse;
import com.apiwatch.entity.ApiTag;
import com.apiwatch.entity.ApiTagMapping;
import com.apiwatch.entity.ApiTagMappingId;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.entity.User;
import com.apiwatch.repository.ApiTagMappingRepository;
import com.apiwatch.repository.ApiTagRepository;
import com.apiwatch.repository.MonitoredApiRepository;
import com.apiwatch.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class ApiTagService {

    private final ApiTagRepository tagRepository;
    private final ApiTagMappingRepository mappingRepository;
    private final MonitoredApiRepository apiRepository;
    private final UserRepository userRepository;

    public ApiTagService(
            ApiTagRepository tagRepository,
            ApiTagMappingRepository mappingRepository,
            MonitoredApiRepository apiRepository,
            UserRepository userRepository
    ) {
        this.tagRepository = tagRepository;
        this.mappingRepository = mappingRepository;
        this.apiRepository = apiRepository;
        this.userRepository = userRepository;
    }

    public ApiTagResponse createTag(String email, ApiTagRequest request) {
        String ownerEmail = normalizeEmail(email);
        String tagName = normalizeTagName(request.getTagName());
        if (tagRepository.existsByUser_EmailAndTagNameIgnoreCase(
                ownerEmail,
                tagName
        )) {
            throw duplicateTag();
        }

        User user = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
        ApiTag tag = new ApiTag();
        tag.setUser(user);
        tag.setTagName(tagName);
        return toResponse(tagRepository.save(tag));
    }

    @Transactional(readOnly = true)
    public List<ApiTagResponse> getMyTags(String email) {
        return tagRepository.findAllByUser_EmailOrderByTagNameAsc(
                        normalizeEmail(email)
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ApiTagResponse renameTag(
            Long tagId,
            String email,
            ApiTagRequest request
    ) {
        String ownerEmail = normalizeEmail(email);
        ApiTag tag = findOwnedTag(tagId, ownerEmail);
        String newName = normalizeTagName(request.getTagName());
        if (tagRepository.existsByUser_EmailAndTagNameIgnoreCaseAndTagIdNot(
                ownerEmail,
                newName,
                tagId
        )) {
            throw duplicateTag();
        }
        tag.setTagName(newName);
        return toResponse(tagRepository.save(tag));
    }

    public void deleteTag(Long tagId, String email) {
        ApiTag tag = findOwnedTag(tagId, normalizeEmail(email));
        mappingRepository.deleteAllByApiTag_TagId(tag.getTagId());
        tagRepository.delete(tag);
    }

    public void assignTag(Long apiId, Long tagId, String email) {
        String ownerEmail = normalizeEmail(email);
        MonitoredApi api = findOwnedApi(apiId, ownerEmail);
        ApiTag tag = findOwnedTag(tagId, ownerEmail);

        if (mappingRepository.existsByMonitoredApi_ApiIdAndApiTag_TagId(
                apiId,
                tagId
        )) {
            return;
        }

        ApiTagMapping mapping = new ApiTagMapping();
        mapping.setId(new ApiTagMappingId(apiId, tagId));
        mapping.setMonitoredApi(api);
        mapping.setApiTag(tag);
        mappingRepository.save(mapping);
    }

    public void removeTag(Long apiId, Long tagId, String email) {
        String ownerEmail = normalizeEmail(email);
        findOwnedApi(apiId, ownerEmail);
        findOwnedTag(tagId, ownerEmail);
        mappingRepository.deleteByMonitoredApi_ApiIdAndApiTag_TagId(
                apiId,
                tagId
        );
    }

    public void removeAllMappingsForApi(Long apiId) {
        mappingRepository.deleteAllByMonitoredApi_ApiId(apiId);
    }

    private MonitoredApi findOwnedApi(Long apiId, String email) {
        return apiRepository.findByApiIdAndUser_Email(apiId, email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Monitored API not found"
                ));
    }

    private ApiTag findOwnedTag(Long tagId, String email) {
        return tagRepository.findByTagIdAndUser_Email(tagId, email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tag not found"
                ));
    }

    private String normalizeTagName(String tagName) {
        if (tagName == null || tagName.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tag name is required"
            );
        }
        String normalized = tagName.trim();
        if (normalized.length() > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tag name cannot exceed 100 characters"
            );
        }
        return normalized;
    }

    private ResponseStatusException duplicateTag() {
        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A tag with this name already exists"
        );
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private ApiTagResponse toResponse(ApiTag tag) {
        return new ApiTagResponse(
                tag.getTagId(),
                tag.getTagName(),
                tag.getCreatedAt()
        );
    }
}
