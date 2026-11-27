package com.example.domain

import com.example.model.QadrRecipe
import com.example.model.RecipeIngredient

internal val regionalRecipesPart1: List<QadrRecipe> = listOf(
    QadrRecipe(
        id = "kabsa_chicken",
        titleAr = "كبسة دجاج سعودية",
        titleEn = "Saudi Chicken Kabsa",
        cuisine = "Gulf",
        cuisineAr = "خليجي",
        servings = 6,
        prepMinutes = 55,
        tags = listOf("HALAL", "FAMILY"),
        allergens = emptyList(),
        ingredients = listOf(
            RecipeIngredient("Basmati Rice", "أرز بسمتي", 0.75, "kg", "GRAINS"),
            RecipeIngredient("Whole Chicken", "دجاج كامل", 1.2, "kg", "POULTRY"),
            RecipeIngredient("Tomatoes", "طماطم", 0.4, "kg", "VEGETABLES"),
            RecipeIngredient("Onions", "بصل", 0.3, "kg", "VEGETABLES"),
            RecipeIngredient("Tomato Paste", "معجون طماطم", 2.0, "tbsp", "CANNED"),
            RecipeIngredient("Kabsa Spice Blend", "بهارات كبسة مشكلة", 20.0, "g", "SPICES"),
            RecipeIngredient("Ghee / Clarified Butter", "سمن", 30.0, "g", "DAIRY")
        ),
        stepsAr = listOf(
            "شوّح البصل في السمن حتى يذبل ثم أضف بهارات الكبسة واللومي.",
            "أضف قطع الدجاج والطماطم ومعجون الطماطم واتركها تنضج ٣٠ دقيقة.",
            "أخرج الدجاج للتحمير وضع الأرز البسمتي المنقوع في المرق على نار هادئة ٢٠ دقيقة."
        ),
        stepsEn = listOf(
            "Saute onions in ghee until golden, then toast Kabsa spices.",
            "Add chicken, chopped tomatoes, and tomato paste; simmer 30 minutes.",
            "Roast chicken briefly while simmering soaked basmati rice in the broth for 20 minutes."
        ),
        caloriesPerServing = 540, proteinG = 32, carbsG = 64, fatG = 16
    ),
    QadrRecipe(
        id = "mandi_lamb",
        titleAr = "مندي لحم مدخّن",
        titleEn = "Smoked Lamb Mandi",
        cuisine = "Gulf",
        cuisineAr = "خليجي",
        servings = 6,
        prepMinutes = 90,
        tags = listOf("HALAL", "GUESTS"),
        allergens = emptyList(),
        ingredients = listOf(
            RecipeIngredient("Basmati Rice", "أرز بسمتي", 0.8, "kg", "GRAINS"),
            RecipeIngredient("Lamb Shoulder / Cuts", "لحم غنم", 1.5, "kg", "MEAT"),
            RecipeIngredient("Onions", "بصل", 0.25, "kg", "VEGETABLES"),
            RecipeIngredient("Saffron Threads", "زعفران", 1.0, "g", "SPICES"),
            RecipeIngredient("Green Cardamom", "هيل", 10.0, "g", "SPICES"),
            RecipeIngredient("Sunflower / Cooking Oil", "زيت دوار الشمس", 45.0, "ml", "OILS")
        ),
        stepsAr = listOf(
            "تبّل اللحم بالهيل والكركم والملح واطهه بالفرن المغطى حتى يطرى.",
            "انقع الأرز واطهه في مرق اللحم مع البصل والبهارات الصحيحة.",
            "رش منقوع الزعفران على الوجه وقدّمه مع الدقوس."
        ),
        stepsEn = listOf(
            "Rub lamb with cardamom, turmeric, and salt; slow-roast covered until tender.",
            "Simmer soaked basmati rice in strained lamb broth with whole spices.",
            "Drizzle saffron infusion over rice and serve with dakos salsa."
        ),
        caloriesPerServing = 680, proteinG = 38, carbsG = 66, fatG = 28
    ),
    QadrRecipe(
        id = "machboos_chicken",
        titleAr = "مجبوس دجاج خليجي",
        titleEn = "Gulf Chicken Machboos",
        cuisine = "Gulf",
        cuisineAr = "خليجي",
        servings = 5,
        prepMinutes = 55,
        tags = listOf("HALAL", "FAMILY"),
        allergens = emptyList(),
        ingredients = listOf(
            RecipeIngredient("Basmati Rice", "أرز بسمتي", 0.65, "kg", "GRAINS"),
            RecipeIngredient("Chicken Thighs", "أفخاذ دجاج", 1.0, "kg", "POULTRY"),
            RecipeIngredient("Onions", "بصل", 0.35, "kg", "VEGETABLES"),
            RecipeIngredient("Dried Black Lime (Loomi)", "لومي (ليمون أسود)", 15.0, "g", "SPICES"),
            RecipeIngredient("Tomatoes", "طماطم", 0.3, "kg", "VEGETABLES"),
            RecipeIngredient("Fresh Cilantro", "كزبرة خضراء", 1.0, "pack", "VEGETABLES")
        ),
        stepsAr = listOf(
            "كرمل البصل ثم أضف اللومي والكركم والكزبرة والدجاج.",
            "أضف الطماطم والماء واترك الدجاج ينضج ثم اطه الأرز في المرق.",
            "زيّن الوجه بالبصل المحمّر والزبيب."
        ),
        stepsEn = listOf(
            "Caramelize onions, add black lime, turmeric, cilantro, and chicken.",
            "Simmer with tomatoes and water, then cook soaked rice in the spiced stock.",
            "Garnish with crispy onions before serving."
        ),
        caloriesPerServing = 520, proteinG = 30, carbsG = 60, fatG = 16
    ),
    QadrRecipe(
        id = "koshari_egyptian",
        titleAr = "كشري مصري أصيل",
        titleEn = "Egyptian Koshari",
        cuisine = "Egyptian",
        cuisineAr = "مصري",
        servings = 6,
        prepMinutes = 50,
        tags = listOf("HALAL", "VEGETARIAN", "BUDGET"),
        allergens = listOf("gluten"),
        ingredients = listOf(
            RecipeIngredient("Egyptian Short-Grain Rice", "أرز مصري", 0.4, "kg", "GRAINS"),
            RecipeIngredient("Brown Lentils", "عدس بني", 0.3, "kg", "GRAINS"),
            RecipeIngredient("Spaghetti Pasta", "مكرونة سباغيتي", 1.0, "pack", "GRAINS"),
            RecipeIngredient("Canned Chickpeas", "حمص معلب", 1.0, "can", "CANNED"),
            RecipeIngredient("Onions", "بصل", 0.4, "kg", "VEGETABLES"),
            RecipeIngredient("Tomato Paste", "معجون طماطم", 3.0, "tbsp", "CANNED"),
            RecipeIngredient("Ground Cumin", "كمون مطحون", 10.0, "g", "SPICES")
        ),
        stepsAr = listOf(
            "اقلِ شرائح البصل حتى تقرمش ثم استخدم نفس الزيت للأرز والعدس.",
            "اسلق المكرونة وحضّر صلصة الطماطم بالثوم والخل والكمون.",
            "رتّب الطبقات مع الحمص والبصل المقرمش."
        ),
        stepsEn = listOf(
            "Fry sliced onions until crisp; use the fragrant oil for rice and brown lentils.",
            "Boil pasta and prepare cumin-garlic-vinegar tomato sauce.",
            "Layer rice, lentils, pasta, chickpeas, sauce, and crispy onions."
        ),
        caloriesPerServing = 490, proteinG = 18, carbsG = 84, fatG = 10
    ),
    QadrRecipe(
        id = "mansaf_jordanian",
        titleAr = "منسف لحم باللبن",
        titleEn = "Lamb Mansaf",
        cuisine = "Levantine",
        cuisineAr = "شامي",
        servings = 6,
        prepMinutes = 80,
        tags = listOf("HALAL", "GUESTS"),
        allergens = listOf("dairy", "nuts"),
        ingredients = listOf(
            RecipeIngredient("Lamb Shoulder / Cuts", "لحم غنم", 1.4, "kg", "MEAT"),
            RecipeIngredient("Egyptian Short-Grain Rice", "أرز مصري", 0.7, "kg", "GRAINS"),
            RecipeIngredient("Laban (Buttermilk)", "لبن طازج", 1.5, "L", "DAIRY"),
            RecipeIngredient("Ghee / Clarified Butter", "سمن", 40.0, "g", "DAIRY"),
            RecipeIngredient("Raw Almonds", "لوز", 80.0, "g", "SWEETS"),
            RecipeIngredient("Arabic Pita Bread", "خبز عربي", 1.0, "pack", "BAKERY")
        ),
        stepsAr = listOf(
            "اطه اللحم في اللبن المطبوخ مع التحريك المستمر حتى الغليان.",
            "اطه الأرز المصري بالسمن والكركم.",
            "افرد الخبز واشربه باللبن ثم ضع الأرز واللحم واللوز المحمص."
        ),
        stepsEn = listOf(
            "Simmer lamb in tempered laban yogurt sauce until fork-tender.",
            "Cook short-grain rice with ghee and a pinch of turmeric.",
            "Layer flatbread soaked in broth, rice, lamb, and toasted almonds."
        ),
        caloriesPerServing = 710, proteinG = 40, carbsG = 62, fatG = 32
    ),
    QadrRecipe(
        id = "shakshuka",
        titleAr = "شكشوكة طماطم وبيض",
        titleEn = "Classic Shakshuka",
        cuisine = "Arabic",
        cuisineAr = "عربي",
        servings = 4,
        prepMinutes = 20,
        tags = listOf("HALAL", "VEGETARIAN", "QUICK", "KID_FRIENDLY"),
        allergens = listOf("eggs"),
        ingredients = listOf(
            RecipeIngredient("Eggs", "بيض", 6.0, "piece", "DAIRY"),
            RecipeIngredient("Tomatoes", "طماطم", 0.5, "kg", "VEGETABLES"),
            RecipeIngredient("Bell Peppers", "فلفل رومي", 0.2, "kg", "VEGETABLES"),
            RecipeIngredient("Onions", "بصل", 0.15, "kg", "VEGETABLES"),
            RecipeIngredient("Extra Virgin Olive Oil", "زيت زيتون بكر", 2.0, "tbsp", "OILS"),
            RecipeIngredient("Ground Cumin", "كمون مطحون", 5.0, "g", "SPICES")
        ),
        stepsAr = listOf(
            "شوّح البصل والفلفل الرومي في زيت الزيتون حتى يطرى.",
            "أضف الطماطم والكمون واترك الصلصة تتسبك ٨ دقائق.",
            "اكسر البيض فوق الصلصة وغطِّ المقلاة حتى ينضج."
        ),
        stepsEn = listOf(
            "Saute onions and bell peppers in olive oil until softened.",
            "Simmer diced tomatoes with cumin and paprika for 8 minutes.",
            "Make wells, crack in eggs, and cover until whites are set."
        ),
        caloriesPerServing = 250, proteinG = 14, carbsG = 12, fatG = 16
    ),
    QadrRecipe(
        id = "ful_medames",
        titleAr = "فول مدمس بالطحينة والزيت",
        titleEn = "Ful Medames with Tahini",
        cuisine = "Egyptian",
        cuisineAr = "مصري",
        servings = 4,
        prepMinutes = 15,
        tags = listOf("HALAL", "VEGETARIAN", "QUICK", "BUDGET"),
        allergens = listOf("sesame"),
        ingredients = listOf(
            RecipeIngredient("Canned Ful Medames", "فول مدمس معلب", 2.0, "can", "CANNED"),
            RecipeIngredient("Tomatoes", "طماطم", 0.2, "kg", "VEGETABLES"),
            RecipeIngredient("Tahini (Sesame Paste)", "طحينة سائلة", 3.0, "tbsp", "OILS"),
            RecipeIngredient("Lemons", "ليمون", 0.15, "kg", "FRUITS"),
            RecipeIngredient("Extra Virgin Olive Oil", "زيت زيتون بكر", 2.0, "tbsp", "OILS"),
            RecipeIngredient("Fresh Parsley", "بقدونس", 0.5, "pack", "VEGETABLES")
        ),
        stepsAr = listOf(
            "سخّن الفول واهرسه جزئياً مع الكمون والملح.",
            "أضف الطحينة وعصير الليمون ثم زيّنه بالطماطم والبقدونس وزيت الزيتون."
        ),
        stepsEn = listOf(
            "Warm fava beans and lightly mash with cumin and salt.",
            "Swirl in tahini and lemon juice, then top with tomatoes, parsley, and olive oil."
        ),
        caloriesPerServing = 290, proteinG = 14, carbsG = 34, fatG = 11
    ),
    QadrRecipe(
        id = "chicken_biryani",
        titleAr = "برياني دجاج بالزعفران",
        titleEn = "Hyderabadi Chicken Biryani",
        cuisine = "South Asian",
        cuisineAr = "آسيوي",
        servings = 6,
        prepMinutes = 65,
        tags = listOf("HALAL", "SPICY", "FAMILY"),
        allergens = listOf("dairy"),
        ingredients = listOf(
            RecipeIngredient("Basmati Rice", "أرز بسمتي", 0.75, "kg", "GRAINS"),
            RecipeIngredient("Chicken Breast", "صدور دجاج", 0.9, "kg", "POULTRY"),
            RecipeIngredient("Plain Yogurt", "زبادي", 1.0, "pack", "DAIRY"),
            RecipeIngredient("Onions", "بصل", 0.35, "kg", "VEGETABLES"),
            RecipeIngredient("Garam Masala", "جارام ماسالا", 15.0, "g", "SPICES"),
            RecipeIngredient("Fresh Mint", "نعناع طازج", 1.0, "pack", "VEGETABLES"),
            RecipeIngredient("Saffron Threads", "زعفران", 1.0, "g", "SPICES")
        ),
        stepsAr = listOf(
            "تبّل الدجاج بالزبادي والبهارات والنعناع لمدة ٣٠ دقيقة ثم اطهه.",
            "اسلق الأرز البسمتي ثلاث أرباع استواء.",
            "رتّب طبقات الدجاج والأرز والزعفران والبصل المقرمش واكتم البخار ٢٠ دقيقة."
        ),
        stepsEn = listOf(
            "Marinate chicken in yogurt, garam masala, and mint, then cook until tender.",
            "Parboil basmati rice to 75% doneness.",
            "Layer chicken and rice with saffron milk and fried onions; steam 20 minutes."
        ),
        caloriesPerServing = 560, proteinG = 34, carbsG = 66, fatG = 17
    ),
    QadrRecipe(
        id = "maqluba_eggplant",
        titleAr = "مقلوبة باذنجان بالدجاج",
        titleEn = "Eggplant & Chicken Maqluba",
        cuisine = "Levantine",
        cuisineAr = "شامي",
        servings = 6,
        prepMinutes = 65,
        tags = listOf("HALAL", "FAMILY"),
        allergens = emptyList(),
        ingredients = listOf(
            RecipeIngredient("Basmati Rice", "أرز بسمتي", 0.65, "kg", "GRAINS"),
            RecipeIngredient("Chicken Thighs", "أفخاذ دجاج", 1.0, "kg", "POULTRY"),
            RecipeIngredient("Eggplant", "باذنجان", 0.6, "kg", "VEGETABLES"),
            RecipeIngredient("Potatoes", "بطاطس", 0.4, "kg", "VEGETABLES"),
            RecipeIngredient("Tomatoes", "طماطم", 0.3, "kg", "VEGETABLES"),
            RecipeIngredient("Cinnamon Sticks / Ground", "قرفة (دارسين)", 8.0, "g", "SPICES")
        ),
        stepsAr = listOf(
            "اشوِ شرائح الباذنجان والبطاطس ثم اسلق الدجاج مع القرفة والهيل.",
            "رتّب الطماطم والخضار والدجاج والأرز في القدر واسكب المرق.",
            "اطه على نار هادئة ٢٥ دقيقة ثم اقلب القدر في طبق التقديم."
        ),
        stepsEn = listOf(
            "Roast eggplant and potato slices; simmer spiced chicken for broth.",
            "Layer tomatoes, vegetables, chicken, and rice in a pot; pour broth over.",
            "Simmer 25 minutes, rest 10 minutes, and flip onto a serving platter."
        ),
        caloriesPerServing = 550, proteinG = 29, carbsG = 62, fatG = 19
    ),
    QadrRecipe(
        id = "mujadara",
        titleAr = "مجدرة عدس وبرغل",
        titleEn = "Lentil & Bulgur Mujadara",
        cuisine = "Levantine",
        cuisineAr = "شامي",
        servings = 4,
        prepMinutes = 35,
        tags = listOf("HALAL", "VEGETARIAN", "BUDGET"),
        allergens = listOf("gluten"),
        ingredients = listOf(
            RecipeIngredient("Brown Lentils", "عدس بني", 0.3, "kg", "GRAINS"),
            RecipeIngredient("Bulgur Wheat", "برغل", 0.3, "kg", "GRAINS"),
            RecipeIngredient("Onions", "بصل", 0.4, "kg", "VEGETABLES"),
            RecipeIngredient("Extra Virgin Olive Oil", "زيت زيتون بكر", 4.0, "tbsp", "OILS"),
            RecipeIngredient("Ground Cumin", "كمون مطحون", 8.0, "g", "SPICES")
        ),
        stepsAr = listOf(
            "اسلق العدس حتى يقارب النضج ثم أضف البرغل والكمون والملح.",
            "حمّر شرائح البصل في زيت الزيتون وقدّمها على الوجه مع الزبادي."
        ),
        stepsEn = listOf(
            "Simmer brown lentils until nearly tender, then fold in bulgur and cumin.",
            "Caramelize onions in olive oil and pile generously on top."
        ),
        caloriesPerServing = 410, proteinG = 16, carbsG = 60, fatG = 12
    ),
    QadrRecipe(
        id = "fattoush_salad",
        titleAr = "سلطة فتوش بالرمان والسماق",
        titleEn = "Fattoush Salad",
        cuisine = "Levantine",
        cuisineAr = "شامي",
        servings = 4,
        prepMinutes = 15,
        tags = listOf("HALAL", "VEGETARIAN", "QUICK"),
        allergens = listOf("gluten"),
        ingredients = listOf(
            RecipeIngredient("Romaine Lettuce", "خس", 1.0, "piece", "VEGETABLES"),
            RecipeIngredient("Cucumbers", "خيار", 0.3, "kg", "VEGETABLES"),
            RecipeIngredient("Tomatoes", "طماطم", 0.3, "kg", "VEGETABLES"),
            RecipeIngredient("Arabic Pita Bread", "خبز عربي", 0.5, "pack", "BAKERY"),
            RecipeIngredient("Pomegranate Molasses", "دبس رمان", 2.0, "tbsp", "OILS"),
            RecipeIngredient("Sumac", "سماق", 10.0, "g", "SPICES"),
            RecipeIngredient("Extra Virgin Olive Oil", "زيت زيتون بكر", 3.0, "tbsp", "OILS")
        ),
        stepsAr = listOf(
            "قطّع الخضار والنعناع وحمّص مكعبات الخبز العربي.",
            "اخلط دبس الرمان وزيت الزيتون والليمون والسماق وتبّل السلطة عند التقديم."
        ),
        stepsEn = listOf(
            "Chop lettuce, cucumbers, tomatoes, and mint; toast pita squares.",
            "Whisk olive oil, lemon, sumac, and pomegranate molasses; toss with toasted pita."
        ),
        caloriesPerServing = 210, proteinG = 5, carbsG = 24, fatG = 11
    ),
    QadrRecipe(
        id = "tabbouleh",
        titleAr = "تبولة بقدونس وبرغل",
        titleEn = "Classic Tabbouleh",
        cuisine = "Levantine",
        cuisineAr = "شامي",
        servings = 4,
        prepMinutes = 20,
        tags = listOf("HALAL", "VEGETARIAN", "QUICK"),
        allergens = listOf("gluten"),
        ingredients = listOf(
            RecipeIngredient("Fresh Parsley", "بقدونس", 3.0, "pack", "VEGETABLES"),
            RecipeIngredient("Fresh Mint", "نعناع طازج", 1.0, "pack", "VEGETABLES"),
            RecipeIngredient("Tomatoes", "طماطم", 0.3, "kg", "VEGETABLES"),
            RecipeIngredient("Bulgur Wheat", "برغل", 0.08, "kg", "GRAINS"),
            RecipeIngredient("Lemons", "ليمون", 0.2, "kg", "FRUITS"),
            RecipeIngredient("Extra Virgin Olive Oil", "زيت زيتون بكر", 3.0, "tbsp", "OILS")
        ),
        stepsAr = listOf(
            "انقع البرغل في عصير الليمون وافرم البقدونس والنعناع والطماطم ناعماً.",
            "امزج المكونات مع زيت الزيتون والملح وقدّمها فوراً."
        ),
        stepsEn = listOf(
            "Soak fine bulgur in lemon juice; finely chop parsley, mint, and tomatoes.",
            "Toss gently with olive oil and salt just before serving."
        ),
        caloriesPerServing = 190, proteinG = 4, carbsG = 18, fatG = 12
    ),
    QadrRecipe(
        id = "red_lentil_soup",
        titleAr = "شوربة عدس دافئة بالكمون",
        titleEn = "Spiced Red Lentil Soup",
        cuisine = "Arabic",
        cuisineAr = "عربي",
        servings = 4,
        prepMinutes = 30,
        tags = listOf("HALAL", "VEGETARIAN", "KID_FRIENDLY", "QUICK"),
        allergens = emptyList(),
        ingredients = listOf(
            RecipeIngredient("Red Lentils", "عدس أحمر", 0.35, "kg", "GRAINS"),
            RecipeIngredient("Carrots", "جزر", 0.2, "kg", "VEGETABLES"),
            RecipeIngredient("Onions", "بصل", 0.15, "kg", "VEGETABLES"),
            RecipeIngredient("Ground Cumin", "كمون مطحون", 8.0, "g", "SPICES"),
            RecipeIngredient("Lemons", "ليمون", 0.15, "kg", "FRUITS")
        ),
        stepsAr = listOf(
            "شوّح البصل والجزر ثم أضف العدس المغسول والكمون والماء.",
            "اتركها تغلي ٢٠ دقيقة ثم اهرسها وقدّمها مع عصير الليمون."
        ),
        stepsEn = listOf(
            "Saute onions and carrots, add rinsed red lentils, cumin, and water.",
            "Simmer 20 minutes, blend smooth, and finish with fresh lemon."
        ),
        caloriesPerServing = 260, proteinG = 15, carbsG = 44, fatG = 3
    ),
    QadrRecipe(
        id = "harira_moroccan",
        titleAr = "حريرة مغربية بالحمص والعدس",
        titleEn = "Moroccan Harira Soup",
        cuisine = "Maghrebi",
        cuisineAr = "مغربي",
        servings = 6,
        prepMinutes = 50,
        tags = listOf("HALAL", "FAMILY"),
        allergens = listOf("gluten"),
        ingredients = listOf(
            RecipeIngredient("Canned Chickpeas", "حمص معلب", 1.0, "can", "CANNED"),
            RecipeIngredient("Brown Lentils", "عدس بني", 0.15, "kg", "GRAINS"),
            RecipeIngredient("Tomatoes", "طماطم", 0.5, "kg", "VEGETABLES"),
            RecipeIngredient("Vermicelli", "شعيرية", 0.5, "pack", "GRAINS"),
            RecipeIngredient("Fresh Cilantro", "كزبرة خضراء", 1.0, "pack", "VEGETABLES"),
            RecipeIngredient("Fresh Ginger", "زنجبيل طازج", 20.0, "g", "VEGETABLES")
        ),
        stepsAr = listOf(
            "اطه الطماطم مع العدس والحمص والزنجبيل والكركم والكزبرة.",
            "أضف الشعيرية في آخر ٨ دقائق وقدّمها مع التمر والليمون."
        ),
        stepsEn = listOf(
            "Simmer blended tomatoes with lentils, chickpeas, ginger, and cilantro.",
            "Stir in vermicelli for the final 8 minutes and serve with lemon."
        ),
        caloriesPerServing = 310, proteinG = 14, carbsG = 54, fatG = 4
    ),
    QadrRecipe(
        id = "molokhia_chicken",
        titleAr = "ملوخية بالدجاج والأرز",
        titleEn = "Chicken Molokhia with Rice",
        cuisine = "Egyptian",
        cuisineAr = "مصري",
        servings = 5,
        prepMinutes = 45,
        tags = listOf("HALAL", "FAMILY"),
        allergens = emptyList(),
        ingredients = listOf(
            RecipeIngredient("Frozen Minced Molokhia", "ملوخية مجمدة", 1.0, "pack", "FROZEN"),
            RecipeIngredient("Whole Chicken", "دجاج كامل", 1.1, "kg", "POULTRY"),
            RecipeIngredient("Egyptian Short-Grain Rice", "أرز مصري", 0.5, "kg", "GRAINS"),
            RecipeIngredient("Garlic", "ثوم", 2.0, "piece", "VEGETABLES"),
            RecipeIngredient("Ground Coriander", "كزبرة ناشفة", 10.0, "g", "SPICES")
        ),
        stepsAr = listOf(
            "اسلق الدجاج للحصول على مرق غني، ثم أذب الملوخية في المرق الساخن.",
            "حضّر طشة الثوم والكزبرة في السمن واسكبها فوق الملوخية وقدّمها مع الأرز."
        ),
        stepsEn = listOf(
            "Poach chicken to make rich broth; whisk minced molokhia into simmering stock.",
            "Sizzle garlic and ground coriander in ghee, pour over molokhia, and serve with rice."
        ),
        caloriesPerServing = 480, proteinG = 31, carbsG = 52, fatG = 16
    ),
    QadrRecipe(
        id = "shawarma_bowl",
        titleAr = "صحن شاورما دجاج منزلي",
        titleEn = "Homemade Chicken Shawarma Bowl",
        cuisine = "Levantine",
        cuisineAr = "شامي",
        servings = 4,
        prepMinutes = 35,
        tags = listOf("HALAL", "QUICK", "KID_FRIENDLY"),
        allergens = listOf("dairy", "sesame"),
        ingredients = listOf(
            RecipeIngredient("Chicken Breast", "صدور دجاج", 0.7, "kg", "POULTRY"),
            RecipeIngredient("Plain Yogurt", "زبادي", 1.0, "pack", "DAIRY"),
            RecipeIngredient("Tahini (Sesame Paste)", "طحينة سائلة", 2.0, "tbsp", "OILS"),
            RecipeIngredient("Cucumbers", "خيار", 0.2, "kg", "VEGETABLES"),
            RecipeIngredient("Tomatoes", "طماطم", 0.25, "kg", "VEGETABLES"),
            RecipeIngredient("Pickled Cucumbers", "مخلل خيار", 0.15, "bottle", "CANNED")
        ),
        stepsAr = listOf(
            "تبّل شرائح الدجاج بالزبادي والكمون والبابريكا والليمون واشوها.",
            "قدّمها مع سلطة الطماطم والخيار والمخلل وصلصة الطحينة."
        ),
        stepsEn = listOf(
            "Marinate chicken strips in yogurt, cumin, paprika, and lemon; sear until golden.",
            "Serve over fresh cucumber-tomato salad with pickles and tahini drizzle."
        ),
        caloriesPerServing = 390, proteinG = 38, carbsG = 16, fatG = 19
    ),
    QadrRecipe(
        id = "jareesh_saudi",
        titleAr = "جريش أبيض باللبن",
        titleEn = "Creamy Saudi Jareesh",
        cuisine = "Gulf",
        cuisineAr = "خليجي",
        servings = 6,
        prepMinutes = 75,
        tags = listOf("HALAL", "FAMILY"),
        allergens = listOf("gluten", "dairy"),
        ingredients = listOf(
            RecipeIngredient("Cracked Wheat (Jareesh)", "جريش", 0.6, "kg", "GRAINS"),
            RecipeIngredient("Laban (Buttermilk)", "لبن طازج", 1.0, "L", "DAIRY"),
            RecipeIngredient("Onions", "بصل", 0.3, "kg", "VEGETABLES"),
            RecipeIngredient("Unsalted Butter", "زبدة", 60.0, "g", "DAIRY"),
            RecipeIngredient("Ground Cumin", "كمون مطحون", 8.0, "g", "SPICES")
        ),
        stepsAr = listOf(
            "اطه الجريش مع البصل والكمون والماء على نار هادئة ساعة كاملة.",
            "أضف اللبن الدافئ واخفق حتى يصبح كريمياً وزيّنه بالمسمنة."
        ),
        stepsEn = listOf(
            "Simmer cracked wheat with onions and cumin gently for an hour until creamy.",
            "Fold in warm laban, mash lightly, and top with spiced caramelized onions."
        ),
        caloriesPerServing = 420, proteinG = 15, carbsG = 62, fatG = 13
    ),
    QadrRecipe(
        id = "saleeq_chicken",
        titleAr = "سليق طائفي بالحليب والسمن",
        titleEn = "Creamy Taif Chicken Saleeq",
        cuisine = "Gulf",
        cuisineAr = "خليجي",
        servings = 5,
        prepMinutes = 55,
        tags = listOf("HALAL", "KID_FRIENDLY", "FAMILY"),
        allergens = listOf("dairy"),
        ingredients = listOf(
            RecipeIngredient("Egyptian Short-Grain Rice", "أرز مصري", 0.6, "kg", "GRAINS"),
            RecipeIngredient("Whole Chicken", "دجاج كامل", 1.1, "kg", "POULTRY"),
            RecipeIngredient("Fresh Milk", "حليب طازج", 0.75, "L", "DAIRY"),
            RecipeIngredient("Ghee / Clarified Butter", "سمن", 40.0, "g", "DAIRY"),
            RecipeIngredient("Green Cardamom", "هيل", 5.0, "g", "SPICES")
        ),
        stepsAr = listOf(
            "اسلق الدجاج بالهيل والمستكة ثم حمّره في الفرن.",
            "اطه الأرز المصري في مرق الدجاج ثم أضف الحليب والسمن حتى يصبح ناعماً."
        ),
        stepsEn = listOf(
            "Simmer chicken with cardamom, then roast skin until crisp.",
            "Cook short-grain rice in chicken stock, then fold in warm milk and ghee."
        ),
        caloriesPerServing = 580, proteinG = 31, carbsG = 64, fatG = 21
    ),
    QadrRecipe(
        id = "bamia_stew",
        titleAr = "إيدام بامية باللحم والطماطم",
        titleEn = "Okra & Lamb Stew (Bamia)",
        cuisine = "Arabic",
        cuisineAr = "عربي",
        servings = 5,
        prepMinutes = 55,
        tags = listOf("HALAL", "FAMILY"),
        allergens = emptyList(),
        ingredients = listOf(
            RecipeIngredient("Okra", "بامية", 0.6, "kg", "VEGETABLES"),
            RecipeIngredient("Beef Stew Cubes", "لحم بقري قطع", 0.6, "kg", "MEAT"),
            RecipeIngredient("Tomatoes", "طماطم", 0.5, "kg", "VEGETABLES"),
            RecipeIngredient("Tomato Paste", "معجون طماطم", 2.0, "tbsp", "CANNED"),
            RecipeIngredient("Garlic", "ثوم", 1.0, "piece", "VEGETABLES"),
            RecipeIngredient("Lemons", "ليمون", 0.1, "kg", "FRUITS")
        ),
        stepsAr = listOf(
            "شوّح اللحم مع البصل والثوم ثم أضف الطماطم وصلصتها واتركه ينضج.",
            "أضف البامية وعصير الليمون واترك الإيدام يتسبك ٢٠ دقيقة."
        ),
        stepsEn = listOf(
            "Brown meat with onions and garlic, add tomatoes and paste, simmer until tender.",
            "Add okra pods and lemon juice; simmer gently for 20 minutes."
        ),
        caloriesPerServing = 380, proteinG = 28, carbsG = 22, fatG = 19
    ),
    QadrRecipe(
        id = "stuffed_zucchini",
        titleAr = "كوسا محشي بالأرز واللحم",
        titleEn = "Stuffed Zucchini (Kousa Mahshi)",
        cuisine = "Levantine",
        cuisineAr = "شامي",
        servings = 5,
        prepMinutes = 70,
        tags = listOf("HALAL", "FAMILY"),
        allergens = emptyList(),
        ingredients = listOf(
            RecipeIngredient("Zucchini", "كوسا", 1.2, "kg", "VEGETABLES"),
            RecipeIngredient("Egyptian Short-Grain Rice", "أرز مصري", 0.35, "kg", "GRAINS"),
            RecipeIngredient("Ground Beef", "لحم بقري مفروم", 0.35, "kg", "MEAT"),
            RecipeIngredient("Tomatoes", "طماطم", 0.5, "kg", "VEGETABLES"),
            RecipeIngredient("Tomato Paste", "معجون طماطم", 2.0, "tbsp", "CANNED"),
            RecipeIngredient("Fresh Mint", "نعناع طازج", 0.5, "pack", "VEGETABLES")
        ),
        stepsAr = listOf(
            "احفر الكوسا واحشها بخليط الأرز واللحم المفروم والبهارات.",
            "اطهها في صلصة الطماطم والنعناع والثوم ٤٠ دقيقة."
        ),
        stepsEn = listOf(
            "Core zucchinis and fill loosely with spiced rice and ground beef.",
            "Simmer in garlicky tomato broth with dried or fresh mint for 40 minutes."
        ),
        caloriesPerServing = 430, proteinG = 22, carbsG = 46, fatG = 16
    ),
    QadrRecipe(
        id = "baked_samboosa",
        titleAr = "سمبوسة لحم وخضار بالفرن",
        titleEn = "Baked Spiced Beef Samboosa",
        cuisine = "Gulf",
        cuisineAr = "خليجي",
        servings = 6,
        prepMinutes = 40,
        tags = listOf("HALAL", "KID_FRIENDLY"),
        allergens = listOf("gluten"),
        ingredients = listOf(
            RecipeIngredient("Samboosa Pastry Sheets", "رقائق سمبوسة", 1.0, "pack", "BAKERY"),
            RecipeIngredient("Ground Beef", "لحم بقري مفروم", 0.4, "kg", "MEAT"),
            RecipeIngredient("Onions", "بصل", 0.2, "kg", "VEGETABLES"),
            RecipeIngredient("Fresh Parsley", "بقدونس", 1.0, "pack", "VEGETABLES"),
            RecipeIngredient("Green Onions", "بصل أخضر", 0.5, "pack", "VEGETABLES"),
            RecipeIngredient("Ground Cumin", "كمون مطحون", 6.0, "g", "SPICES")
        ),
        stepsAr = listOf(
            "عصّج اللحم المفروم مع البصل والكمون ثم أضف البقدونس بعد أن يبرد.",
            "احشُ الرقائق وادهنها بالزيت واخبزها في الفرن ٢٠ دقيقة حتى تقرمش."
        ),
        stepsEn = listOf(
            "Brown beef with onions and cumin; fold in fresh parsley once cooled.",
            "Fold triangles, brush lightly with oil, and bake 20 minutes until golden."
        ),
        caloriesPerServing = 290, proteinG = 18, carbsG = 26, fatG = 12
    )
)
