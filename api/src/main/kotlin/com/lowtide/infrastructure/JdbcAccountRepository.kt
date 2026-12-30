package com.lowtide.infrastructure

import com.lowtide.domain.Account
import com.lowtide.domain.AccountRepository
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import kotlin.jvm.optionals.getOrNull

@Repository
class JdbcAccountRepository(private val jdbc: JdbcClient) : AccountRepository {

    override fun find(): Account? =
        jdbc.sql("select email, password_hash from account")
            .query { row: ResultSet, _: Int -> Account(row.getString("email"), row.getString("password_hash")) }
            .optional()
            .getOrNull()

    override fun create(email: String, passwordHash: String): Boolean =
        jdbc.sql("insert into account (email, password_hash) values (:email, :hash) on conflict do nothing")
            .param("email", email)
            .param("hash", passwordHash)
            .update() == 1

    override fun changePassword(passwordHash: String) {
        jdbc.sql("update account set password_hash = :hash").param("hash", passwordHash).update()
    }
}
