package com.example.healthyapp.util

import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONObject

object ErrorUtils {
    /**
     * Extrae un mensaje legible desde un body de error DRF.
     * Prioriza:
     * - non_field_errors: [ "msg" ]
     * - detail: "msg"
     * - primer campo con arreglo de strings
     */
    fun parseErrorMessage(errorBody: ResponseBody?): String {
        if (errorBody == null) return "Error desconocido"
        return try {
            val raw = errorBody.string()
            val obj = JSONObject(raw)

            // non_field_errors
            if (obj.has("non_field_errors")) {
                val arr = obj.optJSONArray("non_field_errors")
                if (arr != null && arr.length() > 0) {
                    return arr.optString(0)
                }
            }

            // detail
            if (obj.has("detail")) {
                val d = obj.opt("detail")
                if (d is String) return d
                if (d is JSONObject && d.has("message")) return d.optString("message")
            }

            // primer campo con arreglo de strings
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = obj.opt(k)
                if (v is JSONArray && v.length() > 0) {
                    val first = v.opt(0)
                    if (first is String) {
                        return "$k: $first"
                    }
                } else if (v is String) {
                    return "$k: $v"
                }
            }

            raw
        } catch (e: Exception) {
            // fallback al texto original si no es JSON
            try {
                errorBody.string()
            } catch (_: Exception) {
                "Error de validación"
            }
        }
    }
}
