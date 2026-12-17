
package com.instantpay.app.payments.transfer.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.instantpay.app.payments.transfer.models.Transfer;

public interface TransferRepository extends JpaRepository<Transfer, UUID> {

    boolean existsByIdempotencyKey(UUID idempotencyKey);

    @Query("""
        SELECT t FROM Transfer t
        WHERE t.id = :transferId
        AND (
            t.senderWallet.userId = :userId
            OR t.receiverWallet.userId = :userId
        )
    """)
    Optional<Transfer> findByIdAndUserId(
        @Param("transferId") UUID transferId,
        @Param("userId") UUID userId
    );

    @Query("""
        SELECT t FROM Transfer t
        WHERE t.senderWallet.userId = :userId
        OR t.receiverWallet.userId = :userId
        ORDER BY t.startedAt DESC
    """)
    List<Transfer> findAllByUserId(@Param("userId") UUID userId);
}
