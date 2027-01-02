package com.lowtide.web

import com.lowtide.application.ArticleService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/favorites")
class FavoriteController(private val articles: ArticleService) {

    @GetMapping
    fun list(@RequestParam("page", defaultValue = "1") page: Int): FavoritesResponse =
        articles.favorites(page).toResponse()
}
