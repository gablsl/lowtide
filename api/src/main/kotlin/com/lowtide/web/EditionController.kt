package com.lowtide.web

import com.lowtide.application.EditionService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/edition")
class EditionController(private val editions: EditionService) {

    @GetMapping
    fun today() = EditionResponse(editions.today().map { it.toResponse() })
}
