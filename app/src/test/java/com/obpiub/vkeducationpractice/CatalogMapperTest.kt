package com.obpiub.vkeducationpractice

import com.obpiub.vkeducationpractice.data.AppMapper
import com.obpiub.vkeducationpractice.data.CatalogAppMapper
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogMapperTest {
    private val detailsMapper = AppMapper()
    private val catalogMapper = CatalogAppMapper()

    @Test
    fun detailsDtoMapsEveryDomainField() {
        assertEquals(appDetails, detailsMapper.toDomain(detailsDto))
    }

    @Test
    fun detailsDomainMapsEveryDtoField() {
        assertEquals(detailsDto, detailsMapper.toDto(appDetails))
    }

    @Test
    fun detailsDtoWithNoScreenshotsAndZeroAgeKeepsThoseValues() {
        val dto = detailsDto.copy(screenshotUrlList = emptyList(), ageRating = 0)
        val expected = appDetails.copy(screenshotUrlList = emptyList(), ageRating = 0)
        assertEquals(expected, detailsMapper.toDomain(dto))
    }

    @Test
    fun detailsDomainWithEmptyDescriptionKeepsItInDto() {
        assertEquals(detailsDto.copy(description = ""), detailsMapper.toDto(appDetails.copy(description = "")))
    }

    @Test
    fun catalogDtoMapsEveryDomainField() {
        assertEquals(catalogApp, catalogMapper.toDomain(catalogDto))
    }

    @Test
    fun catalogDomainMapsEveryDtoField() {
        assertEquals(catalogDto, catalogMapper.toDto(catalogApp))
    }
}
