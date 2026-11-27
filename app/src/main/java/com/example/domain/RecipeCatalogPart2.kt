package com.example.domain

import com.example.model.QadrRecipe
import com.example.model.RecipeIngredient

internal val internationalRecipesPart2: List<QadrRecipe> = listOf(
    QadrRecipe(
        id = "grilled_kofta",
        titleAr = "كفتة مشوية مع بطاطس",
        titleEn = "Grilled Beef Kofta & Potatoes",
        cuisine = "Arabic",
        cuisineAr = "عربي",
        servings = 4,
        prepMinutes = 35,
        tags = listOf("HALAL", "KID_FRIENDLY"),
        allergens = emptyList(),
        ingredients = listOf(
            RecipeIngredient("Seasoned Kofta", "كفتة متبلة", 0.7, "kg", "MEAT"),
            RecipeIngredient("Potatoes", "بطاطس", 0.5, "kg", "VEGETABLES"),
            RecipeIngredient("Tomatoes", "طماطم", 0.3, "kg", "VEGETABLES"),
            RecipeIngredient("Fresh Parsley", "بقدونس", 1.0, "pack", "VEGETABLES"),
            RecipeIngredient("Sumac", "سماق", 6.0, "g", "SPICES")
        ),
        stepsAr = listOf(
            "شكّل الكفتة واشوها مع شرائح البطاطس والطماطم في الفرن ٢٥ دقيقة.",
            "قدّمها مع البقدونس والسماق."
        ),
        stepsEn = listOf(
            "Shape kofta skewers and roast alongside sliced potatoes and tomatoes for 25 minutes.",
            "Finish with fresh parsley and sumac."
        ),
        caloriesPerServing = 470, proteinG = 32, carbsG = 28, fatG = 25
    ),
    QadrRecipe(
        id = "falafel_bowl",
        titleAr = "طبق فلافل حمص بالفرن",
        titleEn = "Crispy Baked Falafel Bowl",
        cuisine = "Levantine",
        cuisineAr = "شامي",
        servings = 4,
        prepMinutes = 35,
        tags = listOf("HALAL", "VEGETARIAN"),
        allergens = listOf("sesame"),
        ingredients = listOf(
            RecipeIngredient("Dried Chickpeas", "حمص جاف", 0.35, "kg", "GRAINS"),
            RecipeIngredient("Fresh Parsley", "بقدونس", 1.0, "pack", "VEGETABLES"),
            RecipeIngredient("Fresh Cilantro", "كزبرة خضراء", 1.0, "pack", "VEGETABLES"),
            RecipeIngredient("Garlic", "ثوم", 1.0, "piece", "VEGETABLES"),
            RecipeIngredient("Tahini (Sesame Paste)", "طحينة سائلة", 3.0, "tbsp", "OILS"),
            RecipeIngredient("Romaine Lettuce", "خس", 1.0, "piece", "VEGETABLES")
        ),
        stepsAr = listOf(
            "اطحن الحمص المنقوع مع البقدونس والكزبرة والثوم والكمون.",
            "اخبز الأقراص وقدّمها فوق الخس مع صلصة الطحينة."
        ),
        stepsEn = listOf(
            "Pulse soaked chickpeas with parsley, cilantro, garlic, and cumin.",
            "Bake patties until crisp and serve over greens with tahini sauce."
        ),
        caloriesPerServing = 380, proteinG = 16, carbsG = 46, fatG = 14
    ),
    QadrRecipe(
        id = "salmon_quinoa",
        titleAr = "سلمون مشوي مع كينوا وخضار",
        titleEn = "Grilled Salmon & Quinoa Bowl",
        cuisine = "International",
        cuisineAr = "عالمي",
        servings = 2,
        prepMinutes = 25,
        tags = listOf("HALAL", "QUICK", "HIGH_PROTEIN"),
        allergens = listOf("fish"),
        ingredients = listOf(
            RecipeIngredient("Salmon Fillet", "فيليه سلمون", 0.4, "kg", "FISH"),
            RecipeIngredient("Quinoa", "كينوا", 0.18, "kg", "GRAINS"),
            RecipeIngredient("Broccoli", "بروكلي", 1.0, "piece", "VEGETABLES"),
            RecipeIngredient("Lemons", "ليمون", 0.1, "kg", "FRUITS"),
            RecipeIngredient("Extra Virgin Olive Oil", "زيت زيتون بكر", 2.0, "tbsp", "OILS")
        ),
        stepsAr = listOf(
            "اسلق الكينوا واطه البروكلي على البخار.",
            "اشوِ السلمون بزيت الزيتون والليمون ١٢ دقيقة وقدّمه ساخناً."
        ),
        stepsEn = listOf(
            "Simmer quinoa and steam broccoli florets.",
            "Sear salmon fillets in olive oil and lemon for 12 minutes."
        ),
        caloriesPerServing = 510, proteinG = 40, carbsG = 34, fatG = 24
    ),
    QadrRecipe(
        id = "pasta_arrabbiata",
        titleAr = "مكرونة أرابياتا بالطماطم",
        titleEn = "Spicy Pasta Arrabbiata",
        cuisine = "Italian",
        cuisineAr = "إيطالي",
        servings = 4,
        prepMinutes = 25,
        tags = listOf("HALAL", "VEGETARIAN", "SPICY", "QUICK"),
        allergens = listOf("gluten"),
        ingredients = listOf(
            RecipeIngredient("Penne Pasta", "مكرونة بيني", 1.0, "pack", "GRAINS"),
            RecipeIngredient("Canned Chopped Tomatoes", "طماطم مقطعة معلبة", 2.0, "can", "CANNED"),
            RecipeIngredient("Garlic", "ثوم", 1.0, "piece", "VEGETABLES"),
            RecipeIngredient("Green Chili Peppers", "فلفل حار", 0.3, "pack", "VEGETABLES"),
            RecipeIngredient("Extra Virgin Olive Oil", "زيت زيتون بكر", 3.0, "tbsp", "OILS")
        ),
        stepsAr = listOf(
            "اسلق المكرونة وحضّر صلصة الطماطم بالثوم والفلفل الحار وزيت الزيتون.",
            "قلّب المكرونة مع الصلصة وقدّمها ساخنة."
        ),
        stepsEn = listOf(
            "Boil penne al dente while simmering garlic, chili, and chopped tomatoes in olive oil.",
            "Toss pasta in sauce with a splash of pasta water."
        ),
        caloriesPerServing = 420, proteinG = 13, carbsG = 68, fatG = 11
    ),
    QadrRecipe(
        id = "chicken_alfredo",
        titleAr = "باستا ألفريدو بالدجاج",
        titleEn = "Creamy Chicken Alfredo Pasta",
        cuisine = "Italian",
        cuisineAr = "إيطالي",
        servings = 4,
        prepMinutes = 30,
        tags = listOf("HALAL", "KID_FRIENDLY", "QUICK"),
        allergens = listOf("gluten", "dairy"),
        ingredients = listOf(
            RecipeIngredient("Spaghetti Pasta", "مكرونة سباغيتي", 1.0, "pack", "GRAINS"),
            RecipeIngredient("Chicken Breast", "صدور دجاج", 0.5, "kg", "POULTRY"),
            RecipeIngredient("Cooking Cream", "كريمة طبخ", 250.0, "ml", "DAIRY"),
            RecipeIngredient("Fresh Mushrooms", "فطر طازج", 1.0, "pack", "VEGETABLES"),
            RecipeIngredient("Mozzarella Cheese", "جبن موزاريلا", 100.0, "g", "DAIRY")
        ),
        stepsAr = listOf(
            "شوّح شرائح الدجاج والفطر ثم أضف كريمة الطبخ والجبن.",
            "اخلطها مع المكرونة المسلوقة وقدّمها فوراً."
        ),
        stepsEn = listOf(
            "Sear sliced chicken and mushrooms, then pour in cream and mozzarella.",
            "Toss with hot pasta and cracked black pepper."
        ),
        caloriesPerServing = 560, proteinG = 35, carbsG = 52, fatG = 23
    ),
    QadrRecipe(
        id = "mushroom_risotto",
        titleAr = "ريزوتو الفطر الكريمي",
        titleEn = "Creamy Mushroom Risotto",
        cuisine = "Italian",
        cuisineAr = "إيطالي",
        servings = 4,
        prepMinutes = 40,
        tags = listOf("HALAL", "VEGETARIAN"),
        allergens = listOf("dairy"),
        ingredients = listOf(
            RecipeIngredient("Egyptian Short-Grain Rice", "أرز مصري", 0.35, "kg", "GRAINS"),
            RecipeIngredient("Fresh Mushrooms", "فطر طازج", 1.5, "pack", "VEGETABLES"),
            RecipeIngredient("Chicken Broth Carton", "مرق دجاج", 1.0, "pack", "CANNED"),
            RecipeIngredient("Unsalted Butter", "زبدة", 40.0, "g", "DAIRY"),
            RecipeIngredient("Onions", "بصل", 0.15, "kg", "VEGETABLES")
        ),
        stepsAr = listOf(
            "شوّح البصل والفطر في الزبدة ثم أضف الأرز والمرق الساخن تدريجياً.",
            "قلّب حتى يتشرب الأرز ويصبح كريمياً."
        ),
        stepsEn = listOf(
            "Saute onions and mushrooms in butter, toast rice, and ladle warm broth gradually.",
            "Stir until creamy and al dente."
        ),
        caloriesPerServing = 390, proteinG = 10, carbsG = 60, fatG = 12
    ),
    QadrRecipe(
        id = "roasted_chicken_potatoes",
        titleAr = "صينية دجاج وبطاطس بالفرن",
        titleEn = "Lemon Herb Roast Chicken & Potatoes",
        cuisine = "International",
        cuisineAr = "عالمي",
        servings = 5,
        prepMinutes = 55,
        tags = listOf("HALAL", "FAMILY", "KID_FRIENDLY"),
        allergens = emptyList(),
        ingredients = listOf(
            RecipeIngredient("Chicken Thighs", "أفخاذ دجاج", 1.0, "kg", "POULTRY"),
            RecipeIngredient("Potatoes", "بطاطس", 0.8, "kg", "VEGETABLES"),
            RecipeIngredient("Carrots", "جزر", 0.3, "kg", "VEGETABLES"),
            RecipeIngredient("Lemons", "ليمون", 0.15, "kg", "FRUITS"),
            RecipeIngredient("Extra Virgin Olive Oil", "زيت زيتون بكر", 3.0, "tbsp", "OILS")
        ),
        stepsAr = listOf(
            "تبّل الدجاج والبطاطس والجزر بزيت الزيتون والليمون والثوم والبابريكا.",
            "اشوها في الفرن ٤٥ دقيقة حتى تتحمّر."
        ),
        stepsEn = listOf(
            "Toss chicken thighs, potatoes, and carrots with olive oil, lemon, garlic, and paprika.",
            "Roast at 200C for 45 minutes until golden."
        ),
        caloriesPerServing = 490, proteinG = 30, carbsG = 38, fatG = 24
    ),
    QadrRecipe(
        id = "beef_stir_fry",
        titleAr = "لحم سوتيه مع خضار آسيوية",
        titleEn = "Quick Beef & Broccoli Stir-Fry",
        cuisine = "Asian",
        cuisineAr = "آسيوي",
        servings = 3,
        prepMinutes = 25,
        tags = listOf("HALAL", "QUICK"),
        allergens = listOf("soy", "gluten"),
        ingredients = listOf(
            RecipeIngredient("Beef Steak", "ستيك بقري", 0.45, "kg", "MEAT"),
            RecipeIngredient("Broccoli", "بروكلي", 1.0, "piece", "VEGETABLES"),
            RecipeIngredient("Bell Peppers", "فلفل رومي", 0.25, "kg", "VEGETABLES"),
            RecipeIngredient("Soy Sauce", "صلصة صويا", 3.0, "tbsp", "OILS"),
            RecipeIngredient("Fresh Ginger", "زنجبيل طازج", 15.0, "g", "VEGETABLES"),
            RecipeIngredient("Basmati Rice", "أرز بسمتي", 0.3, "kg", "GRAINS")
        ),
        stepsAr = listOf(
            "قلّب شرائح اللحم على نار عالية مع الزنجبيل والثوم.",
            "أضف الخضار وصلصة الصويا وقدّمها مع الأرز."
        ),
        stepsEn = listOf(
            "Sear thin beef strips over high heat with ginger and garlic.",
            "Toss in broccoli, peppers, and soy sauce; serve over steamed rice."
        ),
        caloriesPerServing = 510, proteinG = 34, carbsG = 52, fatG = 17
    ),
    QadrRecipe(
        id = "vegetable_curry",
        titleAr = "كاري خضار وحمص بجوز الهند",
        titleEn = "Coconut Chickpea & Veggie Curry",
        cuisine = "South Asian",
        cuisineAr = "آسيوي",
        servings = 4,
        prepMinutes = 30,
        tags = listOf("HALAL", "VEGETARIAN", "QUICK"),
        allergens = emptyList(),
        ingredients = listOf(
            RecipeIngredient("Canned Chickpeas", "حمص معلب", 2.0, "can", "CANNED"),
            RecipeIngredient("Coconut Milk", "حليب جوز الهند", 1.0, "can", "CANNED"),
            RecipeIngredient("Fresh Spinach", "سبانخ", 1.0, "pack", "VEGETABLES"),
            RecipeIngredient("Tomatoes", "طماطم", 0.3, "kg", "VEGETABLES"),
            RecipeIngredient("Turmeric", "كركم", 6.0, "g", "SPICES"),
            RecipeIngredient("Basmati Rice", "أرز بسمتي", 0.35, "kg", "GRAINS")
        ),
        stepsAr = listOf(
            "اطه البصل والطماطم والكركم والكمون ثم أضف الحمص وحليب جوز الهند.",
            "أضف السبانخ في النهاية وقدّمه مع الأرز."
        ),
        stepsEn = listOf(
            "Simmer aromatics with turmeric, tomatoes, chickpeas, and coconut milk.",
            "Wilt in fresh spinach and serve alongside basmati rice."
        ),
        caloriesPerServing = 460, proteinG = 14, carbsG = 58, fatG = 18
    ),
    QadrRecipe(
        id = "greek_salad",
        titleAr = "سلطة يونانية بالفيتا والزيتون",
        titleEn = "Mediterranean Feta Salad",
        cuisine = "Mediterranean",
        cuisineAr = "متوسطي",
        servings = 3,
        prepMinutes = 10,
        tags = listOf("HALAL", "VEGETARIAN", "QUICK"),
        allergens = listOf("dairy"),
        ingredients = listOf(
            RecipeIngredient("Cucumbers", "خيار", 0.3, "kg", "VEGETABLES"),
            RecipeIngredient("Tomatoes", "طماطم", 0.3, "kg", "VEGETABLES"),
            RecipeIngredient("Feta Cheese", "جبن فيتا", 150.0, "g", "DAIRY"),
            RecipeIngredient("Jarred Olives", "زيتون مخلل", 0.2, "bottle", "CANNED"),
            RecipeIngredient("Extra Virgin Olive Oil", "زيت زيتون بكر", 2.0, "tbsp", "OILS")
        ),
        stepsAr = listOf("قطّع الخضار وأضف الزيتون ومكعبات الفيتا وزيت الزيتون والأوريغانو."),
        stepsEn = listOf("Toss chopped cucumbers, tomatoes, olives, feta, and olive oil."),
        caloriesPerServing = 240, proteinG = 9, carbsG = 11, fatG = 18
    ),
    QadrRecipe(
        id = "tomato_basil_soup",
        titleAr = "شوربة طماطم مشوية بالكريمة",
        titleEn = "Roasted Tomato Soup",
        cuisine = "International",
        cuisineAr = "عالمي",
        servings = 4,
        prepMinutes = 35,
        tags = listOf("HALAL", "VEGETARIAN", "KID_FRIENDLY"),
        allergens = listOf("dairy"),
        ingredients = listOf(
            RecipeIngredient("Tomatoes", "طماطم", 0.9, "kg", "VEGETABLES"),
            RecipeIngredient("Onions", "بصل", 0.2, "kg", "VEGETABLES"),
            RecipeIngredient("Garlic", "ثوم", 1.0, "piece", "VEGETABLES"),
            RecipeIngredient("Cooking Cream", "كريمة طبخ", 100.0, "ml", "DAIRY"),
            RecipeIngredient("Sliced Toast Bread", "خبز توست", 0.3, "pack", "BAKERY")
        ),
        stepsAr = listOf(
            "اشوِ الطماطم والبصل والثوم ثم اهرسها مع المرق.",
            "أضف قليل من الكريمة وقدّمها مع التوست المحمّص."
        ),
        stepsEn = listOf(
            "Roast tomatoes, onions, and garlic; blend smooth with broth.",
            "Swirl in cream and serve with toasted bread."
        ),
        caloriesPerServing = 230, proteinG = 6, carbsG = 26, fatG = 11
    ),
    QadrRecipe(
        id = "tuna_avocado_salad",
        titleAr = "سلطة تونة وأفوكادو سريعة",
        titleEn = "Tuna & Avocado Protein Salad",
        cuisine = "International",
        cuisineAr = "عالمي",
        servings = 2,
        prepMinutes = 10,
        tags = listOf("HALAL", "QUICK", "HIGH_PROTEIN"),
        allergens = listOf("fish"),
        ingredients = listOf(
            RecipeIngredient("Canned Tuna", "تونة معلبة", 2.0, "can", "CANNED"),
            RecipeIngredient("Avocado", "أفوكادو", 1.0, "piece", "FRUITS"),
            RecipeIngredient("Canned Sweet Corn", "ذرة حلوة معلبة", 0.5, "can", "CANNED"),
            RecipeIngredient("Lemons", "ليمون", 0.1, "kg", "FRUITS"),
            RecipeIngredient("Romaine Lettuce", "خس", 0.5, "piece", "VEGETABLES")
        ),
        stepsAr = listOf("امزج التونة المصفاة مع الأفوكادو والذرة وعصير الليمون فوق الخس."),
        stepsEn = listOf("Fold drained tuna with diced avocado, sweet corn, and lemon over lettuce."),
        caloriesPerServing = 340, proteinG = 28, carbsG = 18, fatG = 18
    ),
    QadrRecipe(
        id = "banana_oat_pancakes",
        titleAr = "بان كيك الشوفان والموز للأطفال",
        titleEn = "Banana Oat Pancakes",
        cuisine = "Breakfast",
        cuisineAr = "إفطار",
        servings = 3,
        prepMinutes = 15,
        tags = listOf("HALAL", "VEGETARIAN", "KID_FRIENDLY", "QUICK"),
        allergens = listOf("eggs", "dairy", "gluten"),
        ingredients = listOf(
            RecipeIngredient("Bananas", "موز", 0.3, "kg", "FRUITS"),
            RecipeIngredient("Rolled Oats", "شوفان", 0.15, "kg", "GRAINS"),
            RecipeIngredient("Eggs", "بيض", 2.0, "piece", "DAIRY"),
            RecipeIngredient("Fresh Milk", "حليب طازج", 0.15, "L", "DAIRY"),
            RecipeIngredient("Natural Honey", "عسل طبيعي", 0.1, "bottle", "SWEETS")
        ),
        stepsAr = listOf(
            "اخلط الموز والشوفان والبيض والحليب في الخلاط.",
            "اخبز الأقراص على مقلاة غير لاصقة وقدّمها مع العسل."
        ),
        stepsEn = listOf(
            "Blend ripe bananas, rolled oats, eggs, and milk into a smooth batter.",
            "Cook small pancakes on a warm skillet and drizzle with honey."
        ),
        caloriesPerServing = 290, proteinG = 11, carbsG = 46, fatG = 7
    ),
    QadrRecipe(
        id = "kids_chicken_wraps",
        titleAr = "لفائف دجاج وجبن للأطفال",
        titleEn = "Kids Mini Chicken Tortilla Wraps",
        cuisine = "Kids",
        cuisineAr = "وجبات أطفال",
        servings = 4,
        prepMinutes = 20,
        tags = listOf("HALAL", "KID_FRIENDLY", "QUICK"),
        allergens = listOf("gluten", "dairy"),
        ingredients = listOf(
            RecipeIngredient("Tortilla Wraps", "خبز تورتيلا", 1.0, "pack", "BAKERY"),
            RecipeIngredient("Chicken Breast", "صدور دجاج", 0.4, "kg", "POULTRY"),
            RecipeIngredient("Cheddar Cheese", "جبن شيدر", 100.0, "g", "DAIRY"),
            RecipeIngredient("Cucumbers", "خيار", 0.2, "kg", "VEGETABLES"),
            RecipeIngredient("Plain Yogurt", "زبادي", 0.5, "pack", "DAIRY")
        ),
        stepsAr = listOf(
            "اشوِ الدجاج المقطع وضعيه في التورتيلا مع الشيدر والخيار ودهنة الزبادي.",
            "لفها وحمّصها دقيقتين ثم قطّعها أنصافاً."
        ),
        stepsEn = listOf(
            "Sear seasoned chicken strips; layer into tortillas with cheddar, cucumber, and yogurt.",
            "Toast lightly and slice into kid-sized pinwheels."
        ),
        caloriesPerServing = 340, proteinG = 27, carbsG = 29, fatG = 12
    ),
    QadrRecipe(
        id = "labneh_zaatar_toast",
        titleAr = "توست اللبنة بالزعتر والزيتون",
        titleEn = "Labneh, Za'atar & Olive Toast",
        cuisine = "Breakfast",
        cuisineAr = "إفطار",
        servings = 2,
        prepMinutes = 8,
        tags = listOf("HALAL", "VEGETARIAN", "QUICK", "KID_FRIENDLY"),
        allergens = listOf("gluten", "dairy", "sesame"),
        ingredients = listOf(
            RecipeIngredient("Sliced Toast Bread", "خبز توست", 0.3, "pack", "BAKERY"),
            RecipeIngredient("Labneh", "لبنة", 0.5, "pack", "DAIRY"),
            RecipeIngredient("Za'atar Blend", "زعتر", 15.0, "g", "SPICES"),
            RecipeIngredient("Extra Virgin Olive Oil", "زيت زيتون بكر", 1.0, "tbsp", "OILS"),
            RecipeIngredient("Tomatoes", "طماطم", 0.15, "kg", "VEGETABLES")
        ),
        stepsAr = listOf("حمّص التوست وادهنه باللبنة ثم رش الزعتر وزيت الزيتون وشرائح الطماطم."),
        stepsEn = listOf("Spread creamy labneh over toasted bread; top with za'atar, olive oil, and tomatoes."),
        caloriesPerServing = 270, proteinG = 10, carbsG = 28, fatG = 13
    ),
    QadrRecipe(
        id = "oat_date_porridge",
        titleAr = "عصيدة الشوفان بالتمر والقرفة",
        titleEn = "Warm Date & Cinnamon Oat Porridge",
        cuisine = "Breakfast",
        cuisineAr = "إفطار",
        servings = 2,
        prepMinutes = 10,
        tags = listOf("HALAL", "VEGETARIAN", "QUICK", "KID_FRIENDLY"),
        allergens = listOf("dairy", "gluten"),
        ingredients = listOf(
            RecipeIngredient("Rolled Oats", "شوفان", 0.12, "kg", "GRAINS"),
            RecipeIngredient("Fresh Milk", "حليب طازج", 0.4, "L", "DAIRY"),
            RecipeIngredient("Sukkari Dates", "تمر سكري", 0.1, "kg", "SWEETS"),
            RecipeIngredient("Cinnamon Sticks / Ground", "قرفة (دارسين)", 4.0, "g", "SPICES")
        ),
        stepsAr = listOf("اطه الشوفان في الحليب ٥ دقائق ثم أضف التمر المقطع والقرفة."),
        stepsEn = listOf("Simmer oats in milk for 5 minutes; stir in chopped dates and cinnamon."),
        caloriesPerServing = 310, proteinG = 11, carbsG = 52, fatG = 6
    ),
    QadrRecipe(
        id = "spinach_omelette",
        titleAr = "أومليت السبانخ والفيتا",
        titleEn = "Spinach & Feta Omelette",
        cuisine = "Breakfast",
        cuisineAr = "إفطار",
        servings = 2,
        prepMinutes = 12,
        tags = listOf("HALAL", "VEGETARIAN", "QUICK", "HIGH_PROTEIN"),
        allergens = listOf("eggs", "dairy"),
        ingredients = listOf(
            RecipeIngredient("Eggs", "بيض", 4.0, "piece", "DAIRY"),
            RecipeIngredient("Fresh Spinach", "سبانخ", 0.5, "pack", "VEGETABLES"),
            RecipeIngredient("Feta Cheese", "جبن فيتا", 60.0, "g", "DAIRY"),
            RecipeIngredient("Extra Virgin Olive Oil", "زيت زيتون بكر", 1.0, "tbsp", "OILS")
        ),
        stepsAr = listOf("ذبل السبانخ في زيت الزيتون ثم اسكب البيض المخفوق وأضف جبن الفيتا."),
        stepsEn = listOf("Wilt spinach in olive oil, pour whisked eggs over, and fold with feta."),
        caloriesPerServing = 280, proteinG = 19, carbsG = 3, fatG = 21
    ),
    QadrRecipe(
        id = "hummus_platter",
        titleAr = "حمص بالطحينة وخضار طازجة",
        titleEn = "Creamy Hummus & Veggie Platter",
        cuisine = "Levantine",
        cuisineAr = "شامي",
        servings = 4,
        prepMinutes = 10,
        tags = listOf("HALAL", "VEGETARIAN", "QUICK", "KID_FRIENDLY"),
        allergens = listOf("sesame"),
        ingredients = listOf(
            RecipeIngredient("Canned Chickpeas", "حمص معلب", 2.0, "can", "CANNED"),
            RecipeIngredient("Tahini (Sesame Paste)", "طحينة سائلة", 4.0, "tbsp", "OILS"),
            RecipeIngredient("Lemons", "ليمون", 0.15, "kg", "FRUITS"),
            RecipeIngredient("Carrots", "جزر", 0.25, "kg", "VEGETABLES"),
            RecipeIngredient("Cucumbers", "خيار", 0.25, "kg", "VEGETABLES")
        ),
        stepsAr = listOf("اضرب الحمص مع الطحينة والليمون والثلج في الخلاط وقدّمه مع أصابع الجزر والخيار."),
        stepsEn = listOf("Blend chickpeas, tahini, lemon, and ice water smooth; serve with veggie sticks."),
        caloriesPerServing = 250, proteinG = 9, carbsG = 26, fatG = 13
    ),
    QadrRecipe(
        id = "date_energy_balls",
        titleAr = "كرات الطاقة بالتمر واللوز",
        titleEn = "Date & Almond Energy Bites",
        cuisine = "Snacks",
        cuisineAr = "وجبات خفيفة",
        servings = 6,
        prepMinutes = 15,
        tags = listOf("HALAL", "VEGETARIAN", "KID_FRIENDLY", "QUICK"),
        allergens = listOf("nuts"),
        ingredients = listOf(
            RecipeIngredient("Sukkari Dates", "تمر سكري", 0.25, "kg", "SWEETS"),
            RecipeIngredient("Raw Almonds", "لوز", 100.0, "g", "SWEETS"),
            RecipeIngredient("Rolled Oats", "شوفان", 0.1, "kg", "GRAINS"),
            RecipeIngredient("Shredded Coconut", "جوز هند مبشور", 0.5, "pack", "SWEETS")
        ),
        stepsAr = listOf("اطحن التمر واللوز والشوفان وشكّلها كرات مغطاة بجوز الهند."),
        stepsEn = listOf("Pulse pitted dates, almonds, and oats; roll into balls and coat in coconut."),
        caloriesPerServing = 190, proteinG = 4, carbsG = 29, fatG = 7
    ),
    QadrRecipe(
        id = "rice_pudding_mahalabia",
        titleAr = "أرز بالحليب وماء الورد",
        titleEn = "Rosewater Rice Pudding",
        cuisine = "Desserts",
        cuisineAr = "حلويات",
        servings = 6,
        prepMinutes = 35,
        tags = listOf("HALAL", "VEGETARIAN", "KID_FRIENDLY"),
        allergens = listOf("dairy"),
        ingredients = listOf(
            RecipeIngredient("Egyptian Short-Grain Rice", "أرز مصري", 0.2, "kg", "GRAINS"),
            RecipeIngredient("Fresh Milk", "حليب طازج", 1.0, "L", "DAIRY"),
            RecipeIngredient("White Sugar", "سكر أبيض", 0.15, "kg", "SWEETS"),
            RecipeIngredient("Rose Water", "ماء ورد", 1.0, "tbsp", "BEVERAGES")
        ),
        stepsAr = listOf("اطه الأرز في الحليب على نار هادئة حتى يثخن ثم أضف السكر وماء الورد وبردّه."),
        stepsEn = listOf("Simmer rice gently in milk until thick and creamy; sweeten and scent with rosewater."),
        caloriesPerServing = 240, proteinG = 7, carbsG = 42, fatG = 5
    ),
    QadrRecipe(
        id = "halloumi_veg_skillet",
        titleAr = "صينية حلوم مشوي مع خضار",
        titleEn = "Grilled Halloumi & Veggie Skillet",
        cuisine = "Mediterranean",
        cuisineAr = "متوسطي",
        servings = 3,
        prepMinutes = 20,
        tags = listOf("HALAL", "VEGETARIAN", "QUICK"),
        allergens = listOf("dairy"),
        ingredients = listOf(
            RecipeIngredient("Halloumi Cheese", "جبن حلوم", 1.0, "pack", "DAIRY"),
            RecipeIngredient("Zucchini", "كوسا", 0.3, "kg", "VEGETABLES"),
            RecipeIngredient("Bell Peppers", "فلفل رومي", 0.25, "kg", "VEGETABLES"),
            RecipeIngredient("Tomatoes", "طماطم", 0.25, "kg", "VEGETABLES"),
            RecipeIngredient("Extra Virgin Olive Oil", "زيت زيتون بكر", 2.0, "tbsp", "OILS")
        ),
        stepsAr = listOf("شوّح الكوسا والفلفل والطماطم ثم حمّر شرائح الحلوم وقدّمها بالزعتر."),
        stepsEn = listOf("Saute zucchini, peppers, and tomatoes; sear halloumi slices until golden."),
        caloriesPerServing = 350, proteinG = 20, carbsG = 14, fatG = 24
    )
)
