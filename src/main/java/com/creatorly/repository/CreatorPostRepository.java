package com.creatorly.repository;

import com.creatorly.entity.CreatorPost;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CreatorPostRepository extends JpaRepository<CreatorPost, Long> {
    List<CreatorPost> findAllByOrderByCreatedAtDesc();
}
