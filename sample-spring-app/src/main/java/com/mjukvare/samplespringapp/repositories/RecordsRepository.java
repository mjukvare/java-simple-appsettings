package com.mjukvare.samplespringapp.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RecordsRepository extends JpaRepository<DemoRecord, UUID> {
}