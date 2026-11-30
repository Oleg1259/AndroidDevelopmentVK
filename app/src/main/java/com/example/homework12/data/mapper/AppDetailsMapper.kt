package com.example.homework12.data.mapper

import com.example.homework12.data.local.entity.AppDetailsEntity
import com.example.homework12.domain.model.AppDetails

class AppDetailsMapper {

    fun toDomain(entity:AppDetailsEntity): AppDetails {
        return AppDetails(
            id = entity.id,
            name = entity.name,
            developer = entity.developer,
            description = entity.description,
            iconUrl = entity.iconUrl,
            isInWishlist = entity.isInWishlist
        )
    }

    fun toEntity(domain: AppDetails): AppDetailsEntity {
        return AppDetailsEntity(
            id = domain.id,
            name = domain.name,
            developer = domain.developer,
            description = domain.description,
            iconUrl = domain.iconUrl,
            isInWishlist = domain.isInWishlist
        )
    }
}