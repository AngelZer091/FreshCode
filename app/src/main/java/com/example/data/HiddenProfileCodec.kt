package com.example.data

import org.json.JSONArray
import org.json.JSONObject

data class ParsedHiddenProfile(
    val name: String,
    val resolvedItemKeys: Set<String>,
    val totalTokensFound: Int
)

/**
 * Encodes and decodes shareable FreshCode Hidden Items Profiles as compact,
 * human-readable text + JSON payloads that can be shared via Messages, Email,
 * WhatsApp, or Clipboard without requiring any account or cloud login.
 */
object HiddenProfileCodec {
    private const val PAYLOAD_PREFIX = "FRESHCODE-HIDDEN:v1:"

    /**
     * Produces a friendly shareable message containing both a readable summary
     * and the machine-parseable profile payload.
     */
    fun encodeShareMessage(
        profileName: String,
        hiddenItems: List<ProduceItem>
    ): String {
        val cleanName = profileName.trim().ifEmpty { "Hidden Items Profile" }.take(50)
        // Store PLU/primary codes so profiles remain portable across devices even for custom items
        val codes = hiddenItems.map { it.plu }.distinct().sorted()
        val json = JSONObject().apply {
            put("name", cleanName)
            put("hidden", JSONArray(codes))
        }
        val previewNames = hiddenItems.take(5).joinToString(", ") { "${it.name} (${it.plu})" }
        val suffix = if (hiddenItems.size > 5) " +${hiddenItems.size - 5} more" else ""
        val summaryLine = if (hiddenItems.isEmpty()) {
            "FreshCode Hidden Profile: $cleanName (0 hidden items)"
        } else {
            "FreshCode Hidden Profile: $cleanName (${hiddenItems.size} hidden: $previewNames$suffix)"
        }
        return buildString {
            appendLine(summaryLine)
            appendLine("Paste into FreshCode -> Saved -> Hidden Profile -> Import:")
            append(PAYLOAD_PREFIX)
            append(json.toString())
        }
    }

    /**
     * Parses a pasted FreshCode share message, raw JSON object, or plain comma/whitespace-separated
     * list of PLU/UPC codes and resolves them to itemKeys in the current catalog.
     */
    fun parseSharedText(
        rawText: String,
        allCatalogItems: List<ProduceItem>
    ): ParsedHiddenProfile? {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return null

        val prefixIdx = trimmed.indexOf(PAYLOAD_PREFIX)
        val jsonCandidate = when {
            prefixIdx >= 0 -> trimmed.substring(prefixIdx + PAYLOAD_PREFIX.length).trim()
            trimmed.startsWith("{") && trimmed.endsWith("}") -> trimmed
            else -> null
        }

        if (jsonCandidate != null) {
            val parsedJson = runCatching { JSONObject(jsonCandidate) }.getOrNull()
            if (parsedJson != null && parsedJson.has("hidden")) {
                val name = parsedJson.optString("name", "Imported Profile")
                    .trim()
                    .ifEmpty { "Imported Profile" }
                    .take(50)
                val array = parsedJson.optJSONArray("hidden")
                val rawCodes = mutableListOf<String>()
                if (array != null) {
                    for (i in 0 until array.length()) {
                        val value = array.optString(i).trim()
                        if (value.isNotEmpty()) rawCodes.add(value)
                    }
                }
                val resolved = resolveTokensToKeys(rawCodes, allCatalogItems)
                return ParsedHiddenProfile(
                    name = name,
                    resolvedItemKeys = resolved,
                    totalTokensFound = rawCodes.size
                )
            }
        }

        // Fallback: parse plain comma/space/newline-separated PLU or UPC codes
        val codeTokens = Regex("\\b\\d{4,16}\\b")
            .findAll(trimmed)
            .map { it.value }
            .distinct()
            .toList()
        if (codeTokens.isEmpty()) return null

        val resolved = resolveTokensToKeys(codeTokens, allCatalogItems)
        if (resolved.isEmpty()) return null
        return ParsedHiddenProfile(
            name = "Imported Profile",
            resolvedItemKeys = resolved,
            totalTokensFound = codeTokens.size
        )
    }

    private fun resolveTokensToKeys(
        tokens: List<String>,
        allCatalogItems: List<ProduceItem>
    ): Set<String> {
        val result = mutableSetOf<String>()
        tokens.forEach { token ->
            val directMatch = allCatalogItems.firstOrNull {
                it.itemKey == token || it.plu == token || it.matchesCode(token)
            }
            if (directMatch != null) {
                result.add(directMatch.itemKey)
            } else {
                // Keep numeric PLU keys directly if valid 4-digit IFPS code
                val digits = token.filter { it.isDigit() }
                val candidate = UpcBarcodeEngine.extractPluCandidate(digits)
                if (candidate != null) {
                    val matched = allCatalogItems.firstOrNull { !it.isCustom && it.plu == candidate.basePlu4 }
                    if (matched != null) {
                        result.add(matched.itemKey)
                    }
                }
            }
        }
        return result
    }
}
