package com.edutarget.repository;

import com.edutarget.entity.SeqGeneratorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeqGeneratorRepository extends JpaRepository<SeqGeneratorEntity, String> {
}
