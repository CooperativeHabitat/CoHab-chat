package by.magofrays.kafka

import by.magofrays.kafka.NotificationTestDataFactory.familyNotification
import by.magofrays.service.NotificationService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.kafka.config.KafkaListenerEndpointRegistry
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.kafka.KafkaContainer
import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName
import java.util.concurrent.TimeUnit.SECONDS

@Testcontainers
@SpringBootTest(
    classes = [NotificationKafkaTestConfiguration::class],
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
class NotificationKafkaIntegrationTest @Autowired constructor(
    registry: KafkaListenerEndpointRegistry,
    notifications: NotificationService
) {
    private val kafka = NotificationKafkaTestHelper(broker.bootstrapServers, registry, notifications)

    @Test
    fun shouldPersistNotificationBeforeDeliveringItToTheRecipient() {
        val notification = familyNotification()
        val delivery = kafka.subscribeTo(notification)

        val record = kafka.publish(notification)
        val delivered = delivery.get(15, SECONDS)

        assertThat(delivered).isEqualTo(notification)
        assertThat(kafka.historyFor(notification)).containsExactly(notification)
        kafka.awaitCommit(record)
    }

    @Test
    fun shouldKeepOneHistoryEntryWhenKafkaRedeliversARecord() {
        val notification = familyNotification()
        val record = kafka.publish(notification)
        kafka.awaitCommit(record)

        kafka.replay(record)

        assertThat(kafka.historyFor(notification)).containsExactly(notification)
    }

    @Test
    fun shouldContinueReadingAfterAnInvalidKafkaRecord() {
        val notification = familyNotification()
        kafka.publishMalformedRecord()

        val record = kafka.publish(notification)
        kafka.awaitCommit(record)

        assertThat(kafka.historyFor(notification)).containsExactly(notification)
    }

    companion object {
        @Container
        @JvmField
        val broker = KafkaContainer("apache/kafka:4.0.2")

        @Container
        @JvmField
        val database = PostgreSQLContainer(
            DockerImageName.parse("timescale/timescaledb:2.26.0-pg16").asCompatibleSubstituteFor("postgres")
        )

        @JvmStatic
        @DynamicPropertySource
        fun configure(registry: DynamicPropertyRegistry) {
            registry.add("spring.kafka.bootstrap-servers", broker::getBootstrapServers)
            registry.add("spring.liquibase.url", database::getJdbcUrl)
            registry.add("spring.liquibase.user", database::getUsername)
            registry.add("spring.liquibase.password", database::getPassword)
            registry.add("spring.r2dbc.url") {
                "r2dbc:postgresql://${database.host}:${database.firstMappedPort}/${database.databaseName}"
            }
            registry.add("spring.r2dbc.username", database::getUsername)
            registry.add("spring.r2dbc.password", database::getPassword)
        }
    }
}
