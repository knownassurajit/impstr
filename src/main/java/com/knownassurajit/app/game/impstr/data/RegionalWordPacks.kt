package com.knownassurajit.app.game.impstr.data

/**
 * Bundled, offline regional word packs.
 *
 * Country is an ISO 3166-1 alpha-2 code from coarse location or device locale.
 * Packs stay family-friendly and biased toward words people at that place
 * actually talk about.
 */
object RegionalWordPacks {
    internal val allPacksForValidation: List<RegionPack>
        get() = packList

    fun overlayFor(countryCode: String?): WordOverlay {
        val code = countryCode?.uppercase()?.take(2).orEmpty()
        if (code.isBlank()) return WordOverlay.Empty
        val pack = packs[code] ?: groupedPack(code) ?: return WordOverlay.Empty
        return pack.toOverlay(code)
    }

    fun labelFor(countryCode: String?): String? {
        val code = countryCode?.uppercase()?.take(2).orEmpty()
        if (code.isBlank()) return null
        return packs[code]?.label ?: groupedPack(code)?.label
    }

    private fun groupedPack(code: String): RegionPack? =
        when (code) {
            "IE" -> packs["GB"]
            "NZ" -> packs["AU"]
            "AT", "CH" -> packs["DE"]
            "BE" -> packs["FR"]
            "SA", "QA", "KW", "BH", "OM" -> packs["AE"]
            "GH", "KE" -> packs["NG"]
            "MY" -> packs["SG"]
            "CL", "PE" -> packs["AR"]
            else -> null
        }

    private val packList: List<RegionPack> =
        listOf(
            RegionPack(
                codes = setOf("IN"),
                label = "India",
                suggested = listOf("Around You", "Food & Drinks", "Sports & Activities", "Movies & TV Shows"),
                localWords =
                    listOf(
                        "Biryani", "Samosa", "Dosa", "Idli", "Vada Pav", "Pani Puri", "Chai",
                        "Lassi", "Gulab Jamun", "Jalebi", "Butter Chicken", "Naan", "Paratha",
                        "Masala Dosa", "Pav Bhaji", "Kulfi", "Filter Coffee", "Thali", "Sambar",
                        "Mango", "Cricket", "IPL", "Auto Rickshaw", "Diwali", "Holi", "Rangoli",
                        "Taj Mahal", "Mumbai", "Delhi", "Bengaluru", "Kolkata", "Chennai",
                        "Hyderabad", "Goa", "Jaipur", "Bollywood", "Virat Kohli", "MS Dhoni",
                        "Peacock", "Lotus", "Kurta", "Sari", "Local Train", "Monsoon", "Rasgulla",
                        "Kaju Katli", "Chole Bhature", "Dhokla", "Poha", "Bhel Puri",
                    ),
                extras =
                    mapOf(
                        "Food & Drinks" to listOf("Biryani", "Samosa", "Dosa", "Chai", "Gulab Jamun", "Naan", "Pani Puri", "Butter Chicken"),
                        "Sports & Activities" to listOf("Cricket", "Kabaddi", "Badminton", "Field Hockey"),
                        "World Cities" to listOf("Mumbai", "Delhi", "Bengaluru", "Kolkata", "Chennai", "Jaipur"),
                        "Places & Landmarks" to listOf("Taj Mahal", "Marine Drive", "India Gate", "Hawa Mahal"),
                    ),
            ),
            RegionPack(
                codes = setOf("PK"),
                label = "Pakistan",
                suggested = listOf("Around You", "Food & Drinks", "Sports & Activities"),
                localWords =
                    listOf(
                        "Biryani", "Nihari", "Chapli Kebab", "Chai", "Lassi", "Jalebi",
                        "Cricket", "Lahore", "Karachi", "Islamabad", "Hunza", "Truck Art",
                        "Shalwar Kameez", "Eid", "Hockey", "Mango", "Halwa Puri", "Sajji",
                        "Badshahi Mosque", "K2",
                    ),
                extras =
                    mapOf(
                        "Food & Drinks" to listOf("Nihari", "Chapli Kebab", "Halwa Puri", "Biryani"),
                        "Sports & Activities" to listOf("Cricket", "Field Hockey", "Squash"),
                    ),
            ),
            RegionPack(
                codes = setOf("BD"),
                label = "Bangladesh",
                suggested = listOf("Around You", "Food & Drinks", "Sports & Activities"),
                localWords =
                    listOf(
                        "Hilsa", "Biryani", "Rasgulla", "Chai", "Rickshaw", "Dhaka",
                        "Sundarbans", "Cricket", "Eid", "Monsoon", "Tea Garden", "Fuchka",
                        "Kacchi Biryani", "Pitha", "Cox's Bazar", "Padma River",
                    ),
            ),
            RegionPack(
                codes = setOf("US"),
                label = "United States",
                suggested = listOf("Around You", "Sports & Activities", "Movies & TV Shows", "Food & Drinks"),
                localWords =
                    listOf(
                        "Burger", "Hot Dog", "BBQ", "Apple Pie", "Donut", "Buffalo Wings",
                        "Baseball", "Super Bowl", "Basketball", "Hollywood", "Broadway",
                        "Thanksgiving", "Fourth of July", "Yellow Bus", "Diner", "New York",
                        "Los Angeles", "Chicago", "Miami", "Las Vegas", "Grand Canyon",
                        "Statue of Liberty", "Cheerleading", "Prom", "Pickup Truck",
                        "Tailgate", "Drive-Thru", "Root Beer Float", "Mac and Cheese", "Road Trip",
                    ),
                extras =
                    mapOf(
                        "Sports & Activities" to listOf("Baseball", "American Football", "Basketball", "Ice Hockey"),
                        "Food & Drinks" to listOf("Burger", "BBQ", "Apple Pie", "Hot Dog", "Clam Chowder", "S'mores"),
                        "Places & Landmarks" to listOf("Grand Canyon", "Times Square", "Golden Gate Bridge", "Yellowstone"),
                    ),
            ),
            RegionPack(
                codes = setOf("GB"),
                label = "United Kingdom",
                suggested = listOf("Around You", "Food & Drinks", "Sports & Activities"),
                localWords =
                    listOf(
                        "Tea", "Fish and Chips", "Full English", "Scone", "Biscuit",
                        "Football", "Premier League", "Cricket", "Wimbledon", "London",
                        "Edinburgh", "Double Decker", "Red Phone Box", "Big Ben",
                        "Sunday Roast", "Pub", "Queue", "Umbrella", "Rain",
                        "Yorkshire Pudding", "Cornish Pasty", "Tube", "Tower Bridge", "Stonehenge",
                    ),
                extras =
                    mapOf(
                        "Food & Drinks" to listOf("Fish and Chips", "Sunday Roast", "Scone", "Crumpet"),
                        "Places & Landmarks" to listOf("Big Ben", "Tower Bridge", "Stonehenge", "Buckingham Palace"),
                    ),
            ),
            RegionPack(
                codes = setOf("CA"),
                label = "Canada",
                suggested = listOf("Around You", "Food & Drinks", "Sports & Activities", "Nature & Landscapes"),
                localWords =
                    listOf(
                        "Maple Syrup", "Poutine", "Hockey", "Tim Hortons", "Moose",
                        "Beaver", "Toronto", "Vancouver", "Montreal", "Niagara Falls",
                        "Canoe", "Snow", "Ice Hockey", "Banff", "Nanaimo Bar",
                        "Butter Tart", "Curling", "CN Tower",
                    ),
                extras =
                    mapOf(
                        "Food & Drinks" to listOf("Poutine", "Maple Syrup", "Butter Tart"),
                        "Places & Landmarks" to listOf("Niagara Falls", "CN Tower", "Banff"),
                    ),
            ),
            RegionPack(
                codes = setOf("AU"),
                label = "Australia",
                suggested = listOf("Around You", "Animals", "Sports & Activities", "Food & Drinks"),
                localWords =
                    listOf(
                        "Kangaroo", "Koala", "Vegemite", "Barbecue", "Surfboard",
                        "Sydney", "Melbourne", "Great Barrier Reef", "Boomerang",
                        "Cricket", "AFL", "Ute", "Tim Tam", "Lamington",
                        "Flat White", "Meat Pie", "Bondi Beach", "Platypus", "Wombat",
                    ),
                extras =
                    mapOf(
                        "Food & Drinks" to listOf("Vegemite", "Tim Tam", "Lamington", "Meat Pie"),
                        "Places & Landmarks" to listOf("Opera House", "Great Barrier Reef", "Bondi Beach"),
                    ),
            ),
            RegionPack(
                codes = setOf("JP"),
                label = "Japan",
                suggested = listOf("Around You", "Food & Drinks", "Movies & TV Shows", "Technology & Gadgets"),
                localWords =
                    listOf(
                        "Sushi", "Ramen", "Onigiri", "Matcha", "Tempura", "Tokyo",
                        "Kyoto", "Mount Fuji", "Shinkansen", "Cherry Blossom",
                        "Anime", "Karaoke", "Nintendo", "Bullet Train", "Torii",
                        "Origami", "Kimono", "Onsen", "Takoyaki", "Bento",
                        "Vending Machine", "Shibuya", "Ghibli", "Mochi",
                    ),
                extras =
                    mapOf(
                        "Food & Drinks" to listOf("Sushi", "Ramen", "Takoyaki", "Matcha", "Mochi"),
                        "Places & Landmarks" to listOf("Mount Fuji", "Tokyo Tower", "Shibuya Crossing"),
                    ),
            ),
            RegionPack(
                codes = setOf("KR"),
                label = "South Korea",
                suggested = listOf("Around You", "Food & Drinks", "Movies & TV Shows"),
                localWords =
                    listOf(
                        "Kimchi", "K-Pop", "Seoul", "Bibimbap", "Korean BBQ",
                        "Hanbok", "BTS", "Gyeongbokgung", "Subway", "Ramyeon",
                        "Tteokbokki", "PC Bang", "K-Drama", "Bingsu", "Bulgogi",
                        "Karaoke", "Jeju Island", "Namsan Tower",
                    ),
            ),
            RegionPack(
                codes = setOf("BR"),
                label = "Brazil",
                suggested = listOf("Around You", "Sports & Activities", "Food & Drinks"),
                localWords =
                    listOf(
                        "Football", "Carnival", "Samba", "Rio", "Amazon", "Copacabana",
                        "Feijoada", "Açaí", "Christ the Redeemer", "Pelé", "Beach",
                        "Caipirinha", "Churrasco", "Brigadeiro", "Pão de Queijo", "Iguazu Falls",
                    ),
            ),
            RegionPack(
                codes = setOf("MX"),
                label = "Mexico",
                suggested = listOf("Around You", "Food & Drinks", "Sports & Activities"),
                localWords =
                    listOf(
                        "Tacos", "Guacamole", "Mariachi", "Piñata", "Mexico City",
                        "Chichen Itza", "Football", "Churros", "Salsa", "Sombrero",
                        "Day of the Dead", "Tamales", "Quesadilla", "Elote", "Cenote",
                        "Lucha Libre", "Horchata",
                    ),
            ),
            RegionPack(
                codes = setOf("DE"),
                label = "Germany",
                suggested = listOf("Around You", "Food & Drinks", "Sports & Activities"),
                localWords =
                    listOf(
                        "Football", "Berlin", "Oktoberfest", "Pretzel", "Bratwurst",
                        "Autobahn", "Castle", "Black Forest", "Christmas Market",
                        "Beethoven", "Neuschwanstein", "Currywurst", "Schnitzel",
                        "Brandenburg Gate", "Munich", "Apfelstrudel",
                    ),
            ),
            RegionPack(
                codes = setOf("FR"),
                label = "France",
                suggested = listOf("Around You", "Food & Drinks", "World Cities"),
                localWords =
                    listOf(
                        "Baguette", "Croissant", "Eiffel Tower", "Paris", "Cheese",
                        "Louvre", "Tour de France", "Macaron", "Perfume", "Cannes",
                        "Provence", "Crepe", "Ratatouille", "Mont Saint-Michel", "Cafe",
                    ),
            ),
            RegionPack(
                codes = setOf("ES"),
                label = "Spain",
                suggested = listOf("Around You", "Food & Drinks", "Sports & Activities"),
                localWords =
                    listOf(
                        "Paella", "Tapas", "Flamenco", "Madrid", "Barcelona",
                        "Football", "Siesta", "Churros", "Gaudi", "Ibiza",
                        "Sagrada Familia", "Gazpacho", "Tortilla", "Seville",
                    ),
            ),
            RegionPack(
                codes = setOf("IT"),
                label = "Italy",
                suggested = listOf("Around You", "Food & Drinks", "World Cities"),
                localWords =
                    listOf(
                        "Pizza", "Pasta", "Rome", "Venice", "Gelato", "Colosseum",
                        "Ferrari", "Espresso", "Gondola", "Leaning Tower", "Opera",
                        "Tiramisu", "Vespa", "Amalfi Coast", "Florence",
                    ),
            ),
            RegionPack(
                codes = setOf("AE"),
                label = "Gulf",
                suggested = listOf("Around You", "World Cities", "Food & Drinks"),
                localWords =
                    listOf(
                        "Dubai", "Burj Khalifa", "Dates", "Desert", "Falcon",
                        "Mosque", "Souk", "Camel", "Arabic Coffee", "Dubai Mall",
                        "Fountain", "Dhow", "Shawarma", "Palm Jumeirah", "Dune Bashing",
                    ),
            ),
            RegionPack(
                codes = setOf("NG"),
                label = "Nigeria",
                suggested = listOf("Around You", "Food & Drinks", "Movies & TV Shows"),
                localWords =
                    listOf(
                        "Jollof Rice", "Lagos", "Afrobeats", "Football", "Nollywood",
                        "Ankara", "Suya", "Abuja", "Talking Drum", "Puff Puff",
                        "Plantain", "Danfo",
                    ),
            ),
            RegionPack(
                codes = setOf("PH"),
                label = "Philippines",
                suggested = listOf("Around You", "Food & Drinks"),
                localWords =
                    listOf(
                        "Adobo", "Jeepney", "Manila", "Halo-Halo", "Basketball",
                        "Karaoke", "Mango", "Tricycle", "Fiesta", "Lumpia",
                        "Sinigang", "Boracay", "Palawan",
                    ),
            ),
            RegionPack(
                codes = setOf("ID"),
                label = "Indonesia",
                suggested = listOf("Around You", "Food & Drinks", "Nature & Landscapes"),
                localWords =
                    listOf(
                        "Nasi Goreng", "Bali", "Jakarta", "Komodo", "Batik",
                        "Satay", "Volcano", "Tempeh", "Becak", "Rendang",
                        "Borobudur", "Gamelan",
                    ),
            ),
            RegionPack(
                codes = setOf("TR"),
                label = "Turkey",
                suggested = listOf("Around You", "Food & Drinks", "World Cities"),
                localWords =
                    listOf(
                        "Istanbul", "Kebab", "Baklava", "Turkish Tea", "Grand Bazaar",
                        "Hot Air Balloon", "Simit", "Bosphorus", "Lokum", "Cappadocia",
                        "Turkish Coffee", "Lahmacun",
                    ),
            ),
            RegionPack(
                codes = setOf("SG"),
                label = "Singapore",
                suggested = listOf("Around You", "Food & Drinks", "World Cities"),
                localWords =
                    listOf(
                        "Chili Crab", "Laksa", "Hawker Centre", "Marina Bay",
                        "Merlion", "MRT", "Chicken Rice", "Orchid", "Kaya Toast",
                        "Gardens by the Bay", "Sentosa", "Satay",
                    ),
            ),
            RegionPack(
                codes = setOf("ZA"),
                label = "South Africa",
                suggested = listOf("Around You", "Animals", "Sports & Activities"),
                localWords =
                    listOf(
                        "Safari", "Braai", "Rugby", "Cape Town", "Lion",
                        "Table Mountain", "Biltong", "Springbok", "Kruger",
                        "Penguin", "Bunny Chow", "Garden Route",
                    ),
            ),
            RegionPack(
                codes = setOf("EG"),
                label = "Egypt",
                suggested = listOf("Around You", "World Cities", "Nature & Landscapes"),
                localWords =
                    listOf(
                        "Pyramid", "Sphinx", "Cairo", "Nile", "Pharaoh",
                        "Camel", "Desert", "Felucca", "Koshari", "Luxor",
                        "Falafel", "Red Sea",
                    ),
            ),
            RegionPack(
                codes = setOf("NL"),
                label = "Netherlands",
                suggested = listOf("Around You", "Food & Drinks", "World Cities"),
                localWords =
                    listOf(
                        "Windmill", "Tulip", "Bicycle", "Amsterdam", "Cheese",
                        "Canal", "Stroopwafel", "Clogs", "Bitterballen", "Rotterdam",
                        "Utrecht", "Rijksmuseum",
                    ),
            ),
            RegionPack(
                codes = setOf("SE"),
                label = "Sweden",
                suggested = listOf("Around You", "Food & Drinks", "Nature & Landscapes"),
                localWords =
                    listOf(
                        "Meatballs", "IKEA", "Northern Lights", "Fika",
                        "Stockholm", "Moose", "Cinnamon Bun", "Archipelago", "Sauna",
                        "Gothenburg", "Reindeer", "Nobel Prize",
                    ),
            ),
            RegionPack(
                codes = setOf("PL"),
                label = "Poland",
                suggested = listOf("Around You", "Food & Drinks"),
                localWords =
                    listOf(
                        "Pierogi", "Warsaw", "Krakow", "Castle", "Forest",
                        "Dumpling", "Vistula", "Paczki", "Baltic Sea", "Gdansk",
                        "Borscht", "Tatra Mountains",
                    ),
            ),
            RegionPack(
                codes = setOf("TH"),
                label = "Thailand",
                suggested = listOf("Around You", "Food & Drinks", "Places & Landmarks"),
                localWords =
                    listOf(
                        "Pad Thai", "Bangkok", "Tuk Tuk", "Mango Sticky Rice",
                        "Tom Yum", "Floating Market", "Phuket", "Elephant",
                        "Thai Iced Tea", "Chiang Mai", "Night Market", "Orchid",
                    ),
            ),
            RegionPack(
                codes = setOf("VN"),
                label = "Vietnam",
                suggested = listOf("Around You", "Food & Drinks", "Places & Landmarks"),
                localWords =
                    listOf(
                        "Pho", "Banh Mi", "Hanoi", "Ha Long Bay", "Egg Coffee",
                        "Motorbike", "Lantern", "Spring Rolls", "Ho Chi Minh City",
                        "Mekong Delta", "Hoi An", "Lotus",
                    ),
            ),
            RegionPack(
                codes = setOf("AR"),
                label = "Argentina",
                suggested = listOf("Around You", "Sports & Activities", "Food & Drinks"),
                localWords =
                    listOf(
                        "Tango", "Asado", "Empanada", "Mate", "Buenos Aires",
                        "Lionel Messi", "Patagonia", "Dulce de Leche", "Football",
                        "Iguazu Falls", "Andes", "Choripan",
                    ),
            ),
            RegionPack(
                codes = setOf("CO"),
                label = "Colombia",
                suggested = listOf("Around You", "Food & Drinks", "Nature & Landscapes"),
                localWords =
                    listOf(
                        "Coffee", "Arepa", "Bogota", "Medellin", "Cartagena",
                        "Salsa", "Emerald", "Empanada", "Andes", "Carnival",
                        "Toucan", "Ajiaco",
                    ),
            ),
        )

    private val packs: Map<String, RegionPack> =
        packList.flatMap { pack -> pack.codes.map { it to pack } }.toMap()
}

data class RegionPack(
    val codes: Set<String>,
    val label: String,
    val suggested: List<String>,
    val localWords: List<String>,
    val extras: Map<String, List<String>> = emptyMap(),
) {
    fun toOverlay(countryCode: String): WordOverlay =
        WordOverlay(
            version = 1,
            regionCode = countryCode,
            regionLabel = label,
            suggestedCategories = suggested,
            extraCategories = mapOf(CatalogSnapshot.LOCAL_CATEGORY to localWords),
            extraWordsByCategory = extras,
            bonusEasyWords = localWords,
        )
}
