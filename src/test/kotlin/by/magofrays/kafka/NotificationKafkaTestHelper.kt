package by.magofrays.kafka

import by.magofrays.dto.NotificationDto
import by.magofrays.service.NotificationService
import kotlinx.coroutines.runBlocking
import org.apache.kafka.clients.admin.Admin
import org.apache.kafka.clients.admin.AdminClientConfig
import org.apache.kafka.clients.consumer.OffsetAndMetadata
import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerConfig
import org.apache.kafka.clients.producer.ProducerRecord
import org.apache.kafka.clients.producer.RecordMetadata
import org.apache.kafka.common.TopicPartition
import org.apache.kafka.common.header.internals.RecordHeaders
import org.apache.kafka.common.serialization.ByteArraySerializer
import org.apache.kafka.common.serialization.StringSerializer
import org.awaitility.Awaitility.await
import org.springframework.data.domain.PageRequest
import org.springframework.kafka.config.KafkaListenerEndpointRegistry
import org.springframework.kafka.support.serializer.JacksonJsonSerializer
import java.time.Duration
import java.util.concurrent.TimeUnit.SECONDS

class NotificationKafkaTestHelper(
    private val bootstrapServers: String,
    private val registry: KafkaListenerEndpointRegistry,
    private val notifications: NotificationService
) {
    fun subscribeTo(notification: NotificationDto) = notifications.connectNotifications(notification.recipient)
        .next().timeout(Duration.ofSeconds(15)).toFuture()

    fun publish(notification: NotificationDto): RecordMetadata {
        val headers = RecordHeaders()
        val payload = JacksonJsonSerializer<NotificationDto>().use {
            requireNotNull(it.serialize(TOPIC, headers, notification))
        }
        headers.remove("__TypeId__")
        headers.add("__TypeId__", "by.magofrays.dto.response.NotificationMessage".toByteArray())
        return publish(payload, headers)
    }

    fun publishMalformedRecord() = publish("{\"recipient\":\"not-a-uuid\"}".toByteArray(), RecordHeaders())

    private fun publish(payload: ByteArray, headers: RecordHeaders): RecordMetadata {
        val properties = mapOf(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG to bootstrapServers)
        return KafkaProducer(properties, StringSerializer(), ByteArraySerializer()).use { producer ->
            producer.send(ProducerRecord(TOPIC, 0, "leave-family", payload, headers)).get(10, SECONDS)
        }
    }

    fun historyFor(notification: NotificationDto): List<NotificationDto> = runBlocking {
        notifications.findAllNotificationByMember(
            notification.recipient,
            notification.createdAt.minusSeconds(1),
            notification.createdAt.plusSeconds(1),
            PageRequest.of(0, 10)
        ).content
    }

    fun awaitCommit(record: RecordMetadata) {
        val partition = TopicPartition(record.topic(), record.partition())
        admin().use { admin ->
            await().atMost(Duration.ofSeconds(15)).until {
                val offsets = admin.listConsumerGroupOffsets(GROUP).partitionsToOffsetAndMetadata()
                (offsets.get(5, SECONDS)[partition]?.offset() ?: -1) > record.offset()
            }
        }
    }

    fun replay(record: RecordMetadata) {
        val partition = TopicPartition(record.topic(), record.partition())
        val consumer = requireNotNull(registry.getListenerContainer("notifications"))
        consumer.stop()
        try {
            admin().use { admin ->
                admin.alterConsumerGroupOffsets(GROUP, mapOf(partition to OffsetAndMetadata(record.offset())))
                    .all().get(10, SECONDS)
            }
        } finally {
            consumer.start()
        }
        awaitCommit(record)
    }

    private fun admin() = Admin.create(mapOf(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG to bootstrapServers))

    private companion object {
        const val TOPIC = "notification"
        const val GROUP = "cohab.chat"
    }
}
