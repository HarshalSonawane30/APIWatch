package com.apiwatch.repository;

import com.apiwatch.entity.ApiTag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApiTagRepository extends JpaRepository<ApiTag, Long> {

    List<ApiTag> findAllByUser_EmailOrderByTagNameAsc(String email);

    Optional<ApiTag> findByTagIdAndUser_Email(Long tagId, String email);

    boolean existsByUser_EmailAndTagNameIgnoreCase(
            String email,
            String tagName
    );

    boolean existsByUser_EmailAndTagNameIgnoreCaseAndTagIdNot(
            String email,
            String tagName,
            Long tagId
    );
}
