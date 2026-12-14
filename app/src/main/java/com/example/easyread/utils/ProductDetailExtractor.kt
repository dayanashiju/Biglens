package com.example.easyread.utils

data class ExtractedField(
    val label: String,
    val detectedValue: String?
) {
    val isDetected: Boolean get() = !detectedValue.isNullOrBlank()
}

data class ProductDetailsSummary(
    val price: ExtractedField,
    val manufacturingDate: ExtractedField,
    val expiryDate: ExtractedField,
    val netQuantity: ExtractedField,
    val ingredients: ExtractedField,
    val allergens: ExtractedField,
    val looksLikeMedicine: Boolean
) {
    val allFields: List<ExtractedField>
        get() = listOf(price, manufacturingDate, expiryDate, netQuantity, ingredients, allergens)

    val detectedCount: Int
        get() = allFields.count { it.isDetected }
}

/**
 * Transparent, rule-based extractor for common product and medicine label patterns.
 * Never guesses missing values, never computes expiry dates, and never makes safety claims.
 */
object ProductDetailExtractor {

    private val priceRegex = Regex(
        pattern = """(?i)(?:M\.?\s*R\.?\s*P\.?|MAX\.?\s*RETAIL\s*PRICE|PRICE)\s*[:\-]?\s*(?:Rs\.?|INR|₹|\$|€|£)?\s*\d[\d,]*(?:\.\d{1,2})?(?:\s*/-)?|(?:₹|Rs\.?\s*|INR\s*)\d[\d,]*(?:\.\d{1,2})?(?:\s*/-)?"""
    )

    private val mfgRegex = Regex(
        pattern = """(?i)(?:MFG\.?\s*(?:DT\.?|DATE)?|MFD\.?\s*(?:ON|DATE)?|MANUFACTURED\s*(?:ON|DATE)?|PKD\.?\s*(?:ON|DATE)?|PACKED\s*(?:ON|DATE)?|DOM)\s*[:\-]?\s*([0-3]?\d[\s/\-.](?:[01]?\d|[A-Za-z]{3,9})[\s/\-.]\d{2,4}|(?:[01]?\d|[A-Za-z]{3,9})[\s/\-.]\d{2,4})"""
    )

    private val expRegex = Regex(
        pattern = """(?i)(?:EXP\.?\s*(?:DT\.?|DATE)?|EXPIRY\s*(?:DATE)?|USE\s*BY|BEST\s*BEFORE|B\.?\s*B\.?)\s*[:\-]?\s*([0-3]?\d[\s/\-.](?:[01]?\d|[A-Za-z]{3,9})[\s/\-.]\d{2,4}|(?:[01]?\d|[A-Za-z]{3,9})[\s/\-.]\d{2,4}|\d+\s*(?:MONTHS?|DAYS?|YEARS?)\s*(?:FROM\s*(?:MFG|PKD|PACKAGING|DATE\s*OF\s*MANUFACTURE))?)"""
    )

    private val netQtyRegex = Regex(
        pattern = """(?i)(?:NET\s*(?:WT\.?|WEIGHT|QTY\.?|QUANTITY|VOL\.?|VOLUME|CONTENTS?)\s*[:\-]?\s*\d+(?:\.\d+)?\s*(?:kg|g|gm|gms|grams?|mg|ml|l|ltr|litres?|liters?|oz|lb|tablets?|tabs?|capsules?|caps?|pcs?|pieces?|sachets?|units?)\b|\b\d+(?:\.\d+)?\s*(?:kg|gm|gms|ml|ltr|tablets?|capsules?)\b)"""
    )

    private val ingredientsRegex = Regex(
        pattern = """(?is)(?:INGREDIENTS?)\s*[:\-]\s*([^\n]+(?:\n(?!(?:NUTRITION|ALLERGEN|CONTAINS|STORAGE|MFG|EXP|MRP|NET\s|BEST\s*BEFORE|DIRECTIONS|DOSAGE|WARNING))[^\n]+){0,3})"""
    )

    private val allergensRegex = Regex(
        pattern = """(?im)(?:ALLERGEN(?:S|\s*INFO(?:RMATION)?|\s*ADVICE)?|ALLERGY\s*ADVICE|MAY\s*CONTAIN|CONTAINS)\s*[:\-]?\s*([^\n]+)"""
    )

    private val medicineKeywordRegex = Regex(
        pattern = """(?i)\b(tablets?|capsules?|syrup|dosage|prescription|rx|pharma|pharmacist|ointment|eye\s*drops|ear\s*drops|oral\s*suspension|paracetamol|ibuprofen|amoxicillin|antacid|antibiotic|mg\s*/\s*ml|\d+\s*mg\b|keep\s+out\s+of\s+reach\s+of\s+children|schedule\s+h|i\.p\.|u\.s\.p\.)\b"""
    )

    fun extract(rawText: String): ProductDetailsSummary {
        val text = rawText.trim()
        if (text.isEmpty()) {
            return ProductDetailsSummary(
                price = ExtractedField("MRP / Price", null),
                manufacturingDate = ExtractedField("Manufacturing Date", null),
                expiryDate = ExtractedField("Expiry / Best Before", null),
                netQuantity = ExtractedField("Net Quantity", null),
                ingredients = ExtractedField("Ingredients", null),
                allergens = ExtractedField("Allergen Information", null),
                looksLikeMedicine = false
            )
        }

        val priceMatch = priceRegex.find(text)?.value?.cleanSnippet()
        val mfgMatch = mfgRegex.find(text)?.value?.cleanSnippet()
        val expMatch = expRegex.find(text)?.value?.cleanSnippet()
        val netQtyMatch = netQtyRegex.find(text)?.value?.cleanSnippet()
        val ingredientsMatch = ingredientsRegex.find(text)?.groupValues?.getOrNull(1)?.cleanSnippet(maxLen = 220)
        val allergenMatch = allergensRegex.find(text)?.value?.cleanSnippet(maxLen = 160)
        val looksLikeMedicine = medicineKeywordRegex.containsMatchIn(text)

        return ProductDetailsSummary(
            price = ExtractedField("MRP / Price", priceMatch),
            manufacturingDate = ExtractedField("Manufacturing Date", mfgMatch),
            expiryDate = ExtractedField("Expiry / Best Before", expMatch),
            netQuantity = ExtractedField("Net Quantity", netQtyMatch),
            ingredients = ExtractedField("Ingredients", ingredientsMatch),
            allergens = ExtractedField("Allergen Information", allergenMatch),
            looksLikeMedicine = looksLikeMedicine
        )
    }

    private fun String.cleanSnippet(maxLen: Int = 100): String {
        val normalized = replace(Regex("\\s+"), " ").trim()
        return if (normalized.length > maxLen) {
            normalized.take(maxLen - 1).trimEnd() + "…"
        } else {
            normalized
        }
    }
}
