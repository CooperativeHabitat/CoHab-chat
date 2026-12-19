package by.magofrays.mapper

import by.magofrays.dto.NotificationDto
import by.magofrays.entity.Notification
import org.mapstruct.Mapper
import org.mapstruct.Mapping


@Mapper(componentModel = "spring")
abstract class NotificationMapper {
    @Mapping(target = "from", source = "sender")
    abstract fun toDto(notification: Notification) : NotificationDto
}