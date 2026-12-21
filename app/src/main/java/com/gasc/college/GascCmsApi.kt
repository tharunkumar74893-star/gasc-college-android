package com.gasc.college

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

// உங்கள் SupabaseConfig.kt-ல் URL / Key variable பெயர்கள் வேறு இருந்தால் இந்த 2 வரிகளை மட்டும் மாற்றவும்
private val CMS_URL: String get() = SupabaseConfig.SUPABASE_URL.trimEnd('/')
private val CMS_KEY: String get() = SupabaseConfig.SUPABASE_ANON_KEY

data class HomepageContent(
    val collegeName: String = "Government Arts & Science College",
    val email: String = "",
    val phone: String = "",
    val address: String = "Melvenkatapuram, Ranipet Dist - 631102",
    val heroTitle: String = "Government Arts & Science College",
    val heroSubtitle: String = "MELVENKATAPURAM · RANIPET DIST - 631102",
    val heroText: String = "Unified portal for biometric attendance, digital ID card, timetable, leave & campus notices.",
    val aboutText: String = "",
    val mission: String = "",
    val vision: String = "",
    val facilitiesText: String = "",
    val activitiesText: String = "",
    val heroImageUrl: String = ""
)

data class GalleryEntry(
    val id: String,
    val title: String,
    val url: String
)

data class EventItem(
    val id: Long,
    val title: String,
    val description: String,
    val eventDate: String,
    val location: String,
    val imageUrl: String
)

data class IdCardSettings(
    val batchLabel: String = "2026 - 2029",
    val frontTemplateUrl: String = "",
    val backTemplateUrl: String = ""
)

data class AttendanceSettings(
    val startTime: String = "09:30",
    val endTime: String = "10:30",
    val note: String = "Daily biometric window in IST"
)

data class UploadImageData(
    val bytes: ByteArray,
    val mimeType: String,
    val ext: String
)

data class AdminTimetableRow(
    val id: String,
    val department: String,
    val semester: String,
    val section: String,
    val dayOfWeek: Int,
    val periodLabel: String,
    val startTime: String,
    val endTime: String,
    val subject: String,
    val facultyName: String,
    val room: String
)

object GascCmsApi {

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private fun JSONObject.safeStr(key: String, fallback: String = ""): String =
        if (!has(key) || isNull(key)) fallback else optString(key, fallback)

    private fun enc(value: String): String = URLEncoder.encode(value, "UTF-8")

    private fun utcNowIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    private fun authHeaders(builder: Request.Builder, token: String?): Request.Builder {
        builder.header("apikey", CMS_KEY)
        val bearer = if (!token.isNullOrBlank()) token else CMS_KEY
        builder.header("Authorization", "Bearer $bearer")
        return builder
    }

    private fun extractError(body: String, code: Int): String {
        return try {
            val jo = JSONObject(body)
            jo.safeStr("message")
                .ifBlank { jo.safeStr("msg") }
                .ifBlank { jo.safeStr("error_description") }
                .ifBlank { jo.safeStr("error") }
                .ifBlank { "HTTP $code error" }
        } catch (_: Exception) {
            body.take(180).ifBlank { "HTTP $code error" }
        }
    }

    // ---------- Forgot Password ----------
    suspend fun sendPasswordReset(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = email.trim().lowercase(Locale.US)
            val resetPage = "https://tharunkumar74893-star.github.io/gasc-college-management/reset-password.html"
            val payload = JSONObject().put("email", clean).toString()
            val req = Request.Builder()
                .url("$CMS_URL/auth/v1/recover?redirect_to=${enc(resetPage)}")
                .header("apikey", CMS_KEY)
                .header("Content-Type", "application/json")
                .post(payload.toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) throw IllegalStateException(extractError(body, res.code))
            }
        }
    }

    // ---------- Image Helper ----------
    suspend fun readImageFromUri(
        context: Context,
        uri: Uri,
        maxBytes: Int = 5 * 1024 * 1024
    ): Result<UploadImageData> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val mime = resolver.getType(uri)?.lowercase(Locale.US) ?: "image/jpeg"
            val ext = when {
                mime.contains("png") -> "png"
                mime.contains("webp") -> "webp"
                else -> "jpg"
            }
            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: throw IllegalStateException("Image read panna mudiyala.")
            if (bytes.isEmpty()) throw IllegalStateException("Empty image file.")
            if (bytes.size > maxBytes) {
                throw IllegalStateException("Image size ${maxBytes / (1024 * 1024)} MB-kku kuraivaaga irukkanum.")
            }
            UploadImageData(bytes = bytes, mimeType = mime, ext = ext)
        }
    }

    // ---------- Storage Uploads ----------
    suspend fun uploadWebsiteAsset(
        token: String,
        folder: String,
        fileName: String,
        data: UploadImageData
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanFolder = folder.trim('/').replace(Regex("[^a-zA-Z0-9/_-]"), "_")
            val cleanName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val path = "$cleanFolder/$cleanName"
            val encodedPath = path.split("/").joinToString("/") { enc(it) }
            val req = authHeaders(Request.Builder(), token)
                .url("$CMS_URL/storage/v1/object/website-assets/$encodedPath")
                .header("Content-Type", data.mimeType)
                .header("x-upsert", "true")
                .post(data.bytes.toRequestBody(data.mimeType.toMediaType()))
                .build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) throw IllegalStateException(extractError(body, res.code))
            }
            "$CMS_URL/storage/v1/object/public/website-assets/$encodedPath"
        }
    }

    suspend fun uploadAndSaveMyProfilePhoto(
        token: String,
        userId: String,
        data: UploadImageData
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val path = "$userId/avatar_${System.currentTimeMillis()}.${data.ext}"
            val req = authHeaders(Request.Builder(), token)
                .url("$CMS_URL/storage/v1/object/profile-photos/$path")
                .header("Content-Type", data.mimeType)
                .header("x-upsert", "true")
                .post(data.bytes.toRequestBody(data.mimeType.toMediaType()))
                .build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) throw IllegalStateException(extractError(body, res.code))
            }

            val patchBody = JSONObject().put("photo_path", path).toString()
            val patchReq = authHeaders(Request.Builder(), token)
                .url("$CMS_URL/rest/v1/profiles?id=eq.${enc(userId)}")
                .header("Content-Type", "application/json")
                .header("Prefer", "return=minimal")
                .patch(patchBody.toRequestBody(jsonMedia))
                .build()
            client.newCall(patchReq).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) throw IllegalStateException(extractError(body, res.code))
            }
            path
        }
    }

    // ---------- site_content helpers ----------
    private suspend fun fetchSiteContentRaw(token: String?, contentKey: String): JSONObject? =
        withContext(Dispatchers.IO) {
            val req = authHeaders(Request.Builder(), token)
                .url("$CMS_URL/rest/v1/site_content?content_key=eq.${enc(contentKey)}&select=content")
                .get()
                .build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) throw IllegalStateException(extractError(body, res.code))
                val arr = JSONArray(body)
                if (arr.length() == 0) return@use null
                arr.getJSONObject(0).optJSONObject("content")
            }
        }

    private suspend fun upsertSiteContent(
        token: String,
        adminId: String,
        contentKey: String,
        contentJson: JSONObject
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val row = JSONObject()
                .put("content_key", contentKey)
                .put("content", contentJson)
                .put("updated_by", adminId)
                .put("updated_at", utcNowIso())
            val req = authHeaders(Request.Builder(), token)
                .url("$CMS_URL/rest/v1/site_content?on_conflict=content_key")
                .header("Content-Type", "application/json")
                .header("Prefer", "resolution=merge-duplicates,return=minimal")
                .post(row.toString().toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) throw IllegalStateException(extractError(body, res.code))
            }
        }
    }

    // ---------- Homepage CMS (14 keys preserved safely) ----------
    suspend fun fetchHomepageContent(token: String?): Result<HomepageContent> =
        withContext(Dispatchers.IO) {
            runCatching {
                val obj = fetchSiteContentRaw(token, "homepage") ?: return@runCatching HomepageContent()
                HomepageContent(
                    collegeName = obj.safeStr("collegeName", "Government Arts & Science College"),
                    email = obj.safeStr("email"),
                    phone = obj.safeStr("phone"),
                    address = obj.safeStr("address", "Melvenkatapuram, Ranipet Dist - 631102"),
                    heroTitle = obj.safeStr("heroTitle", obj.safeStr("collegeName", "Government Arts & Science College")),
                    heroSubtitle = obj.safeStr("heroSubtitle", "MELVENKATAPURAM · RANIPET DIST - 631102"),
                    heroText = obj.safeStr("heroText", "Unified portal for attendance, digital ID card, timetable, leave & campus notices."),
                    aboutText = obj.safeStr("aboutText"),
                    mission = obj.safeStr("mission"),
                    vision = obj.safeStr("vision"),
                    facilitiesText = obj.safeStr("facilitiesText"),
                    activitiesText = obj.safeStr("activitiesText"),
                    heroImageUrl = obj.safeStr("heroImageUrl")
                )
            }
        }

    suspend fun saveHomepageContent(
        token: String,
        adminId: String,
        updated: HomepageContent
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            // departments, slides போன்ற ஏற்கனவே உள்ள keys அழியாமல் அப்படியே பாதுகாக்கிறது
            val merged = fetchSiteContentRaw(token, "homepage") ?: JSONObject()
            merged.put("collegeName", updated.collegeName.trim())
            merged.put("email", updated.email.trim())
            merged.put("phone", updated.phone.trim())
            merged.put("address", updated.address.trim())
            merged.put("heroTitle", updated.heroTitle.trim())
            merged.put("heroSubtitle", updated.heroSubtitle.trim())
            merged.put("heroText", updated.heroText.trim())
            merged.put("aboutText", updated.aboutText.trim())
            merged.put("mission", updated.mission.trim())
            merged.put("vision", updated.vision.trim())
            merged.put("facilitiesText", updated.facilitiesText.trim())
            merged.put("activitiesText", updated.activitiesText.trim())
            if (updated.heroImageUrl.isNotBlank()) {
                merged.put("heroImageUrl", updated.heroImageUrl.trim())
            } else {
                merged.remove("heroImageUrl")
            }
            upsertSiteContent(token, adminId, "homepage", merged).getOrThrow()
        }
    }

    // ---------- Gallery ----------
    suspend fun fetchGalleryItems(token: String?): Result<List<GalleryEntry>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val obj = fetchSiteContentRaw(token, "app_gallery") ?: return@runCatching emptyList()
                val arr = obj.optJSONArray("items") ?: return@runCatching emptyList()
                buildList {
                    for (i in 0 until arr.length()) {
                        val item = arr.optJSONObject(i) ?: continue
                        val url = item.safeStr("url")
                        if (url.isNotBlank()) {
                            add(
                                GalleryEntry(
                                    id = item.safeStr("id", "g_$i"),
                                    title = item.safeStr("title", "Campus Photo"),
                                    url = url
                                )
                            )
                        }
                    }
                }
            }
        }

    suspend fun saveGalleryItems(
        token: String,
        adminId: String,
        items: List<GalleryEntry>
    ): Result<Unit> {
        val arr = JSONArray()
        items.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("title", it.title.trim())
                    .put("url", it.url.trim())
            )
        }
        return runCatching {
            upsertSiteContent(token, adminId, "app_gallery", JSONObject().put("items", arr)).getOrThrow()
        }
    }

    // ---------- ID Card Settings ----------
    suspend fun fetchIdCardSettings(token: String?): Result<IdCardSettings> =
        withContext(Dispatchers.IO) {
            runCatching {
                val obj = fetchSiteContentRaw(token, "id_card_settings") ?: return@runCatching IdCardSettings()
                IdCardSettings(
                    batchLabel = obj.safeStr("batchLabel", "2026 - 2029"),
                    frontTemplateUrl = obj.safeStr("frontTemplateUrl"),
                    backTemplateUrl = obj.safeStr("backTemplateUrl")
                )
            }
        }

    suspend fun saveIdCardSettings(
        token: String,
        adminId: String,
        settings: IdCardSettings
    ): Result<Unit> {
        val obj = JSONObject()
            .put("batchLabel", settings.batchLabel.trim().ifBlank { "2026 - 2029" })
            .put("frontTemplateUrl", settings.frontTemplateUrl.trim())
            .put("backTemplateUrl", settings.backTemplateUrl.trim())
        return runCatching {
            upsertSiteContent(token, adminId, "id_card_settings", obj).getOrThrow()
        }
    }

    // ---------- Attendance Settings ----------
    suspend fun fetchAttendanceSettings(token: String?): Result<AttendanceSettings> =
        withContext(Dispatchers.IO) {
            runCatching {
                val obj = fetchSiteContentRaw(token, "attendance_settings") ?: return@runCatching AttendanceSettings()
                AttendanceSettings(
                    startTime = obj.safeStr("startTime", "09:30"),
                    endTime = obj.safeStr("endTime", "10:30"),
                    note = obj.safeStr("note", "Daily biometric window in IST")
                )
            }
        }

    suspend fun saveAttendanceSettings(
        token: String,
        adminId: String,
        settings: AttendanceSettings
    ): Result<Unit> {
        val obj = JSONObject()
            .put("startTime", settings.startTime.trim())
            .put("endTime", settings.endTime.trim())
            .put("note", settings.note.trim())
        return runCatching {
            upsertSiteContent(token, adminId, "attendance_settings", obj).getOrThrow()
        }
    }

    // ---------- Events (exact columns: id, title, description, event_date, location, image_url, created_by, created_at) ----------
    suspend fun fetchEvents(token: String?, limit: Int = 20): Result<List<EventItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val req = authHeaders(Request.Builder(), token)
                    .url("$CMS_URL/rest/v1/events?select=id,title,description,event_date,location,image_url&order=event_date.desc.nullslast,created_at.desc&limit=$limit")
                    .get()
                    .build()
                client.newCall(req).execute().use { res ->
                    val body = res.body?.string().orEmpty()
                    if (!res.isSuccessful) throw IllegalStateException(extractError(body, res.code))
                    val arr = JSONArray(body)
                    buildList {
                        for (i in 0 until arr.length()) {
                            val o = arr.getJSONObject(i)
                            add(
                                EventItem(
                                    id = o.optLong("id"),
                                    title = o.safeStr("title"),
                                    description = o.safeStr("description"),
                                    eventDate = o.safeStr("event_date"),
                                    location = o.safeStr("location"),
                                    imageUrl = o.safeStr("image_url")
                                )
                            )
                        }
                    }
                }
            }
        }

    suspend fun createEvent(
        token: String,
        adminId: String,
        title: String,
        description: String,
        eventDate: String,
        location: String,
        imageUrl: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject()
                .put("title", title.trim())
                .put("description", description.trim())
                .put("location", location.trim())
                .put("image_url", imageUrl.trim())
                .put("created_by", adminId)
            if (eventDate.isNotBlank()) payload.put("event_date", eventDate.trim())
            val req = authHeaders(Request.Builder(), token)
                .url("$CMS_URL/rest/v1/events")
                .header("Content-Type", "application/json")
                .header("Prefer", "return=minimal")
                .post(payload.toString().toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) throw IllegalStateException(extractError(body, res.code))
            }
        }
    }

    suspend fun deleteEvent(token: String, id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val req = authHeaders(Request.Builder(), token)
                .url("$CMS_URL/rest/v1/events?id=eq.$id")
                .delete()
                .build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) throw IllegalStateException(extractError(body, res.code))
            }
        }
    }

    // ---------- Departments Add / Delete ----------
    suspend fun createDepartment(
        token: String,
        code: String,
        name: String,
        hodName: String,
        overview: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject()
                .put("department_code", code.trim().uppercase(Locale.US))
                .put("department_name", name.trim())
                .put("hod_display_name", hodName.trim())
                .put("overview", overview.trim())
            val req = authHeaders(Request.Builder(), token)
                .url("$CMS_URL/rest/v1/departments")
                .header("Content-Type", "application/json")
                .header("Prefer", "return=minimal")
                .post(payload.toString().toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) throw IllegalStateException(extractError(body, res.code))
            }
        }
    }

    suspend fun deleteDepartment(token: String, id: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val req = authHeaders(Request.Builder(), token)
                .url("$CMS_URL/rest/v1/departments?id=eq.${enc(id)}")
                .delete()
                .build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) throw IllegalStateException(extractError(body, res.code))
            }
        }
    }

    // ---------- Admin User Edit & Face Reset ----------
    suspend fun updateProfileByAdmin(
        token: String,
        userId: String,
        name: String,
        department: String,
        mobile: String,
        rollNumber: String,
        universityRegNo: String,
        degree: String,
        semester: String,
        academicYear: String,
        dob: String,
        bloodGroup: String,
        address: String,
        role: String,
        status: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject()
                .put("name", name.trim())
                .put("department", department.trim())
                .put("mobile", mobile.trim())
                .put("roll_number", rollNumber.trim())
                .put("university_reg_no", universityRegNo.trim())
                .put("degree", degree.trim())
                .put("semester", semester.trim())
                .put("academic_year", academicYear.trim())
                .put("dob", dob.trim())
                .put("blood_group", bloodGroup.trim())
                .put("address", address.trim())
                .put("role", role.trim())
                .put("status", status.trim())
            val req = authHeaders(Request.Builder(), token)
                .url("$CMS_URL/rest/v1/profiles?id=eq.${enc(userId)}")
                .header("Content-Type", "application/json")
                .header("Prefer", "return=minimal")
                .patch(payload.toString().toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) throw IllegalStateException(extractError(body, res.code))
            }
        }
    }

    suspend fun resetStudentFace(token: String, userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().put("face_descriptor", JSONObject.NULL)
            val req = authHeaders(Request.Builder(), token)
                .url("$CMS_URL/rest/v1/profiles?id=eq.${enc(userId)}")
                .header("Content-Type", "application/json")
                .header("Prefer", "return=minimal")
                .patch(payload.toString().toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) throw IllegalStateException(extractError(body, res.code))
            }
        }
    }

    // ---------- Timetable Admin List & Delete ----------
    suspend fun fetchAdminTimetableRows(token: String): Result<List<AdminTimetableRow>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val req = authHeaders(Request.Builder(), token)
                    .url("$CMS_URL/rest/v1/timetable_entries?select=id,department,semester,section,day_of_week,period_label,start_time,end_time,subject,faculty_name,room&order=day_of_week.asc,period_num.asc")
                    .get()
                    .build()
                client.newCall(req).execute().use { res ->
                    val body = res.body?.string().orEmpty()
                    if (!res.isSuccessful) throw IllegalStateException(extractError(body, res.code))
                    val arr = JSONArray(body)
                    buildList {
                        for (i in 0 until arr.length()) {
                            val o = arr.getJSONObject(i)
                            add(
                                AdminTimetableRow(
                                    id = o.safeStr("id"),
                                    department = o.safeStr("department"),
                                    semester = o.safeStr("semester"),
                                    section = o.safeStr("section"),
                                    dayOfWeek = o.optInt("day_of_week", 1),
                                    periodLabel = o.safeStr("period_label"),
                                    startTime = o.safeStr("start_time"),
                                    endTime = o.safeStr("end_time"),
                                    subject = o.safeStr("subject"),
                                    facultyName = o.safeStr("faculty_name"),
                                    room = o.safeStr("room")
                                )
                            )
                        }
                    }
                }
            }
        }

    suspend fun deleteTimetableEntry(token: String, id: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val req = authHeaders(Request.Builder(), token)
                    .url("$CMS_URL/rest/v1/timetable_entries?id=eq.${enc(id)}")
                    .delete()
                    .build()
                client.newCall(req).execute().use { res ->
                    val body = res.body?.string().orEmpty()
                    if (!res.isSuccessful) throw IllegalStateException(extractError(body, res.code))
                }
            }
        }
}
