package com.example.domain.usecase

import com.example.domain.model.AcademyModule
import com.example.domain.model.AcademyQuestion

/**
 * Complete offline Human Firewall Academy curriculum covering all 12 digital-safety topics.
 * Calm, educational, non-sensational wording suitable for all age groups.
 */
object AcademyCatalog {

    val dailySafetyTips: List<String> = listOf(
        "Pause for 60 seconds whenever a message creates sudden panic about your bank account or electricity bill.",
        "You never need to enter a UPI PIN or scan a QR code to receive money.",
        "Never install .apk files shared through WhatsApp or SMS—even if they carry a familiar logo.",
        "Genuine police or courts never conduct 'digital arrest' over video calls or ask for clearance deposits.",
        "Before calling a number listed inside an SMS, verify it against the back of your bank card or official app.",
        "Talk to a trusted family member whenever a stranger asks you to keep a financial call secret."
    )

    val modules: List<AcademyModule> = listOf(
        AcademyModule(
            id = "mod_01_understanding_scams",
            number = 1,
            title = "Understanding Online Scams",
            subtitle = "How scammers use emotion instead of hacking",
            readMinutes = 3,
            shortLesson = "Most digital fraud relies on social engineering—creating urgency, fear, or excitement so you act before verifying.",
            simpleExplanation = "Scammers rarely break into your phone directly. Instead, they send convincing messages pretending to be banks, delivery companies, relatives, or officials, hoping you will hand over a code, tap a link, or approve a payment.",
            exampleScam = "“Urgent notice: Your service will stop in 30 minutes unless you confirm your details on this link right now.”",
            warningSigns = listOf(
                "Artificial time pressure ('within 1 hour', 'final warning')",
                "Requests to bypass normal verification or keep things secret",
                "Too-good-to-be-true rewards or sudden alarming threats"
            ),
            safeActions = listOf(
                "Follow the Kavach rule: Pause → Check → Understand → Verify → Ask for help.",
                "Verify every unexpected request through an official app or trusted phone number."
            ),
            quiz = listOf(
                AcademyQuestion(
                    prompt = "What is the most common tactic used in online scams?",
                    options = listOf(
                        "Creating urgency or fear so you act without checking",
                        "Giving you a full week to visit your bank branch",
                        "Asking you to check your official app yourself"
                    ),
                    correctIndex = 0,
                    explanation = "Scammers rely on rushing your decision. Pausing breaks their advantage."
                )
            )
        ),
        AcademyModule(
            id = "mod_02_otp_upi_safety",
            number = 2,
            title = "OTP and UPI Safety",
            subtitle = "Protecting codes, PINs, and payment approvals",
            readMinutes = 3,
            shortLesson = "An OTP or UPI PIN authorizes money to LEAVE your account—never to receive money.",
            simpleExplanation = "One-Time Passwords (OTPs) and UPI PINs act like your digital signature. If someone says 'scan this QR code' or 'enter your UPI PIN to receive a refund', approving it will actually deduct money from your account.",
            exampleScam = "“I have sent Rs 5,000 refund to your UPI. Please approve the collect request and enter your PIN to accept.”",
            warningSigns = listOf(
                "Caller or message asks you to read out a 4-digit or 6-digit OTP",
                "Someone sends a QR code or 'collect request' claiming it is for receiving money",
                "Asking for your UPI PIN to 'verify' your account"
            ),
            safeActions = listOf(
                "Never share an OTP or UPI PIN with anyone.",
                "Decline unexpected UPI collect requests immediately."
            ),
            quiz = listOf(
                AcademyQuestion(
                    prompt = "Do you ever need to enter your UPI PIN to RECEIVE money?",
                    options = listOf(
                        "Yes, for refunds above Rs 1,000",
                        "No, a UPI PIN is only required when sending money",
                        "Only if a customer-care agent asks"
                    ),
                    correctIndex = 1,
                    explanation = "Receiving money over UPI never requires entering your UPI PIN or scanning a QR code."
                )
            )
        ),
        AcademyModule(
            id = "mod_03_fake_banking",
            number = 3,
            title = "Fake Banking Messages",
            subtitle = "Spotting lookalike bank SMS and emails",
            readMinutes = 3,
            shortLesson = "Fraudsters copy bank logos and sender styles to send fake alert messages containing phishing links.",
            simpleExplanation = "Even if a message mentions your bank name or warns of an unauthorized transaction, do not call the phone number written inside that SMS. Open your bank's official app independently.",
            exampleScam = "“Dear Customer, Rs 48,500 debited via NEFT. If not done by you, cancel immediately at http://bank-alert-help.xyz”",
            warningSigns = listOf(
                "Links leading to non-bank domains (.xyz, .top, or hyphenated names)",
                "Personal mobile numbers listed as 'Bank Customer Care'",
                "Requests for NetBanking password, debit card expiry, or CVV"
            ),
            safeActions = listOf(
                "Check your account balance directly inside your verified banking app.",
                "Use only the official helpline number printed on the back of your bank card."
            ),
            quiz = listOf(
                AcademyQuestion(
                    prompt = "You receive an SMS about a suspicious debit with a helpline number inside. What should you do?",
                    options = listOf(
                        "Call the number inside the SMS right away",
                        "Open your official bank app or call the number on your bank card",
                        "Click the 'Cancel Transaction' link in the SMS"
                    ),
                    correctIndex = 1,
                    explanation = "Always verify through your official bank app or card helpline—never via links or numbers inside an unexpected SMS."
                )
            )
        ),
        AcademyModule(
            id = "mod_04_fake_kyc",
            number = 4,
            title = "Fake KYC & Account Blocking",
            subtitle = "Handling PAN, SIM, and bank suspension scares",
            readMinutes = 3,
            shortLesson = "Banks and telecom providers do not suspend your account in 2 hours over an SMS link.",
            simpleExplanation = "Fake KYC messages claim your PAN, Aadhaar, or wallet KYC has expired and demand immediate online submission. They lead to fake forms that collect your banking credentials and OTPs.",
            exampleScam = "“Your bank account will be suspended today at 5 PM. Update PAN KYC now via this link.”",
            warningSigns = listOf(
                "Same-day account or SIM suspension threat",
                "External link asking for NetBanking login and OTP",
                "Generic greeting like 'Dear Customer' paired with urgent countdown"
            ),
            safeActions = listOf(
                "Visit your official banking app or local branch to verify KYC status.",
                "Ignore and delete SMS links claiming urgent KYC expiry."
            ),
            quiz = listOf(
                AcademyQuestion(
                    prompt = "What is the safest way to verify a KYC expiry SMS?",
                    options = listOf(
                        "Fill out the link in the SMS before the deadline",
                        "Check your official bank app or branch independently",
                        "Send your PAN photo on WhatsApp to the sender"
                    ),
                    correctIndex = 1,
                    explanation = "Checking inside your official app or branch removes any risk of phishing."
                )
            )
        ),
        AcademyModule(
            id = "mod_05_digital_arrest",
            number = 5,
            title = "Digital-Arrest Impersonation",
            subtitle = "Recognizing fake police, courier, and court calls",
            readMinutes = 4,
            shortLesson = "There is no legal procedure called 'digital arrest' in India. Law enforcement never demands money over video calls.",
            simpleExplanation = "Scammers impersonate courier staff, cyber police, CBI, or customs officials, claiming an illegal parcel or SIM was linked to your Aadhaar. They demand you stay on video call, stay silent from family, and transfer money to a 'verification account'.",
            exampleScam = "“You are under digital arrest by Cyber Crime Branch. Stay on camera, tell nobody, and transfer funds for RBI verification.”",
            warningSigns = listOf(
                "Claims of a seized parcel, fake FIR, or 'digital arrest'",
                "Instruction to stay on Skype/WhatsApp video call and tell no family members",
                "Demand to transfer money to a 'government verification' account"
            ),
            safeActions = listOf(
                "Hang up calmly and immediately tell a family member.",
                "Report suspicious impersonation calls to 1930 or cybercrime.gov.in."
            ),
            quiz = listOf(
                AcademyQuestion(
                    prompt = "Someone in a police uniform on WhatsApp video says you are under 'digital arrest' and must not tell family. What is true?",
                    options = listOf(
                        "You must transfer money for verification to be released",
                        "Digital arrest over video call is a scam—hang up and talk to family",
                        "You must stay on camera until they confirm"
                    ),
                    correctIndex = 1,
                    explanation = "Genuine Indian police or courts never conduct digital arrest or request verification transfers over video calls."
                )
            )
        ),
        AcademyModule(
            id = "mod_06_suspicious_links",
            number = 6,
            title = "Spotting Suspicious Links",
            subtitle = "Reading domains, subdomains, and short links",
            readMinutes = 3,
            shortLesson = "Always read the main domain right before the first single slash (/), not the reassuring words at the front.",
            simpleExplanation = "In a link like 'sbi-kyc.update-portal.xyz/login', the actual website owner is 'update-portal.xyz'—not SBI. Short links like bit.ly also hide the true destination.",
            exampleScam = "“https://verify-hdfc-rewards.click/redeem”",
            warningSigns = listOf(
                "Brand name placed in a subdomain or hyphenated phrase",
                "Shortened links in financial or reward messages",
                "Raw IP addresses or plain http:// without encryption"
            ),
            safeActions = listOf(
                "Inspect suspicious links in Kavach's Digital Trust Scanner without opening them.",
                "Type official website addresses manually into your browser."
            ),
            quiz = listOf(
                AcademyQuestion(
                    prompt = "In 'https://sbi-kyc.example-portal.xyz/verify', who owns the website?",
                    options = listOf(
                        "SBI",
                        "example-portal.xyz",
                        "Government of India"
                    ),
                    correctIndex = 1,
                    explanation = "The registrable domain right before the first '/' ('example-portal.xyz') identifies the actual site owner."
                )
            )
        ),
        AcademyModule(
            id = "mod_07_apk_risks",
            number = 7,
            title = "APK & App-Installation Risks",
            subtitle = "Why side-loaded files and screen-share apps are dangerous",
            readMinutes = 3,
            shortLesson = "An .apk file shared over chat can secretly read your SMS OTPs and hijack banking sessions.",
            simpleExplanation = "Scammers send files named 'ElectricityBill.apk', 'RTOChallan.apk', or 'WeddingInvite.apk', or ask you to install remote-support apps like AnyDesk so they can watch your screen.",
            exampleScam = "“Open TrafficChallan_2026.apk to view your fine receipt.”",
            warningSigns = listOf(
                "Any .apk attachment sent via WhatsApp, Telegram, or SMS",
                "Android warning asking to 'Allow installs from unknown sources'",
                "Caller asking you to install a remote-access or screen-sharing app"
            ),
            safeActions = listOf(
                "Install apps strictly from official app stores.",
                "Never grant Accessibility or SMS permissions to unverified apps."
            ),
            quiz = listOf(
                AcademyQuestion(
                    prompt = "A stranger sends 'WeddingCard.apk' on WhatsApp. Should you open it?",
                    options = listOf(
                        "Yes, it is just a digital invitation",
                        "No—an .apk file is an Android app installer, not an image or PDF",
                        "Only if Wi-Fi is turned off"
                    ),
                    correctIndex = 1,
                    explanation = "Invitations and bills are images or PDFs, never .apk installer packages."
                )
            )
        ),
        AcademyModule(
            id = "mod_08_social_impersonation",
            number = 8,
            title = "Social-Media Impersonation",
            subtitle = "Fake friend emergencies and cloned profiles",
            readMinutes = 3,
            shortLesson = "Scammers copy a friend's profile photo and message you asking for an urgent UPI loan.",
            simpleExplanation = "If a friend or relative messages from a new number or social account asking for immediate money—especially claiming their own UPI isn't working—always call their real, previously saved phone number first.",
            exampleScam = "“Hi, this is my new number. Stuck at hospital, please send Rs 15,000 to this friend's UPI, will return tonight.”",
            warningSigns = listOf(
                "Urgent money request from a 'new number' or duplicate social account",
                "UPI account name does not match your friend's name",
                "Refusal to speak on a voice call"
            ),
            safeActions = listOf(
                "Call your friend's existing saved number to confirm in person.",
                "Never transfer money based solely on a chat message."
            ),
            quiz = listOf(
                AcademyQuestion(
                    prompt = "A cousin messages from an unknown number asking for Rs 10,000 urgently. What should you do first?",
                    options = listOf(
                        "Transfer immediately so they are not delayed",
                        "Call their original saved phone number to verify",
                        "Ask them to send their profile photo"
                    ),
                    correctIndex = 1,
                    explanation = "Calling the person's known number quickly exposes impersonation."
                )
            )
        ),
        AcademyModule(
            id = "mod_09_job_scams",
            number = 9,
            title = "Job & Work-From-Home Scams",
            subtitle = "Prepaid tasks, fake reviews, and recruitment fees",
            readMinutes = 3,
            shortLesson = "Genuine employers never ask you to deposit money to unlock higher-paying tasks or salary.",
            simpleExplanation = "Task scams start by paying small amounts for liking videos or rating hotels on Telegram, then ask you to deposit larger sums into 'prepaid VIP tasks' where your funds become trapped.",
            exampleScam = "“Earn Rs 5,000 daily from home by rating products! Join our Telegram group and pay Rs 2,000 to unlock Level 2.”",
            warningSigns = listOf(
                "Unsolicited WhatsApp/Telegram job offers promising high daily pay for simple clicks",
                "Requests to pay a registration, laptop, or 'prepaid task' deposit",
                "Pressure to recruit friends or invest more to withdraw earnings"
            ),
            safeActions = listOf(
                "Research the company on its official career website.",
                "Walk away immediately if any job requires you to deposit money."
            ),
            quiz = listOf(
                AcademyQuestion(
                    prompt = "A work-from-home Telegram group paid you Rs 200 yesterday and now asks for Rs 5,000 to unlock a bigger payout. What is this?",
                    options = listOf(
                        "A standard corporate promotion",
                        "A classic prepaid task scam—stop engaging immediately",
                        "A safe investment opportunity"
                    ),
                    correctIndex = 1,
                    explanation = "Small initial payouts are used to build false trust before stealing much larger deposits."
                )
            )
        ),
        AcademyModule(
            id = "mod_10_shopping_scams",
            number = 10,
            title = "Online Shopping Scams",
            subtitle = "Fake delivery fees, cloned stores, and refund traps",
            readMinutes = 3,
            shortLesson = "Beware heavily discounted unknown websites and SMS links asking for tiny 'redelivery fees'.",
            simpleExplanation = "Fake shopping sites copy popular brands with unrealistically low prices and accept only prepaid UPI without buyer protection. Fake courier SMS links also ask for a Rs 5–Rs 25 fee to capture your card details.",
            exampleScam = "“India Post: Your package is on hold due to incomplete address. Pay Rs 10 redelivery fee at this link.”",
            warningSigns = listOf(
                "Prices far below market value on unfamiliar websites",
                "Courier SMS asking for card details to pay a tiny fee",
                "Fake customer-care numbers found in search ads asking for UPI PIN for refunds"
            ),
            safeActions = listOf(
                "Track deliveries only inside the shopping app or official courier website.",
                "Use official in-app customer support for returns and refunds."
            ),
            quiz = listOf(
                AcademyQuestion(
                    prompt = "You receive an SMS asking you to enter card details for a Rs 12 courier address update. What should you do?",
                    options = listOf(
                        "Pay Rs 12 because the amount is very small",
                        "Ignore the link and check your order inside the official shopping app",
                        "Share your OTP so the parcel arrives faster"
                    ),
                    correctIndex = 1,
                    explanation = "Tiny fee links are designed to steal your full card details and OTP for large unauthorized charges."
                )
            )
        ),
        AcademyModule(
            id = "mod_11_prize_lottery",
            number = 11,
            title = "Prize & Lottery Messages",
            subtitle = "Spotting fake lucky draws and cashback claims",
            readMinutes = 2,
            shortLesson = "You cannot win a lottery or lucky draw you never entered—and real prizes never require advance fees.",
            simpleExplanation = "Scammers send audio clips, forged certificates, or WhatsApp graphics claiming you won lakhs in a TV show or festive draw, then demand processing fees, GST, or bank details.",
            exampleScam = "“Congratulations! Your mobile number won Rs 25 Lakh in KBC Lucky Draw. Pay Rs 3,500 processing fee today.”",
            warningSigns = listOf(
                "Claiming your phone number was randomly selected for a huge prize",
                "Demanding advance GST, processing, or transfer fees",
                "Requesting secrecy or immediate payment"
            ),
            safeActions = listOf(
                "Ignore and block unsolicited prize senders.",
                "Remind family members that genuine awards never charge upfront transfer fees."
            ),
            quiz = listOf(
                AcademyQuestion(
                    prompt = "If a prize message asks for a Rs 2,500 GST fee before sending Rs 10 Lakh, what should you do?",
                    options = listOf(
                        "Pay the fee quickly before the offer expires",
                        "Treat it as a scam and do not pay or reply",
                        "Send half the fee first to test it"
                    ),
                    correctIndex = 1,
                    explanation = "Advance-fee prize claims are always fraudulent."
                )
            )
        ),
        AcademyModule(
            id = "mod_12_family_habits",
            number = 12,
            title = "Safe Family Digital Habits",
            subtitle = "Building a supportive, shame-free family firewall",
            readMinutes = 3,
            shortLesson = "The strongest defense against scams is a family culture where anyone can ask for a second opinion without embarrassment.",
            simpleExplanation = "Scammers succeed when people feel rushed or ashamed to ask. Agree on a simple family habit: before making any urgent payment, clicking a bank link, or installing an app suggested by a caller, pause and ask a trusted family member.",
            exampleScam = "Agreeing as a family: “No one transfers money or shares an OTP during a phone call without pausing for 5 minutes first.”",
            warningSigns = listOf(
                "Hesitating to ask family because of fear or embarrassment",
                "Saving passwords or PINs in unencrypted chat notes",
                "Leaving unknown-source app installation enabled"
            ),
            safeActions = listOf(
                "Set up a consent-based Family Circle and Trusted Contacts in Kavach.",
                "Know India's 1930 cyber fraud helpline so everyone can act quickly if needed."
            ),
            quiz = listOf(
                AcademyQuestion(
                    prompt = "What makes a Family Circle most effective against scams?",
                    options = listOf(
                        "Secretly reading each other's private messages",
                        "Encouraging open, judgment-free second opinions whenever something feels urgent",
                        "Never using digital payments at all"
                    ),
                    correctIndex = 1,
                    explanation = "Respectful consent and open communication help everyone pause before acting."
                )
            )
        )
    )

    fun findById(id: String): AcademyModule? = modules.firstOrNull { it.id == id }
}
