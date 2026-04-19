package com.pcos.profiles

import android.content.Context
import android.content.SharedPreferences

data class AppProfile(
    val packageName: String,
    val canAccessPhotos: Boolean,
    val canAccessContacts: Boolean,
    val isRestrictedMode: Boolean
)

class ProfileManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("app_profiles", Context.MODE_PRIVATE)

    fun getProfile(packageName: String): AppProfile {
        val photos = prefs.getBoolean("${packageName}_photos", false)
        val contacts = prefs.getBoolean("${packageName}_contacts", false)
        val restricted = prefs.getBoolean("${packageName}_restricted", true)

        return AppProfile(packageName, photos, contacts, restricted)
    }

    fun saveProfile(profile: AppProfile) {
        prefs.edit().apply {
            putBoolean("${profile.packageName}_photos", profile.canAccessPhotos)
            putBoolean("${profile.packageName}_contacts", profile.canAccessContacts)
            putBoolean("${profile.packageName}_restricted", profile.isRestrictedMode)
            apply()
        }
    }

    fun getAllConfiguredApps(): List<String> {
        val allKeys = prefs.all.keys
        return allKeys.map { it.substringBefore("_") }.distinct()
    }
}
