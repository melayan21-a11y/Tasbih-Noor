package com.example.data.model

import java.util.Calendar

enum class NameCategory(val label: String) {
    MERCY_LOVE("Mercy & Love"),
    MAJESTY_POWER("Majesty & Sovereignty"),
    WISDOM_LIGHT("Wisdom & Light"),
    PROVISION_CARE("Provision & Care"),
    FORGIVENESS_PEACE("Forgiveness & Peace"),
    PROTECTION_WITNESS("Protection & Witness")
}

data class AllahName(
    val number: Int,
    val arabic: String,
    val transliteration: String,
    val meaning: String,
    val dailyPractice: String,
    val category: NameCategory = NameCategory.MERCY_LOVE,
    val rootHint: String = "",
    val quranReference: String = "",
    val shortLesson: String = "",
    val dhikrArabic: String = "يَا $arabic",
    val dhikrTranslit: String = "Ya ${
        transliteration
            .removePrefix("Al-")
            .removePrefix("Ar-")
            .removePrefix("As-")
            .removePrefix("Ash-")
            .removePrefix("Az-")
            .removePrefix("Adh-")
            .removePrefix("Ad-")
            .removePrefix("An-")
            .removePrefix("At-")
    }",
    val suggestedCount: Int = 33
) {
    val propheticOrQuranicDua: NameDua
        get() = AsmaUlHusnaDuas.duaForName(this)

    fun toDhikrItem(): DhikrItem {
        val cleanName = transliteration
        val callTranslit = "Ya ${cleanName.replaceFirstChar { it.uppercase() }}"
        return DhikrItem(
            id = 9000L + number,
            arabicText = "يَا $arabic",
            transliteration = callTranslit,
            englishTranslation = "O $meaning",
            category = "99 Names",
            defaultTarget = suggestedCount,
            virtues = dailyPractice,
            reference = "Al-Asma-ul-Husna ($number/99)",
            isCustom = false,
            orderIndex = 900 + number
        )
    }

    fun duaToDhikrItem(dua: NameDua = propheticOrQuranicDua): DhikrItem {
        return DhikrItem(
            id = 9100L + number,
            arabicText = dua.arabic,
            transliteration = dua.transliteration,
            englishTranslation = dua.meaning,
            category = "99 Names Du'a",
            defaultTarget = dua.suggestedCount.coerceAtLeast(1),
            virtues = "Supplication invoking $transliteration ($meaning) — $dailyPractice",
            reference = dua.source,
            isCustom = false,
            orderIndex = 1000 + number
        )
    }
}

object AsmaUlHusnaRepository {

    val allNames: List<AllahName> = listOf(
        AllahName(
            1, "الرَّحْمَنُ", "Ar-Rahman", "The Entirely Merciful",
            "Show gentle mercy to someone around you without expecting anything back.",
            NameCategory.MERCY_LOVE,
            "Root: ر ح م (R-Ḥ-M) — intense, womb-like tenderness that precedes all creation.",
            "Surah Al-Fatihah 1:1 • Surah Al-A'raf 7:156",
            "Ar-Rahman describes Allah's vast, overflowing mercy that embraces every creature in existence right now. Just as the sun warms everyone alike, His sustaining compassion arrives before we even think to ask."
        ),
        AllahName(
            2, "الرَّحِيمُ", "Ar-Rahim", "The Especially Merciful",
            "Pause in gratitude for a specific hidden mercy Allah placed in your week.",
            NameCategory.MERCY_LOVE,
            "Root: ر ح م (R-Ḥ-M) — enduring, relational mercy directed especially toward believers.",
            "Surah Al-Ahzab 33:43 • Surah Al-Fatihah 1:3",
            "While Ar-Rahman is the ocean of mercy encompassing all worlds, Ar-Rahim is the steady, intimate mercy that guides, forgives, and rewards sincere hearts across this life and the next."
        ),
        AllahName(
            3, "الْمَلِكُ", "Al-Malik", "The Sovereign King",
            "Hand over a worry you cannot control to the True Owner of all affairs.",
            NameCategory.MAJESTY_POWER,
            "Root: م ل ك (M-L-K) — absolute dominion, authority, and rightful ownership.",
            "Surah Al-Hashr 59:23 • Surah Al-Mu'minun 23:116",
            "Al-Malik rules without advisors, fatigue, or fear of losing His throne. Remembering His sovereignty frees your heart from chasing human approval or panicking over shifting circumstances."
        ),
        AllahName(
            4, "الْقُدُّوسُ", "Al-Quddus", "The Purest & Sacred",
            "Purify your intention before your next task with a quiet Bismillah.",
            NameCategory.FORGIVENESS_PEACE,
            "Root: ق د س (Q-D-S) — utter purity free from every flaw, limitation, or blemish.",
            "Surah Al-Hashr 59:23 • Surah Al-Jumu'ah 62:1",
            "Al-Quddus is exalted beyond every human weakness, jealousy, or imperfection. Turning to the Most Sacred invites our inner character, speech, and intentions to become cleaner and calmer."
        ),
        AllahName(
            5, "السَّلَامُ", "As-Salam", "The Source of Peace",
            "Spread salam and calm into a tense moment or conversation today.",
            NameCategory.FORGIVENESS_PEACE,
            "Root: س ل م (S-L-M) — wholeness, soundness, and freedom from harm or discord.",
            "Surah Al-Hashr 59:23",
            "Peace does not originate in distraction or wealth; it flows directly from As-Salam. After every prayer, the Prophet (pbuh) turned first to this Name because tranquility is only found through Him."
        ),
        AllahName(
            6, "الْمُؤْمِنُ", "Al-Mu'min", "The Granter of Security",
            "Be a safe, trustworthy refuge for family and friends today.",
            NameCategory.PROTECTION_WITNESS,
            "Root: أ م ن (A-M-N) — faithfulness, safety, and the quieting of fear.",
            "Surah Al-Hashr 59:23",
            "Al-Mu'min both affirms His messengers and shields anxious hearts with inner certainty. To know Him by this Name is to walk gently so others feel safe in your presence too."
        ),
        AllahName(
            7, "الْمُهَيْمِنُ", "Al-Muhaymin", "The Overarching Guardian",
            "Remember Allah sees and protects every sincere effort even unseen.",
            NameCategory.PROTECTION_WITNESS,
            "Root: هـ ي م ن (H-Y-M-N) — watchful guardianship that oversees and preserves.",
            "Surah Al-Hashr 59:23",
            "Like a vigilant guardian spreading protective wings, Al-Muhaymin watches over every detail of your life, records unseen patience, and shields you from trials you never even noticed."
        ),
        AllahName(
            8, "الْعَزِيزُ", "Al-Aziz", "The Almighty",
            "Stand firm in dignity and integrity, relying on Allah's strength.",
            NameCategory.MAJESTY_POWER,
            "Root: ع ز ز ('-Z-Z) — invincible honor, rarity, and unassailable might.",
            "Surah Al-Hashr 59:23 • Surah Fatir 35:10",
            "Al-Aziz possesses all honor and never weakens. When a believer seeks strength from Him rather than ego or status, Allah clothes their humility with quiet dignity."
        ),
        AllahName(
            9, "الْجَبَّارُ", "Al-Jabbar", "The Mender of Hearts",
            "Ask Allah to mend any broken part of your heart or someone else's.",
            NameCategory.MERCY_LOVE,
            "Root: ج ب ر (J-B-R) — setting a fractured bone and restoring strength after grief.",
            "Surah Al-Hashr 59:23",
            "In classical Arabic, jabara means binding and healing what was shattered. Al-Jabbar pairs irresistible majesty with the gentlest tenderness for the heartbroken and oppressed."
        ),
        AllahName(
            10, "الْمُتَكَبِّرُ", "Al-Mutakabbir", "The Supreme in Majesty",
            "Let humility guide your words while honoring Allah's greatness.",
            NameCategory.MAJESTY_POWER,
            "Root: ك ب ر (K-B-R) — greatness transcending all created limits.",
            "Surah Al-Hashr 59:23",
            "Greatness belongs rightfully to the Creator alone, whereas human arrogance is a borrowed illusion. Recognizing Al-Mutakabbir humbles the ego and brings relief from comparing ourselves to others."
        ),
        AllahName(
            11, "الْخَالِقُ", "Al-Khaliq", "The Creator",
            "Notice one wonder in the sky, light, or nature and praise its Maker.",
            NameCategory.PROVISION_CARE,
            "Root: خ ل ق (Kh-L-Q) — measuring out and bringing into existence from nothing.",
            "Surah Al-Hashr 59:24 • Surah Al-An'am 6:102",
            "Al-Khaliq designs every galaxy and leaf with exact measure before bringing it into being. Pausing to admire creation turns ordinary walks into silent acts of worship."
        ),
        AllahName(
            12, "الْبَارِئُ", "Al-Bari'", "The Originator",
            "Reflect on how harmoniously Allah fashioned your body and breath.",
            NameCategory.PROVISION_CARE,
            "Root: ب ر أ (B-R-') — sculpting free from discord, flaw, or prior blueprint.",
            "Surah Al-Hashr 59:24",
            "Al-Bari' brings the blueprint into vibrant, balanced life without friction or defect. Every synchronized breath and heartbeat testifies to His seamless craftsmanship."
        ),
        AllahName(
            13, "الْمُصَوِّرُ", "Al-Musawwir", "The Fashioner of Forms",
            "Thank Allah for the unique identity and gifts He shaped within you.",
            NameCategory.PROVISION_CARE,
            "Root: ص و ر (Ṣ-W-R) — shaping distinct beauty, features, and character.",
            "Surah Al-Hashr 59:24 • Surah Al-'Imran 3:6",
            "No two fingerprints, voices, or souls are identical because Al-Musawwir crafts each with intentional artistry. Loving how He made you nurtures deep gratitude."
        ),
        AllahName(
            14, "الْغَفَّارُ", "Al-Ghaffar", "The Repeatedly Forgiving",
            "Seek forgiveness sincerely, knowing His mercy covers recurring flaws.",
            NameCategory.FORGIVENESS_PEACE,
            "Root: غ ف ر (Gh-F-R) — covering and shielding like a protective veil.",
            "Surah Nuh 71:10 • Surah Ta-Ha 20:82",
            "The intensive form Al-Ghaffar means One who forgives again and again—not merely once. Even if you stumble repeatedly, returning in honest repentance is never rejected.",
            suggestedCount = 100
        ),
        AllahName(
            15, "الْقَهَّارُ", "Al-Qahhar", "The Subduer of All",
            "Seek Allah's help over an inward habit you want to overcome.",
            NameCategory.MAJESTY_POWER,
            "Root: ق هـ ر (Q-H-R) — effortless mastery before which every force yields.",
            "Surah Ar-Ra'd 13:16 • Surah Sad 38:65",
            "Al-Qahhar humbles tyrants, dissolves false idols, and masters every resistance in the cosmos. Call upon Him whenever your own willpower feels small against stubborn temptations."
        ),
        AllahName(
            16, "الْوَهَّابُ", "Al-Wahhab", "The Bestower of Gifts",
            "Give a small gift, smile, or kind word freely for Allah's sake.",
            NameCategory.PROVISION_CARE,
            "Root: و هـ ب (W-H-B) — pure, unprompted generosity given with zero strings attached.",
            "Surah Al-'Imran 3:8 • Surah Sad 38:35",
            "Al-Wahhab gives continually—sight, guidance, loved ones, and moments of clarity—without waiting for payment or merit. Remembering His gifts softens tight hands into open generosity."
        ),
        AllahName(
            17, "الرَّزَّاقُ", "Ar-Razzaq", "The Constant Provider",
            "Work diligently while trusting that your provision is already written.",
            NameCategory.PROVISION_CARE,
            "Root: ر ز ق (R-Z-Q) — continual nourishment for body, mind, and spirit.",
            "Surah Adh-Dhariyat 51:58",
            "Rizq includes far more than income: restful sleep, faithful companions, peace in prayer, and insight. Strive sincerely, then rest knowing Ar-Razzaq never forgets His dependents."
        ),
        AllahName(
            18, "الْفَتَّاحُ", "Al-Fattah", "The Opener of Doors",
            "Ask the Opener to unlock clarity, opportunity, and softened hearts.",
            NameCategory.PROVISION_CARE,
            "Root: ف ت ح (F-T-Ḥ) — opening locked doors, resolving deadlocks, granting victory.",
            "Surah Saba' 34:26 • Surah Al-A'raf 7:89",
            "When every path seems sealed, Al-Fattah creates openings from directions you never imagined—opening chests to guidance and life chapters to unexpected grace."
        ),
        AllahName(
            19, "الْعَلِيمُ", "Al-Alim", "The All-Knowing",
            "Find comfort that Allah fully understands what you struggle to put into words.",
            NameCategory.WISDOM_LIGHT,
            "Root: ع ل م ('-L-M) — total, timeless knowledge of hidden intentions and vast outcomes.",
            "Surah Al-Baqarah 2:32 • Surah Al-Hujurat 49:16",
            "Nothing slips past Al-Alim—not a falling leaf nor an unspoken ache in your chest. You never need polished speeches in du'a because He already knows what sits beneath your tears."
        ),
        AllahName(
            20, "الْقَابِضُ", "Al-Qabid", "The Withholder in Wisdom",
            "Stay patient in delays; withholding often shields or matures us.",
            NameCategory.WISDOM_LIGHT,
            "Root: ق ب ض (Q-B-Ḍ) — gathering back gently for protection and balance.",
            "Surah Al-Baqarah 2:245",
            "Sometimes Allah narrows a door or pauses a provision not out of stinginess, but to protect our hearts from what would harm them or prepare us for deeper gratitude."
        ),
        AllahName(
            21, "الْبَاسِطُ", "Al-Basit", "The Expander",
            "Ask Allah to expand your chest with ease, joy, and generosity.",
            NameCategory.MERCY_LOVE,
            "Root: ب س ط (B-S-Ṭ) — spreading open generously with spacious relief.",
            "Surah Al-Baqarah 2:245 • Surah Ash-Shura 42:27",
            "Al-Basit always pairs with Al-Qabid, reminding us that constriction is never permanent. When He stretches out mercy, tight chests relax and barren seasons bloom."
        ),
        AllahName(
            22, "الْخَافِضُ", "Al-Khafid", "The Humbler",
            "Guard against pride and remember every blessing is on loan.",
            NameCategory.MAJESTY_POWER,
            "Root: خ ف ض (Kh-F-Ḍ) — lowering arrogance to restore moral balance.",
            "Prophetic Tradition (At-Tirmidhi)",
            "Al-Khafid lowers unrepentant arrogance so truth and justice can breathe. Welcoming humble self-reflection now spares the heart from painful humbling later."
        ),
        AllahName(
            23, "الرَّافِعُ", "Ar-Rafi'", "The Exalter",
            "Elevate someone else through quiet du'a or genuine encouragement.",
            NameCategory.MAJESTY_POWER,
            "Root: ر ف ع (R-F-') — lifting upright in rank, honor, and spiritual light.",
            "Surah Al-Mujadilah 58:11 • Surah Al-An'am 6:83",
            "Whomever Ar-Rafi' raises through sincerity, knowledge, and humility, no human envy can pull down. True elevation happens in quiet character before it ever appears in public."
        ),
        AllahName(
            24, "الْمُعِزُّ", "Al-Mu'izz", "The Giver of Honor",
            "Seek honor in obeying Allah rather than chasing applause.",
            NameCategory.MAJESTY_POWER,
            "Root: ع ز ز ('-Z-Z) — clothing hearts with quiet spiritual nobility.",
            "Surah Al-'Imran 3:26",
            "Dignity cannot be bought by popularity; it is gifted by Al-Mu'izz to those who align with truth, mercy, and integrity even when standing alone."
        ),
        AllahName(
            25, "الْمُذِلُّ", "Al-Mudhill", "The Dishonorer of Arrogance",
            "Replace self-reliance with humble dependence upon Allah.",
            NameCategory.MAJESTY_POWER,
            "Root: ذ ل ل (Dh-L-L) — exposing the hollowness of tyranny and conceit.",
            "Surah Al-'Imran 3:26",
            "Every empire built on injustice eventually unravels before Al-Mudhill. Knowing this keeps our hearts hopeful under hardship and wary of misusing power."
        ),
        AllahName(
            26, "السَّمِيعُ", "As-Sami'", "The All-Hearing",
            "Whisper a secret du'a today knowing the All-Hearing hears it immediately.",
            NameCategory.PROTECTION_WITNESS,
            "Root: س م ع (S-M-') — attentive listening without distance or distraction.",
            "Surah Al-Baqarah 2:127 • Surah Ash-Shura 42:11",
            "As-Sami' hears millions of languages simultaneously—both spoken prayers and the faintest sigh of patience. Speak to Him honestly today; you are never whispering into silence."
        ),
        AllahName(
            27, "الْبَصِيرُ", "Al-Basir", "The All-Seeing",
            "Act with excellence when nobody is watching, for Al-Basir sees.",
            NameCategory.PROTECTION_WITNESS,
            "Root: ب ص ر (B-Ṣ-R) — crystal-clear insight beyond surface appearances.",
            "Surah Al-Isra' 17:1 • Surah Al-Mulk 67:19",
            "Al-Basir sees both the unseen tear and the hidden sacrifice you made to protect your integrity. That awareness brings both quiet accountability and deep comfort."
        ),
        AllahName(
            28, "الْحَكَمُ", "Al-Hakam", "The Impartial Judge",
            "Respond with fairness even when frustrated.",
            NameCategory.WISDOM_LIGHT,
            "Root: ح ك م (Ḥ-K-M) — decisive judgment anchored in absolute wisdom.",
            "Surah Al-An'am 6:114 • Surah Ghafir 40:48",
            "Human courts miss context and waver with emotion, whereas Al-Hakam rules with flawless equity. Trusting His judgment brings composure when earthly verdicts disappoint."
        ),
        AllahName(
            29, "الْعَدْلُ", "Al-Adl", "The Utterly Just",
            "Trust Allah's ultimate justice when life feels uneven.",
            NameCategory.WISDOM_LIGHT,
            "Root: ع د ل ('-D-L) — straightening, balancing, and giving every soul its exact right.",
            "Surah Al-An'am 6:115",
            "Al-Adl never wrongs anyone by an atom's weight. Everything left unsettled in this temporary world will be balanced with shining clarity in His court."
        ),
        AllahName(
            30, "اللَّطِيفُ", "Al-Latif", "The Subtle & Gentle",
            "Look for the gentle, subtle kindness woven inside today's schedule.",
            NameCategory.MERCY_LOVE,
            "Root: ل ط ف (L-Ṭ-F) — fineness, delicacy, and care that moves invisibly.",
            "Surah Ash-Shura 42:19 • Surah Yusuf 12:100",
            "Al-Latif orchestrates blessings behind closed curtains—a missed train that spared harm, a verse read on the hardest morning. He handles fragile hearts with infinite delicacy."
        ),
        AllahName(
            31, "الْخَبِيرُ", "Al-Khabir", "The All-Aware",
            "Bring an honest inner struggle to Him; He knows every detail.",
            NameCategory.WISDOM_LIGHT,
            "Root: خ ب ر (Kh-B-R) — intimate awareness of hidden realities and roots.",
            "Surah Al-Mulk 67:14 • Surah Al-An'am 6:18",
            "Al-Khabir knows not just what happened, but why it hurt, what you intended, and what medicine your soul truly needs next."
        ),
        AllahName(
            32, "الْحَلِيمُ", "Al-Halim", "The Forbearing",
            "Practice forbearance by pausing before reacting in anger.",
            NameCategory.FORGIVENESS_PEACE,
            "Root: ح ل م (Ḥ-L-M) — calm restraint despite having full power to punish.",
            "Surah Al-Baqarah 2:225 • Surah Fatir 35:41",
            "Al-Halim sees our carelessness every day yet withholds swift punishment, gifting us space to breathe, reflect, and grow wiser."
        ),
        AllahName(
            33, "الْعَظِيمُ", "Al-Azim", "The Magnificent",
            "Recite SubhanAllahil-'Azim slowly, honoring His majesty.",
            NameCategory.MAJESTY_POWER,
            "Root: ع ظ م ('-Ẓ-M) — immense grandeur beyond imagination.",
            "Surah Al-Baqarah 2:255 • Surah Al-Waqi'ah 56:96",
            "Standing before the vastness of stars and oceans awakens awe for Al-Azim. That reverent awe puts anxious human worries into serene perspective."
        ),
        AllahName(
            34, "الْغَفُورُ", "Al-Ghafur", "The All-Forgiving",
            "Forgive someone's slip quickly as you hope Allah forgives yours.",
            NameCategory.FORGIVENESS_PEACE,
            "Root: غ ف ر (Gh-F-R) — expansive pardon erasing guilt completely.",
            "Surah Al-Baqarah 2:173 • Surah Az-Zumar 39:53",
            "Al-Ghafur does not merely overlook sins—He transforms sincere regret into renewed closeness and dignity. Let His wide pardon inspire mercy toward those around you."
        ),
        AllahName(
            35, "الشَّكُورُ", "Ash-Shakur", "The Most Appreciative",
            "Offer a small good deed quietly; Ash-Shakur multiplies it abundantly.",
            NameCategory.MERCY_LOVE,
            "Root: ش ك ر (Sh-K-R) — overflowing appreciation and multiplying small goodness.",
            "Surah Fatir 35:30 • Surah Ash-Shura 42:23",
            "Human bosses may overlook quiet dedication, yet Ash-Shakur honors a cup of water, a patient silence, or a single sincere bead pulled in darkness with immense reward."
        ),
        AllahName(
            36, "الْعَلِيُّ", "Al-Aliyy", "The Most High",
            "Lift your gaze above small distractions toward lasting purpose.",
            NameCategory.MAJESTY_POWER,
            "Root: ع ل و ('-L-W) — supreme elevation in essence, status, and power.",
            "Surah Al-Baqarah 2:255 • Surah Ash-Shura 42:51",
            "Al-Aliyy rises infinitely above every flaw and conflict below. Turning to Him lifts your thoughts out of pettiness into noble clarity."
        ),
        AllahName(
            37, "الْكَبِيرُ", "Al-Kabir", "The Most Great",
            "Whisper Allahu Akbar over every worry until it feels small.",
            NameCategory.MAJESTY_POWER,
            "Root: ك ب ر (K-B-R) — greatness transcending time, space, and comparison.",
            "Surah Ar-Ra'd 13:9 • Surah Luqman 31:30",
            "Every time we say Allahu Akbar in prayer, we declare that Allah is greater than the distraction, fear, or attachment tugging at our mind."
        ),
        AllahName(
            38, "الْحَفِيظُ", "Al-Hafiz", "The Preserver",
            "Entrust your loved ones, health, and faith into Allah's keeping.",
            NameCategory.PROTECTION_WITNESS,
            "Root: ح ف ظ (Ḥ-F-Ẓ) — faithful safeguarding against loss or corruption.",
            "Surah Hud 11:57 • Surah Yusuf 12:64",
            "Al-Hafiz preserves both worlds and hearts: He guards the Qur'an across centuries and guards every good deed you feared had been forgotten."
        ),
        AllahName(
            39, "الْمُقِيتُ", "Al-Muqit", "The Sustainer",
            "Nourish your soul with dhikr just as you nourish your body.",
            NameCategory.PROVISION_CARE,
            "Root: ق و ت (Q-W-T) — delivering tailored nourishment that sustains life.",
            "Surah An-Nisa' 4:85",
            "Al-Muqit calibrates the exact strength each creature needs for today—never too late, never insufficient, sustaining both body and spirit."
        ),
        AllahName(
            40, "الْحَسِيبُ", "Al-Hasib", "The Sufficient Reckoner",
            "Remember HasbunAllahu wa ni'mal wakeel when tasks pile up.",
            NameCategory.PROTECTION_WITNESS,
            "Root: ح س ب (Ḥ-S-B) — both complete sufficiency and flawless reckoning.",
            "Surah An-Nisa' 4:6 • Surah Al-Ahzab 33:39",
            "Al-Hasib is enough for whoever relies on Him, and He tallies every injustice and every unseen effort with zero error."
        ),
        AllahName(
            41, "الْجَلِيلُ", "Al-Jalil", "The Majestic",
            "Approach your prayer today with unhurried reverence.",
            NameCategory.MAJESTY_POWER,
            "Root: ج ل ل (J-L-L) — awe-inspiring beauty and luminous majesty.",
            "Surah Ar-Rahman 55:27",
            "Jalal combines grandeur with magnetic nobility. Slowing down in prayer awakens stillness before the Majesty of Al-Jalil."
        ),
        AllahName(
            42, "الْكَرِيمُ", "Al-Karim", "The Most Generous",
            "Expect goodness from Al-Karim and share freely from what you have.",
            NameCategory.MERCY_LOVE,
            "Root: ك ر م (K-R-M) — noble honor coupled with effortless generosity.",
            "Surah Al-Infitar 82:6 • Surah An-Naml 27:40",
            "Al-Karim gives generously without counting, overlooks faults gracefully, and leaves the asker with dignity intact."
        ),
        AllahName(
            43, "الرَّقِيبُ", "Ar-Raqib", "The Watchful",
            "Be mindful of your speech and thoughts, knowing He is near.",
            NameCategory.PROTECTION_WITNESS,
            "Root: ر ق ب (R-Q-B) — tender, uninterrupted attentiveness.",
            "Surah An-Nisa' 4:1 • Surah Al-Ahzab 33:52",
            "Ar-Raqib watches like a loving protector who never blinks. This awareness shields us from idle harm and steadies our character in private."
        ),
        AllahName(
            44, "الْمُجِيبُ", "Al-Mujib", "The Responsive",
            "Ask specifically and confidently—Al-Mujib loves to answer.",
            NameCategory.MERCY_LOVE,
            "Root: ج و ب (J-W-B) — answering immediately with closeness and care.",
            "Surah Hud 11:61 • Surah Al-Baqarah 2:186",
            "Allah is near and responds to the call of the caller—either granting what you asked, shielding you from unseen harm, or storing greater joy ahead."
        ),
        AllahName(
            45, "الْوَاسِعُ", "Al-Wasi'", "The All-Encompassing",
            "Never narrow your hope; Allah's mercy encompasses everything.",
            NameCategory.PROVISION_CARE,
            "Root: و س ع (W-S-') — boundless spaciousness of mercy, wealth, and knowledge.",
            "Surah Al-Baqarah 2:115 • Surah Al-Baqarah 2:268",
            "When human budgets, patience, or horizons feel cramped, Al-Wasi' opens vast new possibilities and reminds us His treasury never shrinks."
        ),
        AllahName(
            46, "الْحَكِيمُ", "Al-Hakim", "The All-Wise",
            "Say Alhamdulillah 'ala kulli hal for a turn of events you don't yet understand.",
            NameCategory.WISDOM_LIGHT,
            "Root: ح ك م (Ḥ-K-M) — placing everything in its most fitting place.",
            "Surah Al-Baqarah 2:32 • Surah Luqman 31:27",
            "Al-Hakim sees the entire tapestry where we only see a tangled knot underneath. Every delay and detour carries purposeful mercy."
        ),
        AllahName(
            47, "الْوَدُودُ", "Al-Wadud", "The Most Loving",
            "Fill your heart with love for Allah and speak kindly to loved ones.",
            NameCategory.MERCY_LOVE,
            "Root: و د د (W-D-D) — active, warm affection expressed through loving deeds.",
            "Surah Hud 11:90 • Surah Al-Buruj 85:14",
            "Wudd is love shown openly—in creation's beauty, answered whispers, and peace dropped into the heart. Al-Wadud loves those who return to Him."
        ),
        AllahName(
            48, "الْمَجِيدُ", "Al-Majid", "The Glorious",
            "Honor the Qur'an by reading or reflecting on a short ayah today.",
            NameCategory.MAJESTY_POWER,
            "Root: م ج د (M-J-D) — radiant nobility paired with abundant goodness.",
            "Surah Hud 11:73 • Surah Al-Buruj 85:15",
            "Al-Majid's glory shines in both majesty and generosity—the Qur'an itself is called Al-Qur'an al-Majid because connecting with His words elevates the soul."
        ),
        AllahName(
            49, "الْبَاعِثُ", "Al-Ba'ith", "The Resurrector",
            "Ask Allah to revive hope and energy in a weary heart.",
            NameCategory.WISDOM_LIGHT,
            "Root: ب ع ث (B-'-Th) — awakening and raising into fresh life.",
            "Surah Al-Hajj 22:7",
            "Just as spring awakens dry winter soil, Al-Ba'ith revives weary hearts with renewed purpose and promises ultimate justice on the Day of Resurrection."
        ),
        AllahName(
            50, "الشَّهِيدُ", "Ash-Shahid", "The Ever-Present Witness",
            "Take comfort that no tear, patience, or kindness goes unwitnessed.",
            NameCategory.PROTECTION_WITNESS,
            "Root: ش هـ د (Sh-H-D) — direct, intimate presence witnessing all events.",
            "Surah Al-Ma'idah 5:117 • Surah Fussilat 41:53",
            "Even when nobody realizes how hard you tried to stay patient or honest, Ash-Shahid was present beside you every single second."
        ),
        AllahName(
            51, "الْحَقُّ", "Al-Haqq", "The Ultimate Truth",
            "Anchor your day in honesty and clarity of purpose.",
            NameCategory.WISDOM_LIGHT,
            "Root: ح ق ق (Ḥ-Q-Q) — unshakable reality and timeless truth.",
            "Surah Al-Hajj 22:6 • Surah Ta-Ha 20:114",
            "Trends fade and appearances shift, whereas Al-Haqq is utterly real and steadfast. Aligning your life with truth anchors you against confusion."
        ),
        AllahName(
            52, "الْوَكِيلُ", "Al-Wakil", "The Disposer of Affairs",
            "Delegate your deepest anxiety to Al-Wakil after doing your part.",
            NameCategory.PROTECTION_WITNESS,
            "Root: و ك ل (W-K-L) — trusting an utterly capable guardian to handle the outcome.",
            "Surah Al-'Imran 3:173 • Surah Az-Zumar 39:62",
            "Tawakkul means tying your camel with sincere effort and then entrusting the storm, timing, and outcome cleanly to Al-Wakil."
        ),
        AllahName(
            53, "الْقَوِيُّ", "Al-Qawiyy", "The All-Strong",
            "Lean on Allah's strength whenever your own energy feels spent.",
            NameCategory.MAJESTY_POWER,
            "Root: ق و ي (Q-W-Y) — inexhaustible vigor untouched by fatigue.",
            "Surah Al-Hajj 22:40 • Surah Ash-Shura 42:19",
            "Human energy dips and falters, while Al-Qawiyy never tires. Admitting our frailty in du'a connects us directly to His limitless strength."
        ),
        AllahName(
            54, "الْمَتِينُ", "Al-Matin", "The Firm & Steadfast",
            "Stay steady on one small daily habit of worship.",
            NameCategory.MAJESTY_POWER,
            "Root: م ت ن (M-T-N) — unbreakable solidity and constancy.",
            "Surah Adh-Dhariyat 51:58",
            "Al-Matin's resolve never wavers or bends. Turning to Him builds steady perseverance—especially in quiet daily habits done with consistency."
        ),
        AllahName(
            55, "الْوَلِيُّ", "Al-Waliyy", "The Protecting Friend",
            "Turn to Allah as your closest friend in quiet moments.",
            NameCategory.MERCY_LOVE,
            "Root: و ل ي (W-L-Y) — nearness, loyal friendship, and loving advocacy.",
            "Surah Ash-Shura 42:28 • Surah Al-Baqarah 2:257",
            "Al-Waliyy stands beside believers as an affectionate ally—guiding them out of layered darkness into peaceful clarity."
        ),
        AllahName(
            56, "الْحَمِيدُ", "Al-Hamid", "The Praiseworthy",
            "Begin and close today with heartfelt Alhamdulillah.",
            NameCategory.MERCY_LOVE,
            "Root: ح م د (Ḥ-M-D) — loving praise earned through beauty and goodness.",
            "Surah Ibrahim 14:1 • Surah Luqman 31:26",
            "Allah is Al-Hamid regardless of whether anyone praises Him—yet saying Alhamdulillah tunes our hearts to notice how rich life already is."
        ),
        AllahName(
            57, "الْمُحْصِي", "Al-Muhsi", "The Accounter of All",
            "Every single bead you pull is counted and treasured with Him.",
            NameCategory.WISDOM_LIGHT,
            "Root: ح ص ي (Ḥ-Ṣ-Y) — exact numbering with flawless memory.",
            "Surah Maryam 19:94 • Surah An-Naba' 78:29",
            "Nothing slips from Al-Muhsi's record—every single silent Tasbih, kind glance, and patient breath is safely preserved."
        ),
        AllahName(
            58, "الْمُبْدِئُ", "Al-Mubdi'", "The Originator",
            "Begin a delayed good goal today with a sincere first step.",
            NameCategory.PROVISION_CARE,
            "Root: ب د أ (B-D-') — initiating fresh beginnings without precedent.",
            "Surah Al-Buruj 85:13 • Surah Yunus 10:34",
            "Al-Mubdi' initiated creation when nothing existed. Whenever you feel stuck, call on the Originator to spark a clean new beginning."
        ),
        AllahName(
            59, "الْمُعِيدُ", "Al-Mu'id", "The Restorer",
            "Ask Allah to restore peace, health, or closeness that faded.",
            NameCategory.FORGIVENESS_PEACE,
            "Root: ع و د ('-W-D) — returning life, hope, and creation cleanly anew.",
            "Surah Al-Buruj 85:13 • Surah Ar-Rum 30:11",
            "Al-Mu'id restores what drifted or withered—from spring blossoms after frost to serenity after a spiritually dry season."
        ),
        AllahName(
            60, "الْمُحْيِي", "Al-Muhyi", "The Giver of Life",
            "Revive your heart with quiet dhikr between busy hours.",
            NameCategory.MERCY_LOVE,
            "Root: ح ي ي (Ḥ-Y-Y) — breathing vitality, growth, and spiritual wakefulness.",
            "Surah Ar-Rum 30:50 • Surah Al-Hadid 57:17",
            "Just as rain revives cracked earth, remembrance revives numb hearts under Al-Muhyi's touch."
        ),
        AllahName(
            61, "الْمُمِيتُ", "Al-Mumit", "The Taker of Life",
            "Use today purposefully and leave a gentle trace of good.",
            NameCategory.MAJESTY_POWER,
            "Root: م و ت (M-W-T) — concluding each earthly chapter by Divine wisdom.",
            "Surah Al-Mulk 67:2 • Surah Qaf 50:43",
            "Remembering Al-Mumit does not darken life—it clarifies what truly matters today so we forgive quicker, love deeper, and live honestly."
        ),
        AllahName(
            62, "الْحَيُّ", "Al-Hayy", "The Ever-Living",
            "Begin your du'a with Ya Hayyu Ya Qayyum for fresh strength.",
            NameCategory.MAJESTY_POWER,
            "Root: ح ي ي (Ḥ-Y-Y) — eternal, undiminished life without sleep or decay.",
            "Surah Al-Baqarah 2:255 • Surah Al-Furqan 25:58",
            "Every earthly support is mortal except Al-Hayy. Placing your deepest trust in the Ever-Living means your Refuge never passes away."
        ),
        AllahName(
            63, "الْقَيُّومُ", "Al-Qayyum", "The Sustainer of All",
            "Trust the One who upholds the heavens and your heartbeat effortlessly.",
            NameCategory.PROVISION_CARE,
            "Root: ق و م (Q-W-M) — self-existing while upholding every atom in existence.",
            "Surah Al-Baqarah 2:255 • Surah Ta-Ha 20:111",
            "Al-Qayyum needs nothing, yet every star, cell, and breath endures solely through His continuous care."
        ),
        AllahName(
            64, "الْوَاجِدُ", "Al-Wajid", "The Perceiver & Resourceful",
            "Ask Him to help you find lost focus, peace, or gratitude.",
            NameCategory.PROVISION_CARE,
            "Root: و ج د (W-J-D) — possessing everything lacking nothing.",
            "Classical Enumeration (At-Tirmidhi)",
            "Al-Wajid lacks nothing and effortlessly finds every lost soul or forgotten effort. Nothing precious is ever truly lost when placed in His care."
        ),
        AllahName(
            65, "الْمَاجِدُ", "Al-Majid", "The Illustrious",
            "Carry nobility of character in how you treat everyone today.",
            NameCategory.MAJESTY_POWER,
            "Root: م ج د (M-J-D) — lofty splendor joined with boundless generosity.",
            "Classical Enumeration (At-Tirmidhi)",
            "Al-Majid inspires us toward spiritual nobility—responding to pettiness with poise, truthfulness, and warmth."
        ),
        AllahName(
            66, "الْوَاحِدُ", "Al-Wahid", "The One",
            "Unify your scattered worries under serving the One True God.",
            NameCategory.WISDOM_LIGHT,
            "Root: و ح د (W-Ḥ-D) — indivisible oneness without rival or peer.",
            "Surah Ar-Ra'd 13:16 • Surah Sad 38:65",
            "Tawhid simplifies an anxious heart: instead of trying to please countless crowds and fears, you live for One loving Lord."
        ),
        AllahName(
            67, "الصَّمَدُ", "As-Samad", "The Eternal Refuge",
            "Run to As-Samad first whenever a need arises today.",
            NameCategory.PROTECTION_WITNESS,
            "Root: ص م د (Ṣ-M-D) — solid, self-sufficient refuge all creation turns toward.",
            "Surah Al-Ikhlas 112:2",
            "As-Samad has no emptiness, needs, or fatigue—the One every creature depends upon in silent urgency when everything else falls short."
        ),
        AllahName(
            68, "الْقَادِرُ", "Al-Qadir", "The All-Capable",
            "Remember nothing is too hard or distant for Allah to mend.",
            NameCategory.MAJESTY_POWER,
            "Root: ق د ر (Q-D-R) — exact capability and measure over all things.",
            "Surah Al-An'am 6:65 • Surah Al-Ahqaf 46:33",
            "Whenever a habit, relationship, or situation feels impossible to repair, Al-Qadir holds infinite capacity to reshape it."
        ),
        AllahName(
            69, "الْمُقْتَدِرُ", "Al-Muqtadir", "The Omnipotent",
            "Pray with boundless hope; His power has no ceiling.",
            NameCategory.MAJESTY_POWER,
            "Root: ق د ر (Q-D-R) — supreme execution of Divine power and wisdom.",
            "Surah Al-Qamar 54:42 • Surah Al-Kahf 18:45",
            "Al-Muqtadir does not merely hold potential power—He brings His wisdom into reality seamlessly without strain."
        ),
        AllahName(
            70, "الْمُقَدِّمُ", "Al-Muqaddim", "The Expediter",
            "Put prayer and family first; Allah aligns the rest.",
            NameCategory.WISDOM_LIGHT,
            "Root: ق د م (Q-D-M) — bringing forward in time, priority, or honor.",
            "Prophetic Du'a (Sahih Muslim)",
            "Al-Muqaddim advances opportunities, righteousness, and clarity at the exact instant our heart is ready to receive them."
        ),
        AllahName(
            71, "الْمُؤَخِّرُ", "Al-Mu'akhkhir", "The Delayer in Wisdom",
            "If a door hasn't opened yet, trust the timing of Al-Mu'akhkhir.",
            NameCategory.WISDOM_LIGHT,
            "Root: أ خ ر ('-Kh-R) — gently holding back until wisdom matures.",
            "Prophetic Du'a (Sahih Muslim)",
            "Delays are often unseen shields. Al-Mu'akhkhir withholds an answer today so you grow strong enough to carry a greater blessing tomorrow."
        ),
        AllahName(
            72, "الْأَوَّلُ", "Al-Awwal", "The First",
            "Start your day by remembering Him before checking anything else.",
            NameCategory.WISDOM_LIGHT,
            "Root: أ و ل ('-W-L) — existing prior to all time and beginnings.",
            "Surah Al-Hadid 57:3",
            "Before every problem, timeline, or birth, Al-Awwal already was. Putting Him first each morning orders everything after."
        ),
        AllahName(
            73, "الْآخِرُ", "Al-Akhir", "The Last",
            "Hold lightly to what passes and invest in what remains with Him.",
            NameCategory.WISDOM_LIGHT,
            "Root: أ خ ر ('-Kh-R) — remaining forever after everything temporary fades.",
            "Surah Al-Hadid 57:3",
            "Al-Akhir remains after every sorrow, applause, and possession dissolves—making deeds done for His sake the truest lasting treasure."
        ),
        AllahName(
            74, "الظَّاهِرُ", "Az-Zahir", "The Manifest",
            "Notice the unmistakable signs of Allah's care around you.",
            NameCategory.WISDOM_LIGHT,
            "Root: ظ هـ ر (Ẓ-H-R) — evident clarity shining through signs and beauty.",
            "Surah Al-Hadid 57:3",
            "Look around at intricate leaves, sunlight, and answered prayers—Az-Zahir's artistry is plainly visible to an attentive heart."
        ),
        AllahName(
            75, "الْبَاطِنُ", "Al-Batin", "The Hidden & Intimate",
            "Guard your secret moments—Al-Batin loves quiet sincerity.",
            NameCategory.MERCY_LOVE,
            "Root: ب ط ن (B-Ṭ-N) — unseen depth closer than our own inner thoughts.",
            "Surah Al-Hadid 57:3",
            "Though unseen by eyes, Al-Batin knows the quietest rooms of your heart—and loves deeds hidden between you and Him alone."
        ),
        AllahName(
            76, "الْوَالِي", "Al-Wali", "The Sole Governor",
            "Accept today's unfolding with calm trust in His governance.",
            NameCategory.MAJESTY_POWER,
            "Root: و ل ي (W-L-Y) — direct, attentive stewardship over all affairs.",
            "Surah Ar-Ra'd 13:11",
            "Al-Wali manages cosmos and tiny daily schedules with seamless coherence, freeing believers from anxious micromanagement."
        ),
        AllahName(
            77, "الْمُتَعَالِي", "Al-Muta'ali", "The Most Exalted",
            "Let awe of Allah quiet petty frustrations.",
            NameCategory.MAJESTY_POWER,
            "Root: ع ل و ('-L-W) — rising supremely above all finite limits.",
            "Surah Ar-Ra'd 13:9",
            "Al-Muta'ali transcends human shortcomings, factions, and doubts—inviting us into reverence and inner stillness."
        ),
        AllahName(
            78, "الْبَرُّ", "Al-Barr", "The Source of Goodness",
            "Honor parents, elders, or neighbors with extra kindness today.",
            NameCategory.MERCY_LOVE,
            "Root: ب ر ر (B-R-R) — expansive, faithful benevolence and gentleness.",
            "Surah At-Tur 52:28",
            "In paradise, believers recall how they used to call upon Him and find Him Al-Barr, Ar-Rahim—faithful in kindness at every turn."
        ),
        AllahName(
            79, "التَّوَّابُ", "At-Tawwab", "The Acceptor of Repentance",
            "Turn back immediately after any slip—His door is always open.",
            NameCategory.FORGIVENESS_PEACE,
            "Root: ت و ب (T-W-B) — turning back repeatedly toward forgiveness and warmth.",
            "Surah Al-Baqarah 2:37 • Surah An-Nasr 110:3",
            "At-Tawwab turns toward His servant first—putting remorse in your chest, welcoming your return, and turning sincere repentance into light."
        ),
        AllahName(
            80, "الْمُنْتَقِمُ", "Al-Muntaqim", "The Avenger of Oppression",
            "Leave grievances with Allah and guard your heart from bitterness.",
            NameCategory.PROTECTION_WITNESS,
            "Root: ن ق م (N-Q-M) — rightful accountability for unrepentant oppression.",
            "Surah As-Sajdah 32:22",
            "Because Allah upholds ultimate justice against persistent cruelty, wronged hearts can release vengefulness and sleep in peace."
        ),
        AllahName(
            81, "الْعَفُوُّ", "Al-'Afuww", "The Pardoner who Erases",
            "Recite Allahumma innaka 'Afuwwun tuhibbul-'afwa fa'fu 'anni.",
            NameCategory.FORGIVENESS_PEACE,
            "Root: ع ف و ('-F-W) — wiping clean until zero trace of fault remains.",
            "Surah An-Nisa' 4:149 • Prophetic Du'a of Laylatul Qadr",
            "Even deeper than concealing a mistake, 'afw erases the record entirely like footprints washed off sand—and the Prophet taught us this Name for the Night of Decree."
        ),
        AllahName(
            82, "الرَّءُوفُ", "Ar-Ra'uf", "The Most Compassionate",
            "Treat yourself and others with tender compassion today.",
            NameCategory.MERCY_LOVE,
            "Root: ر أ ف (R-'-F) — gentle pity that shields from unbearable strain.",
            "Surah Al-Baqarah 2:143 • Surah Al-Hadid 57:9",
            "Ra'fah is tenderness that eases burdens before they break us. Remembering Ar-Ra'uf softens self-criticism into hopeful healing."
        ),
        AllahName(
            83, "مَالِكُ الْمُلْكِ", "Malik-ul-Mulk", "Owner of Sovereignty",
            "Thank the Owner of all sovereignty for every breath and provision.",
            NameCategory.MAJESTY_POWER,
            "Root: م ل ك (M-L-K) — eternal ownership over all kingdoms visible and unseen.",
            "Surah Al-'Imran 3:26",
            "Wealth, positions, and seasons pass through human hands briefly; Malik-ul-Mulk owns the entire stage and distributes authority with wisdom."
        ),
        AllahName(
            84, "ذُو الْجَلَالِ وَالْإِكْرَامِ", "Dhul-Jalali wal-Ikram", "Possessor of Majesty & Honor",
            "Hold closely to Ya Dhal-Jalali wal-Ikram in your prayers.",
            NameCategory.MERCY_LOVE,
            "Root: ج ل ل / ك ر م — awesome majesty united with radiant generosity.",
            "Surah Ar-Rahman 55:27, 78",
            "The Prophet (pbuh) urged believers to cling earnestly to Ya Dhal-Jalali wal-Ikram—uniting deep reverence for His greatness with warm hope in His honor."
        ),
        AllahName(
            85, "الْمُقْسِطُ", "Al-Muqsit", "The Equitable",
            "Give everyone their full right, even in small dealings.",
            NameCategory.WISDOM_LIGHT,
            "Root: ق س ط (Q-S-Ṭ) — fair proportion, integrity, and upright balance.",
            "Surah Al-'Imran 3:18",
            "Qist is active fairness even when it costs convenience. Honoring Al-Muqsit turns daily commerce, promises, and family life into upright worship."
        ),
        AllahName(
            86, "الْجَامِعُ", "Al-Jami'", "The Gatherer",
            "Pray for loved ones to be gathered in goodness and Jannah.",
            NameCategory.PROTECTION_WITNESS,
            "Root: ج م ع (J-M-') — reuniting scattered hearts, virtues, and souls.",
            "Surah Al-'Imran 3:9",
            "Al-Jami' brings fractured families back together, harmonizes scattered thoughts in prayer, and gathers believers into eternal joy."
        ),
        AllahName(
            87, "الْغَنِيُّ", "Al-Ghaniyy", "The Self-Sufficient",
            "Feel rich in contentment by turning to the Self-Sufficient.",
            NameCategory.PROVISION_CARE,
            "Root: غ ن ي (Gh-N-Y) — absolute freedom from need, overflowing in abundance.",
            "Surah Fatir 35:15 • Surah Muhammad 47:38",
            "Every person stands in rich need of Allah, while Al-Ghaniyy is totally independent yet endlessly generous toward His servants."
        ),
        AllahName(
            88, "الْمُغْنِي", "Al-Mughni", "The Enricher",
            "Ask Allah to enrich your heart with sufficiency and halal provision.",
            NameCategory.PROVISION_CARE,
            "Root: غ ن ي (Gh-N-Y) — gifting inner wealth and freedom from begging creation.",
            "Surah At-Tawbah 9:28 • Surah An-Najm 53:48",
            "True wealth is richness of the soul—contentment, dignity, and lawful sufficiency gifted directly by Al-Mughni."
        ),
        AllahName(
            89, "الْمَانِعُ", "Al-Mani'", "The Preventer of Harm",
            "Thank Allah for harms He quietly deflected without you knowing.",
            NameCategory.PROTECTION_WITNESS,
            "Root: م ن ع (M-N-') — blocking harm and shielding from unseen danger.",
            "Prophetic Tradition (Sahih Al-Bukhari)",
            "Just as He bestows openly, Al-Mani' blocks harms silently—often sparing us disasters we never realized were approaching."
        ),
        AllahName(
            90, "الضَّارُّ", "Ad-Darr", "The Distresser in Wisdom",
            "Remember hardship is never random—it calls hearts back to Him.",
            NameCategory.WISDOM_LIGHT,
            "Root: ض ر ر (Ḍ-R-R) — testing through hardship to awaken humility and wisdom.",
            "Surah Al-An'am 6:17 • Surah Yunus 10:107",
            "No test touches a believer except by Allah's permission—never gratuitous, always bounded by mercy, and always carrying the seed of spiritual awakening."
        ),
        AllahName(
            91, "النَّافِعُ", "An-Nafi'", "The Benefiter",
            "Ask Allah to make your time, knowledge, and work beneficial.",
            NameCategory.PROVISION_CARE,
            "Root: ن ف ع (N-F-') — pouring authentic benefit, healing, and blessing.",
            "Surah Al-Fath 48:11",
            "Medicine, effort, and advice only heal when An-Nafi' places barakah inside them. Ask Him to make your life genuinely beneficial to others."
        ),
        AllahName(
            92, "النُّورُ", "An-Nur", "The Light",
            "Ask An-Nur to place clarity and light in your heart and path.",
            NameCategory.WISDOM_LIGHT,
            "Root: ن و ر (N-W-R) — illuminating truth, conscience, heavens, and earth.",
            "Surah An-Nur 24:35",
            "An-Nur illuminates dark doubts with spiritual insight. When anxiety clouds judgment, a sincere whisper to An-Nur clears the horizon."
        ),
        AllahName(
            93, "الْهَادِي", "Al-Hadi", "The Guide",
            "Ask Al-Hadi for guidance before every major choice today.",
            NameCategory.WISDOM_LIGHT,
            "Root: هـ د ي (H-D-Y) — gently showing the upright path step by step.",
            "Surah Al-Furqan 25:31 • Surah Al-Fatihah 1:6",
            "In every rak'ah of Salah we ask Al-Hadi for the straight path, because guidance isn't a one-time trophy—it is fresh light needed every hour."
        ),
        AllahName(
            94, "الْبَدِيعُ", "Al-Badi'", "The Incomparable Originator",
            "Marvel at Allah's creativity in clouds, leaves, and quiet dawns.",
            NameCategory.PROVISION_CARE,
            "Root: ب د ع (B-D-') — inventing wonder beyond any prior example.",
            "Surah Al-Baqarah 2:117 • Surah Al-An'am 6:101",
            "Every sunrise paints colors never repeated twice because Al-Badi' creates endlessly fresh beauty without copying anything prior."
        ),
        AllahName(
            95, "الْبَاقِي", "Al-Baqi", "The Everlasting",
            "Anchor your peace in the One who never fades.",
            NameCategory.MAJESTY_POWER,
            "Root: ب ق ي (B-Q-Y) — eternal permanence untouched by decay or time.",
            "Surah Ar-Rahman 55:27 • Surah Ta-Ha 20:73",
            "Earthly seasons pass, yet Al-Baqi endures forever. Building our hopes around His pleasure guarantees peace that age or loss cannot steal."
        ),
        AllahName(
            96, "الْوَارِثُ", "Al-Warith", "The Inheritor of All",
            "Serve faithfully without clinging anxiously to outcomes.",
            NameCategory.PROVISION_CARE,
            "Root: و ر ث (W-R-Th) — remaining after every temporary steward departs.",
            "Surah Al-Hijr 15:23 • Surah Al-Anbiya' 21:89",
            "Everything entrusted to us—family, health, wealth—is on sacred loan from Al-Warith. Remembering this turns possessions into tools for charity."
        ),
        AllahName(
            97, "الرَّشِيدُ", "Ar-Rashid", "The Rightly Directing",
            "Seek wisdom and sound judgment in today's decisions.",
            NameCategory.WISDOM_LIGHT,
            "Root: ر ش د (R-Sh-D) — sound maturity, discernment, and clear direction.",
            "Surah Al-Kahf 18:10 • Surah Hud 11:87",
            "Ar-Rashid guides affairs toward their wisest conclusion and blesses believers with rushd—calm maturity when decisions carry heavy stakes."
        ),
        AllahName(
            98, "الصَّبُورُ", "As-Sabur", "The Patient",
            "Breathe deeply through slow moments with gentle sabr.",
            NameCategory.FORGIVENESS_PEACE,
            "Root: ص ب ر (Ṣ-B-R) — steadfast serenity unshaken by haste.",
            "Classical Enumeration (At-Tirmidhi)",
            "As-Sabur never rushes in anger or panic; He waits with gentle patience while hearts learn and grow. Remembering Him calms impatient restlessness."
        ),
        AllahName(
            99, "اللَّهُ", "Allah", "The Greatest Comprehensive Name",
            "Gather all praise, love, and reliance in saying La ilaha illallah.",
            NameCategory.MERCY_LOVE,
            "Al-Ism al-A'zam — the unique proper Name uniting every Divine attribute of beauty and majesty.",
            "Surah Al-Ikhlas 112:1 • Surah Ta-Ha 20:14",
            "Allah is the comprehensive sanctuary of all 98 preceding Names—Mercy, Majesty, Light, Peace, and Nearness gathered in a single sacred call of the heart."
        )
    )

    fun nameOfTheDay(calendar: Calendar = Calendar.getInstance()): AllahName {
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR).coerceAtLeast(1)
        val yearOffset = calendar.get(Calendar.YEAR) * 7
        val idx = (dayOfYear + yearOffset - 1).mod(allNames.size)
        return allNames[idx]
    }
}
