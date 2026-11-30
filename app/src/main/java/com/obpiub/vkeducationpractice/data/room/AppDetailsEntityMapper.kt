package com.obpiub.vkeducationpractice.data.room

import com.obpiub.vkeducationpractice.domain.App

internal fun AppDetailsEntity.toDomain(): App = App(
    id = id,
    name = name,
    developer = developer,
    category = category,
    ageRating = ageRating,
    size = size,
    iconUrl = iconUrl,
    screenshotUrlList = screenshotUrlList,
    description = description,
    isInWishlist = isInWishlist,
)

internal fun App.toEntity(): AppDetailsEntity = AppDetailsEntity(
    id = id,
    name = name,
    developer = developer,
    category = category,
    ageRating = ageRating,
    size = size,
    iconUrl = iconUrl,
    screenshotUrlList = screenshotUrlList,
    description = description,
    isInWishlist = isInWishlist,
)
