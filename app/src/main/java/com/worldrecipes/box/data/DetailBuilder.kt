package com.worldrecipes.box.data

import com.worldrecipes.box.data.model.Recipe
import com.worldrecipes.box.data.remote.Meal

/** Builds the method / tips / healthy sections for a dish. */
object DetailBuilder {

    private enum class Kind { DRINK, FROZEN, DESSERT, GRILL, STREET, BREAKFAST, SALAD, MAIN }

    private fun kindOf(r: Recipe): Kind {
        val c = r.categories
        return when {
            "beverages" in c -> Kind.DRINK
            "icecream" in c -> Kind.FROZEN
            "sweets" in c -> Kind.DESSERT
            "bbq" in c -> Kind.GRILL
            "street" in c || "fastfood" in c -> Kind.STREET
            "breakfast" in c -> Kind.BREAKFAST
            "healthy" in c && r.calories < 260 -> Kind.SALAD
            else -> Kind.MAIN
        }
    }

    fun generalSteps(r: Recipe): List<String> {
        val ing = r.ingredients
        val main = ing.firstOrNull() ?: r.name
        val firstThree = ing.take(3).joinToString(", ")
        val rest = ing.drop(1).joinToString(", ").ifBlank { "the remaining ingredients" }
        val simmer = (r.cookingTimeMinutes - 15).coerceAtLeast(5)
        return when (kindOf(r)) {
            Kind.DRINK -> listOf(
                "Measure out $firstThree.",
                "Combine everything (${ing.joinToString(", ")}) and stir or blend until smooth.",
                "Taste and adjust the sweetness.",
                "Serve chilled or hot, depending on the drink."
            )
            Kind.FROZEN -> listOf(
                "Warm $main with the sugar until it dissolves, then let it cool completely.",
                "Stir in $rest.",
                "Pour into moulds or a shallow tray and freeze for 6-8 hours, stirring every hour for the first 3 hours for a smooth texture.",
                "Rest at room temperature for 5 minutes before serving."
            )
            Kind.DESSERT -> listOf(
                "Prepare and measure all ingredients: ${ing.joinToString(", ")}.",
                "Make the base with $main, mixing gently until just combined.",
                "Cook or bake on medium-low heat for about ${r.cookingTimeMinutes} minutes, until set and golden.",
                "Let it rest and cool, then garnish and serve."
            )
            Kind.GRILL -> listOf(
                "Cut $main into even pieces so it cooks evenly.",
                "Marinate with $rest for at least 2 hours (overnight is best).",
                "Heat a charcoal grill or griddle until very hot and lightly oil the grate.",
                "Grill for about $simmer minutes, turning often and basting, until charred outside and juicy inside.",
                "Rest for 5 minutes, then serve with fresh salad, chutney or bread."
            )
            Kind.STREET -> listOf(
                "Prepare the filling or base with $firstThree.",
                "Season well. Street food relies on bold flavour.",
                "Cook quickly on high heat (fry, griddle or toss) for about $simmer minutes, until crisp and hot.",
                "Assemble with $rest and serve immediately."
            )
            Kind.BREAKFAST -> listOf(
                "Get everything ready: ${ing.joinToString(", ")}.",
                "Prepare $main (knead the dough, beat the eggs or soak the grains, as needed).",
                "Cook on a medium-hot pan or griddle for about ${r.cookingTimeMinutes} minutes, until golden.",
                "Serve warm with tea, yogurt or chutney."
            )
            Kind.SALAD -> listOf(
                "Wash and chop $firstThree.",
                "Combine with $rest in a large bowl or pot.",
                "Season lightly with salt, lemon or herbs and toss or simmer briefly.",
                "Serve fresh."
            )
            Kind.MAIN -> listOf(
                "Prep: wash, chop and measure $firstThree and the spices.",
                "Heat oil or ghee in a heavy pot and soften the aromatics (onion, garlic, ginger) until golden.",
                "Add $main and sear well on all sides.",
                "Stir in $rest, season with salt, cover and cook on low heat for about $simmer minutes until tender.",
                "Adjust the seasoning, garnish with fresh herbs and serve hot."
            )
        }
    }

    fun tips(r: Recipe): List<String> = when (kindOf(r)) {
        Kind.DRINK -> listOf("Chill your glasses for a more refreshing drink.", "Use fresh fruit and good-quality tea or coffee.", "Adjust sugar at the end, not the start.")
        Kind.FROZEN -> listOf("Use full-fat milk or cream for a creamy texture.", "Cover the surface to stop ice crystals forming.", "Add nuts or fruit just before it fully sets.")
        Kind.DESSERT -> listOf("Measure ingredients precisely. Desserts need accuracy.", "Bring eggs and butter to room temperature first.", "Let it cool fully before cutting or serving.")
        Kind.GRILL -> listOf("Pat the meat dry before marinating.", "Don't press the meat on the grill or you lose the juices.", "Soak wooden skewers in water for 30 minutes.")
        Kind.STREET -> listOf("Keep the oil at the right heat (about 175 C) for crisp results.", "Prep all toppings before you start cooking.", "Serve straight away while it is hot and crunchy.")
        Kind.BREAKFAST -> listOf("Rest the dough for 15 minutes so it rolls out easily.", "A well-heated pan gives an even golden colour.", "Prep fillings the night before for quick mornings.")
        Kind.SALAD -> listOf("Dry the greens well so the dressing sticks.", "Add salt just before serving.", "Use seasonal produce for the best flavour.")
        Kind.MAIN -> listOf("Brown the onions slowly for a deep flavour.", "Bloom the spices in hot oil for 30 seconds.", "Let it rest 10 minutes before serving so the flavours settle.")
    }

    fun healthy(r: Recipe): List<String> = when (kindOf(r)) {
        Kind.DRINK -> listOf("Halve the sugar or use dates or honey.", "Use low-fat milk or plant milk.", "Add fresh mint or lemon for flavour without calories.")
        Kind.FROZEN -> listOf("Use low-fat milk and a mashed banana for sweetness.", "Go for fruit-based versions (sorbet, paletas).", "Keep portions small and top with fresh fruit.")
        Kind.DESSERT -> listOf("Cut the sugar by a third. Most recipes still work.", "Swap some white flour for whole-wheat or oat flour.", "Bake instead of deep-frying where possible.")
        Kind.GRILL -> listOf("Choose lean cuts and trim visible fat.", "Use a yogurt and lemon marinade instead of oil.", "Fill half the plate with grilled vegetables and salad.")
        Kind.STREET -> listOf("Air-fry or bake instead of deep-frying.", "Use whole-wheat buns, wraps or puris.", "Add extra salad and choose yogurt-based sauces over mayo.")
        Kind.BREAKFAST -> listOf("Use whole-wheat flour and less ghee.", "Add vegetables or eggs for protein and fibre.", "Pair with fresh fruit instead of sweet drinks.")
        Kind.SALAD -> listOf("Already a light choice. Keep dressings simple.", "Add beans, lentils or grilled chicken for protein.", "Go easy on the salt.")
        Kind.MAIN -> listOf("Use half the oil and a non-stick pot.", "Choose lean meat or add lentils and vegetables.", "Serve with brown rice, salad or whole-wheat roti.")
    }

    // ---- TheMealDB (real recipe) ----
    fun mealIngredients(m: Meal): List<String> {
        val pairs = listOf(
            m.i1 to m.m1, m.i2 to m.m2, m.i3 to m.m3, m.i4 to m.m4, m.i5 to m.m5,
            m.i6 to m.m6, m.i7 to m.m7, m.i8 to m.m8, m.i9 to m.m9, m.i10 to m.m10,
            m.i11 to m.m11, m.i12 to m.m12, m.i13 to m.m13, m.i14 to m.m14, m.i15 to m.m15,
            m.i16 to m.m16, m.i17 to m.m17, m.i18 to m.m18, m.i19 to m.m19, m.i20 to m.m20
        )
        return pairs.mapNotNull { (ing, measure) ->
            val name = ing?.trim().orEmpty()
            if (name.isBlank()) null
            else {
                val amt = measure?.trim().orEmpty()
                if (amt.isBlank()) name else "$amt $name"
            }
        }
    }

    fun mealSteps(m: Meal): List<String> {
        val raw = m.strInstructions?.trim().orEmpty()
        if (raw.isBlank()) return emptyList()
        val lines = raw.split(Regex("[\r\n]+"))
            .map { it.trim().replace(Regex("^(step\\s*)?\\d+[.):]?\\s*", RegexOption.IGNORE_CASE), "") }
            .filter { it.length > 3 }
        if (lines.size > 1) return lines
        return raw.split(Regex("(?<=\\.)\\s+")).map { it.trim() }.filter { it.length > 3 }
    }
}
