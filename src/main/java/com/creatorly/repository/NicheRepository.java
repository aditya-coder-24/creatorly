package com.creatorly.repository;

import com.creatorly.entity.Niche;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface NicheRepository extends JpaRepository<Niche, Long> {
    Optional<Niche> findByNicheNameIgnoreCase(String nicheName);
}
