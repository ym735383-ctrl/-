package com.example.domain

import com.example.model.StorageLocation

data class FoodKnowledgeEntry(
    val key: String,
    val nameAr: String,
    val nameEn: String,
    val category: String,
    val defaultLocation: StorageLocation,
    val defaultUnit: String,
    val pantryDays: Int,
    val fridgeDays: Int,
    val freezerDays: Int,
    val openedFactor: Double = 0.5,
    val avgPrice: Double = 10.0,
    val lowStockThreshold: Double = 0.5,
    val allergens: List<String> = emptyList(),
    val aliases: List<String> = emptyList()
) {
    fun suggestedDays(location: StorageLocation, opened: Boolean): Int {
        val base = when (location) {
            StorageLocation.PANTRY -> pantryDays
            StorageLocation.FRIDGE -> fridgeDays
            StorageLocation.FREEZER -> freezerDays
            StorageLocation.OTHER -> pantryDays
        }
        val effective = if (base <= 0) kotlin.math.max(fridgeDays, pantryDays) else base
        return if (opened) kotlin.math.max(1, (effective * openedFactor).toInt()) else effective
    }
}

/**
 * Built-in knowledge base of 160+ common household foods across Arabic & international kitchens.
 */
object ShelfLifeCatalog {
    private fun f(
        key: String, ar: String, en: String, cat: String,
        loc: StorageLocation, unit: String,
        pantry: Int, fridge: Int, freezer: Int,
        price: Double = 10.0, low: Double = 0.5,
        allergens: List<String> = emptyList(), aliases: List<String> = emptyList()
    ) = FoodKnowledgeEntry(key, ar, en, cat, loc, unit, pantry, fridge, freezer, 0.5, price, low, allergens, aliases)

    val entries: List<FoodKnowledgeEntry> = listOf(
        // GRAINS (16)
        f("basmati_rice", "أرز بسمتي", "Basmati Rice", "GRAINS", StorageLocation.PANTRY, "kg", 365, 365, 730, 18.0, 1.0, aliases = listOf("رز", "rice", "عيش")),
        f("egyptian_rice", "أرز مصري", "Egyptian Short-Grain Rice", "GRAINS", StorageLocation.PANTRY, "kg", 365, 365, 730, 12.0, 1.0),
        f("white_flour", "دقيق أبيض", "All-Purpose Flour", "GRAINS", StorageLocation.PANTRY, "kg", 240, 365, 540, 6.0, 0.5, listOf("gluten"), listOf("طحين", "flour")),
        f("whole_wheat_flour", "دقيق قمح كامل", "Whole Wheat Flour", "GRAINS", StorageLocation.PANTRY, "kg", 120, 240, 365, 8.0, 0.5, listOf("gluten")),
        f("oats", "شوفان", "Rolled Oats", "GRAINS", StorageLocation.PANTRY, "kg", 365, 365, 540, 14.0, 0.3, listOf("gluten")),
        f("pasta_spaghetti", "مكرونة سباغيتي", "Spaghetti Pasta", "GRAINS", StorageLocation.PANTRY, "pack", 540, 540, 540, 6.0, 1.0, listOf("gluten"), listOf("باستا", "pasta")),
        f("pasta_penne", "مكرونة بيني", "Penne Pasta", "GRAINS", StorageLocation.PANTRY, "pack", 540, 540, 540, 6.0, 1.0, listOf("gluten")),
        f("red_lentils", "عدس أحمر", "Red Lentils", "GRAINS", StorageLocation.PANTRY, "kg", 365, 540, 730, 10.0, 0.5, aliases = listOf("عدس")),
        f("brown_lentils", "عدس بني", "Brown Lentils", "GRAINS", StorageLocation.PANTRY, "kg", 365, 540, 730, 10.0, 0.5),
        f("dried_chickpeas", "حمص جاف", "Dried Chickpeas", "GRAINS", StorageLocation.PANTRY, "kg", 365, 540, 730, 11.0, 0.5),
        f("fava_beans", "فول مدمس جاف", "Dried Fava Beans", "GRAINS", StorageLocation.PANTRY, "kg", 365, 540, 730, 9.0, 0.5),
        f("bulgur", "برغل", "Bulgur Wheat", "GRAINS", StorageLocation.PANTRY, "kg", 270, 365, 540, 11.0, 0.4, listOf("gluten")),
        f("jareesh", "جريش", "Cracked Wheat (Jareesh)", "GRAINS", StorageLocation.PANTRY, "kg", 270, 365, 540, 12.0, 0.5, listOf("gluten")),
        f("quinoa", "كينوا", "Quinoa", "GRAINS", StorageLocation.PANTRY, "kg", 365, 540, 730, 26.0, 0.3),
        f("vermicelli", "شعيرية", "Vermicelli", "GRAINS", StorageLocation.PANTRY, "pack", 365, 365, 540, 5.0, 1.0, listOf("gluten")),
        f("semolina", "سميد", "Semolina", "GRAINS", StorageLocation.PANTRY, "kg", 240, 365, 540, 8.0, 0.4, listOf("gluten")),

        // DAIRY & EGGS (16)
        f("fresh_milk", "حليب طازج", "Fresh Milk", "DAIRY", StorageLocation.FRIDGE, "L", 0, 7, 60, 7.5, 0.5, listOf("dairy"), listOf("حليب", "milk")),
        f("long_life_milk", "حليب طويل الأجل", "UHT Milk", "DAIRY", StorageLocation.PANTRY, "L", 180, 7, 60, 6.5, 1.0, listOf("dairy")),
        f("laban", "لبن طازج", "Laban (Buttermilk)", "DAIRY", StorageLocation.FRIDGE, "L", 0, 7, 30, 7.0, 0.5, listOf("dairy")),
        f("yogurt", "زبادي", "Plain Yogurt", "DAIRY", StorageLocation.FRIDGE, "pack", 0, 10, 30, 4.0, 1.0, listOf("dairy"), listOf("روب")),
        f("greek_yogurt", "زبادي يوناني", "Greek Yogurt", "DAIRY", StorageLocation.FRIDGE, "pack", 0, 12, 30, 9.0, 1.0, listOf("dairy")),
        f("labneh", "لبنة", "Labneh", "DAIRY", StorageLocation.FRIDGE, "pack", 0, 14, 45, 14.0, 0.5, listOf("dairy")),
        f("eggs", "بيض", "Eggs", "DAIRY", StorageLocation.FRIDGE, "piece", 7, 28, 180, 1.0, 6.0, listOf("eggs"), listOf("egg", "بيضه")),
        f("butter", "زبدة", "Unsalted Butter", "DAIRY", StorageLocation.FRIDGE, "g", 2, 60, 270, 12.0, 100.0, listOf("dairy")),
        f("ghee", "سمن", "Ghee / Clarified Butter", "DAIRY", StorageLocation.PANTRY, "g", 180, 365, 540, 28.0, 100.0, listOf("dairy")),
        f("cheddar_cheese", "جبن شيدر", "Cheddar Cheese", "DAIRY", StorageLocation.FRIDGE, "g", 0, 45, 180, 16.0, 100.0, listOf("dairy")),
        f("mozzarella", "جبن موزاريلا", "Mozzarella Cheese", "DAIRY", StorageLocation.FRIDGE, "g", 0, 21, 180, 18.0, 100.0, listOf("dairy")),
        f("feta_cheese", "جبن فيتا", "Feta Cheese", "DAIRY", StorageLocation.FRIDGE, "g", 0, 30, 90, 14.0, 100.0, listOf("dairy")),
        f("cream_cheese", "جبن كريمي", "Cream Cheese", "DAIRY", StorageLocation.FRIDGE, "pack", 0, 30, 90, 14.0, 1.0, listOf("dairy")),
        f("halloumi", "جبن حلوم", "Halloumi Cheese", "DAIRY", StorageLocation.FRIDGE, "pack", 0, 40, 120, 16.0, 1.0, listOf("dairy")),
        f("cooking_cream", "كريمة طبخ", "Cooking Cream", "DAIRY", StorageLocation.FRIDGE, "ml", 0, 14, 60, 11.0, 200.0, listOf("dairy")),
        f("evaporated_milk", "حليب مبخر", "Evaporated Milk", "DAIRY", StorageLocation.PANTRY, "can", 365, 5, 30, 5.0, 1.0, listOf("dairy")),

        // POULTRY & MEAT & FISH (16)
        f("chicken_breast", "صدور دجاج", "Chicken Breast", "POULTRY", StorageLocation.FRIDGE, "kg", 0, 3, 240, 28.0, 0.5),
        f("whole_chicken", "دجاج كامل", "Whole Chicken", "POULTRY", StorageLocation.FRIDGE, "kg", 0, 3, 270, 20.0, 1.0, aliases = listOf("دجاج")),
        f("chicken_thighs", "أفخاذ دجاج", "Chicken Thighs", "POULTRY", StorageLocation.FRIDGE, "kg", 0, 3, 240, 22.0, 0.5),
        f("ground_beef", "لحم بقري مفروم", "Ground Beef", "MEAT", StorageLocation.FRIDGE, "kg", 0, 2, 120, 42.0, 0.5, aliases = listOf("مفروم")),
        f("beef_stew", "لحم بقري قطع", "Beef Stew Cubes", "MEAT", StorageLocation.FRIDGE, "kg", 0, 4, 240, 48.0, 0.5),
        f("lamb_shoulder", "لحم غنم", "Lamb Shoulder / Cuts", "MEAT", StorageLocation.FRIDGE, "kg", 0, 4, 240, 62.0, 0.5, aliases = listOf("خروف", "غنم")),
        f("lamb_chops", "ريش غنم", "Lamb Chops", "MEAT", StorageLocation.FRIDGE, "kg", 0, 3, 180, 68.0, 0.5),
        f("beef_steak", "ستيك بقري", "Beef Steak", "MEAT", StorageLocation.FRIDGE, "kg", 0, 4, 240, 75.0, 0.5),
        f("kofta", "كفتة متبلة", "Seasoned Kofta", "MEAT", StorageLocation.FRIDGE, "kg", 0, 2, 90, 40.0, 0.5),
        f("turkey_slices", "شرائح ديك رومي", "Smoked Turkey Slices", "POULTRY", StorageLocation.FRIDGE, "pack", 0, 7, 60, 16.0, 1.0),
        f("salmon_fillet", "فيليه سلمون", "Salmon Fillet", "FISH", StorageLocation.FRIDGE, "kg", 0, 2, 120, 78.0, 0.4, listOf("fish")),
        f("hamour_fillet", "فيليه هامور", "Hamour / Grouper Fillet", "FISH", StorageLocation.FRIDGE, "kg", 0, 2, 120, 68.0, 0.4, listOf("fish")),
        f("shrimp", "روبيان طازج", "Fresh Shrimp", "FISH", StorageLocation.FRIDGE, "kg", 0, 2, 180, 58.0, 0.4, listOf("shellfish")),
        f("sea_bass", "سمك قاروص", "Sea Bass", "FISH", StorageLocation.FRIDGE, "kg", 0, 2, 120, 54.0, 0.5, listOf("fish")),
        f("chicken_liver", "كبدة دجاج", "Chicken Liver", "POULTRY", StorageLocation.FRIDGE, "kg", 0, 2, 90, 14.0, 0.5),
        f("beef_sausage", "نقانق بقري", "Beef Sausage", "MEAT", StorageLocation.FRIDGE, "pack", 0, 7, 90, 18.0, 1.0),

        // VEGETABLES (28)
        f("tomatoes", "طماطم", "Tomatoes", "VEGETABLES", StorageLocation.FRIDGE, "kg", 4, 10, 180, 6.0, 0.5, aliases = listOf("بندورة", "tomato")),
        f("onions", "بصل", "Onions", "VEGETABLES", StorageLocation.PANTRY, "kg", 30, 45, 180, 4.5, 0.5, aliases = listOf("onion")),
        f("red_onions", "بصل أحمر", "Red Onions", "VEGETABLES", StorageLocation.PANTRY, "kg", 30, 45, 180, 5.0, 0.5),
        f("garlic", "ثوم", "Garlic", "VEGETABLES", StorageLocation.PANTRY, "piece", 45, 60, 180, 2.0, 2.0),
        f("potatoes", "بطاطس", "Potatoes", "VEGETABLES", StorageLocation.PANTRY, "kg", 25, 14, 180, 5.0, 1.0, aliases = listOf("بطاطا")),
        f("sweet_potatoes", "بطاطا حلوة", "Sweet Potatoes", "VEGETABLES", StorageLocation.PANTRY, "kg", 21, 14, 180, 8.0, 0.5),
        f("cucumbers", "خيار", "Cucumbers", "VEGETABLES", StorageLocation.FRIDGE, "kg", 2, 8, 0, 6.0, 0.5),
        f("carrots", "جزر", "Carrots", "VEGETABLES", StorageLocation.FRIDGE, "kg", 4, 21, 240, 5.5, 0.5),
        f("bell_peppers", "فلفل رومي", "Bell Peppers", "VEGETABLES", StorageLocation.FRIDGE, "kg", 3, 10, 180, 9.0, 0.5),
        f("chili_peppers", "فلفل حار", "Green Chili Peppers", "VEGETABLES", StorageLocation.FRIDGE, "pack", 3, 14, 240, 4.0, 1.0),
        f("zucchini", "كوسا", "Zucchini", "VEGETABLES", StorageLocation.FRIDGE, "kg", 2, 7, 180, 7.0, 0.5),
        f("eggplant", "باذنجان", "Eggplant", "VEGETABLES", StorageLocation.FRIDGE, "kg", 3, 7, 180, 6.5, 0.5),
        f("okra", "بامية", "Okra", "VEGETABLES", StorageLocation.FRIDGE, "kg", 1, 4, 270, 14.0, 0.3),
        f("spinach", "سبانخ", "Fresh Spinach", "VEGETABLES", StorageLocation.FRIDGE, "pack", 0, 5, 240, 6.0, 1.0),
        f("lettuce", "خس", "Romaine Lettuce", "VEGETABLES", StorageLocation.FRIDGE, "piece", 0, 8, 0, 5.0, 1.0),
        f("parsley", "بقدونس", "Fresh Parsley", "VEGETABLES", StorageLocation.FRIDGE, "pack", 0, 6, 120, 2.0, 1.0),
        f("cilantro", "كزبرة خضراء", "Fresh Cilantro", "VEGETABLES", StorageLocation.FRIDGE, "pack", 0, 5, 120, 2.0, 1.0),
        f("mint", "نعناع طازج", "Fresh Mint", "VEGETABLES", StorageLocation.FRIDGE, "pack", 0, 6, 120, 2.0, 1.0),
        f("dill", "شبت", "Fresh Dill", "VEGETABLES", StorageLocation.FRIDGE, "pack", 0, 6, 120, 2.0, 1.0),
        f("green_onions", "بصل أخضر", "Green Onions", "VEGETABLES", StorageLocation.FRIDGE, "pack", 0, 7, 120, 3.0, 1.0),
        f("mushrooms", "فطر طازج", "Fresh Mushrooms", "VEGETABLES", StorageLocation.FRIDGE, "pack", 0, 6, 180, 9.0, 1.0),
        f("broccoli", "بروكلي", "Broccoli", "VEGETABLES", StorageLocation.FRIDGE, "piece", 0, 7, 240, 7.0, 1.0),
        f("cauliflower", "قرنبيط (زهرة)", "Cauliflower", "VEGETABLES", StorageLocation.FRIDGE, "piece", 1, 10, 240, 7.5, 1.0),
        f("cabbage", "ملفوف", "Green Cabbage", "VEGETABLES", StorageLocation.FRIDGE, "piece", 3, 21, 180, 6.0, 1.0),
        f("green_beans", "فاصوليا خضراء", "Green Beans", "VEGETABLES", StorageLocation.FRIDGE, "kg", 1, 6, 240, 10.0, 0.3),
        f("ginger", "زنجبيل طازج", "Fresh Ginger", "VEGETABLES", StorageLocation.FRIDGE, "g", 10, 28, 180, 5.0, 50.0),
        f("corchorus_molokhia", "ملوخية ورق", "Fresh Molokhia Leaves", "VEGETABLES", StorageLocation.FRIDGE, "pack", 0, 3, 240, 6.0, 1.0),
        f("celery", "كرفس", "Celery", "VEGETABLES", StorageLocation.FRIDGE, "pack", 0, 14, 180, 7.0, 1.0),

        // FRUITS (20)
        f("lemons", "ليمون", "Lemons", "FRUITS", StorageLocation.FRIDGE, "kg", 7, 25, 120, 7.5, 0.3),
        f("limes", "ليمون أخضر", "Limes", "FRUITS", StorageLocation.FRIDGE, "kg", 7, 21, 120, 9.0, 0.3),
        f("oranges", "برتقال", "Oranges", "FRUITS", StorageLocation.FRIDGE, "kg", 7, 21, 120, 6.5, 0.5),
        f("apples", "تفاح", "Apples", "FRUITS", StorageLocation.FRIDGE, "kg", 7, 30, 180, 9.0, 0.5),
        f("bananas", "موز", "Bananas", "FRUITS", StorageLocation.PANTRY, "kg", 5, 7, 90, 6.0, 0.5),
        f("strawberries", "فراولة", "Strawberries", "FRUITS", StorageLocation.FRIDGE, "pack", 0, 4, 240, 12.0, 1.0),
        f("blueberries", "توت أزرق", "Blueberries", "FRUITS", StorageLocation.FRIDGE, "pack", 0, 7, 240, 14.0, 1.0),
        f("grapes", "عنب", "Grapes", "FRUITS", StorageLocation.FRIDGE, "kg", 1, 10, 120, 12.0, 0.4),
        f("watermelon", "بطيخ (حبحب)", "Watermelon", "FRUITS", StorageLocation.FRIDGE, "piece", 5, 10, 60, 18.0, 1.0),
        f("pomegranate", "رمان", "Pomegranate", "FRUITS", StorageLocation.FRIDGE, "kg", 7, 30, 180, 12.0, 0.5),
        f("mango", "مانجو", "Mango", "FRUITS", StorageLocation.PANTRY, "kg", 5, 8, 180, 13.0, 0.5),
        f("avocado", "أفوكادو", "Avocado", "FRUITS", StorageLocation.PANTRY, "piece", 4, 7, 90, 5.0, 1.0),
        f("peaches", "خوخ", "Peaches", "FRUITS", StorageLocation.FRIDGE, "kg", 3, 7, 180, 11.0, 0.5),
        f("kiwi", "كيوي", "Kiwi", "FRUITS", StorageLocation.FRIDGE, "kg", 5, 18, 120, 12.0, 0.4),
        f("dates_sukkari", "تمر سكري", "Sukkari Dates", "SWEETS", StorageLocation.FRIDGE, "kg", 60, 180, 365, 25.0, 0.5, aliases = listOf("تمر")),
        f("dates_medjool", "تمر مجدول", "Medjool Dates", "SWEETS", StorageLocation.PANTRY, "kg", 90, 180, 365, 36.0, 0.3),
        f("raisins", "زبيب", "Raisins", "FRUITS", StorageLocation.PANTRY, "g", 240, 365, 540, 10.0, 100.0),
        f("figs_fresh", "تين طازج", "Fresh Figs", "FRUITS", StorageLocation.FRIDGE, "pack", 1, 4, 180, 15.0, 1.0),
        f("pineapple", "أناناس", "Pineapple", "FRUITS", StorageLocation.FRIDGE, "piece", 3, 6, 180, 12.0, 1.0),
        f("pears", "كمثرى", "Pears", "FRUITS", StorageLocation.FRIDGE, "kg", 4, 14, 180, 10.0, 0.5),

        // BAKERY (10)
        f("arabic_bread", "خبز عربي", "Arabic Pita Bread", "BAKERY", StorageLocation.PANTRY, "pack", 4, 10, 90, 2.0, 1.0, listOf("gluten"), aliases = listOf("خبز", "عيش")),
        f("toast_bread", "خبز توست", "Sliced Toast Bread", "BAKERY", StorageLocation.PANTRY, "pack", 5, 12, 90, 5.5, 1.0, listOf("gluten")),
        f("samoli_bread", "خبز صامولي", "Samoli Rolls", "BAKERY", StorageLocation.PANTRY, "pack", 4, 8, 90, 3.0, 1.0, listOf("gluten")),
        f("tortilla_wraps", "خبز تورتيلا", "Tortilla Wraps", "BAKERY", StorageLocation.PANTRY, "pack", 14, 28, 120, 8.0, 1.0, listOf("gluten")),
        f("croissant", "كرواسون", "Croissants", "BAKERY", StorageLocation.PANTRY, "pack", 3, 7, 60, 10.0, 1.0, listOf("gluten", "dairy")),
        f("sourdough", "خبز ساوردو", "Sourdough Loaf", "BAKERY", StorageLocation.PANTRY, "piece", 4, 10, 90, 14.0, 1.0, listOf("gluten")),
        f("breadcrumbs", "بقسماط", "Breadcrumbs", "BAKERY", StorageLocation.PANTRY, "pack", 180, 240, 365, 7.0, 1.0, listOf("gluten")),
        f("sambosa_sheets", "رقائق سمبوسة", "Samboosa Pastry Sheets", "BAKERY", StorageLocation.FRIDGE, "pack", 0, 14, 180, 7.0, 1.0, listOf("gluten")),
        f("kunafa_dough", "عجينة كنافة", "Kunafa Dough", "BAKERY", StorageLocation.FREEZER, "pack", 0, 5, 180, 10.0, 1.0, listOf("gluten")),
        f("burger_buns", "خبز برجر", "Burger Buns", "BAKERY", StorageLocation.PANTRY, "pack", 5, 10, 90, 6.0, 1.0, listOf("gluten")),

        // OILS, SAUCES & CANNED (22)
        f("olive_oil", "زيت زيتون بكر", "Extra Virgin Olive Oil", "OILS", StorageLocation.PANTRY, "bottle", 540, 540, 0, 38.0, 0.2, aliases = listOf("زيت زيتون")),
        f("sunflower_oil", "زيت دوار الشمس", "Sunflower / Cooking Oil", "OILS", StorageLocation.PANTRY, "L", 365, 365, 0, 16.0, 0.5, aliases = listOf("زيت طبخ")),
        f("tahini", "طحينة سائلة", "Tahini (Sesame Paste)", "OILS", StorageLocation.PANTRY, "bottle", 365, 540, 0, 16.0, 0.3, listOf("sesame")),
        f("tomato_paste", "معجون طماطم", "Tomato Paste", "CANNED", StorageLocation.PANTRY, "pack", 540, 7, 90, 12.0, 2.0),
        f("chopped_tomatoes", "طماطم مقطعة معلبة", "Canned Chopped Tomatoes", "CANNED", StorageLocation.PANTRY, "can", 730, 5, 90, 5.0, 1.0),
        f("canned_chickpeas", "حمص معلب", "Canned Chickpeas", "CANNED", StorageLocation.PANTRY, "can", 730, 4, 90, 4.5, 1.0),
        f("canned_fava", "فول مدمس معلب", "Canned Ful Medames", "CANNED", StorageLocation.PANTRY, "can", 730, 4, 90, 4.5, 1.0),
        f("canned_tuna", "تونة معلبة", "Canned Tuna", "CANNED", StorageLocation.PANTRY, "can", 1095, 3, 60, 6.5, 2.0, listOf("fish")),
        f("canned_corn", "ذرة حلوة معلبة", "Canned Sweet Corn", "CANNED", StorageLocation.PANTRY, "can", 730, 4, 90, 5.0, 1.0),
        f("coconut_milk", "حليب جوز الهند", "Coconut Milk", "CANNED", StorageLocation.PANTRY, "can", 540, 5, 60, 8.0, 1.0),
        f("pomegranate_molasses", "دبس رمان", "Pomegranate Molasses", "OILS", StorageLocation.PANTRY, "bottle", 540, 730, 0, 14.0, 0.2),
        f("apple_cider_vinegar", "خل تفاح", "Apple Cider Vinegar", "OILS", StorageLocation.PANTRY, "bottle", 730, 730, 0, 12.0, 0.2),
        f("soy_sauce", "صلصة صويا", "Soy Sauce", "OILS", StorageLocation.PANTRY, "bottle", 540, 730, 0, 11.0, 0.2, listOf("soy", "gluten")),
        f("lemon_juice_bottled", "عصير ليمون", "Bottled Lemon Juice", "OILS", StorageLocation.FRIDGE, "bottle", 180, 180, 365, 7.0, 0.3),
        f("olives_jar", "زيتون مخلل", "Jarred Olives", "CANNED", StorageLocation.PANTRY, "bottle", 540, 60, 0, 13.0, 0.3),
        f("peanut_butter", "زبدة فول سوداني", "Peanut Butter", "OILS", StorageLocation.PANTRY, "bottle", 270, 365, 0, 18.0, 0.3, listOf("peanuts")),
        f("grape_leaves_jar", "ورق عنب معلب", "Jarred Grape Leaves", "CANNED", StorageLocation.PANTRY, "bottle", 540, 30, 90, 16.0, 0.5),
        f("canned_beans", "فاصوليا حمراء معلبة", "Canned Kidney Beans", "CANNED", StorageLocation.PANTRY, "can", 730, 4, 90, 5.0, 1.0),
        f("chicken_broth", "مرق دجاج", "Chicken Broth Carton", "CANNED", StorageLocation.PANTRY, "pack", 365, 5, 90, 8.0, 1.0),
        f("mayonnaise", "مايونيز", "Mayonnaise", "OILS", StorageLocation.FRIDGE, "bottle", 180, 90, 0, 14.0, 0.3, listOf("eggs")),
        f("mustard", "خردل", "Mustard", "OILS", StorageLocation.FRIDGE, "bottle", 365, 365, 0, 11.0, 0.2),
        f("ketchup", "كاتشب", "Tomato Ketchup", "OILS", StorageLocation.FRIDGE, "bottle", 365, 180, 0, 10.0, 0.3),

        // SPICES & HERBS (16)
        f("salt", "ملح طعام", "Table / Sea Salt", "SPICES", StorageLocation.PANTRY, "pack", 1825, 1825, 0, 3.0, 0.3),
        f("black_pepper", "فلفل أسود", "Black Pepper", "SPICES", StorageLocation.PANTRY, "g", 730, 730, 0, 12.0, 30.0),
        f("cumin", "كمون مطحون", "Ground Cumin", "SPICES", StorageLocation.PANTRY, "g", 730, 730, 0, 10.0, 30.0),
        f("coriander_spice", "كزبرة ناشفة", "Ground Coriander", "SPICES", StorageLocation.PANTRY, "g", 730, 730, 0, 9.0, 30.0),
        f("turmeric", "كركم", "Turmeric", "SPICES", StorageLocation.PANTRY, "g", 730, 730, 0, 10.0, 30.0),
        f("kabsa_spice", "بهارات كبسة مشكلة", "Kabsa Spice Blend", "SPICES", StorageLocation.PANTRY, "g", 540, 730, 0, 15.0, 40.0),
        f("cardamom", "هيل", "Green Cardamom", "SPICES", StorageLocation.PANTRY, "g", 730, 730, 0, 32.0, 25.0),
        f("cinnamon", "قرفة (دارسين)", "Cinnamon Sticks / Ground", "SPICES", StorageLocation.PANTRY, "g", 730, 730, 0, 12.0, 30.0),
        f("black_lime", "لومي (ليمون أسود)", "Dried Black Lime (Loomi)", "SPICES", StorageLocation.PANTRY, "g", 730, 730, 0, 12.0, 30.0),
        f("saffron", "زعفران", "Saffron Threads", "SPICES", StorageLocation.PANTRY, "g", 730, 730, 0, 45.0, 2.0),
        f("paprika", "بابريكا", "Paprika", "SPICES", StorageLocation.PANTRY, "g", 730, 730, 0, 11.0, 30.0),
        f("sumac", "سماق", "Sumac", "SPICES", StorageLocation.PANTRY, "g", 540, 730, 0, 12.0, 30.0),
        f("zaatar", "زعتر", "Za'atar Blend", "SPICES", StorageLocation.PANTRY, "g", 365, 540, 0, 15.0, 50.0, listOf("sesame")),
        f("bay_leaves", "ورق غار", "Bay Leaves", "SPICES", StorageLocation.PANTRY, "g", 730, 730, 0, 8.0, 15.0),
        f("cloves", "قرنفل (مسمار)", "Whole Cloves", "SPICES", StorageLocation.PANTRY, "g", 730, 730, 0, 14.0, 20.0),
        f("garam_masala", "جارام ماسالا", "Garam Masala", "SPICES", StorageLocation.PANTRY, "g", 540, 730, 0, 14.0, 30.0),

        // BEVERAGES, FROZEN, SWEETS & NUTS (20+)
        f("arabic_coffee", "قهوة عربية", "Arabic Coffee (Qahwa)", "BEVERAGES", StorageLocation.PANTRY, "g", 365, 540, 540, 32.0, 100.0),
        f("black_tea", "شاي أسود", "Black Tea Bags / Loose", "BEVERAGES", StorageLocation.PANTRY, "pack", 730, 730, 0, 14.0, 1.0),
        f("green_tea", "شاي أخضر", "Green Tea", "BEVERAGES", StorageLocation.PANTRY, "pack", 540, 540, 0, 14.0, 1.0),
        f("ground_coffee", "قهوة مطحونة", "Roasted Ground Coffee", "BEVERAGES", StorageLocation.PANTRY, "g", 180, 270, 365, 35.0, 100.0),
        f("orange_juice", "عصير برتقال طازج", "Fresh Orange Juice", "BEVERAGES", StorageLocation.FRIDGE, "L", 0, 6, 90, 12.0, 0.5),
        f("mineral_water", "مياه شرب", "Bottled Water Pack", "BEVERAGES", StorageLocation.PANTRY, "pack", 730, 730, 0, 14.0, 1.0),
        f("frozen_peas", "بازلاء مجمدة", "Frozen Green Peas", "FROZEN", StorageLocation.FREEZER, "pack", 0, 3, 365, 9.0, 1.0),
        f("frozen_mixed_veg", "خضار مشكلة مجمدة", "Frozen Mixed Vegetables", "FROZEN", StorageLocation.FREEZER, "pack", 0, 3, 365, 9.0, 1.0),
        f("frozen_molokhia", "ملوخية مجمدة", "Frozen Minced Molokhia", "FROZEN", StorageLocation.FREEZER, "pack", 0, 2, 365, 8.0, 1.0),
        f("frozen_fries", "بطاطس مقلية مجمدة", "Frozen French Fries", "FROZEN", StorageLocation.FREEZER, "pack", 0, 2, 365, 14.0, 1.0),
        f("frozen_berries", "توت مشكل مجمد", "Frozen Mixed Berries", "FROZEN", StorageLocation.FREEZER, "pack", 0, 3, 365, 18.0, 1.0),
        f("frozen_chicken_nuggets", "ناجتس دجاج مجمد", "Frozen Chicken Nuggets", "FROZEN", StorageLocation.FREEZER, "pack", 0, 2, 270, 19.0, 1.0, listOf("gluten")),
        f("sugar", "سكر أبيض", "White Sugar", "SWEETS", StorageLocation.PANTRY, "kg", 1095, 1095, 0, 7.0, 0.5, aliases = listOf("سكر")),
        f("brown_sugar", "سكر بني", "Brown Sugar", "SWEETS", StorageLocation.PANTRY, "kg", 730, 730, 0, 12.0, 0.3),
        f("honey", "عسل طبيعي", "Natural Honey", "SWEETS", StorageLocation.PANTRY, "bottle", 1095, 1095, 0, 45.0, 0.2),
        f("almonds", "لوز", "Raw Almonds", "SWEETS", StorageLocation.PANTRY, "g", 270, 365, 540, 22.0, 100.0, listOf("nuts")),
        f("walnuts", "جوز (عين الجمل)", "Walnuts", "SWEETS", StorageLocation.PANTRY, "g", 180, 365, 540, 24.0, 100.0, listOf("nuts")),
        f("cashews", "كاجو", "Cashews", "SWEETS", StorageLocation.PANTRY, "g", 240, 365, 540, 26.0, 100.0, listOf("nuts")),
        f("pine_nuts", "صنوبر", "Pine Nuts", "SWEETS", StorageLocation.FRIDGE, "g", 90, 270, 540, 42.0, 50.0, listOf("nuts")),
        f("dark_chocolate", "شوكولاتة داكنة", "Dark Chocolate", "SWEETS", StorageLocation.PANTRY, "pack", 365, 540, 540, 14.0, 1.0),
        f("baking_powder", "بيكنج باودر", "Baking Powder", "BAKERY", StorageLocation.PANTRY, "pack", 365, 365, 0, 5.0, 1.0),
        f("instant_yeast", "خميرة فورية", "Instant Yeast", "BAKERY", StorageLocation.PANTRY, "pack", 365, 540, 730, 6.0, 1.0),
        f("cornstarch", "نشا الذرة", "Cornstarch", "GRAINS", StorageLocation.PANTRY, "pack", 730, 730, 0, 6.0, 1.0),
        f("rose_water", "ماء ورد", "Rose Water", "BEVERAGES", StorageLocation.PANTRY, "bottle", 730, 730, 0, 9.0, 0.2),
        f("coconut_shredded", "جوز هند مبشور", "Shredded Coconut", "SWEETS", StorageLocation.PANTRY, "pack", 270, 365, 540, 8.0, 1.0),
        f("tahini_halva", "حلاوة طحينية", "Halva", "SWEETS", StorageLocation.PANTRY, "pack", 365, 540, 0, 14.0, 1.0, listOf("sesame")),
        f("pickled_cucumbers", "مخلل خيار", "Pickled Cucumbers", "CANNED", StorageLocation.PANTRY, "bottle", 540, 90, 0, 10.0, 0.3)
    )

    val starterStaples: List<FoodKnowledgeEntry> = entries.filter {
        it.key in setOf(
            "basmati_rice", "olive_oil", "sunflower_oil", "sugar", "white_flour",
            "eggs", "fresh_milk", "tomatoes", "onions", "chicken_breast",
            "arabic_bread", "tomato_paste", "yogurt", "red_lentils", "dates_sukkari"
        )
    }

    fun search(query: String, limit: Int = 8): List<FoodKnowledgeEntry> {
        val norm = UnitConverter.normalizeText(query)
        if (norm.isBlank()) return entries.take(limit)
        return entries
            .mapNotNull { entry ->
                val ar = UnitConverter.normalizeText(entry.nameAr)
                val en = UnitConverter.normalizeText(entry.nameEn)
                val aliasMatch = entry.aliases.any { UnitConverter.normalizeText(it).contains(norm) }
                val score = when {
                    ar == norm || en == norm -> 100
                    ar.startsWith(norm) || en.startsWith(norm) -> 80
                    ar.contains(norm) || en.contains(norm) -> 60
                    aliasMatch -> 50
                    else -> 0
                }
                if (score > 0) entry to score else null
            }
            .sortedByDescending { it.second }
            .take(limit)
            .map { it.first }
    }

    fun bestMatch(name: String): FoodKnowledgeEntry? = search(name, limit = 1).firstOrNull()
}
