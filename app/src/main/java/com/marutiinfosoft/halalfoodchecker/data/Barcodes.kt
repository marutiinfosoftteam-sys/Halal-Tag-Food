package com.marutiinfosoft.halalfoodchecker.data

/** GTIN (EAN / UPC / ITF-14) helpers used by the scanner and by manual entry. */
object Barcodes {

    /** True when the last digit is the correct GS1 check digit (EAN-8, UPC-A, EAN-13, ITF-14). */
    fun hasValidCheckDigit(code: String): Boolean {
        if (code.length !in setOf(8, 12, 13, 14) || !code.all { it.isDigit() }) return false
        val body = code.dropLast(1)
        var sum = 0
        body.reversed().forEachIndexed { i, c -> sum += (c - '0') * if (i % 2 == 0) 3 else 1 }
        return (10 - sum % 10) % 10 == code.last() - '0'
    }

    /** Expands an 8-digit UPC-E code to its 12-digit UPC-A form (the form stored in product databases). */
    fun upcEToUpcA(code: String): String? {
        if (code.length != 8 || !code.all { it.isDigit() }) return null
        val ns = code[0]
        if (ns != '0' && ns != '1') return null
        val d = code.substring(1, 7)
        val check = code[7]
        val middle = when (d[5]) {
            '0', '1', '2' -> "${d[0]}${d[1]}${d[5]}0000${d[2]}${d[3]}${d[4]}"
            '3' -> "${d[0]}${d[1]}${d[2]}00000${d[3]}${d[4]}"
            '4' -> "${d[0]}${d[1]}${d[2]}${d[3]}00000${d[4]}"
            else -> "${d[0]}${d[1]}${d[2]}${d[3]}${d[4]}0000${d[5]}"
        }
        return "$ns$middle$check"
    }

    /**
     * Cache key for a product: UPC-A (12 digits) and ITF-14 with a leading 0 become EAN-13, so
     * "049000028911", "0049000028911" and "00049000028911" share one entry. EAN-8 stays as it is.
     */
    fun normalize(raw: String): String {
        var code = raw.filter { it.isDigit() }
        if (code.length == 14 && code.startsWith("0")) code = code.drop(1)
        if (code.length == 12) code = "0$code"
        return code
    }

    /** Codes to try for one scan, most likely first (UPC-E is expanded to UPC-A / EAN-13). */
    fun lookupCandidates(raw: String): List<String> {
        val code = raw.filter { it.isDigit() }
        if (code.length < 6 || code.length > 14) return emptyList()
        return buildList {
            add(code)
            if (code.length == 8) upcEToUpcA(code)?.takeIf { hasValidCheckDigit(it) }?.let { add(it) }
            if (code.length == 12) add("0$code")
            if (code.length == 13 && code.startsWith("0")) add(code.drop(1))
            if (code.length == 14 && code.startsWith("0")) add(code.drop(1))
        }.distinct()
    }
}
