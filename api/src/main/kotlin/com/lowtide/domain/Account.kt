package com.lowtide.domain

/** The owner of this Lowtide. There is only one. */
data class Account(val email: String, val passwordHash: String)
