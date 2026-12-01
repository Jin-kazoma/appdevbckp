package com.example.classschedulereminderapplication.data

import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom

/** What the Profile screen shows about the logged-in person. */
data class UserProfile(
    val name: String,
    val email: String,
    val studentId: String,
    val school: String,
    val course: String,
    val yearLevel: String,
    val photoPath: String = ""
)

/**
 * Accounts of the app. They are saved on the phone by AppStorage.
 * Passwords are never stored as text: only a salted SHA-256 hash is kept.
 */
object AuthRepository {
    private class Account(
        var salt: String,
        var hash: String,
        var name: String,
        var studentId: String = "",
        var school: String = "",
        var course: String = "",
        var yearLevel: String = "",
        var photoPath: String = ""
    )

    private fun newSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hashOf(salt: String, password: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest((salt + password).toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun newAccount(
        password: String,
        name: String,
        studentId: String = "",
        school: String = "",
        course: String = "",
        yearLevel: String = ""
    ): Account {
        val salt = newSalt()
        return Account(salt, hashOf(salt, password), name, studentId, school, course, yearLevel)
    }

    private val accounts = mutableMapOf<String, Account>()

    init {
        // Demo account for testing - remove before handing in
        accounts[AppStorage.DEMO_EMAIL] = newAccount(
            password = "password123",
            name = "Student",
            studentId = "242014",
            school = "University of Eastern Philippines",
            course = "BS Information Technology",
            yearLevel = "3rd Year"
        )
    }

    /** Name of the person who is logged in right now (empty if nobody). */
    var currentUserName: String = ""
        private set

    /** Email of the person who is logged in right now (empty if nobody). */
    var currentUserEmail: String = ""
        private set

    fun login(email: String, password: String): Boolean {
        val key = email.trim().lowercase()
        val account = accounts[key]
        if (account != null && account.hash == hashOf(account.salt, password)) {
            currentUserName = account.name
            currentUserEmail = key
            AppStorage.onUserChanged(key)
            return true
        }
        return false
    }

    /** Returns false if the email is already registered. */
    fun register(email: String, password: String, fullName: String = ""): Boolean {
        val key = email.trim().lowercase()
        if (accounts.containsKey(key)) return false
        val name = fullName.trim().ifEmpty { key.substringBefore("@") }
        accounts[key] = newAccount(password, name)
        currentUserName = name
        currentUserEmail = key
        AppStorage.onUserChanged(key)
        return true
    }

    fun logout() {
        currentUserName = ""
        currentUserEmail = ""
        AppStorage.onUserChanged("")
    }

    /** True if this is the logged-in person's current password. */
    fun checkPassword(password: String): Boolean {
        val account = accounts[currentUserEmail] ?: return false
        return account.hash == hashOf(account.salt, password)
    }

    /** Saves a new password for the logged-in person. */
    fun changePassword(newPassword: String) {
        val account = accounts[currentUserEmail] ?: return
        account.salt = newSalt()
        account.hash = hashOf(account.salt, newPassword)
    }

    // ---- Forgot password (used in Part 5) ----

    fun hasAccount(email: String): Boolean = accounts.containsKey(email.trim().lowercase())

    /** A random password that is easy to read (no 0/O or 1/l/I). */
    fun newTemporaryPassword(): String {
        val letters = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789"
        val random = SecureRandom()
        return (1..8).map { letters[random.nextInt(letters.length)] }.joinToString("")
    }

    /** Sets a new password for any account (used after the temporary password was emailed). */
    fun setPasswordFor(email: String, newPassword: String): Boolean {
        val account = accounts[email.trim().lowercase()] ?: return false
        account.salt = newSalt()
        account.hash = hashOf(account.salt, newPassword)
        return true
    }

    // ---- Profile ----

    /** The details of the logged-in person (used by the Profile screen). */
    fun currentProfile(): UserProfile {
        val account = accounts[currentUserEmail]
        return UserProfile(
            name = account?.name ?: currentUserName,
            email = currentUserEmail,
            studentId = account?.studentId ?: "",
            school = account?.school ?: "",
            course = account?.course ?: "",
            yearLevel = account?.yearLevel ?: "",
            photoPath = account?.photoPath ?: ""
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

    /** Remembers the profile photo file of the logged-in person (used in Part 4). */
    fun setPhotoPath(path: String) {
        accounts[currentUserEmail]?.photoPath = path
    }

    // ---- Saving and loading (used by AppStorage) ----

    fun exportJson(): String {
        val array = JSONArray()
        accounts.forEach { (email, a) ->
            array.put(
                JSONObject()
                    .put("email", email)
                    .put("salt", a.salt)
                    .put("hash", a.hash)
                    .put("name", a.name)
                    .put("studentId", a.studentId)
                    .put("school", a.school)
                    .put("course", a.course)
                    .put("yearLevel", a.yearLevel)
                    .put("photoPath", a.photoPath)
            )
        }
        return JSONObject()
            .put("current", currentUserEmail)
            .put("accounts", array)
            .toString()
    }

    fun importJson(json: String) {
        val root = JSONObject(json)
        val array = root.getJSONArray("accounts")
        accounts.clear()
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            accounts[o.getString("email")] = Account(
                salt = o.getString("salt"),
                hash = o.getString("hash"),
                name = o.getString("name"),
                studentId = o.optString("studentId", ""),
                school = o.optString("school", ""),
                course = o.optString("course", ""),
                yearLevel = o.optString("yearLevel", ""),
                photoPath = o.optString("photoPath", "")
            )
        }
        val current = root.optString("current", "")
        val account = accounts[current]
        if (account != null) {
            currentUserEmail = current
            currentUserName = account.name
        }
    }
}