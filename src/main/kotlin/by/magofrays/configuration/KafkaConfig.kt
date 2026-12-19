package by.magofrays.configuration

import org.apache.kafka.clients.admin.NewTopic
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.config.TopicBuilder

@Configuration(proxyBeanMethods = false)
class KafkaConfig {
    @Bean
    fun notificationTopic(@Value("\${kafka.topics.notification}") topic: String): NewTopic =
        TopicBuilder.name(topic).build()
}
