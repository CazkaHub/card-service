package com.cazka.card.card.infrastructure.persistence;

import com.cazka.card.card.domain.model.CardStatus;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataCardRepository extends JpaRepository<CardJpaEntity, UUID> {

    boolean existsByUidHash(String uidHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CardJpaEntity c WHERE c.uidHash = :uidHash")
    Optional<CardJpaEntity> findByUidHashForUpdate(@Param("uidHash") String uidHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CardJpaEntity c WHERE c.id = :id")
    Optional<CardJpaEntity> findByIdForUpdate(@Param("id") UUID id);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(
            "UPDATE CardJpaEntity c SET c.lastTapAt = :lastTapAt, c.updatedAt = :updatedAt "
                    + "WHERE c.id = :cardId")
    int updateLastTapAt(
            @Param("cardId") UUID cardId,
            @Param("lastTapAt") Instant lastTapAt,
            @Param("updatedAt") Instant updatedAt);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(
            "UPDATE CardJpaEntity c SET c.balanceRp = :newBalanceRp, c.updatedAt = :updatedAt "
                    + "WHERE c.id = :cardId")
    int updateBalance(
            @Param("cardId") UUID cardId,
            @Param("newBalanceRp") long newBalanceRp,
            @Param("updatedAt") Instant updatedAt);

    @Query("SELECT c FROM CardJpaEntity c ORDER BY c.createdAt DESC")
    Page<CardJpaEntity> findAllOrdered(Pageable pageable);

    @Query("SELECT c FROM CardJpaEntity c WHERE c.status = :status ORDER BY c.createdAt DESC")
    Page<CardJpaEntity> findByStatusOrdered(@Param("status") CardStatus status, Pageable pageable);
}
