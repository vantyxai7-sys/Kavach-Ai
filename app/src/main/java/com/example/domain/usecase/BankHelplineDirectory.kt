package com.example.domain.usecase

/**
 * Curated offline reference directory of major Indian banks' published customer-care / fraud-reporting numbers.
 * Always advise users to cross-check against the back of their debit/credit card or official banking app.
 */
data class BankHelplineEntry(
    val id: String,
    val bankName: String,
    val shortCode: String,
    val helplineNumber: String,
    val secondaryNumber: String? = null,
    val officialWebsite: String,
    val notes: String
)

object BankHelplineDirectory {
    const val LAST_VERIFIED_NOTE = "Reference directory compiled Dec 2026. Always cross-verify numbers against the back of your bank card or official banking app before sharing any details."

    val entries: List<BankHelplineEntry> = listOf(
        BankHelplineEntry(
            id = "cyber_1930",
            bankName = "National Cyber Crime Helpline (I4C)",
            shortCode = "1930",
            helplineNumber = "1930",
            officialWebsite = "https://cybercrime.gov.in/",
            notes = "First call for unauthorized UPI, bank, card, or wallet transactions in India."
        ),
        BankHelplineEntry(
            id = "sbi",
            bankName = "State Bank of India (SBI)",
            shortCode = "SBI",
            helplineNumber = "18001234",
            secondaryNumber = "18002100",
            officialWebsite = "https://sbi.co.in/",
            notes = "24×7 toll-free customer care to block debit cards, YONO, or report unauthorized debits."
        ),
        BankHelplineEntry(
            id = "hdfc",
            bankName = "HDFC Bank",
            shortCode = "HDFC",
            helplineNumber = "18001600",
            secondaryNumber = "18002600",
            officialWebsite = "https://www.hdfcbank.com/",
            notes = "Use official helpline or NetBanking/MobileBanking to hotlist cards immediately."
        ),
        BankHelplineEntry(
            id = "icici",
            bankName = "ICICI Bank",
            shortCode = "ICICI",
            helplineNumber = "18001080",
            officialWebsite = "https://www.icicibank.com/",
            notes = "Report unauthorized transactions or temporarily lock cards inside iMobile Pay."
        ),
        BankHelplineEntry(
            id = "axis",
            bankName = "Axis Bank",
            shortCode = "AXIS",
            helplineNumber = "18604195555",
            secondaryNumber = "18001035577",
            officialWebsite = "https://www.axisbank.com/",
            notes = "Verify card-block options inside the official Axis Mobile app."
        ),
        BankHelplineEntry(
            id = "kotak",
            bankName = "Kotak Mahindra Bank",
            shortCode = "KOTAK",
            helplineNumber = "18602662666",
            officialWebsite = "https://www.kotak.com/",
            notes = "Call to report fraud or freeze debit/credit cards and net banking."
        ),
        BankHelplineEntry(
            id = "pnb",
            bankName = "Punjab National Bank (PNB)",
            shortCode = "PNB",
            helplineNumber = "18001800",
            secondaryNumber = "18002021",
            officialWebsite = "https://www.pnbindia.in/",
            notes = "24×7 toll-free helpline for card hotlisting and fraud reporting."
        ),
        BankHelplineEntry(
            id = "bob",
            bankName = "Bank of Baroda",
            shortCode = "BOB",
            helplineNumber = "18005700",
            officialWebsite = "https://www.bankofbaroda.in/",
            notes = "Report unauthorized debit/UPI activity or block cards immediately."
        ),
        BankHelplineEntry(
            id = "canara",
            bankName = "Canara Bank",
            shortCode = "CANARA",
            helplineNumber = "18001030",
            officialWebsite = "https://canarabank.com/",
            notes = "24×7 toll-free customer support for card blocking and cyber fraud."
        ),
        BankHelplineEntry(
            id = "union",
            bankName = "Union Bank of India",
            shortCode = "UNION",
            helplineNumber = "1800222244",
            officialWebsite = "https://www.unionbankofindia.co.in/",
            notes = "Toll-free support for card/UPI freeze and dispute registration."
        )
    )

    fun filter(query: String): List<BankHelplineEntry> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return entries
        return entries.filter {
            it.bankName.lowercase().contains(q) ||
                it.shortCode.lowercase().contains(q) ||
                it.helplineNumber.contains(q)
        }
    }
}
