package com.tata.rsgenerator.data

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import kotlinx.coroutines.delay
import org.json.JSONObject

class RandomStringRepository(private val context: Context) {

    private val PROVIDER_URI = Uri.parse("content://com.iav.contestdataprovider/text")

    /**
     * Fetches a random string from the IAV content provider.
     * Ensures length <= maxLength and retries on failure.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun fetchRandomString(
        maxLength: Int,
        maxRetries: Int = 3
    ): Result<RandomStringModel> {
        var lastException: Exception? = null

        repeat(maxRetries) { attempt ->
            try {
                val args = Bundle().apply {
                    putInt(ContentResolver.QUERY_ARG_LIMIT, maxLength) // 1 string
                }

                val cursor: Cursor? = context.contentResolver.query(
                    PROVIDER_URI,
                    arrayOf("data"),
                    args,
                    null
                )

                cursor?.use {
                    if (it.moveToFirst()) {
                        val jsonString = it.getString(it.getColumnIndexOrThrow("data"))
                        val json = JSONObject(jsonString).getJSONObject("randomText")

                        val value = json.getString("value").take(maxLength)
                        val length = value.length

                        return Result.success(
                            RandomStringModel(
                                value = value,
                                length = length,
                                created = json.getString("created")
                            )
                        )
                    }
                }

                lastException = Exception("No data returned from provider (attempt ${attempt + 1})")
                delay(200) // small delay between retries

            } catch (e: Exception) {
                lastException = e
            }
        }

        return Result.failure(lastException ?: Exception("Unknown error"))
    }
}
