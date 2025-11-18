package com.example.chumm.core.storage

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private  val PREF_NAME="diary_prefs"
    private  val ACCESS_TOKEN_KEY="access_token"
    private  val REFRESH_TOKEN_KEY="refresh_token"
    private  val UID_KEY="uid"
    private val USER_ID = "user_id"
    private val NAME_KEY="name"
    private val AVATAR_KEY="avatar"

    private fun getPrefs(): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveAccessToken(token: String) {
        getPrefs().edit().putString(ACCESS_TOKEN_KEY, token).apply()
    }
    fun getAccessToken(): String? {
        return getPrefs().getString(ACCESS_TOKEN_KEY, null)
    }

    fun saveRefreshToken(token: String) {
        getPrefs().edit().putString(REFRESH_TOKEN_KEY, token).apply()
    }
    fun getRefreshToken(): String? {
        return getPrefs().getString(REFRESH_TOKEN_KEY, null)
    }
    fun saveUid(uid: String) {
        getPrefs().edit().putString(UID_KEY, uid).apply()
    }

    fun getUid(): String? {
        return getPrefs().getString(UID_KEY, null)
    }
    fun saveUserId(userId: Int) {
        return getPrefs().edit().putInt(USER_ID, userId).apply()
    }
    fun getUserId(): Int? {
        return getPrefs().getInt(USER_ID, 0).takeIf { it != 0 }
    }

    fun saveName(name: String) {
        return getPrefs().edit().putString(NAME_KEY, name).apply()
    }
    fun getName(): String? {
        return getPrefs().getString(NAME_KEY, null)
    }
    fun saveAvatar(avatar: String) {
        return getPrefs().edit().putString(AVATAR_KEY, avatar).apply()
    }
    fun getAvatar(): String? {
        return getPrefs().getString(AVATAR_KEY, null)
    }


    fun clearToken() {
        getPrefs()
            .edit()
            .clear()
            .commit()
    }
}