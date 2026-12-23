package com.rticpz.server

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.sql.DriverManager

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    embeddedServer(Netty, port = port) {
        routing {
            get("/health/live") {
                call.respond(mapOf("service" to "rticpz-api", "status" to "alive"))
            }
            get("/health/ready") {
                val jdbcUrl = System.getenv("JDBC_URL")
                val dbUser = System.getenv("DB_USER")
                val dbPassword = System.getenv("DB_PASSWORD")
                if (jdbcUrl.isNullOrBlank() || dbUser.isNullOrBlank() || dbPassword == null) {
                    call.respond(io.ktor.http.HttpStatusCode.ServiceUnavailable,
                        mapOf("service" to "rticpz-api", "status" to "not_configured"))
                    return@get
                }
                try {
                    DriverManager.getConnection(jdbcUrl, dbUser, dbPassword).use { connection ->
                        connection.createStatement().use { statement ->
                            statement.executeQuery("SELECT 1").use { result ->
                                if (result.next()) {
                                    call.respond(mapOf("service" to "rticpz-api", "status" to "ready", "database" to "connected"))
                                } else {
                                    call.respond(io.ktor.http.HttpStatusCode.ServiceUnavailable,
                                        mapOf("service" to "rticpz-api", "status" to "database_unavailable"))
                                }
                            }
                        }
                    }
                } catch (_: Exception) {
                    call.respond(io.ktor.http.HttpStatusCode.ServiceUnavailable,
                        mapOf("service" to "rticpz-api", "status" to "database_unavailable"))
                }
            }
        }
    }.start(wait = true)
}
