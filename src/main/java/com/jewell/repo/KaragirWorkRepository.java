package com.jewell.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jewell.entity.KaragirWork;

public interface KaragirWorkRepository extends JpaRepository<KaragirWork, Long>
{
	Optional<KaragirWork> findByOrderId(Long orderId);
}
