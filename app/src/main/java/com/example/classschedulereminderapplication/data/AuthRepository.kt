package com.example.classschedulereminderapplication.data

/** What the Profile screen shows about the logged-in person. */
data class UserProfile(
    val name: String,
    val email: String,
    val studentId: String,
    val school: String,
    val course: String,
    val yearLevel: String
)

/**
 * Temporary in-memory accounts so we can test the app.
 * Accounts disappear when the app closes. Later we will replace this with
 * saved accounts (and proper password handling).
 */
object AuthRepository {
    private class Account(
        var password: String,
        var name: String,
        var studentId: String = "",
        var school: String = "",
        var course: String = "",
        var yearLevel: String = ""
    )

    private val accounts = mutableMapOf(
        // Demo account for testing - remove before handing in
        "student@uni.edu" to Account(
            password = "password123",
            name = "Student",
            studentId = "242014",
            school = "University of Eastern Philippines",
            course = "BS Information Technology",
            yearLevel = "3rd Year"
        )
    )

    /** Name of the person who is logged in right now (empty if nobody). */
    var currentUserName: String = ""
        private set

    /** Email of the person who is logged in right now (empty if nobody). */
    var currentUserEmail: String = ""
        private set

    fun login(email: String, password: String): Boolean {
        val key = email.trim().lowercase()
        val account = accounts[key]
        if (account != null && account.password == password) {
            currentUserName = account.name
            currentUserEmail = key
            return true
        }
        return false
    }

    /** Returns false if the email is already registered. */
    fun register(email: String, password: String, fullName: String = ""): Boolean {
        val key = email.trim().lowercase()
        if (accounts.containsKey(key)) return false
        val name = fullName.trim().ifEmpty { key.substringBefore("@") }
        accounts[key] = Account(password, name)
        currentUserName = name
        currentUserEmail = key
        return true
    }

    fun logout() {
        currentUserName = ""
        currentUserEmail = ""
    }

    /** True if this is the logged-in person's current password. */
    fun checkPassword(password: String): Boolean =
        accounts[currentUserEmail]?.password == password

    /** Saves a new password for the logged-in person. */
    fun changePassword(newPassword: String) {
        accounts[currentUserEmail]?.password = newPassword
    }

    /** The details of the logged-in person (used by the Profile screen). */
    fun currentProfile(): UserProfile {
        val account = accounts[currentUserEmail]
        return UserProfile(
            name = account?.name ?: currentUserName,
            email = currentUserEmail,
            studentId = account?.studentId ?: "",
            school = account?.school ?: "",
            course = account?.course ?: "",
            yearLevel = account?.yearLevel ?: ""
        )
    }

    /** Saves new profile details (used by the Edit Profile screen). */
    fun updateProfile(
        name: String,
        studentId: String,
        school: String,
        course: String,
        yearLevel: String
    ) {
        val account = accounts[currentUserEmail] ?: return
        account.name = name.trim()
        account.studentId = studentId.trim()
        account.school = school.trim()
        account.course = course.trim()
        account.yearLevel = yearLevel.trim()
        currentUserName = account.name
    }
}