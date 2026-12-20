package com.gasc.college

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

object DateUtil {
    fun todayIst(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        fmt.timeZone = TimeZone.getTimeZone("Asia/Kolkata")
        return fmt.format(Date())
    }

    fun nowIsoUtc(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        fmt.timeZone = TimeZone.getTimeZone("UTC")
        return fmt.format(Date())
    }

    fun formatDateTimeShort(raw: String): String {
        if (raw.isBlank()) return "-"
        return raw.replace("T", " ").take(16)
    }
}

class SessionStore(private val context: Context) {
    private val prefs = context.getSharedPreferences("gasc_college_prefs", Context.MODE_PRIVATE)

    private fun emailKey(prefix: String, email: String): String =
        prefix + "_" + email.trim().lowercase(Locale.US)

    private fun safeFileHash(email: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(email.trim().lowercase(Locale.US).toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(24)
    }

    fun saveSession(session: AuthSession) {
        prefs.edit()
            .putString("access_token", session.accessToken)
            .putString("refresh_token", session.refreshToken)
            .putString("user_id", session.userId)
            .putString("user_email", session.email)
            .putLong("expires_at_ms", session.expiresAtMs)
            .apply()
    }

    fun loadSession(): AuthSession? {
        val access = prefs.getString("access_token", null) ?: return null
        val refresh = prefs.getString("refresh_token", null) ?: ""
        val userId = prefs.getString("user_id", null) ?: return null
        val email = prefs.getString("user_email", null) ?: ""
        val expiresAt = prefs.getLong("expires_at_ms", 0L)
        if (access.isBlank() || userId.isBlank()) return null
        return AuthSession(access, refresh, userId, email, expiresAt)
    }

    fun clearSession() {
        prefs.edit()
            .remove("access_token")
            .remove("refresh_token")
            .remove("user_id")
            .remove("user_email")
            .remove("expires_at_ms")
            .apply()
    }

    fun savePendingFace(email: String, descriptor: List<Double>) {
        val arr = JSONArray()
        descriptor.forEach { arr.put(it) }
        prefs.edit().putString(emailKey("pending_face", email), arr.toString()).apply()
    }

    fun getPendingFace(email: String): List<Double>? {
        val raw = prefs.getString(emailKey("pending_face", email), null) ?: return null
        return try {
            val arr = JSONArray(raw)
            if (arr.length() != 128) return null
            List(128) { i -> arr.getDouble(i) }
        } catch (_: Exception) {
            null
        }
    }

    fun clearPendingFace(email: String) {
        prefs.edit().remove(emailKey("pending_face", email)).apply()
    }

    fun savePendingBlood(email: String, bloodGroup: String) {
        if (bloodGroup.isBlank()) return
        prefs.edit().putString(emailKey("pending_blood", email), bloodGroup.trim()).apply()
    }

    fun getPendingBlood(email: String): String? =
        prefs.getString(emailKey("pending_blood", email), null)?.takeIf { it.isNotBlank() }

    fun clearPendingBlood(email: String) {
        prefs.edit().remove(emailKey("pending_blood", email)).apply()
    }

    fun savePendingPhoto(email: String, photo: PendingPhoto) {
        val file = File(context.filesDir, "pending_photo_${safeFileHash(email)}.bin")
        file.writeBytes(photo.bytes)
        prefs.edit()
            .putString(emailKey("pending_photo_mime", email), photo.mimeType)
            .putString(emailKey("pending_photo_ext", email), photo.ext)
            .apply()
    }

    fun getPendingPhoto(email: String): PendingPhoto? {
        val file = File(context.filesDir, "pending_photo_${safeFileHash(email)}.bin")
        if (!file.exists()) return null
        val mime = prefs.getString(emailKey("pending_photo_mime", email), null) ?: return null
        val ext = prefs.getString(emailKey("pending_photo_ext", email), null) ?: return null
        return PendingPhoto(file.readBytes(), mime, ext)
    }

    fun clearPendingPhoto(email: String) {
        val file = File(context.filesDir, "pending_photo_${safeFileHash(email)}.bin")
        if (file.exists()) file.delete()
        prefs.edit()
            .remove(emailKey("pending_photo_mime", email))
            .remove(emailKey("pending_photo_ext", email))
            .apply()
    }
}

object SupabaseApi {
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    private val baseUrl = SupabaseConfig.SUPABASE_URL.trimEnd('/')
    private val anonKey = SupabaseConfig.SUPABASE_ANON_KEY

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    private fun enc(value: String): String =
        URLEncoder.encode(value, "UTF-8").replace("+", "%20")

    private fun JSONObject.str(key: String): String =
        if (!has(key) || isNull(key)) "" else optString(key, "").trim()

    private fun JSONObject.parseDoubleList(key: String): List<Double>? {
        if (!has(key) || isNull(key)) return null
        val arr = optJSONArray(key) ?: return null
        if (arr.length() != 128) return null
        return List(128) { i -> arr.optDouble(i, 0.0) }
    }

    private fun buildRequest(
        url: String,
        token: String? = null,
        prefer: String? = null
    ): Request.Builder {
        val b = Request.Builder()
            .url(url)
            .header("apikey", anonKey)
            .header("Accept", "application/json")
        if (!token.isNullOrBlank()) {
            b.header("Authorization", "Bearer $token")
        }
        if (!prefer.isNullOrBlank()) {
            b.header("Prefer", prefer)
        }
        return b
    }

    private suspend fun execute(request: Request): Pair<Int, String> = withContext(Dispatchers.IO) {
        client.newCall(request).execute().use { resp ->
            resp.code to (resp.body?.string() ?: "")
        }
    }

    private fun extractError(body: String, fallback: String): String {
        return try {
            val obj = JSONObject(body)
            listOf("msg", "message", "error_description", "error", "details")
                .firstOrNull { !obj.isNull(it) && obj.optString(it).isNotBlank() }
                ?.let { obj.optString(it) }
                ?: fallback
        } catch (_: Exception) {
            body.take(180).ifBlank { fallback }
        }
    }

    private fun parseProfile(obj: JSONObject): Profile = Profile(
        id = obj.str("id"),
        email = obj.str("email"),
        role = obj.str("role"),
        status = obj.str("status"),
        name = obj.str("name"),
        gender = obj.str("gender"),
        mobile = obj.str("mobile"),
        department = obj.str("department"),
        photoPath = obj.str("photo_path"),
        dob = obj.str("dob"),
        rollNumber = obj.str("roll_number"),
        universityRegNo = obj.str("university_reg_no"),
        degree = obj.str("degree"),
        semester = obj.str("semester"),
        academicYear = obj.str("academic_year"),
        admissionYear = obj.str("admission_year"),
        physicallyChallenged = obj.str("physically_challenged"),
        visuallyChallenged = obj.str("visually_challenged"),
        fatherName = obj.str("father_name"),
        motherName = obj.str("mother_name"),
        address = obj.str("address"),
        designation = obj.str("designation"),
        bloodGroup = obj.str("blood_group"),
        faceVerified = obj.optBoolean("face_verified", false),
        faceDescriptor = obj.parseDoubleList("face_descriptor"),
        faceEnrolledAt = obj.str("face_enrolled_at")
    )

    suspend fun readAndValidatePhoto(context: Context, uri: Uri): Result<PendingPhoto> =
        withContext(Dispatchers.IO) {
            runCatching {
                val rawMime = (context.contentResolver.getType(uri) ?: "image/jpeg").lowercase(Locale.US)
                val mime = if (rawMime == "image/jpg") "image/jpeg" else rawMime
                if (mime !in listOf("image/jpeg", "image/png", "image/webp")) {
                    throw IllegalArgumentException("Photo JPG, PNG illa WEBP format-la irukkanum.")
                }
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IllegalArgumentException("Selected photo read panna mudiyala.")
                if (bytes.isEmpty()) throw IllegalArgumentException("Empty photo file.")
                if (bytes.size > 5 * 1024 * 1024) {
                    throw IllegalArgumentException("Photo size 5 MB-kku kuraivaaga irukkanum.")
                }
                val ext = when (mime) {
                    "image/png" -> "png"
                    "image/webp" -> "webp"
                    else -> "jpg"
                }
                PendingPhoto(bytes, mime, ext)
            }
        }

    suspend fun signUp(
        email: String,
        password: String,
        metadata: Map<String, String>
    ): Result<SignUpOutcome> = runCatching {
        val dataObj = JSONObject()
        metadata.forEach { (k, v) -> dataObj.put(k, v) }
        val payload = JSONObject()
            .put("email", email.trim().lowercase(Locale.US))
            .put("password", password)
            .put("data", dataObj)

        val req = buildRequest("$baseUrl/auth/v1/signup")
            .post(payload.toString().toRequestBody(jsonMedia))
            .build()
        val (code, body) = execute(req)
        if (code !in 200..299) {
            throw Exception(extractError(body, "Registration failed (HTTP $code)."))
        }

        val obj = JSONObject(body)
        val userObj = obj.optJSONObject("user") ?: obj
        val identities = userObj.optJSONArray("identities")
        if (identities != null && identities.length() == 0) {
            throw Exception("Indha email already registered! Email inbox check pannunga illa Login pannunga.")
        }

        val userId = userObj.str("id").ifBlank { null }
        val sessionObj = obj.optJSONObject("session")
        val access = obj.str("access_token").ifBlank { sessionObj?.str("access_token") ?: "" }
        val refresh = obj.str("refresh_token").ifBlank { sessionObj?.str("refresh_token") ?: "" }
        val expiresIn = obj.optLong("expires_in", sessionObj?.optLong("expires_in", 3600L) ?: 3600L)
        val session = if (access.isNotBlank() && !userId.isNullOrBlank()) {
            AuthSession(
                accessToken = access,
                refreshToken = refresh,
                userId = userId,
                email = email.trim().lowercase(Locale.US),
                expiresAtMs = System.currentTimeMillis() + expiresIn * 1000L
            )
        } else null

        SignUpOutcome(userId, email.trim().lowercase(Locale.US), session)
    }

    suspend fun signIn(email: String, password: String): Result<AuthSession> = runCatching {
        val cleanEmail = email.trim().lowercase(Locale.US)
        val payload = JSONObject()
            .put("email", cleanEmail)
            .put("password", password)
        val req = buildRequest("$baseUrl/auth/v1/token?grant_type=password")
            .post(payload.toString().toRequestBody(jsonMedia))
            .build()
        val (code, body) = execute(req)
        if (code !in 200..299) {
            throw Exception(extractError(body, "Email illa password thavaru."))
        }
        val obj = JSONObject(body)
        val user = obj.optJSONObject("user") ?: throw Exception("User data missing.")
        val expiresIn = obj.optLong("expires_in", 3600L)
        AuthSession(
            accessToken = obj.str("access_token"),
            refreshToken = obj.str("refresh_token"),
            userId = user.str("id"),
            email = user.str("email").ifBlank { cleanEmail },
            expiresAtMs = System.currentTimeMillis() + expiresIn * 1000L
        )
    }

    suspend fun refreshSession(current: AuthSession): Result<AuthSession> = runCatching {
        if (current.refreshToken.isBlank()) throw Exception("Session expired. Thirumba login pannunga.")
        val payload = JSONObject().put("refresh_token", current.refreshToken)
        val req = buildRequest("$baseUrl/auth/v1/token?grant_type=refresh_token")
            .post(payload.toString().toRequestBody(jsonMedia))
            .build()
        val (code, body) = execute(req)
        if (code !in 200..299) throw Exception("Session expired.")
        val obj = JSONObject(body)
        val user = obj.optJSONObject("user")
        val expiresIn = obj.optLong("expires_in", 3600L)
        AuthSession(
            accessToken = obj.str("access_token"),
            refreshToken = obj.str("refresh_token").ifBlank { current.refreshToken },
            userId = user?.str("id")?.ifBlank { current.userId } ?: current.userId,
            email = user?.str("email")?.ifBlank { current.email } ?: current.email,
            expiresAtMs = System.currentTimeMillis() + expiresIn * 1000L
        )
    }

    suspend fun ensureValidSession(store: SessionStore): AuthSession? {
        val current = store.loadSession() ?: return null
        if (current.expiresAtMs > 0L && System.currentTimeMillis() < current.expiresAtMs - 90_000L) {
            return current
        }
        return refreshSession(current).getOrNull()?.also { store.saveSession(it) }
            ?: run { store.clearSession(); null }
    }

    suspend fun signOut(token: String) {
        runCatching {
            val req = buildRequest("$baseUrl/auth/v1/logout", token)
                .post("{}".toRequestBody(jsonMedia))
                .build()
            execute(req)
        }
    }

    suspend fun syncPendingAfterLogin(
        store: SessionStore,
        session: AuthSession
    ): List<String> {
        val warnings = mutableListOf<String>()
        val email = session.email

        store.getPendingFace(email)?.let { desc ->
            saveMyFaceDescriptor(session.accessToken, session.userId, desc)
                .onSuccess { store.clearPendingFace(email) }
                .onFailure { warnings.add("Face sync: ${it.message}") }
        }

        store.getPendingBlood(email)?.let { blood ->
            updateProfileFields(
                session.accessToken,
                session.userId,
                JSONObject().put("blood_group", blood)
            )
                .onSuccess { store.clearPendingBlood(email) }
                .onFailure { warnings.add("Blood group sync: ${it.message}") }
        }

        store.getPendingPhoto(email)?.let { photo ->
            uploadProfilePhoto(session.accessToken, session.userId, photo)
                .onSuccess { path ->
                    updateProfileFields(
                        session.accessToken,
                        session.userId,
                        JSONObject().put("photo_path", path)
                    )
                        .onSuccess { store.clearPendingPhoto(email) }
                        .onFailure { warnings.add("Photo path sync: ${it.message}") }
                }
                .onFailure { warnings.add("Photo upload: ${it.message}") }
        }

        return warnings
    }

    suspend fun updateProfileFields(
        token: String,
        userId: String,
        fields: JSONObject
    ): Result<Unit> = runCatching {
        val req = buildRequest(
            "$baseUrl/rest/v1/profiles?id=eq.${enc(userId)}",
            token,
            "return=minimal"
        ).patch(fields.toString().toRequestBody(jsonMedia)).build()
        val (code, body) = execute(req)
        if (code !in 200..299) {
            throw Exception(extractError(body, "Profile update failed (HTTP $code)."))
        }
    }

    suspend fun uploadProfilePhoto(
        token: String,
        userId: String,
        photo: PendingPhoto
    ): Result<String> = runCatching {
        val path = "$userId/${System.currentTimeMillis()}.${photo.ext}"
        val req = Request.Builder()
            .url("$baseUrl/storage/v1/object/profile-photos/$path")
            .header("apikey", anonKey)
            .header("Authorization", "Bearer $token")
            .header("x-upsert", "true")
            .header("Content-Type", photo.mimeType)
            .post(photo.bytes.toRequestBody(photo.mimeType.toMediaType()))
            .build()
        val (code, body) = execute(req)
        if (code !in 200..299) {
            throw Exception(extractError(body, "Photo upload failed (HTTP $code)."))
        }
        path
    }

    suspend fun getSignedPhotoUrl(token: String, photoPath: String): String? {
        if (photoPath.isBlank()) return null
        return runCatching {
            val payload = JSONObject().put("expiresIn", 3600)
            val req = buildRequest(
                "$baseUrl/storage/v1/object/sign/profile-photos/$photoPath",
                token
            ).post(payload.toString().toRequestBody(jsonMedia)).build()
            val (code, body) = execute(req)
            if (code !in 200..299) return@runCatching null
            val signed = JSONObject(body).str("signedURL")
            if (signed.isBlank()) return@runCatching null
            when {
                signed.startsWith("http") -> signed
                signed.startsWith("/storage/v1") -> "$baseUrl$signed"
                signed.startsWith("/") -> "$baseUrl/storage/v1$signed"
                else -> "$baseUrl/storage/v1/$signed"
            }
        }.getOrNull()
    }

    suspend fun downloadBitmap(url: String): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder().url(url).get().build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val bytes = resp.body?.bytes() ?: return@use null
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }
        }.getOrNull()
    }

    suspend fun saveMyFaceDescriptor(
        token: String,
        userId: String,
        descriptor: List<Double>
    ): Result<Unit> = runCatching {
        if (descriptor.size != 128) throw IllegalArgumentException("Invalid 128D face descriptor.")
        val arr = JSONArray()
        descriptor.forEach { arr.put(it) }
        val payload = JSONObject().put("p_descriptor", arr)
        val req = buildRequest("$baseUrl/rest/v1/rpc/save_my_face_descriptor", token)
            .post(payload.toString().toRequestBody(jsonMedia))
            .build()
        val (code, body) = execute(req)
        if (code in 200..299) return@runCatching
        if (code == 404) {
            val fallback = JSONObject()
                .put("face_descriptor", arr)
                .put("face_verified", true)
                .put("face_enrolled_at", DateUtil.nowIsoUtc())
            updateProfileFields(token, userId, fallback).getOrThrow()
            return@runCatching
        }
        throw Exception(extractError(body, "Face save failed (HTTP $code)."))
    }

    suspend fun markFaceAttendance(token: String, distance: Double): Result<Unit> = runCatching {
        val payload = JSONObject().put("p_match_distance", distance)
        val req = buildRequest("$baseUrl/rest/v1/rpc/mark_face_attendance", token)
            .post(payload.toString().toRequestBody(jsonMedia))
            .build()
        val (code, body) = execute(req)
        if (code !in 200..299) {
            throw Exception(extractError(body, "Attendance mark panna mudiyala (HTTP $code)."))
        }
    }

    suspend fun fetchProfile(token: String, userId: String): Result<Profile> = runCatching {
        val req = buildRequest(
            "$baseUrl/rest/v1/profiles?select=*&id=eq.${enc(userId)}&limit=1",
            token
        ).get().build()
        val (code, body) = execute(req)
        if (code !in 200..299) {
            throw Exception(extractError(body, "Profile load failed (HTTP $code)."))
        }
        val arr = JSONArray(body)
        if (arr.length() == 0) throw Exception("Profile kidaikkala. Admin-a contact pannunga.")
        parseProfile(arr.getJSONObject(0))
    }

    suspend fun fetchAllProfilesAdmin(token: String): Result<List<Profile>> = runCatching {
        val req = buildRequest(
            "$baseUrl/rest/v1/profiles?select=*&order=created_at.desc&limit=500",
            token
        ).get().build()
        val (code, body) = execute(req)
        if (code !in 200..299) throw Exception(extractError(body, "Users load failed."))
        val arr = JSONArray(body)
        List(arr.length()) { i -> parseProfile(arr.getJSONObject(i)) }
    }

    suspend fun updateProfileStatus(
        token: String,
        userId: String,
        status: String
    ): Result<Unit> = updateProfileFields(token, userId, JSONObject().put("status", status))

    suspend fun fetchNotices(token: String?, limit: Int = 30): Result<List<NoticeItem>> =
        runCatching {
            val req = buildRequest(
                "$baseUrl/rest/v1/notices?select=id,title,body,description,notice_date,is_published&is_published=eq.true&order=notice_date.desc&limit=$limit",
                token
            ).get().build()
            val (code, body) = execute(req)
            if (code !in 200..299) throw Exception(extractError(body, "Notices load failed."))
            val arr = JSONArray(body)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                NoticeItem(
                    id = o.optLong("id", 0L),
                    title = o.str("title"),
                    body = o.str("body").ifBlank { o.str("description") },
                    noticeDate = o.str("notice_date"),
                    isPublished = o.optBoolean("is_published", true)
                )
            }
        }

    suspend fun fetchAllNoticesAdmin(token: String): Result<List<NoticeItem>> = runCatching {
        val req = buildRequest(
            "$baseUrl/rest/v1/notices?select=id,title,body,description,notice_date,is_published&order=created_at.desc&limit=50",
            token
        ).get().build()
        val (code, body) = execute(req)
        if (code !in 200..299) throw Exception(extractError(body, "Notices load failed."))
        val arr = JSONArray(body)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            NoticeItem(
                id = o.optLong("id", 0L),
                title = o.str("title"),
                body = o.str("body").ifBlank { o.str("description") },
                noticeDate = o.str("notice_date"),
                isPublished = o.optBoolean("is_published", true)
            )
        }
    }

    suspend fun publishNotice(
        token: String,
        adminId: String,
        title: String,
        bodyText: String
    ): Result<Unit> = runCatching {
        val payload = JSONObject()
            .put("title", title.trim())
            .put("body", bodyText.trim())
            .put("description", bodyText.trim())
            .put("notice_date", DateUtil.todayIst())
            .put("is_published", true)
            .put("created_by", adminId)
            .put("created_by_role", "admin")
        val req = buildRequest("$baseUrl/rest/v1/notices", token, "return=minimal")
            .post(payload.toString().toRequestBody(jsonMedia))
            .build()
        val (code, body) = execute(req)
        if (code !in 200..299) throw Exception(extractError(body, "Notice publish failed."))
    }

    suspend fun deleteNotice(token: String, id: Long): Result<Unit> = runCatching {
        val req = buildRequest("$baseUrl/rest/v1/notices?id=eq.$id", token, "return=minimal")
            .delete()
            .build()
        val (code, body) = execute(req)
        if (code !in 200..299) throw Exception(extractError(body, "Notice delete failed."))
    }

    suspend fun fetchDepartments(token: String?): Result<List<DepartmentItem>> = runCatching {
        val req = buildRequest(
            "$baseUrl/rest/v1/departments?select=id,department_name,department_code,hod_display_name,overview&order=id.asc",
            token
        ).get().build()
        val (code, body) = execute(req)
        if (code !in 200..299) throw Exception(extractError(body, "Departments load failed."))
        val arr = JSONArray(body)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            DepartmentItem(
                id = o.optLong("id", 0L),
                departmentName = o.str("department_name"),
                departmentCode = o.str("department_code"),
                hodDisplayName = o.str("hod_display_name"),
                overview = o.str("overview")
            )
        }
    }

    suspend fun updateDepartment(
        token: String,
        id: Long,
        hodName: String,
        overview: String
    ): Result<Unit> = runCatching {
        val payload = JSONObject()
            .put("hod_display_name", hodName.trim())
            .put("overview", overview.trim())
            .put("updated_at", DateUtil.nowIsoUtc())
        val req = buildRequest("$baseUrl/rest/v1/departments?id=eq.$id", token, "return=minimal")
            .patch(payload.toString().toRequestBody(jsonMedia))
            .build()
        val (code, body) = execute(req)
        if (code !in 200..299) throw Exception(extractError(body, "Department update failed."))
    }

    suspend fun fetchDepartmentStudentDirectory(token: String): Result<List<StudentDirectoryItem>> =
        runCatching {
            val req = buildRequest(
                "$baseUrl/rest/v1/rpc/get_department_student_directory",
                token
            ).post("{}".toRequestBody(jsonMedia)).build()
            val (code, body) = execute(req)
            if (code !in 200..299) throw Exception(extractError(body, "Directory load failed."))
            val arr = JSONArray(body)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                StudentDirectoryItem(
                    name = o.str("name"),
                    email = o.str("email"),
                    gender = o.str("gender"),
                    rollNumber = o.str("roll_number")
                )
            }
        }

    suspend fun fetchStudentSessionAttendance(
        token: String,
        profileId: String
    ): Result<List<AttendanceRecordRow>> = runCatching {
        val url = "$baseUrl/rest/v1/attendance_records" +
            "?select=id,session_id,student_id,attendance_status,status,marked_at,session:attendance_sessions(session_date)" +
            "&student_id=eq.${enc(profileId)}&deleted_at=is.null&order=marked_at.desc&limit=100"
        val req = buildRequest(url, token).get().build()
        val (code, body) = execute(req)
        if (code !in 200..299) {
            throw Exception(extractError(body, "Session attendance load failed."))
        }
        val arr = JSONArray(body)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val sess = o.optJSONObject("session")
            AttendanceRecordRow(
                id = o.str("id"),
                sessionId = o.str("session_id"),
                studentId = o.str("student_id"),
                sessionDate = sess?.str("session_date") ?: "-",
                status = o.str("attendance_status").ifBlank { o.str("status") },
                markedAt = o.str("marked_at")
            )
        }
    }

    suspend fun fetchStudentFaceAttendance(
        token: String,
        profileId: String
    ): Result<List<FaceAttendanceRow>> = runCatching {
        val idPayload = JSONObject().put("p_profile_id", profileId)
        val idReq = buildRequest("$baseUrl/rest/v1/rpc/get_or_create_student_id", token)
            .post(idPayload.toString().toRequestBody(jsonMedia))
            .build()
        val (idCode, idBody) = execute(idReq)
        if (idCode !in 200..299) {
            throw Exception(extractError(idBody, "Student ID load failed."))
        }
        val cleaned = idBody.trim().trim('"')
        if (cleaned.isBlank() || cleaned == "null") return@runCatching emptyList()

        val url = "$baseUrl/rest/v1/attendance" +
            "?select=attendance_date,attendance_time,status,verification_status,match_distance" +
            "&student_id=eq.${enc(cleaned)}&order=attendance_date.desc&limit=100"
        val req = buildRequest(url, token).get().build()
        val (code, body) = execute(req)
        if (code !in 200..299) {
            throw Exception(extractError(body, "Face attendance load failed."))
        }
        val arr = JSONArray(body)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            FaceAttendanceRow(
                attendanceDate = o.str("attendance_date"),
                attendanceTime = o.str("attendance_time"),
                status = o.str("status"),
                verificationStatus = o.str("verification_status"),
                matchDistance = if (o.isNull("match_distance")) null else o.optDouble("match_distance")
            )
        }
    }

    suspend fun fetchAttendanceSessions(
        token: String,
        dateIst: String,
        departmentFilter: String
    ): Result<List<AttendanceSession>> = runCatching {
        var url = "$baseUrl/rest/v1/attendance_sessions?select=*&session_date=eq.${enc(dateIst)}&order=department.asc"
        if (departmentFilter.isNotBlank()) {
            url += "&department=eq.${enc(departmentFilter)}"
        }
        val req = buildRequest(url, token).get().build()
        val (code, body) = execute(req)
        if (code !in 200..299) throw Exception(extractError(body, "Sessions load failed."))
        val arr = JSONArray(body)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            AttendanceSession(
                id = o.str("id"),
                department = o.str("department"),
                subject = o.str("subject"),
                sessionDate = o.str("session_date"),
                period = o.optInt("period", 0),
                academicYear = o.str("academic_year"),
                semester = o.str("semester")
            )
        }
    }

    suspend fun fetchAttendanceRoster(
        token: String,
        session: AttendanceSession
    ): Result<List<RosterStudentItem>> = runCatching {
        val payload = JSONObject()
            .put("p_department", session.department)
            .put("p_academic_year", session.academicYear)
            .put("p_semester", session.semester)
        val req = buildRequest("$baseUrl/rest/v1/rpc/get_attendance_student_roster", token)
            .post(payload.toString().toRequestBody(jsonMedia))
            .build()
        val (code, body) = execute(req)
        if (code !in 200..299) throw Exception(extractError(body, "Roster load failed."))
        val arr = JSONArray(body)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            RosterStudentItem(
                id = o.str("id"),
                name = o.str("name"),
                rollNumber = o.str("roll_number"),
                department = o.str("department"),
                academicYear = o.str("academic_year"),
                semester = o.str("semester")
            )
        }
    }

    suspend fun fetchSessionRecords(
        token: String,
        sessionId: String
    ): Result<List<AttendanceRecordRow>> = runCatching {
        val url = "$baseUrl/rest/v1/attendance_records" +
            "?select=id,session_id,student_id,attendance_status,status,marked_at" +
            "&session_id=eq.${enc(sessionId)}&deleted_at=is.null"
        val req = buildRequest(url, token).get().build()
        val (code, body) = execute(req)
        if (code !in 200..299) throw Exception(extractError(body, "Records load failed."))
        val arr = JSONArray(body)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            AttendanceRecordRow(
                id = o.str("id"),
                sessionId = o.str("session_id"),
                studentId = o.str("student_id"),
                sessionDate = "",
                status = o.str("attendance_status").ifBlank { o.str("status") },
                markedAt = o.str("marked_at")
            )
        }
    }

    suspend fun upsertAttendanceRecord(
        token: String,
        sessionId: String,
        studentId: String,
        status: String,
        markedBy: String
    ): Result<Unit> = runCatching {
        val payload = JSONObject()
            .put("session_id", sessionId)
            .put("student_id", studentId)
            .put("attendance_status", status)
            .put("status", status)
            .put("marked_by", markedBy)
            .put("marked_at", DateUtil.nowIsoUtc())
            .put("deleted_at", JSONObject.NULL)
            .put("deleted_by", JSONObject.NULL)
            .put("delete_reason", JSONObject.NULL)
        val req = buildRequest(
            "$baseUrl/rest/v1/attendance_records?on_conflict=session_id,student_id",
            token,
            "resolution=merge-duplicates,return=minimal"
        ).post(payload.toString().toRequestBody(jsonMedia)).build()
        val (code, body) = execute(req)
        if (code !in 200..299) throw Exception(extractError(body, "Save failed."))
    }

    suspend fun softDeleteAttendanceRecord(
        token: String,
        recordId: String,
        deletedBy: String,
        reason: String
    ): Result<Unit> = runCatching {
        val payload = JSONObject()
            .put("deleted_at", DateUtil.nowIsoUtc())
            .put("deleted_by", deletedBy)
            .put("delete_reason", reason.trim())
        val req = buildRequest(
            "$baseUrl/rest/v1/attendance_records?id=eq.${enc(recordId)}",
            token,
            "return=minimal"
        ).patch(payload.toString().toRequestBody(jsonMedia)).build()
        val (code, body) = execute(req)
        if (code !in 200..299) throw Exception(extractError(body, "Delete failed."))
    }

    suspend fun fetchTimetable(
        token: String,
        departmentFilter: String
    ): Result<List<TimetableEntry>> = runCatching {
        var url = "$baseUrl/rest/v1/timetable_entries?select=*&order=day_of_week.asc,start_time.asc&limit=250"
        if (departmentFilter.isNotBlank()) {
            url += "&department=eq.${enc(departmentFilter)}"
        }
        val req = buildRequest(url, token).get().build()
        val (code, body) = execute(req)
        if (code !in 200..299) throw Exception(extractError(body, "Timetable load failed."))
        val arr = JSONArray(body)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val pNum = o.optInt("period", 0)
            TimetableEntry(
                id = o.str("id"),
                department = o.str("department"),
                academicYear = o.str("academic_year"),
                semester = o.str("semester"),
                section = o.str("section").ifBlank { "A" },
                dayOfWeek = o.optInt("day_of_week", 1),
                period = pNum,
                periodLabel = o.str("period_label").ifBlank { if (pNum > 0) "Period $pNum" else "-" },
                startTime = o.str("start_time").take(5),
                endTime = o.str("end_time").take(5),
                subject = o.str("subject"),
                facultyName = o.str("faculty_name"),
                room = o.str("room").ifBlank { "-" }
            )
        }
    }

    suspend fun insertTimetableEntry(
        token: String,
        createdBy: String,
        department: String,
        academicYear: String,
        semester: String,
        section: String,
        dayOfWeek: Int,
        periodNum: Int,
        periodLabel: String,
        startTime: String,
        endTime: String,
        subject: String,
        facultyName: String,
        room: String
    ): Result<Unit> = runCatching {
        val normStart = if (startTime.length == 5) "$startTime:00" else startTime
        val normEnd = if (endTime.length == 5) "$endTime:00" else endTime
        val payload = JSONObject()
            .put("department", department.trim())
            .put("academic_year", academicYear.trim())
            .put("semester", semester.trim())
            .put("section", section.trim().ifBlank { "A" })
            .put("day_of_week", dayOfWeek)
            .put("period", periodNum)
            .put("period_label", periodLabel.trim().ifBlank { "Period $periodNum" })
            .put("start_time", normStart)
            .put("end_time", normEnd)
            .put("subject", subject.trim())
            .put("faculty_name", facultyName.trim())
            .put("room", room.trim())
            .put("created_by", createdBy)
        val req = buildRequest("$baseUrl/rest/v1/timetable_entries", token, "return=minimal")
            .post(payload.toString().toRequestBody(jsonMedia))
            .build()
        val (code, body) = execute(req)
        if (code !in 200..299) throw Exception(extractError(body, "Timetable save failed."))
    }

    suspend fun fetchLeaveRequests(
        token: String,
        profile: Profile
    ): Result<List<LeaveRequest>> = runCatching {
        var url = "$baseUrl/rest/v1/leave_requests?select=*&order=created_at.desc&limit=100"
        if (profile.role == "student") {
            url += "&applicant_id=eq.${enc(profile.id)}"
        } else if (profile.role != "admin") {
            url += "&department=eq.${enc(profile.department)}"
        }
        val req = buildRequest(url, token).get().build()
        val (code, body) = execute(req)
        if (code !in 200..299) throw Exception(extractError(body, "Leave list load failed."))
        val arr = JSONArray(body)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            LeaveRequest(
                id = o.optLong("id", 0L),
                applicantId = o.str("applicant_id"),
                applicantName = o.str("applicant_name"),
                applicantRole = o.str("applicant_role"),
                department = o.str("department"),
                startDate = o.str("start_date"),
                endDate = o.str("end_date"),
                leaveType = o.str("leave_type"),
                reason = o.str("reason"),
                status = o.str("status"),
                createdAt = o.str("created_at")
            )
        }
    }

    suspend fun submitLeaveRequest(
        token: String,
        profile: Profile,
        startDate: String,
        endDate: String,
        leaveType: String,
        reason: String
    ): Result<Unit> = runCatching {
        val payload = JSONObject()
            .put("applicant_id", profile.id)
            .put("applicant_name", profile.name)
            .put("applicant_role", profile.role)
            .put("department", profile.department)
            .put("start_date", startDate)
            .put("end_date", endDate)
            .put("leave_type", leaveType)
            .put("reason", reason.trim())
            .put("status", "pending")
        val req = buildRequest("$baseUrl/rest/v1/leave_requests", token, "return=minimal")
            .post(payload.toString().toRequestBody(jsonMedia))
            .build()
        val (code, body) = execute(req)
        if (code !in 200..299) throw Exception(extractError(body, "Leave submit failed."))
    }

    suspend fun updateLeaveStatus(
        token: String,
        leaveId: Long,
        status: String,
        reviewerId: String
    ): Result<Unit> = runCatching {
        val now = DateUtil.nowIsoUtc()
        val payload = JSONObject()
            .put("status", status)
            .put("reviewed_by", reviewerId)
            .put("reviewed_at", now)
            .put("decision_time", now)
        val req = buildRequest("$baseUrl/rest/v1/leave_requests?id=eq.$leaveId", token, "return=minimal")
            .patch(payload.toString().toRequestBody(jsonMedia))
            .build()
        val (code, body) = execute(req)
        if (code !in 200..299) throw Exception(extractError(body, "Leave update failed."))
    }
}
