package com.example.domain

import com.example.model.CustomRecipe
import com.example.model.QadrRecipe
import com.example.model.RecipeIngredient

object RecipeCatalog {
    val builtInRecipes: List<QadrRecipe> = regionalRecipesPart1 + internationalRecipesPart2

    fun fromCustom(custom: CustomRecipe): QadrRecipe {
        val parsedIngredients = custom.ingredients.mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size >= 4) {
                RecipeIngredient(
                    nameEn = parts[0],
                    nameAr = parts[1],
                    quantity = parts[2].toDoubleOrNull() ?: 1.0,
                    unit = parts[3],
                    category = parts.getOrNull(4) ?: "OTHER"
                )
            } else null
        }
        return QadrRecipe(
            id = custom.id,
            titleAr = custom.titleAr,
            titleEn = custom.titleEn,
            cuisine = custom.cuisine,
            cuisineAr = custom.cuisine,
            servings = custom.servings.toInt().coerceAtLeast(1),
            prepMinutes = custom.prepMinutes.toInt().coerceAtLeast(1),
            tags = custom.tags,
            allergens = emptyList(),
            ingredients = parsedIngredients,
            stepsAr = custom.stepsAr,
            stepsEn = custom.stepsEn,
            caloriesPerServing = custom.caloriesPerServing.toInt(),
            isCustom = true,
            favorite = custom.favorite
        )
    }
}

object SubstitutionCatalog {
    private val map = mapOf(
        "ghee" to ("يمكن استبداله بالزبدة أو زيت الزيتون" to "Substitute with butter or olive oil"),
        "butter" to ("يمكن استبدالها بزيت الزيتون أو السمن" to "Substitute with olive oil or ghee"),
        "yogurt" to ("يمكن استبداله باللبن الرائب أو اللبنة المخففة" to "Substitute with laban buttermilk or thinned labneh"),
        "laban" to ("يمكن استبداله بزبادي مخفوق مع قليل من الماء" to "Substitute with plain yogurt whisked with water"),
        "cooking cream" to ("يمكن استبدالها بالحليب المبخر أو الحليب مع ملعقة زبدة" to "Substitute with evaporated milk or milk + butter"),
        "cilantro" to ("يمكن استبدالها بالبقدونس الطازج" to "Substitute with fresh parsley"),
        "parsley" to ("يمكن استبداله بالكزبرة الخضراء أو الشبت" to "Substitute with fresh cilantro or dill"),
        "basmati" to ("يمكن استبداله بأرز ياسمين أو أرز مصري بكمية ماء أقل" to "Substitute with jasmine or short-grain rice (adjust water)"),
        "quinoa" to ("يمكن استبدالها بالبرغل أو الأرز البني" to "Substitute with bulgur wheat or brown rice"),
        "tahini" to ("يمكن استبدالها بزبادي مع ليمون وثوم" to "Substitute with yogurt, lemon, and garlic"),
        "pine nuts" to ("يمكن استبداله باللوز المحمص أو الكاجو" to "Substitute with toasted almonds or cashews"),
        "pomegranate molasses" to ("يمكن استبداله بعصير ليمون مع رشة سكر" to "Substitute with lemon juice + pinch of sugar"),
        "fresh spinach" to ("يمكن استبدالها بالسبانخ المجمدة أو السلق" to "Substitute with frozen spinach or Swiss chard")
    )

    fun findFor(ingredientNameEn: String): Pair<String, String>? {
        val norm = UnitConverter.normalizeText(ingredientNameEn)
        return map.entries.firstOrNull { norm.contains(it.key) }?.value
    }
}

object LeftoverReuseCatalog {
    data class ReuseIdea(val dishKeyword: String, val ideaAr: String, val ideaEn: String)

    val ideas: List<ReuseIdea> = listOf(
        ReuseIdea("rice", "حوّل الأرز المتبقي إلى أرز مقلي بالخضار والبيض أو كرات أرز مقرمشة.", "Turn leftover rice into quick veggie-egg fried rice or crispy rice patties."),
        ReuseIdea("chicken", "فتّت الدجاج المتبقي لتحضير لفائف شاورما أو شوربة دجاج بالخضار.", "Shred leftover chicken for quick tortilla wraps or hearty chicken soup."),
        ReuseIdea("bread", "حمّص الخبز المتبقي في الفرن لصنع رقائق الفتوش المقرمشة أو البقسماط.", "Toast leftover bread into crunchy fattoush chips or homemade breadcrumbs."),
        ReuseIdea("tomato", "اطبخ الطماطم الطرية في صلصة شكشوكة أو شوربة طماطم مشوية.", "Roast soft tomatoes for shakshuka base or creamy tomato soup."),
        ReuseIdea("banana", "جمّد الموز الناضج لاستخدامه في بان كيك الشوفان أو العصائر.", "Freeze ripe bananas for instant oat pancakes or smoothies."),
        ReuseIdea("yogurt", "استخدم الزبادي القريب من الانتهاء في تتبيلة الدجاج أو صلصة الخيار بالنعناع.", "Use near-expiry yogurt in chicken marinades or cooling cucumber raita.")
    )

    fun suggestFor(itemNameEn: String): ReuseIdea? {
        val norm = UnitConverter.normalizeText(itemNameEn)
        return ideas.firstOrNull { norm.contains(it.dishKeyword) }
    }
}
