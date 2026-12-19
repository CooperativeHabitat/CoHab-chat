package by.magofrays.kafka

import by.magofrays.configuration.KafkaConfig
import by.magofrays.mapper.NotificationMapperImpl
import by.magofrays.repository.NotificationRepository
import by.magofrays.service.NotificationKafkaListener
import by.magofrays.service.NotificationService
import org.springframework.boot.SpringBootConfiguration
import org.springframework.boot.autoconfigure.ImportAutoConfiguration
import org.springframework.boot.data.r2dbc.autoconfigure.DataR2dbcAutoConfiguration
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration
import org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration
import org.springframework.boot.liquibase.autoconfigure.LiquibaseAutoConfiguration
import org.springframework.boot.r2dbc.autoconfigure.R2dbcAutoConfiguration
import org.springframework.context.annotation.Import
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories

@SpringBootConfiguration
@ImportAutoConfiguration(
    JacksonAutoConfiguration::class,
    KafkaAutoConfiguration::class,
    R2dbcAutoConfiguration::class,
    DataR2dbcAutoConfiguration::class,
    LiquibaseAutoConfiguration::class
)
@EnableR2dbcRepositories(basePackageClasses = [NotificationRepository::class])
@Import(KafkaConfig::class, NotificationMapperImpl::class, NotificationKafkaListener::class, NotificationService::class)
class NotificationKafkaTestConfiguration
