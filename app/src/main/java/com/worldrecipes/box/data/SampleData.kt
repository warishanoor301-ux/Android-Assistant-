package com.worldrecipes.box.data

import com.worldrecipes.box.data.model.*

/**
 * Catalog of REAL, famous dishes (30+ per country).
 *
 * Line format:  Name | categoryCodes | minutes | E/M/H | kcal | ingredients (comma separated) | Wikipedia title
 * Category codes:
 *   b breakfast  l lunch  d dinner  h healthy  f fast food  s sweets
 *   i ice cream  z lazy   t street  q bbq & party  v beverages  r traditional
 *
 * Photos are REAL photographs fetched at runtime from the dish's Wikipedia article.
 */
object SampleData {

    val categories = listOf(
        FoodCategory("breakfast", "Breakfast", 'b'),
        FoodCategory("lunch", "Lunch", 'l'),
        FoodCategory("dinner", "Dinner", 'd'),
        FoodCategory("healthy", "Healthy", 'h'),
        FoodCategory("fastfood", "Fast Food", 'f'),
        FoodCategory("sweets", "Sweets", 's'),
        FoodCategory("icecream", "Ice Cream", 'i'),
        FoodCategory("lazy", "Lazy Foods", 'z'),
        FoodCategory("street", "Street Food", 't'),
        FoodCategory("bbq", "BBQ & Party", 'q'),
        FoodCategory("beverages", "Beverages", 'v'),
        FoodCategory("traditional", "Traditional", 'r')
    )

    val countries = listOf(
        Country("pakistan", "Pakistan", "pk", "Biryani", "Biryani", "Pakistani cuisine", "Bold spices, smoky grills"),
        Country("india", "India", "in", "Masala dosa", "Masala Dosa", "Indian cuisine", "Curries, dosas and chaat"),
        Country("turkey", "Turkey", "tr", "Doner kebab", "Doner Kebab", "Turkish cuisine", "Kebabs, mezes and baklava"),
        Country("china", "China", "cn", "Xiaolongbao", "Xiaolongbao", "Chinese cuisine", "Dumplings, noodles, wok"),
        Country("korea", "Korea", "kr", "Bibimbap", "Bibimbap", "Korean cuisine", "Kimchi, BBQ and stews"),
        Country("uzbekistan", "Uzbekistan", "uz", "Plov", "Plov", "Uzbek cuisine", "Plov, samsa, Silk Road"),
        Country("afghanistan", "Afghanistan", "af", "Kabuli palaw", "Kabuli Pulao", "Afghan cuisine", "Pulao, mantu, kebabs"),
        Country("italy", "Italy", "it", "Pizza Margherita", "Pizza Margherita", "Italian cuisine", "Pasta, pizza, gelato"),
        Country("france", "France", "fr", "Croissant", "Croissant", "French cuisine", "Pastry and slow classics"),
        Country("japan", "Japan", "jp", "Sushi", "Sushi", "Japanese cuisine", "Sushi, ramen, umami"),
        Country("thailand", "Thailand", "th", "Pad thai", "Pad Thai", "Thai cuisine", "Sweet, sour, spicy"),
        Country("spain", "Spain", "es", "Paella", "Paella", "Spanish cuisine", "Tapas, paella, churros"),
        Country("mexico", "Mexico", "mx", "Taco", "Tacos", "Mexican cuisine", "Tacos, mole, salsa")
    )

    private val RAW: Map<String, String> = mapOf(
        "pakistan" to """
Chicken Biryani|ldrq|75|H|650|Basmati rice, Chicken, Yogurt, Fried onions, Tomatoes, Biryani masala, Mint, Saffron|Biryani
Chicken Karahi|ldrq|45|M|520|Chicken, Tomatoes, Ginger, Garlic, Green chillies, Black pepper, Oil, Coriander|Karahi
Nihari|dr|240|H|600|Beef shank, Wheat flour, Nihari masala, Ginger, Ghee, Fried onions, Lemon|Nihari
Haleem|dr|240|H|480|Wheat, Lentils, Beef, Ginger, Garlic, Garam masala, Fried onions, Lemon|Haleem
Seekh Kebab|qtd|40|M|380|Minced beef, Onion, Green chillies, Ginger, Garlic, Coriander, Spices|Seekh kebab
Chapli Kebab|qtf|35|M|420|Minced beef, Tomato, Onion, Pomegranate seeds, Coriander seeds, Egg, Maize flour|Chapli kabab
Sajji|qrd|180|H|550|Whole chicken or lamb, Salt, Lemon, Rice, Spices|Sajji
Halwa Puri|br|60|M|700|Semolina, Sugar, Ghee, Flour, Chickpeas, Potatoes, Spices|Halwa poori
Aloo Paratha|bz|30|E|380|Wheat flour, Potatoes, Green chillies, Coriander, Ghee, Spices|Aloo paratha
Anda Paratha|bz|15|E|420|Wheat flour, Eggs, Onion, Green chillies, Ghee|Paratha
Chana Chaat|thz|15|E|250|Chickpeas, Onion, Tomato, Tamarind chutney, Chaat masala, Lemon|Chaat
Gol Gappay|t|30|M|200|Semolina puris, Potatoes, Chickpeas, Tamarind water, Mint, Spices|Panipuri
Samosa|tf|45|M|260|Flour, Potatoes, Peas, Green chillies, Cumin, Oil|Samosa
Bun Kebab|tf|30|E|400|Burger buns, Lentil and beef patty, Egg, Onion, Chutney|Bun kebab
Zinger Burger|fz|30|E|550|Chicken fillet, Bun, Spicy flour coating, Mayonnaise, Lettuce|Zinger
Chicken Shawarma|ft|30|E|450|Chicken, Pita bread, Garlic sauce, Pickles, Cabbage|Shawarma
Daal Chawal|lhz|40|E|420|Yellow lentils, Basmati rice, Garlic, Cumin, Turmeric, Ghee|Dal
Sarson ka Saag|rdh|90|M|300|Mustard greens, Spinach, Maize flour, Ginger, Garlic, Butter|Sarson da saag
Paya|rbd|300|H|450|Trotters, Onion, Tomato, Ginger, Garlic, Spices|Paya (food)
Chicken Tikka|qd|45|M|300|Chicken, Yogurt, Tikka masala, Lemon, Ginger, Garlic|Chicken tikka
Shami Kebab|lf|60|M|260|Beef, Chana dal, Onion, Egg, Spices, Mint|Shami kebab
Aloo Gosht|dr|60|M|480|Mutton, Potatoes, Onion, Tomato, Garlic, Spices|Aloo gosht
Yakhni Pulao|lr|60|M|520|Basmati rice, Mutton, Whole spices, Onion, Yakhni stock|Pilaf
Fruit Chaat|hts|10|E|150|Seasonal fruits, Chaat masala, Lemon, Sugar|Fruit chaat
Gulab Jamun|s|45|M|320|Milk powder, Flour, Ghee, Sugar syrup, Cardamom, Rose water|Gulab jamun
Jalebi|st|40|M|300|Flour, Yogurt, Sugar syrup, Saffron, Oil|Jalebi
Kheer|s|60|E|280|Rice, Milk, Sugar, Cardamom, Almonds, Pistachios|Kheer
Gajar ka Halwa|s|90|M|350|Carrots, Milk, Sugar, Ghee, Khoya, Nuts|Gajar ka halwa
Kulfi|i|30|E|250|Full cream milk, Sugar, Cardamom, Pistachios, Almonds|Kulfi
Falooda|iv|20|E|380|Rose syrup, Vermicelli, Basil seeds, Milk, Kulfi, Jelly|Falooda
Lassi|vb|5|E|180|Yogurt, Water, Sugar or salt, Cardamom|Lassi
Doodh Patti Chai|vbz|10|E|120|Milk, Black tea, Sugar, Cardamom|Masala chai
Rooh Afza Sharbat|v|5|E|110|Rooh Afza syrup, Water, Ice, Lemon|Rooh Afza
""",
        "india" to """
Butter Chicken|dr|50|M|490|Chicken, Butter, Tomatoes, Cream, Garam masala, Kasuri methi|Butter chicken
Masala Dosa|bt|40|M|380|Rice, Urad dal, Potatoes, Onion, Mustard seeds, Curry leaves|Masala dosa
Idli Sambar|bh|30|E|250|Rice, Urad dal, Toor dal, Vegetables, Tamarind, Sambar powder|Idli
Chole Bhature|btr|60|M|650|Chickpeas, Flour, Yogurt, Onion, Tomato, Chole masala|Chole bhature
Pav Bhaji|tfz|40|E|450|Mixed vegetables, Butter, Pav buns, Pav bhaji masala, Onion, Lemon|Pav bhaji
Vada Pav|tf|30|E|300|Potatoes, Gram flour, Pav buns, Garlic chutney, Green chillies|Vada pav
Rogan Josh|dr|90|H|520|Lamb, Yogurt, Kashmiri chilli, Fennel, Ginger, Ghee|Rogan josh
Palak Paneer|dlh|35|E|320|Spinach, Paneer, Onion, Garlic, Cream, Garam masala|Palak paneer
Paneer Tikka|qh|35|M|300|Paneer, Yogurt, Capsicum, Onion, Tikka masala|Paneer tikka
Tandoori Chicken|qd|60|M|350|Chicken, Yogurt, Tandoori masala, Lemon, Ginger, Garlic|Tandoori chicken
Hyderabadi Biryani|ldrq|90|H|650|Basmati rice, Mutton, Yogurt, Fried onions, Saffron, Mint|Hyderabadi biryani
Dal Makhani|dlr|120|M|420|Black lentils, Kidney beans, Butter, Cream, Tomato, Spices|Dal makhani
Rajma Chawal|lhz|60|E|450|Kidney beans, Rice, Onion, Tomato, Ginger, Spices|Rajma
Poha|bhz|15|E|250|Flattened rice, Onion, Peanuts, Turmeric, Curry leaves, Lemon|Poha (rice)
Upma|bh|20|E|230|Semolina, Mustard seeds, Vegetables, Curry leaves, Ghee|Upma
Bhel Puri|thz|10|E|220|Puffed rice, Sev, Onion, Tomato, Tamarind chutney, Coriander|Bhelpuri
Dhokla|bht|40|M|160|Gram flour, Yogurt, Fruit salt, Mustard seeds, Curry leaves|Dhokla
Aloo Gobi|lhd|30|E|220|Potatoes, Cauliflower, Turmeric, Cumin, Tomato|Aloo gobi
Chicken Tikka Masala|dr|50|M|480|Chicken tikka, Tomato, Cream, Onion, Garam masala|Chicken tikka masala
Goan Fish Curry|dr|40|M|380|Fish, Coconut milk, Kokum, Red chillies, Turmeric|Fish curry
Khichdi|lhz|30|E|300|Rice, Moong dal, Turmeric, Ghee, Cumin|Khichdi
Pakora|tz|20|E|280|Gram flour, Onion, Potato, Spinach, Spices|Pakora
Kathi Roll|tf|25|E|420|Paratha, Chicken tikka, Onion, Chutney, Egg|Kati roll
Maggi Masala Noodles|z|5|E|350|Instant noodles, Vegetables, Masala|Maggi
Rasgulla|s|60|M|190|Chhena, Sugar syrup, Cardamom, Rose water|Rasgulla
Kaju Katli|s|40|M|160|Cashews, Sugar, Ghee, Silver leaf|Kaju katli
Mysore Pak|s|30|M|300|Gram flour, Ghee, Sugar|Mysore pak
Rasmalai|s|60|M|250|Chhena, Milk, Saffron, Cardamom, Pistachios|Ras malai
Matka Kulfi|i|30|E|250|Milk, Sugar, Cardamom, Saffron, Pistachios|Kulfi
Mango Lassi|v|5|E|200|Mango, Yogurt, Sugar, Cardamom|Lassi
Masala Chai|vb|10|E|120|Tea, Milk, Ginger, Cardamom, Sugar|Masala chai
Filter Coffee|vb|10|E|110|Coffee powder, Chicory, Milk, Sugar|Indian filter coffee
""",
        "turkey" to """
Doner Kebab|ft|40|M|550|Lamb or chicken, Pita, Tomato, Onion, Yogurt sauce|Doner kebab
Iskender Kebab|dr|45|M|650|Doner meat, Pide bread, Tomato sauce, Butter, Yogurt|Iskender kebap
Adana Kebab|qd|40|M|450|Minced lamb, Red pepper, Sumac onions, Lavash|Adana kebabı
Shish Kebab|q|35|M|380|Lamb cubes, Onion, Peppers, Olive oil, Spices|Shish kebab
Lahmacun|tfl|40|M|300|Flatbread, Minced meat, Tomato, Onion, Parsley, Lemon|Lahmacun
Pide|lf|45|M|500|Dough, Minced meat or cheese, Egg, Butter|Pide
Menemen|bz|15|E|280|Eggs, Tomatoes, Green peppers, Olive oil, Chilli flakes|Menemen (food)
Simit|bt|60|M|300|Flour, Sesame seeds, Grape molasses, Yeast|Simit
Turkish Breakfast|b|20|E|600|Cheese, Olives, Tomatoes, Cucumber, Eggs, Honey, Bread|Turkish breakfast
Borek|bl|60|M|350|Yufka pastry, Feta, Spinach, Egg, Butter|Börek
Manti|dr|90|H|450|Dough, Minced beef, Onion, Yogurt, Garlic, Chilli butter|Manti (food)
Kofte|ldq|30|E|400|Minced beef, Onion, Breadcrumbs, Parsley, Cumin|Köfte
Imam Bayildi|lh|60|M|250|Eggplant, Onion, Tomato, Garlic, Olive oil|İmam bayıldı
Dolma|lrh|90|M|280|Vine leaves, Rice, Onion, Pine nuts, Currants, Mint|Dolma
Mercimek Corbasi|hl|35|E|200|Red lentils, Onion, Carrot, Cumin, Lemon|Mercimek çorbası
Karniyarik|d|60|M|380|Eggplant, Minced beef, Onion, Tomato, Peppers|Karnıyarık
Hunkar Begendi|dr|75|H|550|Lamb, Eggplant, Milk, Butter, Kashar cheese|Hünkar beğendi
Testi Kebab|dr|120|H|500|Lamb or beef, Vegetables, Clay pot, Tomato paste|Testi kebabı
Balik Ekmek|tf|20|E|420|Mackerel, Bread, Onion, Lettuce, Lemon|Balık ekmek
Midye Dolma|t|60|M|250|Mussels, Rice, Onion, Spices, Lemon|Midye dolma
Gozleme|tbl|30|E|350|Dough, Spinach, Feta, Potato, Butter|Gözleme
Kumpir|tfz|60|E|600|Baked potato, Butter, Cheese, Corn, Olives, Pickles|Kumpir
Baklava|s|90|H|430|Phyllo, Pistachios, Butter, Sugar syrup|Baklava
Kunefe|s|40|M|500|Kadaif, Unsalted cheese, Butter, Syrup, Pistachio|Knafeh
Turkish Delight|s|120|H|100|Sugar, Cornstarch, Rose water, Pistachios|Turkish delight
Sutlac|s|45|E|250|Rice, Milk, Sugar, Rice flour, Cinnamon|Sütlaç
Dondurma|i|30|M|260|Milk, Sugar, Salep, Mastic|Dondurma
Turkish Tea|v|10|E|5|Black tea, Water, Sugar|Turkish tea
Turkish Coffee|v|10|M|30|Finely ground coffee, Water, Sugar|Turkish coffee
Ayran|vh|5|E|90|Yogurt, Water, Salt|Ayran
Salep|v|10|E|200|Milk, Salep flour, Sugar, Cinnamon|Salep
""",
        "china" to """
Peking Duck|drq|240|H|600|Duck, Maltose, Pancakes, Spring onion, Cucumber, Hoisin sauce|Peking duck
Kung Pao Chicken|ld|25|M|420|Chicken, Peanuts, Dried chillies, Sichuan pepper, Soy sauce|Kung Pao chicken
Mapo Tofu|ldh|25|M|330|Tofu, Minced meat, Doubanjiang, Sichuan pepper|Mapo tofu
Sweet and Sour Chicken|df|35|M|500|Chicken, Pineapple, Bell peppers, Vinegar, Sugar, Ketchup|Sweet and sour
Xiaolongbao|tr|90|H|300|Flour, Minced meat, Gelatin stock, Ginger, Soy sauce|Xiaolongbao
Jiaozi Dumplings|trl|60|M|300|Flour, Minced meat, Cabbage, Ginger, Spring onion|Jiaozi
Chow Mein|lfz|20|E|450|Egg noodles, Chicken, Cabbage, Soy sauce, Bean sprouts|Chow mein
Yangzhou Fried Rice|lzf|20|E|450|Rice, Eggs, Shrimp, Peas, Carrot, Spring onion|Yangzhou fried rice
Hot Pot|dq|60|M|600|Broth, Sliced meats, Vegetables, Tofu, Dipping sauces|Hot pot
Char Siu|qd|90|M|400|Pork or chicken, Honey, Hoisin, Five spice, Soy sauce|Char siu
Congee|bh|60|E|200|Rice, Water, Ginger, Spring onion, Egg|Congee
Baozi|bt|90|M|280|Flour, Yeast, Minced meat, Ginger, Soy sauce|Baozi
Youtiao|bt|40|M|250|Flour, Baking soda, Salt, Oil|Youtiao
Jianbing|bt|15|E|350|Batter, Egg, Crispy cracker, Scallion, Hoisin|Jianbing
Spring Rolls|tf|40|M|200|Wrappers, Cabbage, Carrot, Mushrooms, Chicken|Spring roll
Wonton Soup|lh|45|M|250|Wonton wrappers, Chicken, Shrimp, Broth, Bok choy|Wonton
Dan Dan Noodles|lt|25|M|500|Noodles, Minced meat, Chilli oil, Sesame paste, Sichuan pepper|Dan dan noodles
Lanzhou Beef Noodles|lr|180|H|480|Hand-pulled noodles, Beef, Radish, Chilli oil, Coriander|Lanzhou beef noodles
Steamed Fish|dh|25|M|220|Whole fish, Ginger, Spring onion, Soy sauce|Steamed fish
Stir-fried Bok Choy|hz|10|E|90|Bok choy, Garlic, Oyster sauce|Bok choy
Egg Drop Soup|hz|10|E|100|Eggs, Chicken broth, Cornstarch, Spring onion|Egg drop soup
Tea Eggs|zt|60|E|80|Eggs, Black tea, Soy sauce, Star anise|Tea egg
Lamb Skewers (Chuanr)|qt|30|E|350|Lamb, Cumin, Chilli flakes, Salt|Chuanr
Mooncake|s|120|H|400|Lotus seed paste, Salted egg yolk, Flour, Golden syrup|Mooncake
Egg Tart|s|50|M|260|Pastry, Eggs, Milk, Sugar|Egg tart
Tangyuan|s|30|E|200|Glutinous rice flour, Black sesame, Sugar|Tangyuan (food)
Mango Pomelo Sago|si|20|E|250|Mango, Pomelo, Sago, Coconut milk|Mango pomelo sago
Red Bean Ice|i|15|E|220|Shaved ice, Sweet red beans, Condensed milk|Red bean ice
Bubble Tea|v|15|E|300|Black tea, Milk, Tapioca pearls, Sugar|Bubble tea
Jasmine Tea|vh|5|E|2|Jasmine tea leaves, Hot water|Jasmine tea
Twice Cooked Beef|d|45|M|500|Beef, Leeks, Doubanjiang, Fermented black beans|Twice cooked pork
""",
        "korea" to """
Bibimbap|lhr|40|M|500|Rice, Beef, Spinach, Bean sprouts, Carrot, Egg, Gochujang|Bibimbap
Bulgogi|dq|40|M|450|Beef, Soy sauce, Pear, Garlic, Sesame oil, Sugar|Bulgogi
Korean BBQ|qd|30|E|600|Sliced meat, Lettuce, Garlic, Ssamjang, Kimchi|Korean barbecue
Galbi|qd|60|M|550|Beef short ribs, Soy sauce, Pear, Garlic, Sesame|Galbi
Kimchi|hr|60|M|30|Napa cabbage, Gochugaru, Garlic, Ginger, Fish sauce, Radish|Kimchi
Kimchi Jjigae|dhz|30|E|300|Kimchi, Meat, Tofu, Gochugaru, Onion|Kimchi-jjigae
Sundubu Jjigae|dh|25|E|280|Soft tofu, Seafood, Gochugaru, Egg, Zucchini|Sundubu-jjigae
Doenjang Jjigae|hl|25|E|200|Soybean paste, Tofu, Zucchini, Potato, Mushroom|Doenjang-jjigae
Tteokbokki|tf|25|E|400|Rice cakes, Gochujang, Fish cakes, Spring onion, Sugar|Tteok-bokki
Kimbap|ltz|30|M|350|Rice, Seaweed, Carrot, Spinach, Egg, Pickled radish|Gimbap
Japchae|lr|35|M|380|Sweet potato noodles, Beef, Spinach, Carrot, Mushroom, Soy sauce|Japchae
Korean Fried Chicken|fdq|60|M|600|Chicken, Potato starch, Gochujang glaze, Garlic, Honey|Korean fried chicken
Samgyetang|dhr|90|M|500|Whole young chicken, Ginseng, Glutinous rice, Jujube, Garlic|Samgye-tang
Naengmyeon|lh|30|M|420|Buckwheat noodles, Cold broth, Pear, Cucumber, Egg|Naengmyeon
Jajangmyeon|lf|30|E|650|Noodles, Black bean paste, Meat, Onion, Zucchini|Jajangmyeon
Ramyeon|z|10|E|500|Instant noodles, Egg, Spring onion, Kimchi|Ramyeon
Haemul Pajeon|lt|25|E|400|Flour, Spring onion, Seafood, Egg|Pajeon
Mandu|ltf|60|M|280|Wrappers, Minced meat, Tofu, Kimchi, Glass noodles|Mandu (food)
Kongguksu|lh|30|E|400|Wheat noodles, Soy milk broth, Cucumber, Sesame|Kong-guksu
Dakgalbi|dq|35|M|500|Chicken, Gochujang, Cabbage, Rice cakes, Sweet potato|Dak-galbi
Juk|bh|40|E|180|Rice, Pumpkin, Water, Sesame oil|Juk
Gyeran-jjim|bhz|15|E|150|Eggs, Water, Spring onion, Salt|Gyeran-jjim
Gyeran-ppang|tb|20|E|250|Batter, Whole egg, Butter|Gyeranppang
Hotteok|st|40|M|280|Dough, Brown sugar, Cinnamon, Nuts|Hotteok
Bungeoppang|st|20|E|200|Batter, Sweet red bean paste|Bungeo-ppang
Yakgwa|s|60|M|250|Flour, Honey, Sesame oil, Ginger|Yakgwa
Songpyeon|sr|60|M|200|Rice flour, Sesame, Honey, Pine needles|Songpyeon
Patbingsu|i|15|E|350|Shaved ice, Sweet red beans, Rice cakes, Condensed milk, Fruit|Bingsu
Sikhye|v|120|E|130|Malted barley, Rice, Sugar, Ginger|Sikhye
Banana Milk|vz|5|E|200|Milk, Banana, Sugar|Banana milk
Yuja Tea|vh|5|E|90|Yuja marmalade, Hot water|Yuja-cha
""",
        "uzbekistan" to """
Plov|ldrq|120|H|650|Rice, Lamb, Carrots, Onion, Cumin, Garlic, Chickpeas|Plov
Samsa|tbf|60|M|350|Pastry, Lamb, Onion, Cumin, Black pepper|Samsa (food)
Manti|dr|90|M|450|Dough, Lamb, Onion, Pumpkin, Butter|Manti (food)
Lagman|ldr|90|M|550|Hand-pulled noodles, Beef, Peppers, Tomato, Garlic|Lagman (food)
Shashlik|qd|40|E|420|Lamb, Onion, Vinegar, Cumin, Salt|Shashlik
Shurpa|dhr|120|M|380|Lamb, Potatoes, Carrots, Tomatoes, Onion, Herbs|Shorba
Uzbek Non Bread|br|180|H|250|Flour, Yeast, Salt, Nigella seeds, Sesame|Non (bread)
Dimlama|dhr|120|M|400|Lamb, Potatoes, Cabbage, Carrots, Peppers, Tomato|Dimlama
Chuchvara|ld|60|M|380|Dough, Minced lamb, Onion, Broth, Sour cream|Chuchvara
Mastava|lh|60|E|350|Rice, Beef, Carrots, Potatoes, Tomato, Yogurt|Mastava
Achichuk Salad|hz|10|E|60|Tomatoes, Onion, Basil, Salt|Achichuk
Norin|rd|180|H|450|Hand-cut noodles, Boiled beef, Onion|Naryn (dish)
Kazan Kebab|dq|60|M|550|Lamb, Potatoes, Onion, Cumin|Kazan kebab
Tandir Kabob|qr|240|H|500|Lamb, Salt, Clay oven|Tandoor
Khanum|ld|60|M|400|Dough, Minced meat, Onion, Pumpkin|Khanum
Uzbek Halim|br|240|H|420|Wheat, Lamb, Salt, Butter|Haleem
Sumalak|sr|1440|H|200|Sprouted wheat, Flour, Oil|Sumalak
Chak-chak|s|60|M|400|Flour, Eggs, Honey, Sugar|Chak-chak
Halva|s|40|M|450|Sesame paste, Sugar, Butter|Halva
Parvarda|s|60|M|100|Sugar, Flour, Lemon|Parvarda
Kok Choy Green Tea|vh|5|E|2|Green tea, Hot water|Green tea
Katyk Ayran|vh|5|E|100|Katyk yogurt, Water, Salt|Ayran
Kompot|v|30|E|90|Dried fruits, Sugar, Water|Kompot
Gumma|tf|45|M|300|Dough, Potatoes or meat, Onion, Oil|Pirozhki
Kuk Samsa|th|60|M|250|Pastry, Spinach, Herbs, Onion|Samsa (food)
Tushbera|ld|60|M|300|Small dumplings, Lamb, Broth, Dill|Dushbara
Kuurdak|dz|40|E|500|Lamb, Onion, Potatoes|Kuurdak
Plombir Ice Cream|i|30|E|250|Cream, Milk, Sugar, Vanilla|Plombir
Uzbek Melon Platter|hz|10|E|150|Melon, Grapes, Pomegranate, Apricots|Melon
Qatlama|bz|30|E|380|Flour, Butter, Salt|Katlama
Shivit Oshi|lr|60|M|450|Dill noodles, Beef stew, Vegetables, Yogurt|Shivit oshi
""",
        "afghanistan" to """
Kabuli Pulao|ldrq|120|H|650|Rice, Lamb, Carrots, Raisins, Almonds, Cardamom|Kabuli palaw
Mantu|dr|90|M|450|Dough, Minced beef, Onion, Yogurt, Lentil sauce|Mantu
Aushak|dr|90|M|380|Dough, Leeks, Yogurt, Mint, Meat sauce|Aushak
Bolani|tbz|30|E|300|Flatbread dough, Potatoes, Leeks, Coriander|Bolani
Afghan Chapli Kebab|qt|35|M|420|Minced beef, Tomato, Onion, Coriander, Egg|Chapli kabab
Lamb Tikka Kebab|q|40|M|400|Lamb, Onion, Salt, Black pepper|Kebab
Kofta Chalaw|d|60|M|500|Minced beef, Rice, Tomato sauce, Onion|Kofta
Qorma Sabzi|dh|90|M|380|Spinach, Lamb, Onion, Garlic, Spices|Korma
Shorwa|dhr|120|M|350|Lamb, Potatoes, Chickpeas, Tomatoes, Onion|Shorba
Aush Soup|lh|60|M|350|Noodles, Yogurt, Kidney beans, Meatballs, Dill|Ash (food)
Sheer Khurma|sr|30|E|400|Vermicelli, Milk, Dates, Nuts, Cardamom|Sheer khurma
Firni|s|30|E|250|Milk, Rice flour, Sugar, Cardamom, Pistachios|Firni
Afghan Jalebi|st|40|M|300|Flour, Sugar syrup, Saffron|Jalebi
Gosh-e-Fil|s|30|M|200|Dough, Powdered sugar, Pistachios, Cardamom|Gosh-e fil
Sheer Yakh|i|60|M|250|Milk, Sugar, Rose water, Cardamom, Pistachios|Faloodeh
Doogh|vh|5|E|90|Yogurt, Water, Mint, Salt|Doogh
Kahwah|vh|10|E|10|Green tea, Cardamom, Sugar|Kahwah
Afghan Naan|br|120|M|250|Flour, Yeast, Nigella, Sesame|Afghan bread
Tokhme Banjan|b|20|E|250|Eggs, Eggplant, Tomato, Onion|Shakshouka
Kichiri Quroot|dh|60|M|400|Rice, Mung beans, Quroot yogurt, Meatballs|Khichdi
Borani Banjan|lh|45|M|220|Eggplant, Tomato, Yogurt, Garlic, Mint|Borani
Sabzi Challow|lh|60|E|350|Spinach, Rice, Onion, Garlic|Spinach
Dopiaza|d|60|M|450|Lamb, Lots of onions, Vinegar, Spices|Dopiaza
Chainaki|dr|180|M|450|Lamb, Chickpeas, Onion, Split peas|Lamb and mutton
Sambosa|tf|45|M|260|Pastry, Minced meat, Chickpeas, Onion|Samosa
Pakawra|tz|20|E|250|Potatoes, Gram flour, Spices|Pakora
Shor Nakhod|th|20|E|200|Chickpeas, Potatoes, Vinegar, Mint|Chickpea
Halwa-e-Aurd|s|30|E|380|Flour, Sugar, Ghee, Cardamom|Halva
Maushawa|lh|60|M|380|Mung beans, Rice, Meatballs, Yogurt|Mung bean
Kebab-e Dashi|qd|60|M|450|Lamb chops, Onion, Garlic, Spices|Lamb chop
Afghan Burger|ftz|15|E|500|Bread, Fries, Sausage, Egg, Chutney|Hamburger
""",
        "italy" to """
Margherita Pizza|lfdq|90|M|800|Pizza dough, Tomatoes, Mozzarella, Basil, Olive oil|Pizza Margherita
Spaghetti Carbonara|ldz|25|M|650|Spaghetti, Guanciale or beef bacon, Eggs, Pecorino, Black pepper|Carbonara
Lasagne|dr|120|H|700|Pasta sheets, Beef ragu, Bechamel, Parmesan|Lasagna
Risotto alla Milanese|dr|40|M|550|Arborio rice, Saffron, Broth, Butter, Parmesan|Risotto alla milanese
Spaghetti Bolognese|ld|90|M|600|Spaghetti, Minced beef, Tomatoes, Onion, Carrot, Celery|Bolognese sauce
Fettuccine Alfredo|lz|20|E|700|Fettuccine, Butter, Parmesan|Fettuccine Alfredo
Penne Arrabbiata|lzh|25|E|450|Penne, Tomatoes, Garlic, Chilli, Olive oil|Arrabbiata sauce
Pesto Pasta|lh|20|E|500|Pasta, Basil, Pine nuts, Parmesan, Garlic, Olive oil|Pesto
Osso Buco|dr|150|H|600|Veal shanks, Broth, Tomatoes, Gremolata|Ossobuco
Minestrone|hl|50|E|200|Beans, Vegetables, Pasta, Tomato, Parmesan rind|Minestrone
Caprese Salad|hz|10|E|250|Tomatoes, Mozzarella, Basil, Olive oil|Caprese salad
Bruschetta|tzq|15|E|180|Bread, Tomatoes, Garlic, Basil, Olive oil|Bruschetta
Arancini|tf|60|M|300|Risotto rice, Mozzarella, Ragu, Breadcrumbs|Arancini
Focaccia|bt|120|M|300|Flour, Olive oil, Rosemary, Sea salt|Focaccia
Calzone|f|60|M|700|Pizza dough, Ricotta, Mozzarella, Vegetables|Calzone
Panini|fzb|10|E|450|Ciabatta, Turkey ham, Mozzarella, Tomato|Panini (sandwich)
Gnocchi|ld|60|M|400|Potatoes, Flour, Egg, Butter, Sage|Gnocchi
Ravioli|ld|60|M|450|Pasta dough, Ricotta, Spinach, Butter, Sage|Ravioli
Chicken Parmigiana|d|50|M|650|Chicken, Breadcrumbs, Tomato sauce, Mozzarella, Parmesan|Chicken parmigiana
Grilled Sea Bass|qh|30|E|300|Sea bass, Lemon, Olive oil, Herbs|European seabass
Bistecca alla Fiorentina|qr|30|M|700|T-bone steak, Olive oil, Salt, Rosemary|Bistecca alla fiorentina
Cornetto|b|10|E|350|Cornetto pastry, Espresso, Milk|Cornetto
Frittata|bhz|20|E|280|Eggs, Vegetables, Parmesan, Olive oil|Frittata
Tiramisu|s|30|M|450|Mascarpone, Ladyfingers, Espresso, Eggs, Cocoa|Tiramisu
Panna Cotta|s|20|E|350|Cream, Sugar, Gelatin, Vanilla, Berries|Panna cotta
Cannoli|s|60|H|300|Pastry shells, Ricotta, Sugar, Chocolate chips|Cannoli
Gelato|i|40|M|250|Milk, Cream, Sugar, Flavourings|Gelato
Affogato|iv|5|E|200|Vanilla gelato, Espresso|Affogato
Espresso|v|5|E|5|Coffee beans, Water|Espresso
Italian Lemonade|v|10|E|120|Lemons, Sugar, Sparkling water|Lemonade
Pizza Napoletana|lfr|90|M|750|Pizza dough, San Marzano tomatoes, Mozzarella, Basil|Neapolitan pizza
""",
        "france" to """
Croissant|b|240|H|280|Flour, Butter, Yeast, Milk, Sugar|Croissant
Pain au Chocolat|b|240|H|300|Laminated dough, Dark chocolate|Pain au chocolat
Crepes|bst|20|E|250|Flour, Eggs, Milk, Butter, Sugar|Crêpe
Croque Monsieur|lfz|15|E|500|Bread, Turkey ham, Gruyere, Bechamel|Croque monsieur
Quiche Lorraine|lb|60|M|450|Pastry, Eggs, Cream, Beef bacon, Gruyere|Quiche Lorraine
French Onion Soup|dr|60|M|350|Onions, Beef broth, Baguette, Gruyere|French onion soup
Coq au Vin|dr|150|H|550|Chicken, Grape juice or wine, Mushrooms, Onions|Coq au vin
Boeuf Bourguignon|dr|180|H|600|Beef, Red grape juice or wine, Carrots, Mushrooms, Onions|Beef bourguignon
Ratatouille|hld|60|E|200|Eggplant, Zucchini, Peppers, Tomatoes, Herbes de Provence|Ratatouille
Bouillabaisse|dr|90|H|450|Fish, Shellfish, Saffron, Fennel, Tomato, Rouille|Bouillabaisse
Cassoulet|dr|240|H|700|White beans, Duck confit, Sausages|Cassoulet
Duck Confit|dr|180|H|600|Duck legs, Salt, Garlic, Thyme|Duck confit
Steak Frites|df|30|M|800|Steak, Fries, Butter, Shallots|Steak frites
Salade Nicoise|hl|20|E|350|Tuna, Eggs, Potatoes, Green beans, Olives|Salade niçoise
Gratin Dauphinois|dl|75|M|400|Potatoes, Cream, Garlic, Nutmeg|Gratin dauphinois
Baguette Sandwich|fz|10|E|450|Baguette, Turkey ham, Butter, Cheese|Jambon-beurre
Galette Bretonne|tl|20|E|400|Buckwheat flour, Egg, Ham, Cheese|Galette
Moules Frites|dt|30|M|600|Mussels, Garlic, Shallots, Fries|Moules-frites
Merguez Grill|qt|20|E|400|Merguez sausages, Baguette, Harissa|Merguez
Lamb Chops Provencal|q|30|M|500|Lamb chops, Garlic, Rosemary, Thyme|Lamb chop
French Omelette|bhz|10|E|250|Eggs, Butter, Herbs|Omelette
Macarons|s|90|H|90|Almond flour, Egg whites, Sugar, Ganache|Macaron
Creme Brulee|s|60|M|400|Cream, Egg yolks, Sugar, Vanilla|Crème brûlée
Eclair|s|90|H|260|Choux pastry, Pastry cream, Chocolate glaze|Éclair
Tarte Tatin|s|75|M|350|Apples, Butter, Sugar, Puff pastry|Tarte Tatin
Chocolate Mousse|s|20|E|350|Dark chocolate, Eggs, Sugar|Chocolate mousse
Profiteroles|si|60|M|300|Choux pastry, Ice cream, Chocolate sauce|Profiterole
Sorbet|ih|30|E|120|Fruit puree, Sugar, Water, Lemon|Sorbet
Cafe au Lait|v|5|E|90|Coffee, Hot milk|Café au lait
Chocolat Chaud|v|10|E|250|Milk, Dark chocolate, Sugar|Hot chocolate
Citron Presse|vh|5|E|60|Lemon juice, Water, Sugar|Lemonade
""",
        "japan" to """
Sushi|lrq|60|H|350|Sushi rice, Fresh fish, Nori, Rice vinegar, Wasabi|Sushi
Sashimi|hr|20|M|200|Fresh salmon, Tuna, Soy sauce, Wasabi|Sashimi
Ramen|ldr|240|H|550|Noodles, Broth, Sliced meat, Egg, Nori, Spring onion|Ramen
Udon|lh|20|E|400|Udon noodles, Dashi, Soy sauce, Spring onion|Udon
Soba|lh|15|E|350|Buckwheat noodles, Dipping sauce, Spring onion|Soba
Tempura|df|30|M|400|Shrimp, Vegetables, Tempura batter, Dipping sauce|Tempura
Tonkatsu|dl|30|M|600|Cutlet, Panko, Egg, Cabbage, Tonkatsu sauce|Tonkatsu
Katsu Curry|dl|50|M|750|Chicken cutlet, Japanese curry, Rice|Katsu curry
Teriyaki Chicken|dq|25|E|400|Chicken, Soy sauce, Mirin, Sugar|Teriyaki
Yakitori|qt|30|E|250|Chicken, Tare sauce, Spring onion|Yakitori
Gyoza|tf|40|M|300|Wrappers, Minced meat, Cabbage, Garlic, Ginger|Gyoza
Takoyaki|t|30|M|300|Batter, Octopus, Pickled ginger, Takoyaki sauce, Bonito|Takoyaki
Okonomiyaki|tl|30|M|500|Flour, Cabbage, Egg, Meat, Okonomiyaki sauce|Okonomiyaki
Onigiri|bzl|15|E|200|Rice, Nori, Salmon or umeboshi, Salt|Onigiri
Tamagoyaki|bh|15|M|150|Eggs, Dashi, Sugar, Soy sauce|Tamagoyaki
Miso Soup|hbz|10|E|80|Dashi, Miso paste, Tofu, Wakame|Miso soup
Edamame|hz|10|E|120|Soybeans, Sea salt|Edamame
Gyudon|lzf|20|E|650|Rice, Beef, Onion, Soy sauce, Egg|Gyūdon
Oyakodon|lz|20|E|550|Rice, Chicken, Egg, Onion, Dashi|Oyakodon
Sukiyaki|dr|40|M|550|Beef, Tofu, Vegetables, Soy sauce, Sugar, Egg|Sukiyaki
Shabu-shabu|dhq|30|M|400|Thin beef, Vegetables, Tofu, Ponzu|Shabu-shabu
Unagi Don|dr|30|M|600|Grilled eel, Rice, Kabayaki sauce|Unadon
Japanese Curry Rice|lz|40|E|650|Curry roux, Rice, Potatoes, Carrots, Beef|Japanese curry
Mochi|s|40|M|100|Glutinous rice, Sweet red bean|Mochi
Dorayaki|s|30|E|250|Pancake batter, Red bean paste|Dorayaki
Dango|st|30|E|150|Rice flour, Soy glaze|Dango
Taiyaki|ts|25|E|220|Batter, Red bean paste|Taiyaki
Matcha Ice Cream|i|30|E|220|Milk, Cream, Matcha, Sugar|Green tea ice cream
Mochi Ice Cream|i|40|M|100|Mochi, Ice cream|Mochi ice cream
Matcha Latte|v|5|E|150|Matcha, Milk, Sugar|Matcha
Ramune|v|1|E|90|Ramune soda|Ramune
Cup Noodles|z|5|E|350|Cup noodles, Hot water|Cup Noodles
""",
        "thailand" to """
Pad Thai|ltd|25|M|500|Rice noodles, Shrimp, Tofu, Bean sprouts, Peanuts, Tamarind|Pad thai
Tom Yum Goong|hd|25|M|200|Shrimp, Lemongrass, Galangal, Lime leaves, Chilli|Tom yum
Green Curry|dr|35|M|450|Chicken, Green curry paste, Coconut milk, Thai basil, Eggplant|Green curry
Massaman Curry|dr|90|M|550|Beef, Potatoes, Peanuts, Massaman paste, Coconut milk|Massaman curry
Red Curry|d|35|M|450|Chicken, Red curry paste, Coconut milk, Bamboo shoots|Red curry
Panang Curry|d|30|M|480|Beef, Panang paste, Coconut cream, Lime leaves|Phanaeng
Tom Kha Gai|hd|30|E|300|Chicken, Coconut milk, Galangal, Lemongrass, Mushrooms|Tom kha kai
Som Tam|ht|15|E|120|Green papaya, Tomatoes, Peanuts, Lime, Fish sauce, Chilli|Green papaya salad
Pad Kra Pao|lz|15|E|500|Minced chicken, Holy basil, Chilli, Garlic, Fried egg|Phat kaphrao
Khao Pad|lzf|15|E|450|Rice, Egg, Chicken or shrimp, Onion, Fish sauce|Thai fried rice
Pad See Ew|lt|20|E|550|Wide rice noodles, Chinese broccoli, Egg, Soy sauce|Pad see ew
Khao Soi|lr|45|M|600|Egg noodles, Curry broth, Chicken, Pickled mustard|Khao soi
Larb|hl|20|E|250|Minced meat, Lime, Fish sauce, Toasted rice, Mint|Larb
Gai Yang|q|60|M|400|Chicken, Lemongrass, Garlic, Fish sauce, Sticky rice|Kai yang
Satay|qt|30|E|300|Chicken skewers, Turmeric, Peanut sauce|Satay
Moo Ping Skewers|qtb|30|E|300|Meat skewers, Coconut milk, Garlic, Sticky rice|Mu ping
Thai Spring Rolls|tf|30|M|200|Rice paper, Vegetables, Glass noodles, Sweet chilli sauce|Spring roll
Jok|bh|40|E|200|Rice, Meatballs, Ginger, Egg|Jok (food)
Pa Thong Ko|bt|30|M|250|Flour, Baking soda, Oil|Youtiao
Khao Man Gai|lr|60|M|550|Chicken, Rice, Ginger, Garlic, Soy bean sauce|Hainanese chicken rice
Boat Noodles|t|40|M|350|Rice noodles, Beef, Dark broth, Herbs|Boat noodles
Yam Woon Sen|h|15|E|200|Glass noodles, Shrimp, Lime, Chilli, Herbs|Yam (Thai salad)
Pla Pao|qh|45|M|300|Whole fish, Salt crust, Lemongrass|Pla pao
Mango Sticky Rice|s|40|E|400|Glutinous rice, Mango, Coconut milk, Sugar|Mango sticky rice
Khanom Krok|st|30|M|150|Rice flour, Coconut milk, Sugar|Khanom khrok
Thai Coconut Ice Cream|i|30|E|250|Coconut milk, Sugar, Peanuts, Sticky rice|Coconut ice cream
Banana Roti|ts|20|E|400|Roti dough, Banana, Condensed milk|Roti
Thai Iced Tea|v|10|E|200|Thai tea, Condensed milk, Ice|Thai tea
Cha Manao|v|10|E|100|Black tea, Lime, Sugar|Iced tea
Coconut Water|vh|1|E|45|Fresh coconut|Coconut water
Mama Noodles|z|5|E|350|Instant noodles, Egg|Mama (instant noodle)
""",
        "spain" to """
Paella Valenciana|ldrq|60|H|600|Bomba rice, Chicken, Green beans, Saffron, Paprika|Paella
Seafood Paella|dr|60|H|550|Rice, Prawns, Mussels, Squid, Saffron|Seafood paella
Tortilla Espanola|bl|40|M|350|Eggs, Potatoes, Onion, Olive oil|Spanish omelette
Gazpacho|hl|15|E|120|Tomatoes, Cucumber, Peppers, Garlic, Olive oil, Bread|Gazpacho
Salmorejo|h|15|E|200|Tomatoes, Bread, Olive oil, Garlic, Egg|Salmorejo
Patatas Bravas|tzq|30|E|350|Potatoes, Spicy tomato sauce, Aioli|Patatas bravas
Gambas al Ajillo|td|15|E|250|Prawns, Garlic, Olive oil, Chilli|Gambas al ajillo
Croquetas|tf|60|M|300|Bechamel, Chicken, Breadcrumbs|Croquette
Pan con Tomate|bz|5|E|200|Bread, Tomato, Garlic, Olive oil|Pa amb tomàquet
Churros con Chocolate|bst|30|M|450|Flour, Water, Sugar, Thick hot chocolate|Churro
Pulpo a la Gallega|dr|60|M|300|Octopus, Paprika, Olive oil, Potatoes|Pulpo a la gallega
Fabada Asturiana|dr|180|H|650|White beans, Sausages, Saffron, Paprika|Fabada asturiana
Cocido Madrileno|dr|180|H|700|Chickpeas, Meats, Vegetables, Noodle soup|Cocido madrileño
Albondigas|ld|45|M|400|Meatballs, Tomato sauce, Garlic, Paprika|Albóndigas
Pimientos de Padron|hq|10|E|90|Padron peppers, Olive oil, Sea salt|Padrón peppers
Pinchos Morunos|qt|30|E|350|Lamb or chicken skewers, Paprika, Cumin|Pincho moruno
Bocadillo de Calamares|ft|20|E|500|Squid rings, Baguette, Aioli|Bocadillo de calamares
Bocadillo|fz|5|E|400|Baguette, Cheese, Tomato, Olive oil|Bocadillo
Empanada Gallega|lt|60|M|400|Pastry, Tuna, Peppers, Onion|Empanada
Escalivada|hq|50|E|150|Eggplant, Peppers, Onion, Olive oil|Escalivada
Pisto|hld|45|E|180|Tomatoes, Peppers, Zucchini, Onion, Olive oil|Pisto
Crema Catalana|s|40|M|350|Milk, Egg yolks, Sugar, Lemon zest|Crema catalana
Flan|s|60|E|300|Eggs, Milk, Sugar, Caramel|Crème caramel
Turron|s|60|M|150|Almonds, Honey, Egg whites|Turrón
Tarta de Santiago|s|60|E|350|Almonds, Eggs, Sugar, Lemon|Tarta de Santiago
Helado de Turron|i|30|E|250|Turron, Milk, Cream, Sugar|Ice cream
Horchata de Chufa|vh|10|E|150|Tiger nuts, Water, Sugar, Cinnamon|Horchata
Sangria Sin Alcohol|v|10|E|120|Grape juice, Orange, Lemon, Sparkling water|Sangria
Cafe con Leche|vb|5|E|90|Espresso, Hot milk|Café con leche
Tostada con Aceite|bz|5|E|200|Toast, Tomato, Olive oil|Toast
Chicken al Ajillo|dq|40|E|450|Chicken, Garlic, Olive oil, Bay leaf|Garlic chicken
""",
        "mexico" to """
Tacos al Pastor|tfq|60|M|400|Marinated chicken or lamb, Pineapple, Corn tortillas, Onion, Coriander|Al pastor
Carne Asada Tacos|qtf|30|E|420|Beef steak, Tortillas, Lime, Salsa, Onion|Carne asada
Burrito|lfz|20|E|650|Flour tortilla, Rice, Beans, Meat, Cheese, Salsa|Burrito
Enchiladas|dr|45|M|550|Corn tortillas, Chicken, Chilli sauce, Cheese, Cream|Enchilada
Quesadilla|zft|10|E|450|Tortilla, Cheese, Chicken, Peppers|Quesadilla
Chiles en Nogada|dr|120|H|500|Poblano peppers, Picadillo, Walnut sauce, Pomegranate|Chiles en nogada
Mole Poblano|dr|180|H|550|Chicken, Chillies, Chocolate, Spices, Sesame|Mole poblano
Pozole|dr|180|H|450|Hominy, Chicken, Chillies, Radish, Lettuce|Pozole
Tamales|br|120|H|350|Masa, Meat, Corn husks, Salsa|Tamale
Chilaquiles|bz|20|E|450|Tortilla chips, Salsa, Cheese, Cream, Egg|Chilaquiles
Huevos Rancheros|b|20|E|400|Eggs, Tortillas, Ranchero sauce, Beans|Huevos rancheros
Guacamole|hzq|10|E|200|Avocado, Lime, Onion, Tomato, Coriander, Chilli|Guacamole
Pico de Gallo|h|10|E|50|Tomatoes, Onion, Coriander, Lime, Chilli|Pico de gallo
Ceviche|h|30|E|200|Fish, Lime, Onion, Tomato, Coriander|Ceviche
Tortilla Soup|lh|30|E|300|Tortilla strips, Tomato broth, Avocado, Cheese|Tortilla soup
Elote|tq|15|E|250|Corn on the cob, Mayonnaise, Cheese, Chilli powder, Lime|Elote
Esquites|t|15|E|220|Corn kernels, Lime, Cheese, Chilli|Esquites
Tostadas|tl|15|E|300|Fried tortillas, Beans, Chicken, Lettuce, Cream|Tostada (tortilla)
Nachos|fz|10|E|500|Tortilla chips, Cheese, Jalapenos, Salsa|Nachos
Fajitas|qd|25|E|450|Chicken or beef, Peppers, Onion, Tortillas|Fajita
Carnitas|dl|180|M|500|Slow-cooked beef, Orange, Garlic, Spices|Carnitas
Cochinita Pibil|qr|240|H|450|Chicken, Achiote, Orange juice, Banana leaves|Cochinita pibil
Birria|dr|180|H|550|Goat or beef, Chillies, Spices, Broth|Birria
Torta|fl|10|E|600|Bolillo bread, Meat, Beans, Avocado, Jalapeno|Torta
Mexican Churros|st|30|M|300|Flour, Water, Sugar, Cinnamon|Churro
Tres Leches Cake|s|60|M|400|Sponge cake, Three milks, Whipped cream|Tres leches cake
Flan Napolitano|s|60|E|300|Eggs, Condensed milk, Evaporated milk, Caramel|Flan
Paletas|i|20|E|100|Fruit, Sugar, Water or cream|Paleta
Nieve de Garrafa|i|40|M|200|Fruit, Sugar, Ice, Salt|Ice cream
Horchata|v|10|E|150|Rice, Cinnamon, Sugar, Milk|Horchata
Agua de Jamaica|vh|10|E|80|Hibiscus flowers, Sugar, Water|Hibiscus tea
Champurrado|vb|20|E|200|Masa, Chocolate, Milk, Piloncillo|Champurrado
"""
    )

    private val codeToCategory: Map<Char, String> = categories.associate { it.code to it.id }

    private fun slug(s: String) = s.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')

    val catalog: List<Recipe> by lazy {
        RAW.flatMap { (countryId, block) ->
            block.lines().map { it.trim() }.filter { it.isNotEmpty() }.mapNotNull { line ->
                val p = line.split("|").map { it.trim() }
                if (p.size < 7) return@mapNotNull null
                Recipe(
                    id = "${countryId}_${slug(p[0])}",
                    countryId = countryId,
                    name = p[0],
                    categories = p[1].mapNotNull { codeToCategory[it] }.toCollection(LinkedHashSet()),
                    cookingTimeMinutes = p[2].toIntOrNull() ?: 30,
                    difficulty = when (p[3]) { "E" -> Difficulty.EASY; "H" -> Difficulty.HARD; else -> Difficulty.MEDIUM },
                    calories = p[4].toIntOrNull() ?: 400,
                    ingredients = p[5].split(",").map { it.trim() }.filter { it.isNotEmpty() },
                    wikiTitle = p[6]
                )
            }
        }
    }
}
