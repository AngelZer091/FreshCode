package com.example.data

/**
 * GS1-compliant UPC-A check digit calculation, PLU-to-UPC-A normalization,
 * and exact 95-module UPC-A linear barcode encoding.
 */
object UpcBarcodeEngine {

    private val LEFT_ODD_PARITY = arrayOf(
        "0001101", // 0
        "0011001", // 1
        "0010011", // 2
        "0111101", // 3
        "0100011", // 4
        "0110001", // 5
        "0101111", // 6
        "0111011", // 7
        "0110111", // 8
        "0001011"  // 9
    )

    private val RIGHT_EVEN_PARITY = arrayOf(
        "1110010", // 0
        "1100110", // 1
        "1101100", // 2
        "1000010", // 3
        "1011100", // 4
        "1001110", // 5
        "1010000", // 6
        "1000100", // 7
        "1001000", // 8
        "1110100"  // 9
    )

    /**
     * Computes standard GS1 Modulo-10 check digit for an 11-digit UPC-A body.
     */
    fun computeCheckDigit(elevenDigits: String): Int {
        require(elevenDigits.length == 11 && elevenDigits.all { it.isDigit() }) {
            "Expected 11 numeric digits, got: $elevenDigits"
        }
        var oddPositionSum = 0
        var evenPositionSum = 0
        for (i in 0 until 11) {
            val digit = elevenDigits[i] - '0'
            if (i % 2 == 0) {
                oddPositionSum += digit
            } else {
                evenPositionSum += digit
            }
        }
        val total = oddPositionSum * 3 + evenPositionSum
        return (10 - (total % 10)) % 10
    }

    /**
     * Converts a 4-digit or 5-digit IFPS produce PLU (e.g. "4011" or "94011")
     * into a valid 12-digit retail UPC-A code with GS1 check digit.
     * Example: "4011" -> "000000040118", "94011" -> "000000940119"
     */
    fun pluToUpcA(plu: String): String {
        val digitsOnly = plu.filter { it.isDigit() }
        val body11 = digitsOnly.padStart(11, '0').takeLast(11)
        val checkDigit = computeCheckDigit(body11)
        return "$body11$checkDigit"
    }

    /**
     * Formats a 12-digit UPC-A string for effortless human scanning: "0 00000 04011 8".
     */
    fun formatUpcA(upc12: String): String {
        val clean = upc12.filter { it.isDigit() }
        if (clean.length != 12) return upc12
        return "${clean[0]} ${clean.substring(1, 6)} ${clean.substring(6, 11)} ${clean[11]}"
    }

    /**
     * Encodes a 12-digit UPC-A string into a 95-module BooleanArray
     * (true = dark bar, false = light space).
     */
    fun encodeUpcAModules(upc12: String): BooleanArray {
        val clean = upc12.filter { it.isDigit() }
        val normalized = when {
            clean.length == 12 -> clean
            clean.length == 11 -> "$clean${computeCheckDigit(clean)}"
            else -> pluToUpcA(clean)
        }
        val bits = StringBuilder(95)
        bits.append("101") // Left guard
        for (i in 0 until 6) {
            bits.append(LEFT_ODD_PARITY[normalized[i] - '0'])
        }
        bits.append("01010") // Center guard
        for (i in 6 until 12) {
            bits.append(RIGHT_EVEN_PARITY[normalized[i] - '0'])
        }
        bits.append("101") // Right guard
        return BooleanArray(bits.length) { index -> bits[index] == '1' }
    }

    /**
     * Extracts candidate PLU digits and organic flag from a scanned or pasted
     * 4-digit PLU, 5-digit organic PLU, 12-digit UPC-A, or 13-digit EAN-13 code.
     */
    data class ParsedProduceCode(
        val basePlu4: String,
        val isOrganic: Boolean
    )

    fun extractPluCandidate(rawInput: String): ParsedProduceCode? {
        val digits = rawInput.filter { it.isDigit() }
        if (digits.isEmpty()) return null

        // Direct 4-digit IFPS PLU (3000-4999)
        if (digits.length == 4 && (digits.startsWith("3") || digits.startsWith("4"))) {
            return ParsedProduceCode(basePlu4 = digits, isOrganic = false)
        }
        // Direct 5-digit Organic PLU (93000-94999)
        if (digits.length == 5 && digits.startsWith("9")) {
            val base = digits.substring(1)
            if (base.startsWith("3") || base.startsWith("4")) {
                return ParsedProduceCode(basePlu4 = base, isOrganic = true)
            }
        }
        // 12-digit UPC-A or 13-digit EAN-13 (leading 0 + UPC-A)
        val upc12 = when {
            digits.length == 13 && digits.startsWith("0") -> digits.substring(1)
            digits.length == 12 -> digits
            else -> null
        }
        if (upc12 != null) {
            val body11 = upc12.substring(0, 11)
            val trimmed = body11.trimStart('0')
            if (trimmed.length == 4 && (trimmed.startsWith("3") || trimmed.startsWith("4"))) {
                return ParsedProduceCode(basePlu4 = trimmed, isOrganic = false)
            }
            if (trimmed.length == 5 && trimmed.startsWith("9")) {
                val base = trimmed.substring(1)
                if (base.startsWith("3") || base.startsWith("4")) {
                    return ParsedProduceCode(basePlu4 = base, isOrganic = true)
                }
            }
            // Also check trailing 5 or 4 digits before check digit for vendor-prefixed produce UPCs
            val last5 = body11.takeLast(5)
            if (last5.startsWith("9") && (last5[1] == '3' || last5[1] == '4')) {
                return ParsedProduceCode(basePlu4 = last5.substring(1), isOrganic = true)
            }
            val last4 = body11.takeLast(4)
            if (last4.startsWith("3") || last4.startsWith("4")) {
                return ParsedProduceCode(basePlu4 = last4, isOrganic = false)
            }
        }
        return null
    }
}
