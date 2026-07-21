package com.xu.kiko.server.pair;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PairRepository extends JpaRepository<PairEntity, UUID> {
    @Query("""
            select pair from PairEntity pair
            where pair.status = com.xu.kiko.server.pair.PairStatus.ACTIVE
              and (pair.userAId = :userId or pair.userBId = :userId)
            """)
    Optional<PairEntity> findActiveByUserId(@Param("userId") UUID userId);

    @Query("""
            select count(pair) > 0 from PairEntity pair
            where pair.status = com.xu.kiko.server.pair.PairStatus.ACTIVE
              and (pair.userAId = :userId or pair.userBId = :userId)
            """)
    boolean existsActiveByUserId(@Param("userId") UUID userId);

    @Query("""
            select pair from PairEntity pair
            where pair.userAId = :userId or pair.userBId = :userId
            order by pair.createdAt asc
            """)
    List<PairEntity> findAllByUserIdOrderByCreatedAtAsc(@Param("userId") UUID userId);
}