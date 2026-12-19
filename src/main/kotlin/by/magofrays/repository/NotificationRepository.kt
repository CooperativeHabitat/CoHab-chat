package by.magofrays.repository

import by.magofrays.entity.Notification
import org.springframework.data.domain.Pageable
import org.springframework.data.r2dbc.repository.Modifying
import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.r2dbc.repository.R2dbcRepository
import org.springframework.stereotype.Repository
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.time.Instant
import java.util.*

@Repository
interface NotificationRepository : R2dbcRepository<Notification, UUID> {

    @Modifying
    @Query("""
        INSERT INTO notifications (id, sender, recipient, message, created_at)
        VALUES (:id, :sender, :recipient, :message, :createdAt)
        ON CONFLICT (id, created_at) DO NOTHING
    """)
    fun insertIfAbsent(
        id: UUID,
        sender: String,
        recipient: UUID,
        message: String,
        createdAt: Instant
    ): Mono<Int>

    fun findByRecipientAndCreatedAtBetween(
        recipient: UUID,
        startDate: Instant?,
        endDate: Instant?,
        pageable: Pageable
    ): Flux<Notification>

    fun countByRecipientAndCreatedAtBetween(
        recipient: UUID,
        startDate: Instant?,
        endDate: Instant?
    ): Mono<Long>
}