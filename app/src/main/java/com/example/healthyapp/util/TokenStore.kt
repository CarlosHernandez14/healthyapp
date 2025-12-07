package com.example.healthyapp.util

import android.content.Context
import android.content.Context.MODE_PRIVATE
import androidx.core.content.edit

object TokenStore {
    private const val PREFS = "healty_prefs";
    private const val KEY_ACCESS = "access_token";
    private const val KEY_REFRESH = "refresh_token";
    private const val KEY_USERNAME = "username";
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

    fun getRefresh(context: Context): String? =
        context.getSharedPreferences(PREFS, MODE_PRIVATE)
            .getString(KEY_REFRESH, null)

    fun setUsername(context: Context, username: String) {
        context.getSharedPreferences(PREFS, MODE_PRIVATE).edit {
            putString(KEY_USERNAME, username)
        }
    }

    fun getUsername(context: Context): String? =
        context.getSharedPreferences(PREFS, MODE_PRIVATE)
            .getString(KEY_USERNAME, null)

    fun updateAccess(context: Context, access: String) {
        context.getSharedPreferences(PREFS, MODE_PRIVATE).edit {
            putString(KEY_ACCESS, access)
        }
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, MODE_PRIVATE).edit {
            remove(KEY_ACCESS)
            remove(KEY_REFRESH)
            remove(KEY_USERNAME)
        }
    }
}
