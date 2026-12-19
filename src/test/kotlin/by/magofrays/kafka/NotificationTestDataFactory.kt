package by.magofrays.kafka

import by.magofrays.dto.NotificationDto
import java.time.Instant
import java.util.UUID

object NotificationTestDataFactory {
    fun familyNotification() = NotificationDto(
        from = "FamilyService",
        recipient = UUID.randomUUID(),
        message = "Семья Тестовая:\nПользователь вышел из семьи",
        createdAt = Instant.parse("2026-04-15T10:20:30.123456Z")
    )
}
