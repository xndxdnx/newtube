package com.newtube.domain.model

data class Account (
    val name: String,
    val login : String,
    val passwordHash: String,
    val salt: String,
    val avatarPath: String = ""
)