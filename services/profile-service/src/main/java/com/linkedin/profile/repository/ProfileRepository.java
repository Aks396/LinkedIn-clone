package com.linkedin.profile.repository;

import com.linkedin.profile.model.Profile;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, UUID> {
    
    @Override
    @EntityGraph(attributePaths = {"experiences", "educations"})
    Optional<Profile> findById(UUID id);
}
