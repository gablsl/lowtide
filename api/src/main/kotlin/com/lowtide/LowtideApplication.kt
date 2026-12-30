package com.lowtide

import com.lowtide.infrastructure.COMMAND_PROFILE
import org.springframework.boot.SpringApplication
import org.springframework.boot.WebApplicationType
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.builder.SpringApplicationBuilder
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import org.springframework.scheduling.annotation.EnableScheduling
import java.time.Clock
import kotlin.system.exitProcess

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableScheduling
class LowtideApplication {

    @Bean
    fun clock(): Clock = Clock.systemUTC()
}

fun main(args: Array<String>) {
    if ("reset-password" in args) resetPassword() else runApplication<LowtideApplication>(*args)
}

private fun resetPassword() {
    val context = SpringApplicationBuilder(LowtideApplication::class.java)
        .web(WebApplicationType.NONE)
        .profiles(COMMAND_PROFILE)
        .properties("logging.level.root=warn", "spring.main.banner-mode=off")
        .run()
    exitProcess(SpringApplication.exit(context))
}
