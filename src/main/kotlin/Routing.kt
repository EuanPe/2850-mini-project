package example.com

import io.ktor.server.application.*
import io.ktor.server.http.content.staticResources
import io.ktor.server.pebble.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.sessions.*

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondRedirect("/login")
        }

        get("/login") {
            call.respondTemplate("login.peb", emptyMap<String, Any>())
        }

        post("/login") {
            // Read what was typed into the form
            val form = call.receiveParameters()
            val email = form["email"] ?: ""
            val password = form["password"] ?: ""
            val type = form["type"] ?: ""

            // Look for a matching user
            val user = UserStore.find(email, password, type)

            if (user == null) {
                // No match: show the form again with an error
                call.respondTemplate("login.peb", mapOf("error" to "Incorrect details"))
            } else {
                // Match: remember who they are, then go to the home page
                call.sessions.set(UserSession(user.id, user.first, user.type))
                call.respondRedirect("/home")
            }
        }

        get("/home") {
            val session = call.sessions.get<UserSession>()
            if (session == null) {
                call.respondRedirect("/login")
            } else if (session.type == "STUDENT") {
                call.respondTemplate("home-student.peb", mapOf("name" to session.name))
            } else {
                call.respondTemplate("home-staff.peb", mapOf("name" to session.name))
            }
        }
        get("/logout") {
            call.sessions.clear<UserSession>()
            call.respondRedirect("/login")
        }

        staticResources("/static", "static")
    }
}