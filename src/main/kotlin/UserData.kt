package example.com

sealed class User(
    val id: Int,
    val first: String,
    val second: String,
    val email: String,
    val password: String,
    val course: String
) {
    abstract val type: String
}

class Student(
    id: Int, first: String, second: String,
    email: String, password: String, course: String
) : User(id, first, second, email, password, course) {
    override val type = "STUDENT"
    // later: val assignments, val timetable
}

class Staff(
    id: Int, first: String, second: String,
    email: String, password: String, course: String
) : User(id, first, second, email, password, course) {
    override val type = "STAFF"
    // later: val timetable
}

object UserStore {

    val users = mutableListOf<User>()

    init {
        val file = UserStore::class.java.getResourceAsStream("/users.csv")
        val lines = file!!.bufferedReader().readLines()

        for (i in 1 until lines.size) {
            val line = lines[i]
            if (line.isBlank()) continue

            val parts = line.split(",")

            val id = parts[0].toInt() // UserID
            val first = parts[1] // Firstname
            val second = parts[2] // Secondname
            val email = parts[4] // Email
            val password = parts[5] // Passowrd
            val course = parts[6] // Course
            val type = parts[7] // Type of Account

            if (type == "STUDENT") {
                users.add(Student(id, first, second, email, password, course))
            } else if (type == "STAFF") {
                users.add(Staff(id, first, second, email, password, course))
            } else {
                println("Unknown user type '$type' on line ${i + 1} of users.csv")
            }
        }
    }

    // Look for a user matching the details typed into the login form
    fun find(email: String, password: String, type: String): User? {
        for (user in users) {
            if (user.email == email && user.password == password && user.type == type) {
                return user// found a match, so stop and give it back
            }
        }
        return null// no match found
    }
}