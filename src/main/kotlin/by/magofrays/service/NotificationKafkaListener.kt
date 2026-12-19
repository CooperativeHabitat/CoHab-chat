package by.magofrays.service

import by.magofrays.dto.NotificationDto
import by.magofrays.repository.NotificationRepository
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Service
import reactor.core.publisher.Mono
import java.util.UUID

@Service
class NotificationKafkaListener(
    private val notificationRepository: NotificationRepository,
    private val notificationService: NotificationService
) {
    @KafkaListener(id = "notifications", idIsGroup = false, topics = ["\${kafka.topics.notification}"])
    fun consume(record: ConsumerRecord<String, NotificationDto>): Mono<Void> = Mono.defer {
        val notification = record.value() ?: return@defer Mono.empty()
        val messageId = "${record.topic()}:${record.partition()}:${record.offset()}:${record.timestamp()}"
        notificationRepository.insertIfAbsent(
            UUID.nameUUIDFromBytes(messageId.toByteArray(Charsets.UTF_8)),
            notification.from,
            notification.recipient,
            notification.message,
            notification.createdAt
        ).doOnNext { inserted ->
            if (inserted > 0) notificationService.sendNotification(notification.recipient, notification)
        }.then()
    }
}
