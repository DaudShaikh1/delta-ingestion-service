package com.example.delta.repo;

import com.example.delta.entity.CustomerStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerStatusRepository extends JpaRepository<CustomerStatus, Long> {

     List<CustomerStatus> findAll();
}