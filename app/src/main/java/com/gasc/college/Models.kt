package com.gasc.college

data class AuthSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String,
    val expiresAtMs: Long
)

data class SignUpOutcome(
    val userId: String?,
    val email: String,
    val session: AuthSession?
)

data class PendingPhoto(
    val bytes: ByteArray,
    val mimeType: String,
    val ext: String
)

data class Profile(
    val id: String,
    val email: String,
    val role: String,
    val status: String,
    val name: String,
    val gender: String,
    val mobile: String,
    val department: String,
    val photoPath: String,
    val dob: String,
    val rollNumber: String,
    val universityRegNo: String,
    val degree: String,
    val semester: String,
    val academicYear: String,
    val admissionYear: String,
    val physicallyChallenged: String,
    val visuallyChallenged: String,
    val fatherName: String,
    val motherName: String,
    val address: String,
    val designation: String,
    val bloodGroup: String,
    val faceVerified: Boolean,
    val faceDescriptor: List<Double>?,
    val faceEnrolledAt: String
) {
    val hasFaceDescriptor: Boolean
        get() = faceDescriptor != null && faceDescriptor.size == 128
}

data class NoticeItem(
    val id: Long,
    val title: String,
    val body: String,
    val noticeDate: String,
    val isPublished: Boolean
)

data class DepartmentItem(
    val id: Long,
    val departmentName: String,
    val departmentCode: String,
    val hodDisplayName: String,
    val overview: String
)

data class TimetableEntry(
    val id: String,
    val department: String,
    val academicYear: String,
    val semester: String,
    val section: String,
    val dayOfWeek: Int,
    val period: Int,
    val periodLabel: String,
    val startTime: String,
    val endTime: String,
    val subject: String,
    val facultyName: String,
    val room: String
)

data class LeaveRequest(
    val id: Long,
    val applicantId: String,
    val applicantName: String,
    val applicantRole: String,
    val department: String,
    val startDate: String,
    val endDate: String,
    val leaveType: String,
    val reason: String,
    val status: String,
    val createdAt: String
)

data class AttendanceSession(
    val id: String,
    val department: String,
    val subject: String,
    val sessionDate: String,
    val period: Int,
    val academicYear: String,
    val semester: String
)

data class AttendanceRecordRow(
    val id: String,
    val sessionId: String,
    val studentId: String,
    val sessionDate: String,
    val status: String,
    val markedAt: String
)

data class FaceAttendanceRow(
    val attendanceDate: String,
    val attendanceTime: String,
    val status: String,
    val verificationStatus: String,
    val matchDistance: Double?
)

data class StudentDirectoryItem(
    val name: String,
    val email: String,
    val gender: String,
    val rollNumber: String
)

data class RosterStudentItem(
    val id: String,
    val name: String,
    val rollNumber: String,
    val department: String,
    val academicYear: String,
    val semester: String
)
