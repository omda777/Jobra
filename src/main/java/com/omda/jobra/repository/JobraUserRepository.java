package com.omda.jobra.repository;

import com.omda.jobra.entity.JobraUser;
import com.omda.jobra.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JobraUserRepository extends JpaRepository<JobraUser, Long> {


    Optional<JobraUser> findByEmailOrMobileNumber(String email, String mobileNumber);

    JobraUser findByEmail(String email);
}