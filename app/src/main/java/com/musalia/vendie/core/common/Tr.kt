package com.musalia.vendie.core.common

/**
 * The words on screen. English is written in the code and is also the lookup key;
 * anything without a Swahili entry stays in English. Values go in as {0}, {1}, {2}.
 */
object Tr {
    var language: String = "en"
}

fun tr(english: String, vararg args: Any?): String {
    var text = if (Tr.language == "sw") swahili[english] ?: english else english
    args.forEachIndexed { index, value -> text = text.replace("{$index}", value.toString()) }
    return text
}

internal val swahili: Map<String, String> = mapOf(
    "From {0}" to
        "Kutoka {0}",
    "Supplier (optional)" to
        "Msambazaji (si lazima)",
    "Total cost paid (optional)" to
        "Jumla uliyolipa (si lazima)",
    "A total cost updates this item's buying price." to
        "Ukiweka jumla, bei ya kununua ya bidhaa hii itabadilika.",
    "Receipt #{0}" to
        "Risiti #{0}",
    "Total: {0}" to
        "Jumla: {0}",
    "Not yet paid" to
        "Bado haijalipwa",
    "Customer: {0}" to
        "Mteja: {0}",
    "Share receipt" to
        "Tuma risiti",
    "What kind of business?" to
        "Ni biashara ya aina gani?",
    "Retail & Kiosk" to
        "Duka na Kioski",
    "Food & Produce" to
        "Chakula na Mazao",
    "Fashion & Mitumba" to
        "Mitindo na Mitumba",
    "Salon & Personal Care" to
        "Saluni na Urembo",
    "Repair & Maintenance" to
        "Ufundi na Matengenezo",
    "Freelancer & Services" to
        "Huduma Binafsi",
    "Workshop & Trades" to
        "Karakana na Ufundi",
    "SALES & LEDGER" to
        "MAUZO NA DAFTARI",
    "+ Record Sale" to
        "+ Rekodi Mauzo",
    "+ Expense" to
        "+ Matumizi",
    "Credit Accounts" to
        "Akaunti za Madeni",
    "Settle" to
        "Lipa",
    "Recent Ledger" to
        "Rekodi za Karibuni",
    "No transactions yet" to
        "Bado hakuna miamala",
    "Cancel" to
        "Ghairi",
    "Record Sale" to
        "Rekodi Mauzo",
    "No Stock" to
        "Bila bidhaa",
    "Amount paid now" to
        "Kiasi kilicholipwa sasa",
    "All cash" to
        "Yote taslimu",
    "All M-Pesa" to
        "Yote M-Pesa",
    "Cash" to
        "Taslimu",
    "Save" to
        "Hifadhi",
    "Record Expense" to
        "Rekodi Matumizi",
    "Bank" to
        "Benki",
    "Apply" to
        "Weka",
    "Keep it" to
        "Iache",
    "Cancel it" to
        "Ighairi",
    "Dismiss" to
        "Funga",
    "OK" to
        "Sawa",
    "Activity • {0}" to
        "Shughuli • {0}",
    "{0} open" to
        "{0} hazijalipwa",
    "Balance: {0} • {1}" to
        "Salio: {0} • {1}",
    "Record a sale or expense above to start tracking cashflow for {0}." to
        "Rekodi mauzo au matumizi hapo juu ili kufuatilia pesa za {0}.",
    "Sale total ({0})" to
        "Jumla ya mauzo ({0})",
    "Unpaid (Madeni): {0}" to
        "Haijalipwa (Madeni): {0}",
    "Change to give: {0}" to
        "Chenji ya kurudisha: {0}",
    "Amount ({0})" to
        "Kiasi ({0})",
    "Settle {0}" to
        "Lipa deni la {0}",
    "Open balance: {0}" to
        "Salio la deni: {0}",
    "Payment ({0})" to
        "Malipo ({0})",
    "Note (optional)" to
        "Maelezo (si lazima)",
    "Note (e.g., rent, packaging)" to
        "Maelezo (mfano kodi, vifungashio)",
    "Cancel this sale?" to
        "Ghairi mauzo haya?",
    "Cancel this expense?" to
        "Ghairi matumizi haya?",
    "{0} will be reversed. The original stays in your history." to
        "{0} itabatilishwa. Rekodi ya awali inabaki kwenye historia.",
    "Quantity" to
        "Idadi",
    "M-Pesa (recorded manually)" to
        "M-Pesa (unarekodi mwenyewe)",
    "M-Pesa reference (optional)" to
        "Kumbukumbu ya M-Pesa (si lazima)",
    "Customer name *" to
        "Jina la mteja *",
    "Phone (optional)" to
        "Simu (si lazima)",
    "Reason *" to
        "Sababu *",
    "OFFLINE-FIRST BUSINESS OS" to
        "MFUMO WA BIASHARA BILA MTANDAO",
    "Run better. Grow smarter. Connect further." to
        "Endesha vyema. Kua kwa busara. Ungana zaidi.",
    "Built for independent businesses" to
        "Imeundwa kwa biashara ndogo",
    "Track stock, daily sales, expenses, customer credit, and live cashflow — completely offline with zero subscriptions." to
        "Fuatilia bidhaa, mauzo ya kila siku, matumizi, madeni na mzunguko wa pesa — bila mtandao na bila ada.",
    "Create Account" to
        "Fungua Akaunti",
    "Sign In" to
        "Ingia",
    "Welcome back" to
        "Karibu tena",
    "Sign in to access your local businesses." to
        "Ingia ili uone biashara zako.",
    "Email" to
        "Barua pepe",
    "Password" to
        "Nenosiri",
    "Signing in..." to
        "Unaingia...",
    "Forgot password?" to
        "Umesahau nenosiri?",
    "Need an account? Create one" to
        "Huna akaunti? Fungua",
    "Create account" to
        "Fungua akaunti",
    "Your data stays on this device." to
        "Taarifa zako zinabaki kwenye simu hii.",
    "Full Name" to
        "Jina kamili",
    "Phone (needed to reset a password)" to
        "Simu (inahitajika kubadilisha nenosiri)",
    "Password (6+ chars)" to
        "Nenosiri (herufi 6+)",
    "Creating..." to
        "Inafungua...",
    "Already have an account? Sign in" to
        "Una akaunti? Ingia",
    "Reset password" to
        "Badilisha nenosiri",
    "Enter the email and phone number saved on this account." to
        "Weka barua pepe na namba ya simu iliyo kwenye akaunti hii.",
    "Account Email" to
        "Barua pepe ya akaunti",
    "Saved Phone" to
        "Simu iliyohifadhiwa",
    "New Password (6+ chars)" to
        "Nenosiri jipya (herufi 6+)",
    "Update Password" to
        "Badilisha Nenosiri",
    "Back to Sign In" to
        "Rudi kuingia",
    "CATALOG & STOCK" to
        "BIDHAA NA HIFADHI",
    "+ Item" to
        "+ Bidhaa",
    "No items yet" to
        "Bado hakuna bidhaa",
    "Service" to
        "Huduma",
    "Edit" to
        "Hariri",
    "Add stock" to
        "Ongeza",
    "Remove" to
        "Ondoa",
    "Recent Stock Movements" to
        "Mabadiliko ya Karibuni ya Bidhaa",
    "Removed item" to
        "Bidhaa iliyoondolewa",
    "Damaged" to
        "Imeharibika",
    "Count correction" to
        "Kurekebisha hesabu",
    "To sell an item, use Record Sale." to
        "Kuuza bidhaa, tumia Rekodi Mauzo.",
    "Product" to
        "Bidhaa",
    "Tap again to remove" to
        "Gusa tena kuondoa",
    "Remove item" to
        "Ondoa bidhaa",
    "{0} items • {1} low stock" to
        "Bidhaa {0} • {1} zinaisha",
    "Tap + Item to add products or services for {0}." to
        "Gusa + Bidhaa kuongeza bidhaa au huduma za {0}.",
    "Cost: {0}" to
        "Gharama: {0}",
    "{0} {1} • Low" to
        "{0} {1} • Inaisha",
    "{0} {1} in stock" to
        "{0} {1} zipo",
    "Add stock to {0}" to
        "Ongeza {0}",
    "Remove stock from {0}" to
        "Ondoa {0}",
    "Quantity ({0})" to
        "Idadi ({0})",
    "New item" to
        "Bidhaa mpya",
    "Edit item" to
        "Hariri bidhaa",
    "Selling price ({0})" to
        "Bei ya kuuza ({0})",
    "Cost price ({0}, optional)" to
        "Bei ya kununua ({0}, si lazima)",
    "Search products and services" to
        "Tafuta bidhaa na huduma",
    "Name" to
        "Jina",
    "Unit (pcs, pack, kg)" to
        "Kipimo (pcs, pakiti, kg)",
    "Opening stock" to
        "Idadi ya kuanzia",
    "Warn me when stock reaches" to
        "Nijulishe zikibaki",
    "SKU (optional)" to
        "Namba ya bidhaa (si lazima)",
    "ORDERS & JOBS" to
        "ODA NA KAZI",
    "+ New" to
        "+ Mpya",
    "Orders" to
        "Oda",
    "Jobs" to
        "Kazi",
    "Appointments" to
        "Miadi",
    "No work items yet" to
        "Bado hakuna oda wala kazi",
    "New Work Item" to
        "Oda au kazi mpya",
    "Title *" to
        "Kichwa *",
    "Customer (optional)" to
        "Mteja (si lazima)",
    "Estimate (optional)" to
        "Makadirio (si lazima)",
    "Due in how many days? (0 = today)" to
        "Baada ya siku ngapi? (0 = leo)",
    "All ({0})" to
        "Zote ({0})",
    "Track customer orders, repair jobs, or salon appointments for {0}." to
        "Fuatilia oda, kazi za ufundi au miadi ya {0}.",
    "Due {0}" to
        "Inahitajika {0}",
    "Order" to
        "Oda",
    "Job" to
        "Kazi",
    "Appointment" to
        "Miadi",
    "DIRECTORY" to
        "ORODHA",
    "+ Customer" to
        "+ Mteja",
    "+ Supplier" to
        "+ Msambazaji",
    "No customers yet" to
        "Bado hakuna wateja",
    "No suppliers yet" to
        "Bado hakuna wasambazaji",
    "Edit customer" to
        "Hariri mteja",
    "Edit supplier" to
        "Hariri msambazaji",
    "Name *" to
        "Jina *",
    "Phone" to
        "Simu",
    "What they supply" to
        "Wanasambaza nini",
    "Notes" to
        "Maelezo",
    "This customer owes money, so the name cannot change and they cannot be removed." to
        "Mteja huyu ana deni, kwa hivyo jina haliwezi kubadilishwa wala kuondolewa.",
    "New Customer" to
        "Mteja Mpya",
    "New Supplier" to
        "Msambazaji Mpya",
    "Supply focus (optional)" to
        "Anachosambaza (si lazima)",
    "Notes (optional)" to
        "Maelezo (si lazima)",
    "Customers ({0})" to
        "Wateja ({0})",
    "Suppliers ({0})" to
        "Wasambazaji ({0})",
    "Add repeat buyers or credit (Madeni) accounts for {0}." to
        "Ongeza wateja wa kawaida au wa madeni wa {0}.",
    "Track wholesalers, distributors, and stock vendors for {0}." to
        "Fuatilia wauzaji wa jumla na wasambazaji wa {0}.",
    "Owes {0}" to
        "Anadaiwa {0}",
    "WORKSPACE" to
        "BIASHARA",
    "Your account" to
        "Akaunti yako",
    "Active Businesses" to
        "Biashara zako",
    "Active" to
        "Inatumika",
    "Switch" to
        "Badilisha",
    "Team & Roles" to
        "Timu na Majukumu",
    "+ Add Member" to
        "+ Ongeza Mtu",
    "Add Another Business" to
        "Ongeza Biashara Nyingine",
    "Log Out" to
        "Toka",
    "Add Team Member" to
        "Ongeza mtu kwenye timu",
    "Add an existing local Vendie account by email." to
        "Ongeza akaunti ya Vendie iliyo kwenye simu hii kwa barua pepe.",
    "Member Email" to
        "Barua pepe ya mtu huyo",
    "Add" to
        "Ongeza",
    "MORE & SETTINGS" to
        "ZAIDI NA MIPANGILIO",
    "All local records saved offline" to
        "Rekodi zote zimehifadhiwa kwenye simu",
    "{0} change(s) queued for sync" to
        "Mabadiliko {0} yanasubiri kusawazishwa",
    "Account & Backup" to
        "Akaunti na Nakala",
    "Businesses, team, backup, log out" to
        "Biashara, timu, nakala, kutoka",
    "Customers & Suppliers" to
        "Wateja na Wasambazaji",
    "Manage business directory" to
        "Simamia orodha ya biashara",
    "Orders, Jobs & Appointments" to
        "Oda, Kazi na Miadi",
    "Track active work items" to
        "Fuatilia kazi zinazoendelea",
    "Vendie Coach" to
        "Mshauri wa Vendie",
    "Deterministic insights & cashflow" to
        "Ushauri kutoka rekodi zako",
    "Business Passport" to
        "Pasipoti ya Biashara",
    "Verification & consent controls" to
        "Uthibitisho na ruhusa",
    "Export Ledger (CSV)" to
        "Toa Daftari (CSV)",
    "Download offline backup copy" to
        "Pakua nakala ya rekodi",
    "DASHBOARD" to
        "MUHTASARI",
    "Sales today" to
        "Mauzo ya leo",
    "Inventory Health" to
        "Hali ya Bidhaa",
    "Quick Actions" to
        "Vitendo vya Haraka",
    "Stock" to
        "Bidhaa",
    "Reports and insights" to
        "Ripoti na uchambuzi",
    "Breakdown by payment method and inventory margin" to
        "Mchanganuo wa malipo na faida ya bidhaa",
    "{0} active items • {1} low stock" to
        "Bidhaa {0} zinatumika • {1} zinaisha",
    "Retail value: {0}" to
        "Thamani ya kuuza: {0}",
    "Expenses today" to
        "Matumizi ya leo",
    "Estimated profit" to
        "Faida inayokadiriwa",
    "All expenses" to
        "Matumizi yote",
    "Owed to you" to
        "Unaodai",
    "ANALYTICS" to
        "UCHAMBUZI",
    "On credit" to
        "Kwa deni",
    "Inventory Valuation" to
        "Thamani ya Bidhaa",
    "CSV Copied to Clipboard" to
        "CSV imenakiliwa",
    "Copy Ledger CSV Summary" to
        "Nakili Muhtasari wa CSV",
    "Insights • {0}" to
        "Uchambuzi • {0}",
    "{0} records in this period" to
        "Rekodi {0} katika kipindi hiki",
    "An estimate using each item's current cost price. Do not record stock purchases as expenses too, or they are counted twice." to
        "Makadirio kwa bei ya sasa ya kununua. Usirekodi manunuzi ya bidhaa kama matumizi pia, yatahesabiwa mara mbili.",
    " {0} of sales have no cost price, so profit may look too high." to
        " Mauzo ya {0} hayana bei ya kununua, kwa hivyo faida inaweza kuonekana kubwa kuliko halisi.",
    "Money" to
        "Pesa",
    "Sales" to
        "Mauzo",
    "Sold on credit" to
        "Mauzo ya deni",
    "Money received" to
        "Pesa zilizopokelewa",
    "Expenses" to
        "Matumizi",
    "Money received minus expenses" to
        "Pesa zilizopokelewa toa matumizi",
    "Customers owe you (all time)" to
        "Wateja wanadaiwa (jumla)",
    "Cost of goods sold" to
        "Gharama ya bidhaa zilizouzwa",
    "Best sellers" to
        "Zinazouzwa zaidi",
    "Top customers" to
        "Wateja wakuu",
    "How you were paid" to
        "Jinsi ulivyolipwa",
    "Cost Value" to
        "Thamani ya kununua",
    "Retail Value" to
        "Thamani ya kuuza",
    "Est. Potential Margin" to
        "Faida inayotarajiwa",
    "Today" to
        "Leo",
    "7 days" to
        "Siku 7",
    "30 days" to
        "Siku 30",
    "All" to
        "Zote",
    "7 Days" to
        "Siku 7",
    "30 Days" to
        "Siku 30",
    "VENDIE COACH" to
        "MSHAURI WA VENDIE",
    "Deterministic insights from your recorded ledger." to
        "Ushauri kutoka kwa rekodi zako.",
    "{0} offline change(s) pending sync." to
        "Mabadiliko {0} yanasubiri kusawazishwa.",
    "Summary ({0})" to
        "Muhtasari ({0})",
    "{0} ledger entry(ies) included" to
        "Rekodi {0} zimejumuishwa",
    "Source: {0}" to
        "Chanzo: {0}",
    "Credit repaid" to
        "Madeni yaliyolipwa",
    "Net cashflow" to
        "Pesa halisi",
    "HIGH" to
        "UHAKIKA",
    "MEDIUM" to
        "WASTANI",
    "INSUFFICIENT DATA" to
        "DATA HAITOSHI",
    "Not enough data yet" to
        "Bado data haitoshi",
    "Negative net cashflow" to
        "Pesa zinatoka zaidi ya zinazoingia",
    "Positive net cashflow" to
        "Pesa zinazoingia ni zaidi",
    "Unpaid customer credit" to
        "Madeni ya wateja hayajalipwa",
    "Low-stock alert" to
        "Bidhaa zinaisha",
    "Catalog inventory" to
        "Orodha ya bidhaa",
    "Record sales and expenses in {0} to unlock deterministic business insights." to
        "Rekodi mauzo na matumizi ({0}) ili upate ushauri.",
    "Ledger ({0})" to
        "Daftari ({0})",
    "Recorded expenses exceed recorded inflows for {0}." to
        "Matumizi yamezidi pesa zilizoingia ({0}).",
    "Recorded sales and repayments exceed recorded expenses for {0}." to
        "Mauzo na malipo yamezidi matumizi ({0}).",
    "Ledger summary ({0}, {1} entries)" to
        "Muhtasari wa daftari ({0}, rekodi {1})",
    "Open Madeni balances remain outstanding and reduce available cash ({0})." to
        "Madeni ambayo hayajalipwa yanapunguza pesa mkononi ({0}).",
    "Credit accounts ({0})" to
        "Akaunti za madeni ({0})",
    "{0} active catalog item(s) are at or below their low-stock threshold." to
        "Bidhaa {0} zimefikia au kupungua kiwango cha tahadhari.",
    "BUSINESS PASSPORT" to
        "PASIPOTI YA BIASHARA",
    "Private by default. Nothing in your Business Passport is shared without your explicit consent." to
        "Ni siri. Hakuna kitu kinachoshirikiwa bila ruhusa yako.",
    "Verification Status" to
        "Hali ya Uthibitisho",
    "Performance indicators eligible" to
        "Vipimo vya utendaji vinastahili",
    "Sharing & Consent" to
        "Kushiriki na Ruhusa",
    "YES" to
        "NDIYO",
    "NO" to
        "HAPANA",
    "Identity verification" to
        "Uthibitisho wa utambulisho",
    "Business activity verification" to
        "Uthibitisho wa shughuli za biashara",
    "Share business location" to
        "Shiriki mahali biashara ilipo",
    "Share operating history" to
        "Shiriki historia ya biashara",
    "Share performance indicators" to
        "Shiriki vipimo vya utendaji",
    "Share contact details" to
        "Shiriki mawasiliano",
    "UNVERIFIED" to
        "HAIJATHIBITISHWA",
    "PENDING" to
        "INASUBIRI",
    "VERIFIED" to
        "IMETHIBITISHWA",
    "ONBOARDING" to
        "KUANZA",
    "Set up your business" to
        "Sajili biashara yako",
    "Every catalog item, sale, expense, and credit balance stays strictly scoped to this business." to
        "Bidhaa, mauzo, matumizi na madeni yote yanabaki ndani ya biashara hii pekee.",
    "Business Name" to
        "Jina la biashara",
    "Category" to
        "Aina ya biashara",
    "Country" to
        "Nchi",
    "Currency Code" to
        "Alama ya sarafu",
    "Location / Market (optional)" to
        "Mahali / Soko (si lazima)",
    "Description (optional)" to
        "Maelezo (si lazima)",
    "Saving..." to
        "Inahifadhi...",
    "Create Business" to
        "Sajili Biashara",
    "Back up data" to
        "Hifadhi nakala",
    "Restore backup" to
        "Rudisha nakala",
    "Restore this backup?" to
        "Rudisha nakala hii?",
    "Everything now in the app will be replaced by the backup. The app will restart and you will sign in again." to
        "Kila kitu kwenye programu kitabadilishwa na nakala hii. Programu itaanza upya na utaingia tena.",
    "Replace and restore" to
        "Badilisha na urudishe",
    "Backup saved." to
        "Nakala imehifadhiwa.",
    "Backup failed: {0}" to
        "Imeshindwa kuhifadhi nakala: {0}",
    "Restore failed: {0}" to
        "Imeshindwa kurudisha: {0}",
    "The database is busy. Try again." to
        "Hifadhidata ina shughuli. Jaribu tena.",
    "Could not open that location." to
        "Imeshindwa kufungua mahali hapo.",
    "Could not read that file." to
        "Imeshindwa kusoma faili hiyo.",
    "That file is not a Vendie backup that this app can read." to
        "Faili hiyo si nakala ya Vendie inayosomeka.",
    "Saved {0} ({1} rows)" to
        "Imehifadhiwa {0} (safu {1})",
    "Home" to
        "Nyumbani",
    "Business" to
        "Biashara",
    "Activity" to
        "Shughuli",
    "Insights" to
        "Uchambuzi",
    "More" to
        "Zaidi",
    "Back" to
        "Rudi",
    "More & Settings" to
        "Zaidi na Mipangilio",
    "Orders & Jobs" to
        "Oda na Kazi",
    "Opportunities" to
        "Fursa",
    "Offline-first mode active" to
        "Unafanya kazi bila mtandao",
    "{0} queued" to
        "{0} zinasubiri",
    "SALE" to
        "MAUZO",
    "EXPENSE" to
        "MATUMIZI",
    "CREDIT PAYMENT" to
        "MALIPO YA DENI",
    "CASH" to
        "TASLIMU",
    "MOBILE MONEY" to
        "M-PESA",
    "BANK TRANSFER" to
        "BENKI",
    "CREDIT" to
        "DENI",
    "OPEN" to
        "HAIJALIPWA",
    "PARTIAL" to
        "IMELIPWA KIASI",
    "SETTLED" to
        "IMEMALIZIKA",
    "RESTOCK" to
        "KUONGEZA",
    "SALE DEDUCTION" to
        "IMEUZWA",
    "ADJUSTMENT" to
        "MAREKEBISHO",
    "WASTAGE" to
        "IMEHARIBIKA",
    "ORDER" to
        "ODA",
    "JOB" to
        "KAZI",
    "APPOINTMENT" to
        "MIADI",
    "IN PROGRESS" to
        "INAENDELEA",
    "COMPLETED" to
        "IMEKAMILIKA",
    "CANCELLED" to
        "IMEGHAIRIWA",
    "OWNER" to
        "MMILIKI",
    "MANAGER" to
        "MENEJA",
    "ATTENDANT" to
        "MHUDUMU",
    "Sale ledger deduction" to
        "Imeuzwa",
    "Credit repayment" to
        "Malipo ya deni",
    "Sale cancelled" to
        "Mauzo yameghairiwa",
    "Enter a valid sale amount." to
        "Weka kiasi sahihi cha mauzo.",
    "Enter a valid quantity." to
        "Weka idadi sahihi.",
    "Recorded sale" to
        "Mauzo yamerekodiwa",
    "Enter a valid cash amount." to
        "Weka kiasi sahihi cha taslimu.",
    "Enter a valid M-Pesa amount." to
        "Weka kiasi sahihi cha M-Pesa.",
    "Enter a valid bank amount." to
        "Weka kiasi sahihi cha benki.",
    "Invalid payment." to
        "Malipo si sahihi.",
    "Enter a valid expense amount." to
        "Weka kiasi sahihi cha matumizi.",
    "Recorded expense" to
        "Matumizi yamerekodiwa",
    "Enter a valid payment amount." to
        "Weka kiasi sahihi cha malipo.",
    "Cancelled" to
        "Imeghairiwa",
    "Password updated locally. Sign in with your new password." to
        "Nenosiri limebadilishwa. Ingia kwa nenosiri jipya.",
    "Enter a valid cost price." to
        "Weka bei sahihi ya kununua.",
    "Enter a valid selling price." to
        "Weka bei sahihi ya kuuza.",
    "Enter a valid opening quantity." to
        "Weka idadi sahihi ya kuanzia.",
    "Enter a valid low-stock threshold." to
        "Weka kiwango sahihi cha tahadhari.",
    "Enter a valid low-stock level." to
        "Weka kiwango sahihi cha tahadhari.",
    "Saved changes" to
        "Mabadiliko yamehifadhiwa",
    "Item removed" to
        "Bidhaa imeondolewa",
    "Customer saved." to
        "Mteja amehifadhiwa.",
    "Supplier saved." to
        "Msambazaji amehifadhiwa.",
    "Removed." to
        "Imeondolewa.",
    "Saved." to
        "Imehifadhiwa.",
    "Item added." to
        "Imeongezwa.",
    "Could not update work item status." to
        "Imeshindwa kubadilisha hali.",
    "Cancelled." to
        "Imeghairiwa.",
    "Team member added" to
        "Mtu ameongezwa kwenye timu",
    "Amount must be greater than zero." to
        "Kiasi lazima kizidi sifuri.",
    "Quantity must be greater than zero." to
        "Idadi lazima izidi sifuri.",
    "Customer name is required for credit repayments." to
        "Jina la mteja linahitajika kwa malipo ya deni.",
    "Business name must be at least 2 characters." to
        "Jina la biashara liwe na angalau herufi 2.",
    "Business category is required." to
        "Aina ya biashara inahitajika.",
    "Currency code must be a 3-letter ISO code (e.g., KES)." to
        "Alama ya sarafu iwe herufi 3 (mfano KES).",
    "Sale amount must be greater than zero." to
        "Kiasi cha mauzo lazima kizidi sifuri.",
    "Payments cannot be negative." to
        "Malipo hayawezi kuwa chini ya sifuri.",
    "M-Pesa and bank payments are more than the sale total." to
        "Malipo ya M-Pesa na benki yamezidi jumla ya mauzo.",
    "Work item title is required." to
        "Kichwa kinahitajika.",
    "Estimated amount cannot be negative." to
        "Makadirio hayawezi kuwa chini ya sifuri.",
    "Item name is required." to
        "Jina la bidhaa linahitajika.",
    "Prices cannot be negative." to
        "Bei haiwezi kuwa chini ya sifuri.",
    "Quantities cannot be negative." to
        "Idadi haiwezi kuwa chini ya sifuri.",
    "Values cannot be negative." to
        "Thamani haiwezi kuwa chini ya sifuri.",
    "Item not found in active business." to
        "Bidhaa haipatikani katika biashara hii.",
    "Restock quantity must be positive." to
        "Idadi ya kuongeza lazima izidi sifuri.",
    "Quantity must be positive." to
        "Idadi lazima izidi sifuri.",
    "Adjustment cannot be zero." to
        "Marekebisho hayawezi kuwa sifuri.",
    "Enter a valid email address." to
        "Weka barua pepe sahihi.",
    "Cannot assign OWNER role here." to
        "Huwezi kumpa mtu umiliki hapa.",
    "Owner role cannot be changed." to
        "Jukumu la mmiliki haliwezi kubadilishwa.",
    "Cannot promote to OWNER here." to
        "Huwezi kumfanya mmiliki hapa.",
    "Owner cannot be removed." to
        "Mmiliki hawezi kuondolewa.",
    "Enter your full name." to
        "Weka jina lako kamili.",
    "Password must be at least 6 characters." to
        "Nenosiri liwe na angalau herufi 6.",
    "An account with this email already exists." to
        "Akaunti yenye barua pepe hii tayari ipo.",
    "Account already exists for this email." to
        "Akaunti yenye barua pepe hii tayari ipo.",
    "No local account found for that email." to
        "Hakuna akaunti yenye barua pepe hiyo.",
    "Incorrect password." to
        "Nenosiri si sahihi.",
    "New password must be at least 6 characters." to
        "Nenosiri jipya liwe na angalau herufi 6.",
    "This account has no saved phone number, so the password cannot be reset." to
        "Akaunti hii haina namba ya simu, nenosiri haliwezi kubadilishwa.",
    "Enter the phone number saved on this account." to
        "Weka namba ya simu iliyo kwenye akaunti hii.",
    "Business name is required." to
        "Jina la biashara linahitajika.",
    "Customer name is required." to
        "Jina la mteja linahitajika.",
    "Supplier name is required." to
        "Jina la msambazaji linahitajika.",
    "Invalid split payment." to
        "Malipo yaliyogawanywa si sahihi.",
    "Customer name is required for credit sales." to
        "Jina la mteja linahitajika kwa mauzo ya deni.",
    "Selected item not found in active business." to
        "Bidhaa uliyochagua haipatikani.",
    "Payments do not add up to the sale total." to
        "Malipo hayalingani na jumla ya mauzo.",
    "Enter the customer name for the unpaid balance." to
        "Weka jina la mteja kwa salio ambalo halijalipwa.",
    "Enter a reason." to
        "Weka sababu.",
    "Record not found." to
        "Rekodi haipatikani.",
    "This record cannot be cancelled." to
        "Rekodi hii haiwezi kughairiwa.",
    "Customer not found." to
        "Mteja hapatikani.",
    "Customer debt account not found." to
        "Akaunti ya deni ya mteja haipatikani.",
    "This was already cancelled." to
        "Hii tayari imeghairiwa.",
    "Expense amount must be greater than zero." to
        "Kiasi cha matumizi lazima kizidi sifuri.",
    "Payment amount must be greater than zero." to
        "Kiasi cha malipo lazima kizidi sifuri.",
    "Credit account not found." to
        "Akaunti ya deni haipatikani.",
    "This credit account is already settled." to
        "Deni hili tayari limelipwa.",
    "Payment is more than the balance owed." to
        "Malipo yamezidi deni.",
    "Updated {0} ({1})" to
        "Imebadilishwa: {0} ({1})",
    "Added {0}" to
        "{0} imeongezwa",
    "Updated {0}: {1} {2}" to
        "{0} sasa: {1} {2}",
    "Updated {0} to {1}" to
        "{0} sasa ni {1}",
    "Removed {0}" to
        "{0} ameondolewa",
    "Insufficient stock ({0} {1} available)." to
        "Bidhaa hazitoshi (zipo {0} {1}).",
    "Insufficient stock for {0} ({1} {2} left)." to
        "{0} hazitoshi (zimebaki {1} {2}).",
    "{0} has already paid part of this debt, so it cannot be cancelled yet." to
        "{0} ameshalipa sehemu ya deni, haliwezi kughairiwa bado.",
    "No local account found for {0}. Create that account first." to
        "Hakuna akaunti ya {0}. Fungua akaunti hiyo kwanza.",
    "{0} is already on this team." to
        "{0} tayari yumo kwenye timu."
)
