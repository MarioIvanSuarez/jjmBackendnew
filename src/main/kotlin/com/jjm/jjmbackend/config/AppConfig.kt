package com.jjm.jjmbackend.config

import io.github.cdimascio.dotenv.dotenv

object AppConfig {

    private val dotenv = dotenv {
        ignoreIfMissing = true
    }

    private fun get(name: String): String {
        return System.getenv(name)
            ?: dotenv[name]
            ?: throw IllegalStateException("La variable '$name' no está definida.")
    }

    val jdbcUrl: String by lazy {
        val databaseUrl = System.getenv("DATABASE_URL")
            ?: System.getenv("DATABASE_PUBLIC_URL")
        if (databaseUrl != null) {
            val uri = java.net.URI(databaseUrl)
            val userInfo = uri.userInfo?.split(":")
            if (userInfo != null && userInfo.size == 2) {
                System.setProperty("dbUser", userInfo[0])
                System.setProperty("dbPassword", userInfo[1])
            }
            val port = if (uri.port > 0) ":${uri.port}" else ""
            "jdbc:postgresql://${uri.host}$port${uri.path}"
        } else {
            val host = get("PGHOST")
            val port = get("PGPORT")
            val db = get("PGDATABASE")
            "jdbc:postgresql://$host:$port/$db"
        }
    }

    val dbUser: String by lazy {
        System.getProperty("dbUser") ?: get("PGUSER")
    }

    val dbPassword: String by lazy {
        System.getProperty("dbPassword") ?: get("PGPASSWORD")
    }
}