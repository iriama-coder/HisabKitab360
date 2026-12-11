package com.example.data.model

enum class UserPersona(
    val title: String,
    val subtitle: String,
    val iconEmoji: String,
    val defaultCategories: List<String>
) {
    STUDENT(
        title = "Student",
        subtitle = "Pocket money, hostel, books, chai kharcha",
        iconEmoji = "🎓",
        defaultCategories = listOf("Chai & Sutta", "Hostel / Canteen", "Books & Xerox", "Tuition Fee", "Mobile Package", "Pocket Money")
    ),
    FREELANCER(
        title = "Freelancer",
        subtitle = "Client invoices, tech tools, remote earnings",
        iconEmoji = "💻",
        defaultCategories = listOf("Client Project", "Upwork / Fiverr", "Software Subscriptions", "Co-working Space", "Hardware & Gear", "Internet Bill")
    ),
    OFFICE_WORKER(
        title = "Office Worker",
        subtitle = "Monthly salary, house rent, groceries, commute",
        iconEmoji = "💼",
        defaultCategories = listOf("Monthly Salary", "House Rent", "Groceries & Rashan", "Electricity / Gas", "Petrol & Commute", "Family & Kids")
    ),
    ENTREPRENEUR(
        title = "Entrepreneur",
        subtitle = "Cash flow, marketing, payroll, vendor dues",
        iconEmoji = "🚀",
        defaultCategories = listOf("Product Sales", "Marketing & Ads", "Team Payroll", "Vendor Dues", "Office Supplies", "Client Advance")
    ),
    SHOPKEEPER(
        title = "Shopkeeper / Dukan",
        subtitle = "Daily galla cash in/out, customer udhar, wholesale",
        iconEmoji = "🏪",
        defaultCategories = listOf("Daily Galla (Sales)", "Wholesale Purchase", "Shop Rent", "Bijli Bill", "Labour / Chotu Kharcha", "Customer Udhar Vasooli")
    )
}

enum class AppLanguage(val label: String) {
    HINGLISH("Roman Urdu / Hinglish"),
    ENGLISH("English"),
    URDU("اردو / Nastaliq")
}

enum class TransactionType {
    INCOME,
    EXPENSE
}

enum class PaymentMethod(val label: String, val iconEmoji: String) {
    CASH("Cash", "💵"),
    JAZZCASH("JazzCash", "📱"),
    EASYPAISA("Easypaisa", "🟢"),
    BANK("Bank Transfer", "🏦"),
    CARD("Debit / Credit Card", "💳"),
    RAAST("Raast", "⚡")
}

enum class UdharType(val labelRoman: String, val labelEnglish: String) {
    RECEIVABLE("Udhar Dena Hai (You will get)", "Receivable (Customer owes you)"),
    PAYABLE("Udhar Lena Hai (You owe)", "Payable (You owe them)")
}
