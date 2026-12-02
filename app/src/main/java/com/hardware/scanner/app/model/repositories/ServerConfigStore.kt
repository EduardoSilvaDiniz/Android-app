package com.hardware.scanner.app.model.repositories

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit

@Singleton
class ServerConfigStore @Inject constructor(
  @ApplicationContext context: Context
) {
  private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
  private val DEBUG = false

  fun saveServerUrl(url: String) {
    Log.i("ServerConfigStore", "Saving server URL: $url")
    preferences.edit { putString(SERVER_URL_KEY, url) }
  }

  fun webhookUrl(path: String): String {
    if (this.getServerUrl() == null) {
      Log.e("ServerConfigStore", "Server URL is not set. Cannot construct webhook URL.")
      return ""
    }

    if (this.DEBUG) {
      Log.i("ServerConfigStore", "Debug True, url gen: $path")
      return "${normalizeUrl(this.getServerUrl()!!)}/webhook-test/$path"
    }

    return "${normalizeUrl(this.getServerUrl()!!)}/webhook/$path"
  }

  fun getUrlHealth(): String {
    if (this.getServerUrl() == null) {
      Log.e("ServerConfigStore", "Server URL is not set. Cannot construct webhook URL.")
      return ""
    }
    return "${normalizeUrl(this.getServerUrl()!!)}/healthz/readiness"
  }

  fun getServerUrl(): String? {
    Log.i("ServerConfigStore", "Retrieving server URL: ${preferences.getString(SERVER_URL_KEY, null)}")
    return preferences.getString(SERVER_URL_KEY, null)
  }

  private fun normalizeUrl(url: String): String {
    val trimmedUrl = url.trim().removeSuffix("/")
    return if (trimmedUrl.startsWith("http://") || trimmedUrl.startsWith("https://")) {
      trimmedUrl
    } else {
      "http://$trimmedUrl"
    }
  }

  private companion object {
    const val PREFERENCES_NAME = "server_configuration"
    const val SERVER_URL_KEY = "server_url"
  }
}
