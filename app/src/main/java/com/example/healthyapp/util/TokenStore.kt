package com.example.healthyapp.util

import android.content.Context
import android.content.Context.MODE_PRIVATE
import androidx.core.content.edit

object TokenStore {
    private const val PREFS = "healty_prefs";
    private const val KEY_ACCESS = "access_token";
    private const val KEY_REFRESH = "refresh_token";
    fun save(context: Context, access: String, refresh: String) {
        context.getSharedPreferences(PREFS, MODE_PRIVATE)
            .edit {
                putString(KEY_ACCESS, access)
                    .putString(KEY_REFRESH, refresh)
            }
    }
    fun getAccess(context: Context): String? =
        context.getSharedPreferences(PREFS, MODE_PRIVATE)
            .getString(KEY_ACCESS, null)
}