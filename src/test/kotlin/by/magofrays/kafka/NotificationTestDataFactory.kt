package by.magofrays.kafka

import by.magofrays.dto.NotificationDto
import java.time.Instant
import java.util.UUID

object NotificationTestDataFactory {
    fun familyNotification() = NotificationDto(
        from = "FamilyService",
        recipient = UUID.randomUUID(),
        message = "Семья Проверка сериализации CoHab:\nСемья была создана",
        createdAt = Instant.parse("2026-04-15T10:20:30.123456Z")
    )

    fun familyNotificationPayload(recipient: UUID): ByteArray = """
        {
          "message": "Семья Проверка сериализации CoHab:\nСемья была создана",
          "from": "FamilyService",
          "recipient": "$recipient",
          "createdAt": "2026-04-15T10:20:30.123456000Z"
        }
    """.trimIndent().toByteArray(Charsets.UTF_8)
}
