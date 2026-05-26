package com.linkedin.feed.repository;

import com.linkedin.feed.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.UUID;

@Repository
public interface PostRepository extends JpaRepository<Post, UUID> {
    Page<Post> findAllByAuthorIdInOrderByCreatedAtDesc(Collection<UUID> authorIds, Pageable pageable);
    Page<Post> findAllByAuthorIdOrderByCreatedAtDesc(UUID authorId, Pageable pageable);
}
