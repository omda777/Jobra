package com.omda.jobra.repository;

import com.omda.jobra.entity.JobraUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobraUserRepository extends JpaRepository<JobraUser, Long> {
}