package com.xu.kiko.server.pair;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PairInviteRepository extends JpaRepository<PairInviteEntity, UUID> {
    List<PairInviteEntity> findByReceiverIdAndStatusOrderByCreatedAtDesc(UUID receiverId, PairInviteStatus status);

    List<PairInviteEntity> findBySenderIdAndStatusOrderByCreatedAtDesc(UUID senderId, PairInviteStatus status);

    long countByReceiverIdAndStatus(UUID receiverId, PairInviteStatus status);

    long countBySenderIdAndStatus(UUID senderId, PairInviteStatus status);

    @Query("""
            select invite from PairInviteEntity invite
            where invite.status = com.xu.kiko.server.pair.PairInviteStatus.PENDING
              and ((invite.senderId = :userA and invite.receiverId = :userB)
                or (invite.senderId = :userB and invite.receiverId = :userA))
            order by invite.createdAt desc
            """)
    List<PairInviteEntity> findPendingBetween(@Param("userA") UUID userA, @Param("userB") UUID userB);

    @Modifying
    @Query("""
            update PairInviteEntity invite
            set invite.status = com.xu.kiko.server.pair.PairInviteStatus.CANCELLED,
                invite.respondedAt = :respondedAt
            where invite.status = com.xu.kiko.server.pair.PairInviteStatus.PENDING
              and invite.id <> :acceptedInviteId
              and ((invite.senderId = :userA and invite.receiverId = :userB)
                or (invite.senderId = :userB and invite.receiverId = :userA))
            """)
    void cancelOtherPendingBetween(
            @Param("acceptedInviteId") UUID acceptedInviteId,
            @Param("userA") UUID userA,
            @Param("userB") UUID userB,
            @Param("respondedAt") java.time.Instant respondedAt
    );
}