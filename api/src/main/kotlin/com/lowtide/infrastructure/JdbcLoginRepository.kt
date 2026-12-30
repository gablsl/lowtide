package com.lowtide.infrastructure

import com.lowtide.domain.LoginRepository
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

/** Spring Session creates and reads the logins. Here we only end them all, which is simple because there is one owner. */
@Repository
class JdbcLoginRepository(private val jdbc: JdbcClient) : LoginRepository {

    override fun endAll() {
        jdbc.sql("delete from spring_session").update()
    }
}
