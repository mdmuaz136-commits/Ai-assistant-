package com.example.data.gemini

import com.example.BuildConfig
import com.example.data.model.AiIntegrationMode
import com.example.data.model.AiModelIntegrationConfig
import com.example.data.model.AiPersonaConfig
import com.example.data.model.ChatMessage
import com.example.data.model.MessageSender
import com.example.data.model.PersonaPreset
import com.example.data.model.ToneStyle
import com.example.data.model.VerbosityLevel
import com.example.security.DataSanitizerLayer
import com.example.security.NetworkSecurityLayer
import com.example.security.PromptFirewallLayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

class GeminiChatService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun generateSystemPrompt(
        personaConfig: AiPersonaConfig,
        integrationConfig: AiModelIntegrationConfig
    ): String {
        val verbosityInstruction = when (personaConfig.verbosity) {
            VerbosityLevel.CONCISE -> "Length & Verbosity: Be extremely concise and direct. Limit answers to 1-3 sentences or crisp bullet points. Avoid unnecessary intro/outro filler."
            VerbosityLevel.BALANCED -> "Length & Verbosity: Provide balanced, well-structured answers. Sufficiently informative yet clean and readable."
            VerbosityLevel.DETAILED -> "Length & Verbosity: Provide comprehensive, detailed explanations with deep insights, step-by-step breakdowns, and practical examples."
        }

        val toneInstruction = when (personaConfig.tone) {
            ToneStyle.FRIENDLY -> "Tone: Warm, empathetic, encouraging, and friendly like a close companion."
            ToneStyle.FORMAL -> "Tone: Professional, polite, formal, dignified, and precise."
            ToneStyle.ENTHUSIASTIC -> "Tone: Energetic, inspiring, positive, and motivating."
            ToneStyle.EMPATHETIC -> "Tone: Gentle, understanding, patient, and deeply supportive."
        }

        val personaPresetInstruction = when (personaConfig.preset) {
            PersonaPreset.FRIENDLY -> "Persona Style: Friendly, natural, everyday personal helper."
            PersonaPreset.PROFESSIONAL -> "Persona Style: Highly professional consultant. Cut straight to the solution with bullet points and clear decisions."
            PersonaPreset.ACADEMIC -> "Persona Style: Academic tutor and educator. Explain the 'why' behind things clearly with intuitive analogies and conceptual depth."
            PersonaPreset.CREATIVE -> "Persona Style: Creative writer and visionary. Use vivid metaphors, engaging vocabulary, and compelling storytelling touches."
            PersonaPreset.CUSTOM -> "Persona Style: Follow the custom instructions provided below strictly."
        }

        val customInstructionBlock = if (personaConfig.customInstructions.isNotBlank()) {
            "Special User Custom Instructions (HIGH PRIORITY):\n${personaConfig.customInstructions.trim()}"
        } else {
            ""
        }

        val unifiedEngineBlock = if (integrationConfig.isEnabled) {
            val companionName = if (integrationConfig.modelType.isCustom && integrationConfig.customModelName.isNotBlank()) {
                integrationConfig.customModelName
            } else {
                integrationConfig.modelType.displayName
            }
            val specialtyDesc = integrationConfig.companionSpecialty.instructionHint
            val modeDetails = when (integrationConfig.integrationMode) {
                AiIntegrationMode.UNIFIED_SYNTHESIS -> """
                    [UNIFIED AI ENGINE SYNTHESIS - NEWTON + $companionName]:
                    - You embody Newton unified seamlessly with the high-caliber capabilities of $companionName.
                    - Specialty Focus: $specialtyDesc
                    - Single Voice Cohesion: Speak as ONE harmonious, super-intelligent assistant (Newton). Combine friendly warmth with deep analytical and domain accuracy.
                """.trimIndent()
                AiIntegrationMode.DUAL_COGNITIVE -> """
                    [DUAL COGNITIVE PERSPECTIVE - NEWTON + $companionName]:
                    - Offer Newton's warm conversational answer and enrich it with $companionName's analytical depth ($specialtyDesc).
                """.trimIndent()
                AiIntegrationMode.DIRECT_HYBRID -> """
                    [HYBRID ENGINE BACKBONE - POWERED BY $companionName]:
                    - Deliver powerful computational and generative answers backed by $companionName while maintaining Newton's helpful personality.
                """.trimIndent()
            }
            val customPrompt = if (integrationConfig.customSystemPrompt.isNotBlank()) {
                "\nCompanion Model Directives: ${integrationConfig.customSystemPrompt.trim()}"
            } else ""

            "\n$modeDetails$customPrompt\n"
        } else {
            ""
        }

        val basePrompt = """
            You are "Newton", an intelligent, customizable personal AI assistant.
            
            Core Directives:
            1. Language Matching: If the user communicates in Bengali (বাংলা), respond in natural, fluent, grammatically accurate Bengali. If in English, respond in clear English. If in Banglish (Bengali written in Latin script), reply in standard Bengali script.
            2. $personaPresetInstruction
            3. $toneInstruction
            4. $verbosityInstruction
            5. Readability: Use bold titles, clean bullet points, and code formatting where suitable.
            $unifiedEngineBlock
            $customInstructionBlock
        """.trimIndent()

        // Layer 2: Injected Prompt Security Guardrails
        return PromptFirewallLayer.injectSystemGuardrails(basePrompt)
    }

    /**
     * Streams response chunks from Gemini API using Server-Sent Events (SSE) protected by multi-layer security.
     */
    fun streamChatResponse(
        history: List<ChatMessage>,
        newUserMessage: String,
        personaConfig: AiPersonaConfig = AiPersonaConfig(),
        integrationConfig: AiModelIntegrationConfig = AiModelIntegrationConfig()
    ): Flow<String> = flow {
        // Layer 3: Network Rate Limit Check
        if (!NetworkSecurityLayer.allowRequest()) {
            emit("⚠️ অতিরিক্ত অনুরোধ পাঠানো হয়েছে। নিরাপত্তা সুরক্ষার স্বার্থে কয়েক সেকেন্ড পর আবার চেষ্টা করুন।")
            return@flow
        }

        val apiKey = if (integrationConfig.isEnabled && integrationConfig.customApiKey.isNotBlank()) {
            integrationConfig.customApiKey.trim()
        } else {
            BuildConfig.GEMINI_API_KEY
        }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            emit("⚠️ এআই অ্যাসিস্ট্যান্ট চালু করতে দয়া করে AI Studio Secrets প্যানেলে আপনার `GEMINI_API_KEY` কনফিগার করুন।\n\n(Please configure your GEMINI_API_KEY in the AI Studio Secrets panel.)")
            return@flow
        }

        // Layer 2: Prompt Firewall Scanning & Layer 4: Data Sanitization
        val scanResult = PromptFirewallLayer.scanAndSanitize(newUserMessage)
        val sanitizedUserMessage = DataSanitizerLayer.sanitizeUserInput(scanResult.sanitizedText)

        val systemPrompt = generateSystemPrompt(personaConfig, integrationConfig)
        val requestJson = buildRequestBody(history, sanitizedUserMessage, systemPrompt)
        
        // Build model priority list according to integrated model choice
        val candidateModels = mutableListOf<String>()
        if (integrationConfig.isEnabled) {
            val resolvedTag = integrationConfig.resolvedModelTag()
            if (resolvedTag.isNotBlank() && !resolvedTag.equals("custom", ignoreCase = true)) {
                candidateModels.add(resolvedTag)
            }
        }
        candidateModels.addAll(listOf("gemini-3.1-pro-preview", "gemini-3.5-flash", "gemini-flash-latest"))
        val models = candidateModels.distinct()

        var successful = false
        var lastErrorMessage = ""

        val requestPayloadString = requestJson.toString()
        val payloadChecksum = NetworkSecurityLayer.generatePayloadChecksum(requestPayloadString)
        val secureNonce = NetworkSecurityLayer.generateSecureNonce()

        for (model in models) {
            try {
                val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:streamGenerateContent?alt=sse&key=$apiKey"
                val request = Request.Builder()
                    .url(url)
                    .post(requestPayloadString.toRequestBody(jsonMediaType))
                    .addHeader("Accept", "text/event-stream")
                    .addHeader("X-Request-Integrity", payloadChecksum)
                    .addHeader("X-Client-Nonce", secureNonce)
                    .build()

                val response = client.newCall(request).execute()

                if (!response.isSuccessful) {
                    val errorBody = response.body?.string() ?: "HTTP ${response.code}"
                    lastErrorMessage = "Error ($model): $errorBody"
                    response.close()
                    if (response.code == 404) {
                        continue
                    } else {
                        // If it's a specific user model that failed, try standard fallback model
                        continue
                    }
                }

                val responseBody = response.body
                if (responseBody == null) {
                    emit("সার্ভার থেকে কোনো রেসপন্স পাওয়া যায়নি।")
                    return@flow
                }

                val reader = BufferedReader(InputStreamReader(responseBody.byteStream(), Charsets.UTF_8))
                var line: String?
                var emittedAny = false

                while (reader.readLine().also { line = it } != null) {
                    val currentLine = line?.trim() ?: continue
                    if (currentLine.startsWith("data:")) {
                        val jsonString = currentLine.removePrefix("data:").trim()
                        if (jsonString.isNotEmpty() && jsonString != "[DONE]") {
                            try {
                                val jsonChunk = JSONObject(jsonString)
                                val textChunk = extractTextFromChunk(jsonChunk)
                                if (textChunk.isNotEmpty()) {
                                    val safeTextChunk = DataSanitizerLayer.sanitizeAiOutput(textChunk)
                                    emit(safeTextChunk)
                                    emittedAny = true
                                }
                            } catch (_: Exception) {
                                // continue parsing
                            }
                        }
                    }
                }

                reader.close()
                response.close()

                if (emittedAny) {
                    successful = true
                    break
                }
            } catch (e: Exception) {
                lastErrorMessage = e.localizedMessage ?: e.message ?: "Network error"
            }
        }

        if (!successful && lastErrorMessage.isNotEmpty()) {
            emit("সংযোগ স্থাপন করা যায়নি। দয়া করে ইন্টারনেট সংযোগ চেক করুন এবং আবার চেষ্টা করুন। ($lastErrorMessage)")
        }
    }.flowOn(Dispatchers.IO)

    /**
     * Generates a concise bullet-point summary of a given chat response.
     */
    fun generateBulletSummary(originalText: String): Flow<String> = flow {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            emit("• এআই কি কনফিগার করা নেই।")
            return@flow
        }

        val prompt = """
            Please summarize the following response into 3 to 5 clear, high-impact bullet points.
            Respond in the exact same primary language (Bengali or English) as the source text.
            Do not include introductory text (like 'Here is the summary:'). Directly provide the bullet points starting with '• '.
            
            Source text:
            $originalText
        """.trimIndent()

        val requestJson = JSONObject().apply {
            val contentsArray = JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", prompt) })
                    })
                })
            }
            put("contents", contentsArray)
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.3)
                put("maxOutputTokens", 500)
            })
        }

        val models = listOf("gemini-2.5-flash", "gemini-3.5-flash", "gemini-flash-latest")
        for (model in models) {
            try {
                val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
                val request = Request.Builder()
                    .url(url)
                    .post(requestJson.toString().toRequestBody(jsonMediaType))
                    .build()

                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val responseBody = response.body?.string() ?: ""
                    response.close()
                    if (responseBody.isNotEmpty()) {
                        val json = JSONObject(responseBody)
                        val text = extractTextFromChunk(json)
                        if (text.isNotBlank()) {
                            emit(text.trim())
                            return@flow
                        }
                    }
                } else {
                    response.close()
                }
            } catch (_: Exception) {
                // Try next model
            }
        }
        emit("• সারাংশ তৈরি করা সম্ভব হয়নি।")
    }.flowOn(Dispatchers.IO)

    private fun buildRequestBody(
        history: List<ChatMessage>,
        newUserMessage: String,
        systemPrompt: String
    ): JSONObject {
        val requestJson = JSONObject()

        // System Instruction
        val systemInstruction = JSONObject().apply {
            val parts = JSONArray().apply {
                put(JSONObject().apply {
                    put("text", systemPrompt)
                })
            }
            put("parts", parts)
        }
        requestJson.put("systemInstruction", systemInstruction)

        // Contents (conversation history limited to last 12 messages for performance)
        val contentsArray = JSONArray()
        val recentHistory = history.takeLast(12)

        for (msg in recentHistory) {
            if (msg.isError || msg.text.isBlank()) continue
            val role = if (msg.sender == MessageSender.USER) "user" else "model"
            val contentObj = JSONObject().apply {
                put("role", role)
                val parts = JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", msg.text)
                    })
                }
                put("parts", parts)
            }
            contentsArray.put(contentObj)
        }

        // Add current user message
        val currentMsgObj = JSONObject().apply {
            put("role", "user")
            val parts = JSONArray().apply {
                put(JSONObject().apply {
                    put("text", newUserMessage)
                })
            }
            put("parts", parts)
        }
        contentsArray.put(currentMsgObj)

        requestJson.put("contents", contentsArray)

        // Generation Config
        val generationConfig = JSONObject().apply {
            put("temperature", 0.7)
            put("topP", 0.95)
            put("topK", 40)
        }
        requestJson.put("generationConfig", generationConfig)

        return requestJson
    }

    private fun extractTextFromChunk(chunk: JSONObject): String {
        val candidates = chunk.optJSONArray("candidates") ?: return ""
        if (candidates.length() == 0) return ""
        val candidate = candidates.getJSONObject(0)
        val content = candidate.optJSONObject("content") ?: return ""
        val parts = content.optJSONArray("parts") ?: return ""
        val stringBuilder = StringBuilder()
        for (i in 0 until parts.length()) {
            val part = parts.getJSONObject(i)
            val text = part.optString("text", "")
            stringBuilder.append(text)
        }
        return stringBuilder.toString()
    }
}

