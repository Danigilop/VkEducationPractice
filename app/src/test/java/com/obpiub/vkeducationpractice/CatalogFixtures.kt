package com.obpiub.vkeducationpractice

import com.obpiub.vkeducationpractice.data.AppDetailsDto
import com.obpiub.vkeducationpractice.data.CatalogAppDto
import com.obpiub.vkeducationpractice.domain.App
import com.obpiub.vkeducationpractice.domain.CatalogApp

internal val detailsDto = AppDetailsDto(
    name = "Maps",
    developer = "Example Studio",
    category = "navigation",
    id = "example.maps",
    ageRating = 12,
    size = 14.75,
    iconUrl = "https://example.test/icon.png",
    screenshotUrlList = listOf("https://example.test/one.png", "https://example.test/two.png"),
    description = "Offline maps",
)

internal val appDetails = App(
    name = "Maps",
    developer = "Example Studio",
    category = "navigation",
    id = "example.maps",
    ageRating = 12,
    size = 14.75,
    iconUrl = "https://example.test/icon.png",
    screenshotUrlList = listOf("https://example.test/one.png", "https://example.test/two.png"),
    description = "Offline maps",
)

internal val catalogDto = CatalogAppDto(
    id = "example.maps",
    name = "Maps",
    description = "Offline maps",
    category = "navigation",
    iconUrl = "https://example.test/icon.png",
)

internal val catalogApp = CatalogApp(
    id = "example.maps",
    name = "Maps",
    description = "Offline maps",
    category = "navigation",
    iconUrl = "https://example.test/icon.png",
)
