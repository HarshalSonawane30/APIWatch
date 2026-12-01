package com.apiwatch.service;

import com.apiwatch.dto.ApiTagRequest;
import com.apiwatch.entity.ApiTag;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.entity.User;
import com.apiwatch.repository.ApiTagMappingRepository;
import com.apiwatch.repository.ApiTagRepository;
import com.apiwatch.repository.MonitoredApiRepository;
import com.apiwatch.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApiTagServiceTest {

    private final ApiTagRepository tags = mock(ApiTagRepository.class);
    private final ApiTagMappingRepository mappings =
            mock(ApiTagMappingRepository.class);
    private final MonitoredApiRepository apis =
            mock(MonitoredApiRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final ApiTagService service = new ApiTagService(
            tags,
            mappings,
            apis,
            users
    );

    @Test
    void createsTagsForTheAuthenticatedOwner() {
        User owner = new User();
        owner.setEmail("owner@example.com");
        when(tags.existsByUser_EmailAndTagNameIgnoreCase(
                "owner@example.com", "Payments"
        )).thenReturn(false);
        when(users.findByEmail("owner@example.com"))
                .thenReturn(Optional.of(owner));
        when(tags.save(any(ApiTag.class))).thenAnswer(invocation -> {
            ApiTag saved = invocation.getArgument(0);
            return saved;
        });
        ApiTagRequest request = new ApiTagRequest();
        request.setTagName(" Payments ");

        var response = service.createTag(" Owner@Example.com ", request);

        assertEquals("Payments", response.getTagName());
        verify(tags).save(org.mockito.ArgumentMatchers.argThat(tag ->
                tag.getUser() == owner
                        && "Payments".equals(tag.getTagName())
        ));
    }

    @Test
    void assignsOwnedTagToOwnedApi() {
        MonitoredApi api = new MonitoredApi();
        ApiTag tag = new ApiTag();
        when(apis.findByApiIdAndUser_Email(9L, "owner@example.com"))
                .thenReturn(Optional.of(api));
        when(tags.findByTagIdAndUser_Email(4L, "owner@example.com"))
                .thenReturn(Optional.of(tag));
        when(tags.findByTagIdAndUser_Email(5L, "owner@example.com"))
                .thenReturn(Optional.of(new ApiTag()));
        when(mappings.existsByMonitoredApi_ApiIdAndApiTag_TagId(9L, 4L))
                .thenReturn(false);
        when(mappings.existsByMonitoredApi_ApiIdAndApiTag_TagId(9L, 5L))
                .thenReturn(false);

        service.assignTag(9L, 4L, " Owner@Example.com ");
        service.assignTag(9L, 5L, " Owner@Example.com ");

        verify(mappings).save(org.mockito.ArgumentMatchers.argThat(mapping ->
                mapping.getId().getApiId().equals(9L)
                        && mapping.getId().getTagId().equals(4L)
                        && mapping.getMonitoredApi() == api
                        && mapping.getApiTag() == tag
        ));
        verify(mappings, times(2)).save(any());
    }

    @Test
    void rejectsAssigningAnotherUsersTag() {
        when(apis.findByApiIdAndUser_Email(9L, "owner@example.com"))
                .thenReturn(Optional.of(new MonitoredApi()));
        when(tags.findByTagIdAndUser_Email(4L, "owner@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> service.assignTag(9L, 4L, "owner@example.com"));

        verify(mappings, never()).save(any());
    }
}
