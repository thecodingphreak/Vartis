package com.vartis.app.ui.viewmodel

import com.vartis.app.data.IntentJson
import com.vartis.app.domain.intent.ClarificationQuestion
import com.vartis.app.domain.model.Deadline
import com.vartis.app.domain.model.LiveSearchId
import com.vartis.app.domain.model.UserIntent
import com.vartis.app.domain.model.WatchDraft
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.time.LocalDate

/**
 * Encodes the create-watch flow as a small JSON string for [androidx.lifecycle.SavedStateHandle],
 * so an in-progress request, clarification or review survives process death.
 *
 * In-flight work can't survive, so a state that was mid-submit is restored
 * as ready to resubmit, with the user's last message back in the input.
 * The draft isn't stored: it's rebuilt from the intent the same way the
 * flow builds it.
 */
object CreateFlowStateCodec {

    fun encode(state: VartisUiState): String {
        val json = JSONObject()
        when (state) {
            is VartisUiState.Home -> json
                .put("type", "home")
                .put("rawInput", state.rawInput)
                .putDeadline(state.deadline)

            is VartisUiState.Clarifying -> {
                // If an answer was being sent, save the state as it was before sending it.
                val pending = state.isSubmitting && state.conversation.lastOrNull()?.fromUser == true
                val conversation = if (pending) state.conversation.dropLast(1) else state.conversation
                val answer = if (pending) state.conversation.last().text else state.answerInput
                json
                    .put("type", "clarifying")
                    .put("intent", IntentJson.intentToJson(state.intent))
                    .putDeadline(state.deadline)
                    .put("questionKey", state.question.missingAttributeKey)
                    .put("questionPrompt", state.question.prompt)
                    .put("conversation", conversation.toJson())
                    .put("answerInput", answer)
            }

            is VartisUiState.Confirming -> json
                .put("type", "confirming")
                .put("intent", IntentJson.intentToJson(state.intent))
                .putDeadline(state.deadline)
                .put("conversation", state.conversation.toJson())

            is VartisUiState.LiveSearchReady -> json
                .put("type", "ready")
                .put("watchId", state.watchId.value)
        }
        return json.toString()
    }

    /** Returns null for missing or unreadable input, so callers fall back to a fresh Home. */
    fun decode(encoded: String?, draftFor: (UserIntent) -> WatchDraft): VartisUiState? {
        if (encoded.isNullOrBlank()) return null
        return try {
            val json = JSONObject(encoded)
            when (json.getString("type")) {
                "home" -> VartisUiState.Home(rawInput = json.optString("rawInput"), deadline = json.deadline())
                "clarifying" -> VartisUiState.Clarifying(
                    intent = IntentJson.intentFromJson(json.getJSONObject("intent")),
                    deadline = json.deadline(),
                    question = ClarificationQuestion(json.getString("questionKey"), json.getString("questionPrompt")),
                    conversation = json.getJSONArray("conversation").toTurns(),
                    answerInput = json.optString("answerInput"),
                )

                "confirming" -> {
                    val intent = IntentJson.intentFromJson(json.getJSONObject("intent"))
                    VartisUiState.Confirming(
                        intent = intent,
                        deadline = json.deadline(),
                        draft = draftFor(intent),
                        conversation = json.getJSONArray("conversation").toTurns(),
                    )
                }

                "ready" -> VartisUiState.LiveSearchReady(LiveSearchId(json.getString("watchId")))
                else -> null
            }
        } catch (e: JSONException) {
            null
        } catch (e: RuntimeException) {
            null
        }
    }

    private fun JSONObject.putDeadline(deadline: Deadline): JSONObject =
        put("deadline", (deadline as? Deadline.On)?.date?.toString() ?: JSONObject.NULL)

    private fun JSONObject.deadline(): Deadline =
        if (isNull("deadline")) Deadline.None else Deadline.On(LocalDate.parse(getString("deadline")))

    private fun List<ConversationTurn>.toJson(): JSONArray = JSONArray().also { array ->
        forEach { array.put(JSONObject().put("fromUser", it.fromUser).put("text", it.text)) }
    }

    private fun JSONArray.toTurns(): List<ConversationTurn> = List(length()) { i ->
        val turn = getJSONObject(i)
        ConversationTurn(fromUser = turn.getBoolean("fromUser"), text = turn.getString("text"))
    }
}
