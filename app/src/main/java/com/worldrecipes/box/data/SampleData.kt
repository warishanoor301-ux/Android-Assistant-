package com.worldrecipes.box.data

import com.worldrecipes.box.data.model.*

object SampleData {

// ---------------------------------------------------------------------------
// 13 COUNTRIES  (mealDbArea = TheMealDB area name, null if not available)
// ---------------------------------------------------------------------------
val countries = listOf(
    Country("pakistan",   "Pakistan",   "🇵🇰", "https://source.unsplash.com/600x300/?pakistani,food", null),
    Country("india",      "India",      "🇮🇳", "https://source.unsplash.com/600x300/?indian,food", "Indian"),
    Country("turkey",     "Turkey",     "🇹🇷", "https://source.unsplash.com/600x300/?turkish,food", "Turkish"),
    Country("china",      "China",      "🇨🇳", "https://source.unsplash.com/600x300/?chinese,food", "Chinese"),
    Country("korea",      "Korea",      "🇰🇷", "https://source.unsplash.com/600x300/?korean,food", null),
    Country("uzbekistan", "Uzbekistan", "🇺🇿", "https://source.unsplash.com/600x300/?uzbek,food", null),
    Country("afghanistan","Afghanistan","🇦🇫", "https://source.unsplash.com/600x300/?afghan,food", null),
    Country("italy",      "Italy",      "🇮🇹", "https://source.unsplash.com/600x300/?italian,food", "Italian"),
    Country("france",     "France",     "🇫🇷", "https://source.unsplash.com/600x300/?french,food", "French"),
    Country("japan",      "Japan",      "🇯🇵", "https://source.unsplash.com/600x300/?japanese,food", "Japanese"),
    Country("thailand",   "Thailand",   "🇹🇭", "https://source.unsplash.com/600x300/?thai,food", "Thai"),
    Country("spain",      "Spain",      "🇪🇸", "https://source.unsplash.com/600x300/?spanish,food", "Spanish"),
    Country("mexico",     "Mexico",     "🇲🇽", "https://source.unsplash.com/600x300/?mexican,food", "Mexican")
)

// ---------------------------------------------------------------------------
// GLOBAL CATEGORIES
// ---------------------------------------------------------------------------
val categories = listOf(
    FoodCategory("breakfast",  "Breakfast",     "🍳"),
    FoodCategory("lunch",      "Lunch",         "🍱"),
    FoodCategory("dinner",     "Dinner",        "🍽️"),
    FoodCategory("healthy",    "Healthy Diet",  "🥗"),
    FoodCategory("fastfood",   "Fast Food",     "🍔"),
    FoodCategory("sweets",     "Sweets",        "🍰"),
    FoodCategory("icecream",   "Ice Cream",     "🍦"),
    FoodCategory("lazy",       "Lazy Foods",    "🛋️"),
    FoodCategory("street",     "Street Foods",  "🌮"),
    FoodCategory("bbq",        "BBQ & Party",   "🔥"),
    FoodCategory("beverages",  "Beverages",     "🥤"),
    FoodCategory("traditional","Traditional",   "🍲")
)

// ---------------------------------------------------------------------------
// DISH NAME POOL (>=10 real-ish dishes per category, reused across cuisines)
// ---------------------------------------------------------------------------
private val DISH_POOL = mapOf(
    "breakfast"  to listOf("Paratha","Masala Omelette","Pancakes","French Toast","Oatmeal Bowl","Fruit Plate","Veg Sandwich","Porridge","Bagel","Croissant","Waffles","Idli Sambar"),
    "lunch"      to listOf("Rice Bowl","Noodle Soup","Grilled Plate","Chicken Wrap","Thali","Club Sandwich","Pasta","Garden Salad","Veg Curry","Biryani Plate","Cheese Burger","Margherita Pizza"),
    "dinner"     to listOf("Roast Platter","Slow Curry","Hearty Stew","Grill Plate","Baked Pasta","Festive Rice","Kebab Plate","Stir Fry","Soup Pot","Roast Chicken","Lamb Plate","Fish Curry"),
    "healthy"    to listOf("Veggie Bowl","Quinoa Salad","Grilled Fish","Green Soup","Fruit Mix","Yogurt Bowl","Steamed Veg","Smoothie Bowl","Leafy Salad","Tofu Stir Fry","Oats Bowl","Boiled Egg Plate"),
    "fastfood"   to listOf("Classic Burger","Fries","Pepperoni Pizza","Hot Dog","Chicken Nuggets","Sub Sandwich","Beef Taco","Fried Chicken","Onion Rings","Vanilla Shake","Chicken Wrap","Loaded Nachos"),
    "sweets"     to listOf("Gulab Jamun","Jalebi","Barfi","Tiramisu","Fudge Brownie","Cake Slice","Glazed Donut","Cupcake","Sooji Halwa","Besan Laddu","Cheesecake","Pudding Cup"),
    "icecream"   to listOf("Kulfi","Waffle Cone","Hot Fudge Sundae","Pistachio Gelato","Falooda","Mango Scoop","Gola Ganda","Fruit Popsicle","Vanilla Scoop","Banana Split","Matka Kulfi","Cassata Slice"),
    "lazy"       to listOf("Instant Noodles","Maggi Bowl","Bread Omelette","Cheese Toast","French Toast","Grilled Cheese","Mug Cake","Packet Soup","Fried Egg","Buttered Toast","Cup Noodles","Quick Wrap"),
    "street"     to listOf("Golgappa","Samosa","Takoyaki","Bao Bun","Dumpling","Dahi Chaat","Kebab Roll","Pani Puri","Bhel Puri","Vada Pav","Meat Skewer","Fried Snack"),
    "bbq"        to listOf("Seekh Kebab","Chicken Tikka","BBQ Ribs","Grilled Lamb","Shashlik","Charcoal Chicken","Beef Boti","Smoky Wings","Grilled Fish","Lamb Chops","Malai Tikka","Sausage Grill"),
    "beverages"  to listOf("Sweet Lassi","Karak Chai","Lemonade","Mango Shake","Cold Coffee","Green Tea","Fruit Juice","Iced Tea","Berry Smoothie","Rooh Afza","Vanilla Milkshake","Sparkling Cooler"),
    "traditional"to listOf("Chicken Biryani","Chicken Karahi","Nihari","Veg Plov","Seafood Paella","Margherita Pizza","Ramen Bowl","Pad Thai","Kabsa","Creamy Pasta","Coconut Curry","Mushroom Risotto")
)

// Categories where we prefix the country name for a more authentic feel.
private val PREFIXED = setOf("traditional", "dinner", "lunch", "fastfood", "street", "bbq")

private fun meta(catId: String): Triple<Int, Difficulty, Int> = when (catId) {
    "breakfast"   -> Triple(20, Difficulty.EASY, 300)
    "lunch"       -> Triple(35, Difficulty.MEDIUM, 520)
    "dinner"      -> Triple(60, Difficulty.MEDIUM, 580)
    "healthy"     -> Triple(20, Difficulty.EASY, 220)
    "fastfood"    -> Triple(15, Difficulty.EASY, 480)
    "sweets"      -> Triple(45, Difficulty.MEDIUM, 350)
    "icecream"    -> Triple(20, Difficulty.EASY, 320)
    "lazy"        -> Triple(10, Difficulty.EASY, 340)
    "street"      -> Triple(20, Difficulty.EASY, 240)
    "bbq"         -> Triple(50, Difficulty.MEDIUM, 460)
    "beverages"   -> Triple(5,  Difficulty.EASY, 150)
    "traditional" -> Triple(70, Difficulty.HARD, 600)
    else          -> Triple(30, Difficulty.MEDIUM, 400)
}

private fun buildRecipe(countryId: String, countryName: String, catId: String, dish: String): Recipe {
    val (time, diff, cal) = meta(catId)
    val name = if (catId in PREFIXED) "$countryName $dish" else dish
    val slug = "${countryId}_${catId}_${dish.replace(' ', '_')}"
    return Recipe(
        id = slug,
        countryId = countryId,
        categoryId = catId,
        name = name,
        imageUrl = "https://source.unsplash.com/400x300/?${name.replace(' ', '+')}",
        ingredients = listOf(
            "${dish.split(" ").first()} main ingredient",
            "Onion", "Tomato", "Ginger & garlic", "Spices", "Salt to taste", "Fresh herbs"
        ),
        procedure = listOf(
            "Prep and chop all ingredients for $name.",
            "Cook on medium heat until tender and aromatic.",
            "Garnish with herbs and serve $name hot."
        ),
        cookingTimeMinutes = time,
        difficulty = diff,
        tips = listOf(
            "Use fresh, high-quality ingredients.",
            "Taste as you cook and adjust the spices.",
            "Don't overcook — keeps texture and nutrition."
        ),
        makeHealthy = "For a healthier $name, use lean protein, add more vegetables, and reduce oil or butter.",
        calories = cal
    )
}

/**
 * Guarantees >=10 dishes per category for every country (13 x 12 x 10).
 * Dish images use real Unsplash photos. For supported countries the live
 * TheMealDB section (see RecipeRepository) layers on 100% real photos + recipes.
 */
val catalog: List<Recipe> = buildList {
    countries.forEach { c ->
        categories.forEach { cat ->
            val pool = DISH_POOL[cat.id].orEmpty()
            repeat(10) { i -> add(buildRecipe(c.id, c.name, cat.id, pool[i])) }
        }
    }
}
}
