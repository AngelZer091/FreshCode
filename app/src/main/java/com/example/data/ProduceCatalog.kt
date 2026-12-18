package com.example.data

/**
 * Curated IFPS standard PLU & retail UPC-A directory for fresh fruits,
 * vegetables, herbs, greens, citrus, tropicals, berries, melons, and roots.
 */
object ProduceCatalog {

    val items: List<ProduceItem> = listOf(
        // === POPULAR STAPLES & FRUITS ===
        ProduceItem("4011", "Banana", "Yellow Cavendish", ProduceCategory.CITRUS_TROPICAL, PricingUnit.LB, "🍌", listOf("bananas", "yellow banana"), isPopular = true),
        ProduceItem("4235", "Banana", "Plantain / Cooking", ProduceCategory.CITRUS_TROPICAL, PricingUnit.LB, "🍌", listOf("plantains", "green plantain")),
        ProduceItem("4236", "Banana", "Red / Burro", ProduceCategory.CITRUS_TROPICAL, PricingUnit.LB, "🍌", listOf("red banana")),
        ProduceItem("3283", "Apple", "Honeycrisp (Large)", ProduceCategory.FRUITS, PricingUnit.LB, "🍎", listOf("honey crisp", "apples"), isPopular = true),
        ProduceItem("4131", "Apple", "Fuji (Large)", ProduceCategory.FRUITS, PricingUnit.LB, "🍎", listOf("fuji apple")),
        ProduceItem("4135", "Apple", "Gala (Large)", ProduceCategory.FRUITS, PricingUnit.LB, "🍎", listOf("gala apple", "royal gala"), isPopular = true),
        ProduceItem("4017", "Apple", "Granny Smith (Large)", ProduceCategory.FRUITS, PricingUnit.LB, "🍏", listOf("green apple", "granny smith")),
        ProduceItem("4130", "Apple", "Pink Lady / Cripps Pink", ProduceCategory.FRUITS, PricingUnit.LB, "🍎", listOf("pink lady")),
        ProduceItem("3507", "Apple", "Cosmic Crisp", ProduceCategory.FRUITS, PricingUnit.LB, "🍎", listOf("cosmic crisp")),
        ProduceItem("4016", "Apple", "Red Delicious (Large)", ProduceCategory.FRUITS, PricingUnit.LB, "🍎", listOf("red delicious")),
        ProduceItem("4020", "Apple", "Golden Delicious (Large)", ProduceCategory.FRUITS, PricingUnit.LB, "🍏", listOf("yellow apple", "golden delicious")),
        ProduceItem("3616", "Apple", "Envy", ProduceCategory.FRUITS, PricingUnit.LB, "🍎", listOf("envy apple")),
        ProduceItem("4103", "Apple", "Braeburn", ProduceCategory.FRUITS, PricingUnit.LB, "🍎", listOf("braeburn")),
        ProduceItem("4019", "Apple", "McIntosh", ProduceCategory.FRUITS, PricingUnit.LB, "🍎", listOf("macintosh")),
        ProduceItem("4409", "Pear", "Bartlett (Green)", ProduceCategory.FRUITS, PricingUnit.LB, "🍐", listOf("pears", "bartlett pear")),
        ProduceItem("4416", "Pear", "Anjou (Green)", ProduceCategory.FRUITS, PricingUnit.LB, "🍐", listOf("d'anjou", "green pear")),
        ProduceItem("4413", "Pear", "Bosc (Brown)", ProduceCategory.FRUITS, PricingUnit.LB, "🍐", listOf("bosc pear")),
        ProduceItem("4408", "Pear", "Asian / Nashi", ProduceCategory.FRUITS, PricingUnit.EACH, "🍐", listOf("asian pear", "apple pear")),
        ProduceItem("4038", "Peach", "Yellow Flesh (Large)", ProduceCategory.FRUITS, PricingUnit.LB, "🍑", listOf("peaches", "yellow peach")),
        ProduceItem("4401", "Peach", "White Flesh", ProduceCategory.FRUITS, PricingUnit.LB, "🍑", listOf("white peach")),
        ProduceItem("4378", "Nectarine", "Yellow Flesh (Large)", ProduceCategory.FRUITS, PricingUnit.LB, "🍑", listOf("nectarines")),
        ProduceItem("3035", "Nectarine", "White Flesh", ProduceCategory.FRUITS, PricingUnit.LB, "🍑", listOf("white nectarine")),
        ProduceItem("4040", "Plum", "Black", ProduceCategory.FRUITS, PricingUnit.LB, "🟣", listOf("plums", "black plum")),
        ProduceItem("4042", "Plum", "Red", ProduceCategory.FRUITS, PricingUnit.LB, "🔴", listOf("red plum")),
        ProduceItem("4218", "Apricot", "Regular", ProduceCategory.FRUITS, PricingUnit.LB, "🍑", listOf("apricots")),
        ProduceItem("4045", "Cherries", "Red / Bing", ProduceCategory.FRUITS, PricingUnit.LB, "🍒", listOf("cherry", "sweet cherries")),
        ProduceItem("4258", "Cherries", "Rainier (Yellow-Red)", ProduceCategory.FRUITS, PricingUnit.LB, "🍒", listOf("rainier cherries")),
        ProduceItem("4022", "Grapes", "Green Seedless", ProduceCategory.FRUITS, PricingUnit.LB, "🍇", listOf("white grapes", "green grape"), isPopular = true),
        ProduceItem("4023", "Grapes", "Red Seedless", ProduceCategory.FRUITS, PricingUnit.LB, "🍇", listOf("red grape")),
        ProduceItem("4056", "Grapes", "Black Seedless", ProduceCategory.FRUITS, PricingUnit.LB, "🍇", listOf("black grape")),
        ProduceItem("3127", "Pomegranate", "Large", ProduceCategory.FRUITS, PricingUnit.EACH, "🔴", listOf("pomegranates")),
        ProduceItem("4427", "Persimmon", "Fuyu (Crisp)", ProduceCategory.FRUITS, PricingUnit.EACH, "🍊", listOf("fuyu persimmon")),
        ProduceItem("4265", "Figs", "Black Mission", ProduceCategory.FRUITS, PricingUnit.LB, "🟣", listOf("fig")),

        // === CITRUS & TROPICAL ===
        ProduceItem("4225", "Avocado", "Hass (Large)", ProduceCategory.CITRUS_TROPICAL, PricingUnit.EACH, "🥑", listOf("avocados", "large avocado", "hass"), isPopular = true),
        ProduceItem("4046", "Avocado", "Hass (Small / Medium)", ProduceCategory.CITRUS_TROPICAL, PricingUnit.EACH, "🥑", listOf("small avocado")),
        ProduceItem("4770", "Avocado", "Hass (Extra Large)", ProduceCategory.CITRUS_TROPICAL, PricingUnit.EACH, "🥑", listOf("jumbo avocado")),
        ProduceItem("4012", "Orange", "Navel (Large)", ProduceCategory.CITRUS_TROPICAL, PricingUnit.LB, "🍊", listOf("oranges", "navel orange"), isPopular = true),
        ProduceItem("4014", "Orange", "Valencia (Juice)", ProduceCategory.CITRUS_TROPICAL, PricingUnit.LB, "🍊", listOf("valencia orange")),
        ProduceItem("4381", "Orange", "Blood Orange", ProduceCategory.CITRUS_TROPICAL, PricingUnit.LB, "🍊", listOf("blood oranges")),
        ProduceItem("3107", "Orange", "Cara Cara (Pink Navel)", ProduceCategory.CITRUS_TROPICAL, PricingUnit.LB, "🍊", listOf("cara cara")),
        ProduceItem("4053", "Lemon", "Large Yellow", ProduceCategory.CITRUS_TROPICAL, PricingUnit.EACH, "🍋", listOf("lemons"), isPopular = true),
        ProduceItem("4958", "Lemon", "Small Yellow", ProduceCategory.CITRUS_TROPICAL, PricingUnit.EACH, "🍋", listOf("small lemon")),
        ProduceItem("4048", "Lime", "Persian / Regular", ProduceCategory.CITRUS_TROPICAL, PricingUnit.EACH, "🟢", listOf("limes", "green lime"), isPopular = true),
        ProduceItem("4305", "Lime", "Key Lime", ProduceCategory.CITRUS_TROPICAL, PricingUnit.LB, "🟢", listOf("key limes")),
        ProduceItem("4027", "Grapefruit", "Ruby Red", ProduceCategory.CITRUS_TROPICAL, PricingUnit.EACH, "🍊", listOf("red grapefruit", "pink grapefruit")),
        ProduceItem("4450", "Mandarin", "Clementine / Cuties", ProduceCategory.CITRUS_TROPICAL, PricingUnit.LB, "🍊", listOf("tangerine", "clementines", "halos")),
        ProduceItem("4051", "Mango", "Red / Tommy Atkins", ProduceCategory.CITRUS_TROPICAL, PricingUnit.EACH, "🥭", listOf("mangoes", "red mango")),
        ProduceItem("4312", "Mango", "Ataulfo / Champagne (Yellow)", ProduceCategory.CITRUS_TROPICAL, PricingUnit.EACH, "🥭", listOf("honey mango", "yellow mango")),
        ProduceItem("4430", "Pineapple", "Golden (Large)", ProduceCategory.CITRUS_TROPICAL, PricingUnit.EACH, "🍍", listOf("pineapples")),
        ProduceItem("4030", "Kiwifruit", "Green Hayward", ProduceCategory.CITRUS_TROPICAL, PricingUnit.EACH, "🥝", listOf("kiwi", "kiwis")),
        ProduceItem("3279", "Kiwifruit", "SunGold (Yellow)", ProduceCategory.CITRUS_TROPICAL, PricingUnit.EACH, "🥝", listOf("gold kiwi", "golden kiwi")),
        ProduceItem("4394", "Papaya", "Maradol (Large)", ProduceCategory.CITRUS_TROPICAL, PricingUnit.LB, "🥭", listOf("papayas")),
        ProduceItem("4261", "Coconut", "Fresh Brown / Young", ProduceCategory.CITRUS_TROPICAL, PricingUnit.EACH, "🥥", listOf("coconuts")),
        ProduceItem("3040", "Dragon Fruit", "Pitaya (Red / White)", ProduceCategory.CITRUS_TROPICAL, PricingUnit.EACH, "🐉", listOf("pitaya", "dragonfruit")),
        ProduceItem("4397", "Passion Fruit", "Purple", ProduceCategory.CITRUS_TROPICAL, PricingUnit.EACH, "🟣", listOf("passionfruit")),

        // === BERRIES & MELONS ===
        ProduceItem("4028", "Strawberries", "1 lb Clamshell / Bulk", ProduceCategory.BERRIES_MELONS, PricingUnit.EACH, "🍓", listOf("strawberry"), isPopular = true),
        ProduceItem("4240", "Blueberries", "Fresh Pint / Bulk", ProduceCategory.BERRIES_MELONS, PricingUnit.EACH, "🫐", listOf("blueberry")),
        ProduceItem("4054", "Raspberries", "Red (6 oz)", ProduceCategory.BERRIES_MELONS, PricingUnit.EACH, "🍓", listOf("raspberry")),
        ProduceItem("4239", "Blackberries", "Fresh (6 oz)", ProduceCategory.BERRIES_MELONS, PricingUnit.EACH, "🫐", listOf("blackberry")),
        ProduceItem("4242", "Cranberries", "Fresh Whole", ProduceCategory.BERRIES_MELONS, PricingUnit.EACH, "🔴", listOf("cranberry")),
        ProduceItem("4032", "Watermelon", "Seedless (Whole)", ProduceCategory.BERRIES_MELONS, PricingUnit.EACH, "🍉", listOf("seedless watermelon"), isPopular = true),
        ProduceItem("3421", "Watermelon", "Mini Personal Seedless", ProduceCategory.BERRIES_MELONS, PricingUnit.EACH, "🍉", listOf("mini watermelon")),
        ProduceItem("4050", "Cantaloupe", "Large", ProduceCategory.BERRIES_MELONS, PricingUnit.EACH, "🍈", listOf("muskmelon", "cantaloupes")),
        ProduceItem("4034", "Honeydew", "Green Flesh (Large)", ProduceCategory.BERRIES_MELONS, PricingUnit.EACH, "🍈", listOf("honeydew melon")),

        // === VEGETABLES ===
        ProduceItem("4087", "Tomato", "Roma / Plum", ProduceCategory.VEGETABLES, PricingUnit.LB, "🍅", listOf("roma tomatoes", "plum tomato"), isPopular = true),
        ProduceItem("4664", "Tomato", "On-the-Vine (Cluster)", ProduceCategory.VEGETABLES, PricingUnit.LB, "🍅", listOf("vine tomatoes", "tov"), isPopular = true),
        ProduceItem("4799", "Tomato", "Beefsteak / Hot House", ProduceCategory.VEGETABLES, PricingUnit.LB, "🍅", listOf("beefsteak tomato", "red tomato")),
        ProduceItem("4064", "Tomato", "Vine Ripe (Large)", ProduceCategory.VEGETABLES, PricingUnit.LB, "🍅", listOf("slicing tomato")),
        ProduceItem("4796", "Tomato", "Heirloom", ProduceCategory.VEGETABLES, PricingUnit.LB, "🍅", listOf("heirloom tomatoes")),
        ProduceItem("4801", "Tomatillo", "Green Husk", ProduceCategory.VEGETABLES, PricingUnit.LB, "🟢", listOf("tomatillos", "salsa verde")),
        ProduceItem("3082", "Broccoli", "Crowns", ProduceCategory.VEGETABLES, PricingUnit.LB, "🥦", listOf("broccoli crown"), isPopular = true),
        ProduceItem("4060", "Broccoli", "Bunch", ProduceCategory.VEGETABLES, PricingUnit.BUNCH, "🥦", listOf("broccoli stalks")),
        ProduceItem("4079", "Cauliflower", "White Head", ProduceCategory.VEGETABLES, PricingUnit.EACH, "🥦", listOf("cauliflower head")),
        ProduceItem("4550", "Brussels Sprouts", "Loose / Bulk", ProduceCategory.VEGETABLES, PricingUnit.LB, "🥬", listOf("brussel sprouts")),
        ProduceItem("4069", "Cabbage", "Green Head", ProduceCategory.VEGETABLES, PricingUnit.LB, "🥬", listOf("green cabbage")),
        ProduceItem("4554", "Cabbage", "Red / Purple", ProduceCategory.VEGETABLES, PricingUnit.LB, "🟣", listOf("red cabbage", "purple cabbage")),
        ProduceItem("4552", "Cabbage", "Napa / Chinese", ProduceCategory.VEGETABLES, PricingUnit.LB, "🥬", listOf("napa cabbage")),
        ProduceItem("4070", "Celery", "Bunch / Stalk", ProduceCategory.VEGETABLES, PricingUnit.BUNCH, "🥬", listOf("celery bunch")),
        ProduceItem("4062", "Cucumber", "Slicing / Regular", ProduceCategory.VEGETABLES, PricingUnit.EACH, "🥒", listOf("cucumbers", "garden cucumber"), isPopular = true),
        ProduceItem("4593", "Cucumber", "English / Seedless Long", ProduceCategory.VEGETABLES, PricingUnit.EACH, "🥒", listOf("hothouse cucumber", "seedless cucumber")),
        ProduceItem("4596", "Cucumber", "Persian / Mini", ProduceCategory.VEGETABLES, PricingUnit.LB, "🥒", listOf("persian cucumbers")),
        ProduceItem("4067", "Zucchini", "Green Squash", ProduceCategory.VEGETABLES, PricingUnit.LB, "🥒", listOf("courgette", "green squash")),
        ProduceItem("4782", "Yellow Squash", "Straightneck / Crookneck", ProduceCategory.VEGETABLES, PricingUnit.LB, "🟡", listOf("summer squash")),
        ProduceItem("4759", "Butternut Squash", "Whole", ProduceCategory.VEGETABLES, PricingUnit.LB, "🎃", listOf("butternut")),
        ProduceItem("4750", "Acorn Squash", "Green", ProduceCategory.VEGETABLES, PricingUnit.LB, "🎃", listOf("acorn")),
        ProduceItem("4776", "Spaghetti Squash", "Yellow", ProduceCategory.VEGETABLES, PricingUnit.LB, "🎃", listOf("spaghetti squash")),
        ProduceItem("4088", "Bell Pepper", "Red Sweet", ProduceCategory.VEGETABLES, PricingUnit.EACH, "🫑", listOf("red pepper", "sweet pepper"), isPopular = true),
        ProduceItem("4065", "Bell Pepper", "Green", ProduceCategory.VEGETABLES, PricingUnit.EACH, "🫑", listOf("green pepper")),
        ProduceItem("4689", "Bell Pepper", "Yellow", ProduceCategory.VEGETABLES, PricingUnit.EACH, "🫑", listOf("yellow pepper")),
        ProduceItem("3121", "Bell Pepper", "Orange", ProduceCategory.VEGETABLES, PricingUnit.EACH, "🫑", listOf("orange pepper")),
        ProduceItem("4693", "Jalapeño Pepper", "Green Chili", ProduceCategory.VEGETABLES, PricingUnit.LB, "🌶️", listOf("jalapeno", "jalapenos")),
        ProduceItem("4709", "Serrano Pepper", "Hot Green Chili", ProduceCategory.VEGETABLES, PricingUnit.LB, "🌶️", listOf("serrano")),
        ProduceItem("4705", "Poblano Pepper", "Pasilla / Ancho Fresh", ProduceCategory.VEGETABLES, PricingUnit.LB, "🌶️", listOf("poblano", "pasilla")),
        ProduceItem("3125", "Habanero Pepper", "Orange Hot Chili", ProduceCategory.VEGETABLES, PricingUnit.LB, "🌶️", listOf("habanero")),
        ProduceItem("4080", "Asparagus", "Green Spears", ProduceCategory.VEGETABLES, PricingUnit.LB, "🥬", listOf("asparagus bunch")),
        ProduceItem("4066", "Green Beans", "Snap / String Beans", ProduceCategory.VEGETABLES, PricingUnit.LB, "🫛", listOf("string beans", "french beans")),
        ProduceItem("4675", "Sugar Snap Peas", "Bulk", ProduceCategory.VEGETABLES, PricingUnit.LB, "🫛", listOf("snap peas", "snow peas")),
        ProduceItem("4078", "Sweet Corn", "Yellow / Bi-Color Ear", ProduceCategory.VEGETABLES, PricingUnit.EACH, "🌽", listOf("corn on the cob", "corn")),
        ProduceItem("4081", "Eggplant", "Regular Purple Globe", ProduceCategory.VEGETABLES, PricingUnit.EACH, "🍆", listOf("aubergine")),
        ProduceItem("4085", "Mushrooms", "White Button (Bulk)", ProduceCategory.VEGETABLES, PricingUnit.LB, "🍄", listOf("white mushroom")),
        ProduceItem("4648", "Mushrooms", "Cremini / Baby Bella", ProduceCategory.VEGETABLES, PricingUnit.LB, "🍄", listOf("baby bella", "brown mushroom")),
        ProduceItem("4650", "Mushrooms", "Portabella Caps", ProduceCategory.VEGETABLES, PricingUnit.LB, "🍄", listOf("portobello")),
        ProduceItem("4084", "Artichoke", "Green Globe (Large)", ProduceCategory.VEGETABLES, PricingUnit.EACH, "🥬", listOf("artichokes")),
        ProduceItem("4655", "Okra", "Green Fresh", ProduceCategory.VEGETABLES, PricingUnit.LB, "🫛", listOf("fresh okra")),

        // === HERBS & LEAFY GREENS ===
        ProduceItem("4061", "Lettuce", "Iceberg Head", ProduceCategory.HERBS_GREENS, PricingUnit.EACH, "🥬", listOf("iceberg lettuce")),
        ProduceItem("4640", "Lettuce", "Romaine Head", ProduceCategory.HERBS_GREENS, PricingUnit.EACH, "🥬", listOf("romaine")),
        ProduceItem("4076", "Lettuce", "Green Leaf", ProduceCategory.HERBS_GREENS, PricingUnit.EACH, "🥬", listOf("green leaf lettuce")),
        ProduceItem("4075", "Lettuce", "Red Leaf", ProduceCategory.HERBS_GREENS, PricingUnit.EACH, "🥬", listOf("red leaf lettuce")),
        ProduceItem("4632", "Lettuce", "Butter / Boston Bibb", ProduceCategory.HERBS_GREENS, PricingUnit.EACH, "🥬", listOf("butter lettuce", "bibb")),
        ProduceItem("4090", "Spinach", "Bunch / Loose Leaf", ProduceCategory.HERBS_GREENS, PricingUnit.BUNCH, "🥬", listOf("fresh spinach")),
        ProduceItem("4627", "Kale", "Curly Green Bunch", ProduceCategory.HERBS_GREENS, PricingUnit.BUNCH, "🥬", listOf("green kale")),
        ProduceItem("3095", "Kale", "Lacinato / Tuscan Dinosaur", ProduceCategory.HERBS_GREENS, PricingUnit.BUNCH, "🥬", listOf("dino kale", "tuscan kale")),
        ProduceItem("4545", "Bok Choy", "Shanghai / Baby", ProduceCategory.HERBS_GREENS, PricingUnit.LB, "🥬", listOf("pak choi")),
        ProduceItem("4586", "Swiss Chard", "Rainbow / Green", ProduceCategory.HERBS_GREENS, PricingUnit.BUNCH, "🥬", listOf("chard")),
        ProduceItem("4614", "Collard Greens", "Fresh Bunch", ProduceCategory.HERBS_GREENS, PricingUnit.BUNCH, "🥬", listOf("collards")),
        ProduceItem("4889", "Cilantro", "Fresh Coriander Bunch", ProduceCategory.HERBS_GREENS, PricingUnit.BUNCH, "🌿", listOf("coriander"), isPopular = true),
        ProduceItem("4901", "Parsley", "Italian Flat-Leaf", ProduceCategory.HERBS_GREENS, PricingUnit.BUNCH, "🌿", listOf("italian parsley", "flat parsley")),
        ProduceItem("4899", "Parsley", "Curly Leaf", ProduceCategory.HERBS_GREENS, PricingUnit.BUNCH, "🌿", listOf("curly parsley")),
        ProduceItem("4885", "Basil", "Sweet Fresh Bunch", ProduceCategory.HERBS_GREENS, PricingUnit.BUNCH, "🌿", listOf("sweet basil")),
        ProduceItem("4896", "Mint", "Fresh Spearmint Bunch", ProduceCategory.HERBS_GREENS, PricingUnit.BUNCH, "🌿", listOf("fresh mint")),
        ProduceItem("4891", "Dill", "Fresh Dill Weed", ProduceCategory.HERBS_GREENS, PricingUnit.BUNCH, "🌿", listOf("dill weed")),
        ProduceItem("4068", "Green Onions", "Scallions Bunch", ProduceCategory.HERBS_GREENS, PricingUnit.BUNCH, "🧅", listOf("scallions", "spring onion"), isPopular = true),

        // === ROOTS, POTATOES & ALLIUMS ===
        ProduceItem("4093", "Onion", "Yellow Cooking", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.LB, "🧅", listOf("yellow onion", "brown onion"), isPopular = true),
        ProduceItem("4082", "Onion", "Red / Purple", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.LB, "🧅", listOf("red onion"), isPopular = true),
        ProduceItem("4663", "Onion", "White", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.LB, "🧅", listOf("white onion")),
        ProduceItem("4166", "Onion", "Sweet / Vidalia", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.LB, "🧅", listOf("vidalia", "sweet onion")),
        ProduceItem("4662", "Shallots", "Bulk", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.LB, "🧅", listOf("shallot")),
        ProduceItem("4629", "Leeks", "Fresh Bunch", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.BUNCH, "🧅", listOf("leek")),
        ProduceItem("4608", "Garlic", "Fresh White Bulb", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.EACH, "🧄", listOf("garlic bulb", "garlic head"), isPopular = true),
        ProduceItem("4612", "Ginger Root", "Fresh Yellow", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.LB, "🫚", listOf("ginger")),
        ProduceItem("4072", "Potato", "Russet Baking", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.LB, "🥔", listOf("russet potato", "idaho potato"), isPopular = true),
        ProduceItem("4073", "Potato", "Red Skin", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.LB, "🥔", listOf("red potato")),
        ProduceItem("4727", "Potato", "Yukon Gold / Yellow", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.LB, "🥔", listOf("yukon gold", "yellow potato")),
        ProduceItem("4074", "Sweet Potato", "Garnet / Red Yam", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.LB, "🍠", listOf("yam", "red yam", "sweet potatoes")),
        ProduceItem("4091", "Sweet Potato", "White / Jewel", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.LB, "🍠", listOf("jewel yam")),
        ProduceItem("4562", "Carrots", "Loose / Bulk", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.LB, "🥕", listOf("carrot", "bulk carrots")),
        ProduceItem("4094", "Carrots", "Bunch with Tops", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.BUNCH, "🥕", listOf("bunched carrots")),
        ProduceItem("4539", "Beets", "Red Bunch", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.BUNCH, "🟣", listOf("beetroot", "red beets")),
        ProduceItem("4089", "Radishes", "Red Bunch", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.BUNCH, "🔴", listOf("radish")),
        ProduceItem("4626", "Jicama", "Whole Root", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.LB, "🥔", listOf("mexican turnip")),
        ProduceItem("4811", "Turnip", "Purple Top", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.LB, "🟣", listOf("turnips")),
        ProduceItem("4672", "Parsnip", "Loose Root", ProduceCategory.ROOTS_ALLIUMS, PricingUnit.LB, "🥕", listOf("parsnips"))
    )

    private val byPlu: Map<String, ProduceItem> = items.associateBy { it.plu }

    val popularStaples: List<ProduceItem> = items.filter { it.isPopular }.take(8)

    fun findByPlu(plu4: String): ProduceItem? = byPlu[plu4]

    fun matchScannedOrPastedCode(rawInput: String): Pair<ProduceItem, Boolean>? {
        val candidate = UpcBarcodeEngine.extractPluCandidate(rawInput) ?: return null
        val matched = byPlu[candidate.basePlu4] ?: return null
        return matched to candidate.isOrganic
    }

    fun search(query: String, category: ProduceCategory): List<ProduceItem> {
        val base = if (category == ProduceCategory.ALL) {
            items
        } else {
            items.filter { it.category == category }
        }
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return base

        val normalizedQuery = trimmed.lowercase()
        val digitsOnly = trimmed.filter { it.isDigit() }
        val extracted = UpcBarcodeEngine.extractPluCandidate(trimmed)

        return base.filter { item ->
            if (extracted != null && item.plu == extracted.basePlu4) return@filter true
            if (item.name.lowercase().contains(normalizedQuery)) return@filter true
            if (item.variety.lowercase().contains(normalizedQuery)) return@filter true
            if (item.aliases.any { it.lowercase().contains(normalizedQuery) }) return@filter true
            if (digitsOnly.isNotEmpty()) {
                if (item.conventionalPlu.contains(digitsOnly)) return@filter true
                if (item.organicPlu.contains(digitsOnly)) return@filter true
                if (item.conventionalUpcA.contains(digitsOnly)) return@filter true
                if (item.organicUpcA.contains(digitsOnly)) return@filter true
            }
            false
        }
    }
}
