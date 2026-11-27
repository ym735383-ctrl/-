package com.example.localization

import android.os.Build
import com.example.model.AppetiteLevel
import com.example.model.EventStyle
import com.example.model.ExpiryState
import com.example.model.HouseholdRole
import com.example.model.LeftoverLevel
import com.example.model.MealSlot
import com.example.model.NumeralStyle
import com.example.model.PantryEventType
import com.example.model.StorageLocation
import com.example.model.WasteReason
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

data class QadrStrings(
    val appName: String,
    val brandTagline: String,
    val arabicLabel: String,
    val englishLabel: String,
    val skip: String,
    val next: String,
    val back: String,
    val getStarted: String,
    val signInWithGoogle: String,
    val signOut: String,
    val onboardingTitle1: String,
    val onboardingDesc1: String,
    val onboardingTitle2: String,
    val onboardingDesc2: String,
    val onboardingTitle3: String,
    val onboardingDesc3: String,
    val setupHouseholdTitle: String,
    val createHouseholdTab: String,
    val joinHouseholdTab: String,
    val householdNameLabel: String,
    val adultsLabel: String,
    val childrenLabel: String,
    val teensLabel: String,
    val starterPantryTitle: String,
    val createAndEnter: String,
    val inviteCodeLabel: String,
    val joinHouseholdBtn: String,
    // Navigation tabs
    val navHome: String,
    val navPantry: String,
    val navPlan: String,
    val navShop: String,
    val navInsights: String,
    // Quick actions
    val addItem: String,
    val scanReceipt: String,
    val forecastMeal: String,
    val shoppingList: String,
    val voiceOrQuickAdd: String,
    val parseAndAdd: String,
    // Home
    val greetingMorning: String,
    val greetingAfternoon: String,
    val greetingEvening: String,
    val useSoonTitle: String,
    val todaysSuggestionTitle: String,
    val whyThisSuggestion: String,
    val lowStockTitle: String,
    val weeklySummaryTitle: String,
    val savedThisMonth: String,
    val wastePrevented: String,
    val notificationsTitle: String,
    val snooze1d: String,
    val snooze3d: String,
    val allFreshMessage: String,
    val offlineBanner: String,
    // Pantry
    val searchPantryHint: String,
    val allFilter: String,
    val expiringSoonFilter: String,
    val lowStockFilter: String,
    val emptyPantryTitle: String,
    val emptyPantryDesc: String,
    val useAction: String,
    val finishAction: String,
    val freezeAction: String,
    val moveAction: String,
    val discardWasteAction: String,
    val editAction: String,
    val deleteAction: String,
    val suggestedBadge: String,
    val openedBadge: String,
    val historyTimeline: String,
    val bulkSelect: String,
    val bulkSelectedCount: String,
    val undo: String,
    val save: String,
    val cancel: String,
    val confirm: String,
    val itemNameLabel: String,
    val quantityLabel: String,
    val unitLabel: String,
    val locationLabel: String,
    val categoryLabel: String,
    val priceOptionalLabel: String,
    val brandOptionalLabel: String,
    val notesOptionalLabel: String,
    val barcodeOptionalLabel: String,
    val lookupBarcode: String,
    val advancedDetails: String,
    val expiryDateLabel: String,
    val daysOutSuffix: String,
    val wasteReasonPrompt: String,
    val viewerReadOnlyNotice: String,
    // Plan & Recipes & Forecast
    val tabRecipes: String,
    val tabForecast: String,
    val tabWeeklyPlan: String,
    val searchRecipesHint: String,
    val canICookThis: String,
    val ingredientsAvailablePct: String,
    val missingItemsLabel: String,
    val addMissingToList: String,
    val substitutionsLabel: String,
    val cookThisBtn: String,
    val confirmCookFefo: String,
    val servingsLabel: String,
    val estimateNutritionLabel: String,
    val importRecipeText: String,
    val pasteRecipeHint: String,
    val parseWithGemini: String,
    val newRecipeBtn: String,
    val forecastTitle: String,
    val appetiteLabel: String,
    val guestModeToggle: String,
    val eventStyleLabel: String,
    val safetyMarginLabel: String,
    val calculateForecast: String,
    val confidenceLabel: String,
    val logMealFeedbackTitle: String,
    val leftoverQuestion: String,
    val weeklyPlanTitle: String,
    val generateWeekShoppingList: String,
    val assignRecipe: String,
    // Shop & Receipts
    val addShoppingItemHint: String,
    val completeTripBtn: String,
    val confirmTripTitle: String,
    val storeNameLabel: String,
    val manualReceiptBtn: String,
    val receiptOcrGeminiBtn: String,
    val receiptOcrDemoBtn: String,
    val demoModeBadge: String,
    val reviewReceiptTitle: String,
    val purchaseHistoryTitle: String,
    val emptyShopTitle: String,
    val emptyShopDesc: String,
    // Insights
    val overviewTitle: String,
    val wasteBreakdownTitle: String,
    val spendingTrendTitle: String,
    val zeroWasteStreakTitle: String,
    val exportJsonBtn: String,
    val exportCsvBtn: String,
    val shareSummaryBtn: String,
    // Settings & Household
    val settingsTitle: String,
    val householdMembersTitle: String,
    val inviteCodeShareLabel: String,
    val languageSetting: String,
    val themeSetting: String,
    val numeralsSetting: String,
    val currencySetting: String,
    val hijriToggle: String,
    val alertWindowLabel: String,
    val quietHoursToggle: String,
    val aiKitchenCompanion: String,
    val askAiHint: String,
    val retry: String,
    val loading: String,
    val deleteAccountData: String,
    val deleteConfirmMessage: String,
    val quickOpenLocal: String,
    val localModeBanner: String,
    val connectGoogleBtn: String,
    val simpleLoginSubtitle: String,
    val howItWorks: String
)

val ArabicStrings = QadrStrings(
    appName = "قَدْر AI",
    brandTagline = "كل شيءٍ بمقدار — اشترِ بقدر، اطبخ بقدر، ولا تهدر شيئاً",
    arabicLabel = "العربية",
    englishLabel = "English",
    skip = "تخطي",
    next = "التالي",
    back = "رجوع",
    getStarted = "ابدأ الآن",
    signInWithGoogle = "تسجيل الدخول بحساب Google",
    signOut = "تسجيل الخروج",
    onboardingTitle1 = "مخزون منزلك بوضوح وهدوء",
    onboardingDesc1 = "تتبّع ما في الثلاجة والفريزر والمؤونة خلال ثوانٍ مع تواريخ صلاحية مقترحة ذكياً.",
    onboardingTitle2 = "اطبخ بالكمية المناسبة لأسرتك",
    onboardingDesc2 = "توقّع الكميات يتعلّم من ملاحظاتك بعد كل وجبة ليقترح المقدار الأدق دون فائض.",
    onboardingTitle3 = "تسوّق أذكى ووفّر أكثر",
    onboardingDesc3 = "حوّل النواقص والوجبات إلى قائمة تسوق مرتبة، وراقب التوفير الشهري بالريال والكمية.",
    setupHouseholdTitle = "إعداد المنزل",
    createHouseholdTab = "إنشاء منزل جديد",
    joinHouseholdTab = "انضمام برمز دعوة",
    householdNameLabel = "اسم المنزل (مثلاً: بيت المنصور)",
    adultsLabel = "البالغون",
    childrenLabel = "الأطفال",
    teensLabel = "اليافعون",
    starterPantryTitle = "أضف أساسيات سريعة للبدء (اختياري)",
    createAndEnter = "إنشاء المنزل والبدء",
    inviteCodeLabel = "رمز الدعوة (مثلاً QADR4829)",
    joinHouseholdBtn = "انضم للمنزل",
    navHome = "الرئيسية",
    navPantry = "المخزون",
    navPlan = "التخطيط",
    navShop = "التسوق",
    navInsights = "التقارير",
    addItem = "إضافة صنف",
    scanReceipt = "مسح فاتورة",
    forecastMeal = "تقدير الكمية",
    shoppingList = "قائمة التسوق",
    voiceOrQuickAdd = "إضافة سريعة (مثلاً: أضف 2 كيلو أرز بسمتي)",
    parseAndAdd = "تحليل وإضافة",
    greetingMorning = "صباح الخير والبركة",
    greetingAfternoon = "طاب يومك",
    greetingEvening = "مساء الخير",
    useSoonTitle = "تحتاج انتباهاً قريباً",
    todaysSuggestionTitle = "اقتراح اليوم",
    whyThisSuggestion = "لماذا هذا الاقتراح؟",
    lowStockTitle = "أوشكت على النفاد",
    weeklySummaryTitle = "ملخص الأسبوع",
    savedThisMonth = "وفّر المنزل",
    wastePrevented = "تم تجنّب هدره",
    notificationsTitle = "مركز التنبيهات",
    snooze1d = "تأجيل يوم",
    snooze3d = "تأجيل ٣ أيام",
    allFreshMessage = "مخزونك متوازن! لا توجد أصناف قريبة الانتهاء اليوم.",
    offlineBanner = "وضع عدم الاتصال — التعديلات محفوظة وستُزامَن تلقائياً",
    searchPantryHint = "ابحث في الثلاجة أو المؤونة...",
    allFilter = "الكل",
    expiringSoonFilter = "قريبة الانتهاء",
    lowStockFilter = "ناقص",
    emptyPantryTitle = "مطبخك جاهز للبداية",
    emptyPantryDesc = "أضف أول صنف أو امسح فاتورة لتبدأ متابعة الصلاحية والكميات.",
    useAction = "استخدام",
    finishAction = "انتهى",
    freezeAction = "تجميد",
    moveAction = "نقل",
    discardWasteAction = "تسجيل هدر",
    editAction = "تعديل",
    deleteAction = "حذف",
    suggestedBadge = "مقترح",
    openedBadge = "مفتوح",
    historyTimeline = "سجل النشاط",
    bulkSelect = "تحديد متعدد",
    bulkSelectedCount = "محدد",
    undo = "تراجع",
    save = "حفظ",
    cancel = "إلغاء",
    confirm = "تأكيد",
    itemNameLabel = "اسم الصنف",
    quantityLabel = "الكمية",
    unitLabel = "الوحدة",
    locationLabel = "مكان الحفظ",
    categoryLabel = "التصنيف",
    priceOptionalLabel = "السعر المدفوع (اختياري)",
    brandOptionalLabel = "العلامة التجارية (اختياري)",
    notesOptionalLabel = "ملاحظات (اختياري)",
    barcodeOptionalLabel = "الباركود (اختياري)",
    lookupBarcode = "بحث",
    advancedDetails = "تفاصيل إضافية",
    expiryDateLabel = "الصلاحية المتبقية (أيام)",
    daysOutSuffix = "أيام",
    wasteReasonPrompt = "ما سبب الاستغناء عن الصنف؟ (دون أي لوم، لتحسين التوقعات)",
    viewerReadOnlyNotice = "وضع المشاهدة فقط — التعديل متاح لأعضاء المنزل المحررين.",
    tabRecipes = "الوصفات",
    tabForecast = "تقدير الكمية",
    tabWeeklyPlan = "جدول الأسبوع",
    searchRecipesHint = "ابحث عن كبسة، برياني، شوربة...",
    canICookThis = "هل يمكنني طبخها؟",
    ingredientsAvailablePct = "متوفر في مطبخك",
    missingItemsLabel = "المكونات الناقصة",
    addMissingToList = "أضف النواقص للتسوق",
    substitutionsLabel = "بدائل مقترحة",
    cookThisBtn = "اطبخ هذه الوصفة",
    confirmCookFefo = "سيتم خصم المكونات حسب الأقدم صلاحية أولاً (FEFO):",
    servingsLabel = "عدد الحصص",
    estimateNutritionLabel = "قيم غذائية تقديرية للحصة",
    importRecipeText = "استيراد وصفة بالنص",
    pasteRecipeHint = "الصق نص وصفة بالعربية أو الإنجليزية...",
    parseWithGemini = "تحليل الوصفة بـ QADR AI",
    newRecipeBtn = "وصفة جديدة",
    forecastTitle = "كم أطبخ أو أشتري؟",
    appetiteLabel = "مستوى الشهية",
    guestModeToggle = "وضع الضيوف والمناسبات",
    eventStyleLabel = "نوع الضيافة",
    safetyMarginLabel = "هامش الأمان",
    calculateForecast = "احسب المقادير المناسبة",
    confidenceLabel = "مستوى الثقة",
    logMealFeedbackTitle = "تقييم كمية الوجبة",
    leftoverQuestion = "كم تبقّى بعد الوجبة؟",
    weeklyPlanTitle = "خطة وجبات الأسبوع",
    generateWeekShoppingList = "توليد قائمة تسوق الأسبوع",
    assignRecipe = "اختر وصفة",
    addShoppingItemHint = "أضف غرضاً للتسوق...",
    completeTripBtn = "إنهاء رحلة التسوق",
    confirmTripTitle = "مراجعة المشتريات وإضافتها للمخزون",
    storeNameLabel = "اسم المتجر",
    manualReceiptBtn = "إدخال فاتورة يدوياً",
    receiptOcrGeminiBtn = "قراءة صورة الفاتورة (AI)",
    receiptOcrDemoBtn = "تجربة فاتورة (وضع تجريبي)",
    demoModeBadge = "وضع التجربة",
    reviewReceiptTitle = "مراجعة بنود الفاتورة قبل الحفظ",
    purchaseHistoryTitle = "سجل المشتريات والأسعار",
    emptyShopTitle = "قائمة التسوق فارغة",
    emptyShopDesc = "أضف احتياجاتك يدوياً أو انقل النواقص من الوصفات والمخزون.",
    overviewTitle = "نظرة عامة",
    wasteBreakdownTitle = "تحليل الفاقد حسب السبب",
    spendingTrendTitle = "الإنفاق والتوفير التقديري",
    zeroWasteStreakTitle = "إنجازات المنزل المستمرة",
    exportJsonBtn = "تصدير JSON",
    exportCsvBtn = "تصدير CSV",
    shareSummaryBtn = "مشاركة الملخص الشهري",
    settingsTitle = "الإعدادات والمنزل",
    householdMembersTitle = "أعضاء المنزل والأدوار",
    inviteCodeShareLabel = "رمز دعوة المنزل",
    languageSetting = "اللغة",
    themeSetting = "المظهر",
    numeralsSetting = "الأرقام",
    currencySetting = "العملة",
    hijriToggle = "عرض التاريخ الهجري",
    alertWindowLabel = "التنبيه قبل الانتهاء بـ",
    quietHoursToggle = "ساعات الهدوء",
    aiKitchenCompanion = "مساعد المطبخ الذكي",
    askAiHint = "اسأل عن وصفة لما أوشك على الانتهاء أو بدائل...",
    retry = "إعادة المحاولة",
    loading = "جارٍ التحميل...",
    deleteAccountData = "حذف بياناتي وخروج",
    deleteConfirmMessage = "سيتم مسح ملفك الشخصي وإزالة عضويتك أو حذف منزلك إذا كنت المالك الوحيد.",
    quickOpenLocal = "فتح التطبيق مباشرة (بدون تسجيل)",
    localModeBanner = "وضع محلي تجريبي — التعديلات على الجهاز فقط",
    connectGoogleBtn = "حفظ ومزامنة بـ Google",
    simpleLoginSubtitle = "اضغط للدخول بحساب Google ومزامنة مطبخ أسرتك، أو افتح التطبيق مباشرة للتجربة الفورية.",
    howItWorks = "كيف يعمل قَدْر؟"
)

val EnglishStrings = QadrStrings(
    appName = "QADR AI",
    brandTagline = "Everything in its right measure — buy right, cook right, waste nothing",
    arabicLabel = "العربية",
    englishLabel = "English",
    skip = "Skip",
    next = "Next",
    back = "Back",
    getStarted = "Get Started",
    signInWithGoogle = "Sign in with Google",
    signOut = "Sign out",
    onboardingTitle1 = "Your kitchen inventory, calm and clear",
    onboardingDesc1 = "Track fridge, freezer, and pantry items in seconds with smart suggested expiry dates.",
    onboardingTitle2 = "Cook the exact right amount",
    onboardingDesc2 = "Meal quantity forecasting learns from your household feedback after every meal.",
    onboardingTitle3 = "Shop smarter and track savings",
    onboardingDesc3 = "Turn missing recipe items into grouped shopping lists and see food and money saved.",
    setupHouseholdTitle = "Household Setup",
    createHouseholdTab = "Create Household",
    joinHouseholdTab = "Join with Code",
    householdNameLabel = "Household Name (e.g. Al-Mansoor Home)",
    adultsLabel = "Adults",
    childrenLabel = "Children",
    teensLabel = "Teens",
    starterPantryTitle = "Quick-add pantry staples (optional)",
    createAndEnter = "Create Household & Start",
    inviteCodeLabel = "Invite Code (e.g. QADR4829)",
    joinHouseholdBtn = "Join Household",
    navHome = "Home",
    navPantry = "Pantry",
    navPlan = "Plan",
    navShop = "Shop",
    navInsights = "Insights",
    addItem = "Add Item",
    scanReceipt = "Scan Receipt",
    forecastMeal = "Forecast",
    shoppingList = "Shopping List",
    voiceOrQuickAdd = "Quick add (e.g. Add 2 kg Basmati Rice)",
    parseAndAdd = "Parse & Add",
    greetingMorning = "Good morning",
    greetingAfternoon = "Good afternoon",
    greetingEvening = "Good evening",
    useSoonTitle = "Needs attention soon",
    todaysSuggestionTitle = "Today's Suggestion",
    whyThisSuggestion = "Why this suggestion?",
    lowStockTitle = "Running low",
    weeklySummaryTitle = "Weekly Summary",
    savedThisMonth = "Estimated Saved",
    wastePrevented = "Waste Prevented",
    notificationsTitle = "Notification Center",
    snooze1d = "Snooze 1d",
    snooze3d = "Snooze 3d",
    allFreshMessage = "Everything looks balanced! No items need urgent attention today.",
    offlineBanner = "Offline mode — changes are queued and sync automatically",
    searchPantryHint = "Search fridge, freezer, or pantry...",
    allFilter = "All",
    expiringSoonFilter = "Use soon",
    lowStockFilter = "Low stock",
    emptyPantryTitle = "Your pantry is ready",
    emptyPantryDesc = "Add your first item or scan a receipt to start tracking freshness and stock.",
    useAction = "Use",
    finishAction = "Finish",
    freezeAction = "Freeze",
    moveAction = "Move",
    discardWasteAction = "Discard",
    editAction = "Edit",
    deleteAction = "Delete",
    suggestedBadge = "Suggested",
    openedBadge = "Opened",
    historyTimeline = "Activity History",
    bulkSelect = "Multi-select",
    bulkSelectedCount = "selected",
    undo = "Undo",
    save = "Save",
    cancel = "Cancel",
    confirm = "Confirm",
    itemNameLabel = "Item Name",
    quantityLabel = "Quantity",
    unitLabel = "Unit",
    locationLabel = "Storage Location",
    categoryLabel = "Category",
    priceOptionalLabel = "Price Paid (optional)",
    brandOptionalLabel = "Brand (optional)",
    notesOptionalLabel = "Notes (optional)",
    barcodeOptionalLabel = "Barcode (optional)",
    lookupBarcode = "Lookup",
    advancedDetails = "Advanced details",
    expiryDateLabel = "Days until expiry",
    daysOutSuffix = "days",
    wasteReasonPrompt = "Why is this item being discarded? (Helps improve future suggestions)",
    viewerReadOnlyNotice = "View-only access — editing is restricted for Viewer role.",
    tabRecipes = "Recipes",
    tabForecast = "Forecast",
    tabWeeklyPlan = "Weekly Plan",
    searchRecipesHint = "Search Kabsa, Biryani, Soup...",
    canICookThis = "Can I cook this?",
    ingredientsAvailablePct = "ingredients on hand",
    missingItemsLabel = "Missing Ingredients",
    addMissingToList = "Add Missing to List",
    substitutionsLabel = "Smart Substitutions",
    cookThisBtn = "Cook This",
    confirmCookFefo = "Will deduct scaled ingredients using oldest-expiry-first (FEFO):",
    servingsLabel = "Servings",
    estimateNutritionLabel = "Estimated nutrition per serving",
    importRecipeText = "Import Recipe Text",
    pasteRecipeHint = "Paste any Arabic or English recipe text...",
    parseWithGemini = "Parse with QADR AI",
    newRecipeBtn = "New Recipe",
    forecastTitle = "How much should I cook/buy?",
    appetiteLabel = "Appetite Level",
    guestModeToggle = "Guest / Event Mode",
    eventStyleLabel = "Hospitality Style",
    safetyMarginLabel = "Safety Margin",
    calculateForecast = "Calculate Quantities",
    confidenceLabel = "Confidence",
    logMealFeedbackTitle = "Post-Meal Feedback",
    leftoverQuestion = "How much was left over?",
    weeklyPlanTitle = "Weekly Meal Planner",
    generateWeekShoppingList = "Generate Week Shopping List",
    assignRecipe = "Assign Recipe",
    addShoppingItemHint = "Add item to buy...",
    completeTripBtn = "Complete Trip",
    confirmTripTitle = "Review Checked Items for Pantry",
    storeNameLabel = "Store Name",
    manualReceiptBtn = "Manual Receipt",
    receiptOcrGeminiBtn = "Scan Receipt Photo (AI)",
    receiptOcrDemoBtn = "Demo Receipt Scan",
    demoModeBadge = "Demo Mode",
    reviewReceiptTitle = "Review Extracted Receipt Lines",
    purchaseHistoryTitle = "Purchase & Price History",
    emptyShopTitle = "Shopping list is clear",
    emptyShopDesc = "Add groceries manually or send missing recipe ingredients here.",
    overviewTitle = "Overview",
    wasteBreakdownTitle = "Waste by Reason",
    spendingTrendTitle = "Spending & Estimated Savings",
    zeroWasteStreakTitle = "Gentle Household Milestones",
    exportJsonBtn = "Export JSON",
    exportCsvBtn = "Export CSV",
    shareSummaryBtn = "Share Monthly Report",
    settingsTitle = "Settings & Household",
    householdMembersTitle = "Members & Roles",
    inviteCodeShareLabel = "Household Invite Code",
    languageSetting = "Language",
    themeSetting = "Theme",
    numeralsSetting = "Numerals",
    currencySetting = "Currency",
    hijriToggle = "Show Hijri Date",
    alertWindowLabel = "Expiry Alert Window",
    quietHoursToggle = "Quiet Hours",
    aiKitchenCompanion = "Smart Kitchen Companion",
    askAiHint = "Ask for ideas using expiring items or substitutions...",
    retry = "Retry",
    loading = "Loading...",
    deleteAccountData = "Delete My Data & Sign Out",
    deleteConfirmMessage = "This removes your profile and leaves or deletes your household if you are the sole owner.",
    quickOpenLocal = "Open App Directly (No Sign-In)",
    localModeBanner = "Local Preview Mode — changes stay on this device",
    connectGoogleBtn = "Sync with Google",
    simpleLoginSubtitle = "Sign in with one tap via Google to sync your household, or open the app immediately to try it out.",
    howItWorks = "How QADR works"
)

object FormatUtils {
    fun formatDigits(raw: String, style: NumeralStyle): String {
        if (style == NumeralStyle.WESTERN) return raw
        val eastern = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return buildString(raw.length) {
            for (ch in raw) {
                if (ch in '0'..'9') append(eastern[ch - '0']) else append(ch)
            }
        }
    }

    fun formatNumber(value: Double, style: NumeralStyle, decimals: Int = 1): String {
        val text = if (value % 1.0 == 0.0) {
            value.toInt().toString()
        } else {
            String.format(Locale.US, "%.${decimals}f", value).trimEnd('0').trimEnd('.')
        }
        return formatDigits(text, style)
    }

    fun formatCurrency(amount: Double, currency: String, isArabic: Boolean, style: NumeralStyle): String {
        val formatted = String.format(Locale.US, "%.2f", amount)
        val num = formatDigits(formatted, style)
        val unit = if (isArabic) {
            when (currency) {
                "SAR" -> "ر.س"
                "AED" -> "د.إ"
                "KWD" -> "د.ك"
                "QAR" -> "ر.ق"
                "EGP" -> "ج.م"
                else -> currency
            }
        } else currency
        return "$num $unit"
    }

    fun formatDate(epochMs: Long, isArabic: Boolean, useHijri: Boolean, style: NumeralStyle): String {
        val locale = if (isArabic) Locale("ar") else Locale.ENGLISH
        val greg = SimpleDateFormat("d MMM yyyy", locale).format(Date(epochMs))
        val gregDigits = formatDigits(greg, style)
        if (!useHijri || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return gregDigits
        return try {
            val localDate = Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).toLocalDate()
            val hijri = HijrahDate.from(localDate)
            val formatter = DateTimeFormatter.ofPattern("d MMM yyyy", locale)
            val hijriStr = formatDigits(hijri.format(formatter), style)
            "$gregDigits • $hijriStr"
        } catch (_: Exception) {
            gregDigits
        }
    }

    fun pluralItems(count: Int, isArabic: Boolean, style: NumeralStyle): String {
        val numStr = formatDigits(count.toString(), style)
        if (!isArabic) return if (count == 1) "$numStr item" else "$numStr items"
        val mod100 = count % 100
        return when {
            count == 0 -> "لا توجد أصناف"
            count == 1 -> "صنف واحد"
            count == 2 -> "صنفان"
            mod100 in 3..10 -> "$numStr أصناف"
            mod100 in 11..99 -> "$numStr صنفاً"
            else -> "$numStr صنف"
        }
    }

    fun expiryLabel(days: Int?, state: ExpiryState, isArabic: Boolean, style: NumeralStyle): String {
        if (days == null) return if (isArabic) "بدون تاريخ" else "No expiry"
        val absDays = formatDigits(kotlin.math.abs(days).toString(), style)
        return if (isArabic) {
            when (state) {
                ExpiryState.EXPIRED -> "منتهي منذ $absDays يوم"
                ExpiryState.EXPIRES_TODAY -> "ينتهي اليوم"
                ExpiryState.USE_SOON -> if (days == 1) "ينتهي غداً" else "ينتهي خلال $absDays أيام"
                ExpiryState.FRESH -> "صالح لـ $absDays يوم"
            }
        } else {
            when (state) {
                ExpiryState.EXPIRED -> "Expired ${absDays}d ago"
                ExpiryState.EXPIRES_TODAY -> "Expires today"
                ExpiryState.USE_SOON -> if (days == 1) "Expires tomorrow" else "Use in ${absDays}d"
                ExpiryState.FRESH -> "${absDays}d left"
            }
        }
    }

    fun locationLabel(loc: StorageLocation, isArabic: Boolean): String = if (isArabic) {
        when (loc) {
            StorageLocation.FRIDGE -> "الثلاجة"
            StorageLocation.FREEZER -> "الفريزر"
            StorageLocation.PANTRY -> "المؤونة"
            StorageLocation.OTHER -> "أخرى"
        }
    } else {
        when (loc) {
            StorageLocation.FRIDGE -> "Fridge"
            StorageLocation.FREEZER -> "Freezer"
            StorageLocation.PANTRY -> "Pantry"
            StorageLocation.OTHER -> "Other"
        }
    }

    fun categoryLabel(cat: String, isArabic: Boolean): String = if (isArabic) {
        when (cat) {
            "GRAINS" -> "الحبوب والأرز"
            "DAIRY" -> "الألبان والأجبان"
            "MEAT" -> "اللحوم"
            "POULTRY" -> "الدواجن"
            "FISH" -> "الأسماك"
            "VEGETABLES" -> "الخضروات"
            "FRUITS" -> "الفواكه"
            "BAKERY" -> "المخبوزات"
            "SPICES" -> "البهارات"
            "OILS" -> "الزيوت"
            "BEVERAGES" -> "المشروبات"
            "CANNED" -> "المعلبات"
            "FROZEN" -> "المجمدات"
            "SWEETS" -> "الحلويات والتمور"
            else -> "أخرى"
        }
    } else {
        when (cat) {
            "GRAINS" -> "Grains & Rice"
            "DAIRY" -> "Dairy & Eggs"
            "MEAT" -> "Meat"
            "POULTRY" -> "Poultry"
            "FISH" -> "Seafood"
            "VEGETABLES" -> "Vegetables"
            "FRUITS" -> "Fruits"
            "BAKERY" -> "Bakery"
            "SPICES" -> "Spices"
            "OILS" -> "Oils & Fats"
            "BEVERAGES" -> "Beverages"
            "CANNED" -> "Canned"
            "FROZEN" -> "Frozen"
            "SWEETS" -> "Dates & Sweets"
            else -> "Other"
        }
    }

    fun wasteReasonLabel(reason: WasteReason, isArabic: Boolean): String = if (isArabic) {
        when (reason) {
            WasteReason.EXPIRED -> "انتهت الصلاحية"
            WasteReason.SPOILED -> "تلف قبل الموعد"
            WasteReason.LEFTOVERS_UNEATEN -> "بقايا لم تُؤكل"
            WasteReason.OVERCOOKED -> "تلف أثناء الطهي"
            WasteReason.OTHER -> "سبب آخر"
        }
    } else {
        when (reason) {
            WasteReason.EXPIRED -> "Expired"
            WasteReason.SPOILED -> "Spoiled early"
            WasteReason.LEFTOVERS_UNEATEN -> "Uneaten leftovers"
            WasteReason.OVERCOOKED -> "Overcooked"
            WasteReason.OTHER -> "Other"
        }
    }

    fun roleLabel(role: HouseholdRole, isArabic: Boolean): String = if (isArabic) {
        when (role) {
            HouseholdRole.OWNER -> "مالك"
            HouseholdRole.MANAGER -> "مدير"
            HouseholdRole.MEMBER -> "عضو"
            HouseholdRole.VIEWER -> "مشاهد"
        }
    } else role.name.lowercase().replaceFirstChar { it.uppercase() }

    fun appetiteLabel(level: AppetiteLevel, isArabic: Boolean): String = if (isArabic) {
        when (level) {
            AppetiteLevel.LIGHT -> "خفيفة"
            AppetiteLevel.NORMAL -> "معتدلة"
            AppetiteLevel.HEARTY -> "كبيرة"
        }
    } else level.name.lowercase().replaceFirstChar { it.uppercase() }

    fun leftoverLabel(level: LeftoverLevel, isArabic: Boolean): String = if (isArabic) {
        when (level) {
            LeftoverLevel.NONE -> "لا شيء (نفد بالكامل)"
            LeftoverLevel.LITTLE -> "قليل جداً"
            LeftoverLevel.MODERATE -> "متوسط"
            LeftoverLevel.A_LOT -> "كثير"
        }
    } else {
        when (level) {
            LeftoverLevel.NONE -> "None (finished)"
            LeftoverLevel.LITTLE -> "A little"
            LeftoverLevel.MODERATE -> "Moderate"
            LeftoverLevel.A_LOT -> "A lot"
        }
    }

    fun eventStyleLabel(style: EventStyle, isArabic: Boolean): String = if (isArabic) {
        when (style) {
            EventStyle.FAMILY_DINNER -> "وليمة عائلية"
            EventStyle.BUFFET -> "بوفيه مفتوح"
            EventStyle.PLATED -> "حصص فردية"
        }
    } else {
        when (style) {
            EventStyle.FAMILY_DINNER -> "Family Platter"
            EventStyle.BUFFET -> "Buffet"
            EventStyle.PLATED -> "Plated"
        }
    }

    fun mealSlotLabel(slot: MealSlot, isArabic: Boolean): String = if (isArabic) {
        when (slot) {
            MealSlot.BREAKFAST -> "الإفطار"
            MealSlot.LUNCH -> "الغداء"
            MealSlot.DINNER -> "العشاء"
            MealSlot.SNACK -> "وجبة خفيفة"
        }
    } else slot.name.lowercase().replaceFirstChar { it.uppercase() }

    fun eventTypeLabel(type: PantryEventType, isArabic: Boolean): String = if (isArabic) {
        when (type) {
            PantryEventType.ADD -> "إضافة"
            PantryEventType.USE -> "استخدام"
            PantryEventType.FINISH -> "إنهاء"
            PantryEventType.DISCARD_WASTE -> "تسجيل هدر"
            PantryEventType.MOVE -> "نقل"
            PantryEventType.FREEZE -> "تجميد"
            PantryEventType.EDIT -> "تعديل"
            PantryEventType.COOK_DEDUCT -> "خصم لوصفة"
        }
    } else {
        when (type) {
            PantryEventType.ADD -> "Added"
            PantryEventType.USE -> "Used"
            PantryEventType.FINISH -> "Finished"
            PantryEventType.DISCARD_WASTE -> "Discarded"
            PantryEventType.MOVE -> "Moved"
            PantryEventType.FREEZE -> "Frozen"
            PantryEventType.EDIT -> "Edited"
            PantryEventType.COOK_DEDUCT -> "Cooked"
        }
    }
}
