package com.example.firebase

import android.util.Log
import com.google.firebase.auth.FirebaseAuth

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

private fun escapeJson(value: String?): String {
    if (value == null) return "null"
    val escaped = value
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
        .replace("\t", "\\t")
    return "\"$escaped\""
}

/**
 * Formats and logs structured Firestore diagnostic context on permission or backend failures.
 */
fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?,
    auth: FirebaseAuth? = null
): String {
    val resolvedAuth = auth ?: runCatching { FirebaseAuth.getInstance() }.getOrNull()
    val user = resolvedAuth?.currentUser
    val providers = user?.providerData?.joinToString(",") { info ->
        """{"providerId":${escapeJson(info.providerId)},"displayName":${escapeJson(info.displayName)},"email":${escapeJson(info.email)},"photoUrl":${escapeJson(info.photoUrl?.toString())}}"""
    } ?: ""

    val json = """{"error":${escapeJson(exception.message ?: exception::class.java.simpleName)},"operationType":${escapeJson(operationType.value)},"path":${escapeJson(path)},"authInfo":{"userId":${escapeJson(user?.uid)},"email":${escapeJson(user?.email)},"emailVerified":${user?.isEmailVerified ?: false},"isAnonymous":${user?.isAnonymous ?: false},"tenantId":${escapeJson(user?.tenantId)},"providerInfo":[$providers]}}"""
    Log.e("FirestoreError", json, exception)
    return json
}
