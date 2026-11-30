package com.vartis.app.data

import com.vartis.app.domain.model.IntentAttribute
import com.vartis.app.domain.model.UserIntent
import com.vartis.app.domain.model.UserIntentId
import org.json.JSONArray
import org.json.JSONObject

/** JSON encoding of intents, shared by the database and saved UI state. */
object IntentJson {

    fun attributesToJson(attributes: List<IntentAttribute>): String = JSONArray().apply {
        attributes.forEach { attribute ->
            put(
                JSONObject()
                    .put("key", attribute.key)
                    .put("values", JSONArray(attribute.values))
                    .put("required", attribute.required)
            )
        }
    }.toString()

    fun attributesFromJson(json: String): List<IntentAttribute> {
        val array = JSONArray(json)
        return List(array.length()) { i ->
            val item = array.getJSONObject(i)
            val values = item.getJSONArray("values")
            IntentAttribute(
                key = item.getString("key"),
                values = List(values.length()) { values.getString(it) },
                required = item.optBoolean("required"),
            )
        }
    }

    fun intentToJson(intent: UserIntent): JSONObject = JSONObject()
        .put("id", intent.id.value)
        .put("domain", intent.domain)
        .put("rawExpression", intent.rawExpression)
        .put("attributes", attributesToJson(intent.attributes))
        .put("isActionable", intent.isActionable)

    fun intentFromJson(json: JSONObject): UserIntent = UserIntent(
        id = UserIntentId(json.getString("id")),
        domain = json.getString("domain"),
        rawExpression = json.getString("rawExpression"),
        attributes = attributesFromJson(json.getString("attributes")),
        isActionable = json.getBoolean("isActionable"),
    )
}
