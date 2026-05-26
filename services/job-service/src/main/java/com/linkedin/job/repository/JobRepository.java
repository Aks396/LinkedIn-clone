package com.linkedin.job.repository;

import com.linkedin.job.model.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JobRepository extends JpaRepository<Job, UUID> {
    
    @Query("SELECT j FROM Job j WHERE " +
           "(:query IS NULL OR j.title LIKE %:query% OR j.companyName LIKE %:query% OR j.description LIKE %:query%) " +
           "AND (:location IS NULL OR j.location LIKE %:location%)")
    Page<Job> searchJobs(@Param("query") String query, @Param("location") String location, Pageable pageable);
}
