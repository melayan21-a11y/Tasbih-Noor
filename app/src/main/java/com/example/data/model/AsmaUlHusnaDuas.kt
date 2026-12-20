package com.example.data.model

data class NameDua(
    val arabic: String,
    val transliteration: String,
    val meaning: String,
    val source: String,
    val suggestedCount: Int = 7
)

object AsmaUlHusnaDuas {

    private val specificByNumber: Map<Int, NameDua> = mapOf(
        1 to NameDua(
            arabic = "رَبَّنَا آتِنَا مِن لَّدُنكَ رَحْمَةً وَهَيِّئْ لَنَا مِنْ أَمْرِنَا رَشَدًا",
            transliteration = "Rabbana atina min ladunka rahmatan wa hayyi' lana min amrina rashada",
            meaning = "Our Lord, grant us from Yourself mercy and prepare for us from our affair right guidance.",
            source = "Surah Al-Kahf 18:10",
            suggestedCount = 7
        ),
        2 to NameDua(
            arabic = "رَبِّ اغْفِرْ وَارْحَمْ وَأَنتَ خَيْرُ الرَّاحِمِينَ",
            transliteration = "Rabbighfir warham wa Anta khayrur-rahimin",
            meaning = "My Lord, forgive and have mercy, and You are the best of the merciful.",
            source = "Surah Al-Mu'minun 23:118",
            suggestedCount = 11
        ),
        3 to NameDua(
            arabic = "اللَّهُمَّ أَنتَ الْمَلِكُ لَا إِلَهَ إِلَّا أَنتَ، أَنتَ رَبِّي وَأَنَا عَبْدُكَ",
            transliteration = "Allahumma Antal-Maliku la ilaha illa Anta, Anta Rabbi wa ana 'abduka",
            meaning = "O Allah, You are the Sovereign King; there is no deity except You. You are my Lord and I am Your servant.",
            source = "Sahih Muslim 771",
            suggestedCount = 7
        ),
        4 to NameDua(
            arabic = "سُبُّوحٌ قُدُّوسٌ رَبُّ الْمَلَائِكَةِ وَالرُّوحِ",
            transliteration = "Subbuhun Quddusun Rabbul-mala'ikati war-Ruh",
            meaning = "Most Glorified, Most Holy, Lord of the angels and the Spirit.",
            source = "Sahih Muslim 487",
            suggestedCount = 11
        ),
        5 to NameDua(
            arabic = "اللَّهُمَّ أَنتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            transliteration = "Allahumma Antas-Salamu wa minkas-salamu, tabarakta ya Dhal-Jalali wal-Ikram",
            meaning = "O Allah, You are Peace and from You comes peace. Blessed are You, O Possessor of Majesty and Honor.",
            source = "Sahih Muslim 591",
            suggestedCount = 7
        ),
        6 to NameDua(
            arabic = "اللَّهُمَّ آمِنْ رَوْعَاتِي وَاحْفَظْنِي مِن بَيْنِ يَدَيَّ وَمِنْ خَلْفِي",
            transliteration = "Allahumma amin raw'ati wahfazni min bayni yadayya wa min khalfi",
            meaning = "O Allah, calm my fears and guard me from before me and behind me.",
            source = "Sunan Abi Dawud 5074",
            suggestedCount = 7
        ),
        7 to NameDua(
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ",
            transliteration = "Allahumma inni as'alukal-'afwa wal-'afiyata fid-dunya wal-akhirah",
            meaning = "O Allah, I ask You for pardon and complete well-being in this life and the Hereafter.",
            source = "Sunan Ibn Majah 3871",
            suggestedCount = 7
        ),
        8 to NameDua(
            arabic = "رَبَّنَا وَاغْفِرْ لَنَا رَبَّنَا إِنَّكَ أَنتَ الْعَزِيزُ الْحَكِيمُ",
            transliteration = "Rabbana waghfir lana Rabbana innaka Antal-'Azizul-Hakim",
            meaning = "Our Lord, forgive us. Our Lord, indeed You are the Exalted in Might, the Wise.",
            source = "Surah Al-Mumtahanah 60:5",
            suggestedCount = 7
        ),
        9 to NameDua(
            arabic = "اللَّهُمَّ اغْفِرْ لِي وَارْحَمْنِي وَاجْبُرْنِي وَاهْدِنِي وَارْزُقْنِي",
            transliteration = "Allahummaghfir li warhamni wajburni wahdini warzuqni",
            meaning = "O Allah, forgive me, have mercy on me, mend what is broken in me, guide me, and provide for me.",
            source = "Sunan At-Tirmidhi 284",
            suggestedCount = 11
        ),
        10 to NameDua(
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، عَدَدَ خَلْقِهِ وَرِضَا نَفْسِهِ وَزِنَةَ عَرْشِهِ وَمِدَادَ كَلِمَاتِهِ",
            transliteration = "SubhanAllahi wa bihamdihi, 'adada khalqihi wa rida nafsihi wa zinata 'arshihi wa midada kalimatih",
            meaning = "Glory and praise be to Allah as numerous as His creation, His pleasure, the weight of His Throne, and the ink of His words.",
            source = "Sahih Muslim 2726",
            suggestedCount = 3
        ),
        13 to NameDua(
            arabic = "اللَّهُمَّ كَمَا حَسَّنْتَ خَلْقِي فَحَسِّنْ خُلُقِي",
            transliteration = "Allahumma kama hassanta khalqi fa hassin khuluqi",
            meaning = "O Allah, just as You made my outer form beautiful, make my inner character beautiful.",
            source = "Musnad Ahmad 24392",
            suggestedCount = 7
        ),
        14 to NameDua(
            arabic = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ الَّذِي لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ وَأَتُوبُ إِلَيْهِ",
            transliteration = "Astaghfirullahal-'Azim alladhi la ilaha illa Huwal-Hayyul-Qayyumu wa atubu ilayh",
            meaning = "I seek forgiveness from Allah the Magnificent, besides whom there is no deity, the Ever-Living, the Sustainer, and I repent to Him.",
            source = "Sunan At-Tirmidhi 3577",
            suggestedCount = 33
        ),
        15 to NameDua(
            arabic = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ وَالْعَجْزِ وَالْكَسَلِ",
            transliteration = "Allahumma inni a'udhu bika minal-hammi wal-hazani wal-'ajzi wal-kasal",
            meaning = "O Allah, I seek refuge in You from anxiety, grief, helplessness, and laziness.",
            source = "Sahih Al-Bukhari 6369",
            suggestedCount = 7
        ),
        16 to NameDua(
            arabic = "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً ۚ إِنَّكَ أَنتَ الْوَهَّابُ",
            transliteration = "Rabbana la tuzigh qulubana ba'da idh hadaytana wa hab lana min ladunka rahmatan innaka Antal-Wahhab",
            meaning = "Our Lord, let not our hearts deviate after You have guided us, and bestow upon us mercy from Yourself. Indeed, You are the Bestower.",
            source = "Surah Ali 'Imran 3:8",
            suggestedCount = 7
        ),
        17 to NameDua(
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا وَرِزْقًا طَيِّبًا وَعَمَلًا مُتَقَبَّلًا",
            transliteration = "Allahumma inni as'aluka 'ilman nafi'an wa rizqan tayyiban wa 'amalan mutaqabbala",
            meaning = "O Allah, I ask You for beneficial knowledge, pure wholesome provision, and accepted deeds.",
            source = "Sunan Ibn Majah 925",
            suggestedCount = 7
        ),
        18 to NameDua(
            arabic = "رَبَّنَا افْتَحْ بَيْنَنَا وَبَيْنَ قَوْمِنَا بِالْحَقِّ وَأَنتَ خَيْرُ الْفَاتِحِينَ",
            transliteration = "Rabbanaftah baynana wa bayna qawmina bil-haqqi wa Anta khayrul-fatihin",
            meaning = "Our Lord, decide and open between us and our people in truth, and You are the best of openers.",
            source = "Surah Al-A'raf 7:89",
            suggestedCount = 7
        ),
        19 to NameDua(
            arabic = "رَبِّ زِدْنِي عِلْمًا",
            transliteration = "Rabbi zidni 'ilma",
            meaning = "My Lord, increase me in knowledge.",
            source = "Surah Ta-Ha 20:114",
            suggestedCount = 11
        ),
        21 to NameDua(
            arabic = "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي",
            transliteration = "Rabbishrah li sadri wa yassir li amri",
            meaning = "My Lord, expand my chest for me and ease my task for me.",
            source = "Surah Ta-Ha 20:25-26",
            suggestedCount = 7
        ),
        26 to NameDua(
            arabic = "رَبَّنَا تَقَبَّلْ مِنَّا ۖ إِنَّكَ أَنتَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Rabbana taqabbal minna innaka Antas-Sami'ul-'Alim",
            meaning = "Our Lord, accept this from us. Indeed, You are the All-Hearing, the All-Knowing.",
            source = "Surah Al-Baqarah 2:127",
            suggestedCount = 7
        ),
        27 to NameDua(
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ خَشْيَتَكَ فِي الْغَيْبِ وَالشَّهَادَةِ",
            transliteration = "Allahumma inni as'aluka khashyataka fil-ghaybi wash-shahadah",
            meaning = "O Allah, I ask You for awareness and reverence of You in private and in public.",
            source = "Sunan An-Nasa'i 1305",
            suggestedCount = 7
        ),
        30 to NameDua(
            arabic = "رَبِّ إِنِّي لِمَا أَنزَلْتَ إِلَيَّ مِنْ خَيْرٍ فَقِيرٌ",
            transliteration = "Rabbi inni lima anzalta ilayya min khayrin faqir",
            meaning = "My Lord, indeed I am in urgent need of whatever good You send down to me.",
            source = "Surah Al-Qasas 28:24",
            suggestedCount = 11
        ),
        33 to NameDua(
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            transliteration = "SubhanAllahi wa bihamdihi, SubhanAllahil-'Azim",
            meaning = "Glory and praise be to Allah; glory be to Allah the Magnificent.",
            source = "Sahih Al-Bukhari 6406",
            suggestedCount = 33
        ),
        34 to NameDua(
            arabic = "اللَّهُمَّ إِنِّي ظَلَمْتُ نَفْسِي ظُلْمًا كَثِيرًا وَلَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنتَ فَاغْفِرْ لِي مَغْفِرَةً مِّنْ عِندِكَ وَارْحَمْنِي ۖ إِنَّكَ أَنتَ الْغَفُورُ الرَّحِيمُ",
            transliteration = "Allahumma inni zalamtu nafsi zulman kathiran wa la yaghfirudh-dhunuba illa Anta, faghfir li maghfiratan min 'indika warhamni innaka Antal-Ghafurur-Rahim",
            meaning = "O Allah, I have wronged myself greatly and none forgives sins except You. Grant me forgiveness from Yourself and have mercy on me; You are the All-Forgiving, the Merciful.",
            source = "Sahih Al-Bukhari 834",
            suggestedCount = 7
        ),
        35 to NameDua(
            arabic = "رَبِّ أَوْزِعْنِي أَنْ أَشْكُرَ نِعْمَتَكَ الَّتِي أَنْعَمْتَ عَلَيَّ وَعَلَىٰ وَالِدَيَّ",
            transliteration = "Rabbi awzi'ni an ashkura ni'matakallati an'amta 'alayya wa 'ala walidayya",
            meaning = "My Lord, inspire me to be grateful for Your favor which You bestowed upon me and my parents.",
            source = "Surah An-Naml 27:19",
            suggestedCount = 7
        ),
        38 to NameDua(
            arabic = "فَاللَّهُ خَيْرٌ حَافِظًا ۖ وَهُوَ أَرْحَمُ الرَّاحِمِينَ",
            transliteration = "Fallahu khayrun hafizan wa Huwa arhamur-rahimin",
            meaning = "Allah is the best Guardian, and He is the Most Merciful of the merciful.",
            source = "Surah Yusuf 12:64",
            suggestedCount = 7
        ),
        42 to NameDua(
            arabic = "اللَّهُمَّ اغْفِرْ لِي ذَنْبِي وَوَسِّعْ لِي فِي دَارِي وَبَارِكْ لِي فِي رِزْقِي",
            transliteration = "Allahummaghfir li dhanbi wa wassi' li fi dari wa barik li fi rizqi",
            meaning = "O Allah, forgive my sins, grant spaciousness in my home, and bless my provision.",
            source = "Sunan At-Tirmidhi 3500",
            suggestedCount = 7
        ),
        44 to NameDua(
            arabic = "رَبِّ هَبْ لِي مِن لَّدُنكَ ذُرِّيَّةً طَيِّبَةً ۖ إِنَّكَ سَمِيعُ الدُّعَاءِ",
            transliteration = "Rabbi hab li min ladunka dhurriyyatan tayyibatan innaka Sami'ud-du'a",
            meaning = "My Lord, grant me from Yourself a good, pure blessing; indeed, You are the Hearer of supplication.",
            source = "Surah Ali 'Imran 3:38",
            suggestedCount = 7
        ),
        46 to NameDua(
            arabic = "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا",
            transliteration = "Rabbana hab lana min azwajina wa dhurriyyatina qurrata a'yunin waj'alna lil-muttaqina imama",
            meaning = "Our Lord, grant us from our spouses and offspring comfort to our eyes and make us leaders for the righteous.",
            source = "Surah Al-Furqan 25:74",
            suggestedCount = 7
        ),
        47 to NameDua(
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ حُبَّكَ وَحُبَّ مَن يُحِبُّكَ وَالْعَمَلَ الَّذِي يُبَلِّغُنِي حُبَّكَ",
            transliteration = "Allahumma inni as'aluka hubbaka wa hubba man yuhibbuka wal-'amalalladhi yuballighuni hubbak",
            meaning = "O Allah, I ask You for Your love, the love of those who love You, and deeds that bring me to Your love.",
            source = "Sunan At-Tirmidhi 3490",
            suggestedCount = 7
        ),
        52 to NameDua(
            arabic = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
            transliteration = "HasbunAllahu wa ni'mal-Wakil",
            meaning = "Sufficient for us is Allah, and He is the best Disposer of affairs.",
            source = "Surah Ali 'Imran 3:173",
            suggestedCount = 11
        ),
        55 to NameDua(
            arabic = "أَنتَ وَلِيِّي فِي الدُّنْيَا وَالْآخِرَةِ ۖ تَوَفَّنِي مُسْلِمًا وَأَلْحِقْنِي بِالصَّالِحِينَ",
            transliteration = "Anta Waliyyi fid-dunya wal-akhirah, tawaffani musliman wa alhiqni bis-salihin",
            meaning = "You are my Protector in this world and the Hereafter. Cause me to die in submission to You and join me with the righteous.",
            source = "Surah Yusuf 12:101",
            suggestedCount = 7
        ),
        56 to NameDua(
            arabic = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ حَمْدًا كَثِيرًا طَيِّبًا مُبَارَكًا فِيهِ",
            transliteration = "Alhamdulillahi Rabbil-'alamin hamdan kathiran tayyiban mubarakan fih",
            meaning = "All praise belongs to Allah, Lord of all worlds—abundant, pure, and blessed praise.",
            source = "Sahih Al-Bukhari 799",
            suggestedCount = 11
        ),
        62 to NameDua(
            arabic = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ أَصْلِحْ لِي شَأْنِي كُلَّهُ وَلَا تَكِلْنِي إِلَىٰ نَفْسِي طَرْفَةَ عَيْنٍ",
            transliteration = "Ya Hayyu Ya Qayyum bi-rahmatika astaghith, aslih li sha'ni kullahu wa la takilni ila nafsi tarfata 'ayn",
            meaning = "O Ever-Living, O Sustainer, in Your mercy I seek relief; set right all of my affairs and do not leave me to myself even for the blink of an eye.",
            source = "Sunan An-Nasa'i al-Kubra 10330",
            suggestedCount = 7
        ),
        63 to NameDua(
            arabic = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ",
            transliteration = "Ya Hayyu Ya Qayyum bi-rahmatika astaghith",
            meaning = "O Ever-Living, O Self-Sustaining Supporter, in Your mercy I seek rescue and help.",
            source = "Sunan At-Tirmidhi 3524",
            suggestedCount = 11
        ),
        70 to NameDua(
            arabic = "اللَّهُمَّ اغْفِرْ لِي مَا قَدَّمْتُ وَمَا أَخَّرْتُ، أَنتَ الْمُقَدِّمُ وَأَنتَ الْمُؤَخِّرُ",
            transliteration = "Allahummaghfir li ma qaddamtu wa ma akhkhartu, Antal-Muqaddimu wa Antal-Mu'akhkhir",
            meaning = "O Allah, forgive my past and future slips; You are the Expediter and You are the Delayer.",
            source = "Sahih Muslim 771",
            suggestedCount = 7
        ),
        71 to NameDua(
            arabic = "اللَّهُمَّ خِرْ لِي وَاخْتَرْ لِي وَلَا تَكِلْنِي إِلَىٰ نَفْسِي",
            transliteration = "Allahumma khir li wakhtar li wa la takilni ila nafsi",
            meaning = "O Allah, decree goodness for me, choose what is best for me, and do not leave me to my own judgment.",
            source = "Sunan At-Tirmidhi 3516",
            suggestedCount = 7
        ),
        79 to NameDua(
            arabic = "وَتُبْ عَلَيْنَا ۖ إِنَّكَ أَنتَ التَّوَّابُ الرَّحِيمُ",
            transliteration = "Wa tub 'alayna innaka Antat-Tawwabur-Rahim",
            meaning = "And accept our repentance. Indeed, You are the Accepting of Repentance, the Merciful.",
            source = "Surah Al-Baqarah 2:128",
            suggestedCount = 11
        ),
        81 to NameDua(
            arabic = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
            transliteration = "Allahumma innaka 'Afuwwun tuhibbul-'afwa fa'fu 'anni",
            meaning = "O Allah, indeed You are Pardoning and love to pardon, so pardon me completely.",
            source = "Sunan At-Tirmidhi 3513",
            suggestedCount = 33
        ),
        83 to NameDua(
            arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            transliteration = "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan wa qina 'adhaban-nar",
            meaning = "Our Lord, grant us good in this world and good in the Hereafter, and protect us from the punishment of the Fire.",
            source = "Surah Al-Baqarah 2:201",
            suggestedCount = 7
        ),
        84 to NameDua(
            arabic = "يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            transliteration = "Ya Dhal-Jalali wal-Ikram",
            meaning = "O Possessor of Majesty and Honor (cling steadfastly to this invocation in du'a).",
            source = "Sunan At-Tirmidhi 3525",
            suggestedCount = 33
        ),
        87 to NameDua(
            arabic = "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ",
            transliteration = "Allahummakfini bi-halalika 'an haramika wa aghnini bi-fadlika 'amman siwak",
            meaning = "O Allah, suffice me with what You have made lawful over what You have forbidden, and enrich me by Your grace beyond need of anyone besides You.",
            source = "Sunan At-Tirmidhi 3563",
            suggestedCount = 7
        ),
        88 to NameDua(
            arabic = "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ",
            transliteration = "Allahummakfini bi-halalika 'an haramika wa aghnini bi-fadlika 'amman siwak",
            meaning = "O Allah, suffice me with lawful provision and enrich my soul by Your bounty alone.",
            source = "Sunan At-Tirmidhi 3563",
            suggestedCount = 7
        ),
        92 to NameDua(
            arabic = "اللَّهُمَّ اجْعَلْ فِي قَلْبِي نُورًا، وَفِي بَصَرِي نُورًا، وَفِي سَمْعِي نُورًا",
            transliteration = "Allahummaj'al fi qalbi nuran wa fi basari nuran wa fi sam'i nura",
            meaning = "O Allah, place light in my heart, light in my sight, and light in my hearing.",
            source = "Sahih Al-Bukhari 6316",
            suggestedCount = 7
        ),
        93 to NameDua(
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى",
            transliteration = "Allahumma inni as'alukal-huda wat-tuqa wal-'afafa wal-ghina",
            meaning = "O Allah, I ask You for guidance, mindfulness of You, chastity of heart, and contentment.",
            source = "Sahih Muslim 2721",
            suggestedCount = 7
        ),
        96 to NameDua(
            arabic = "رَبِّ لَا تَذَرْنِي فَرْدًا وَأَنتَ خَيْرُ الْوَارِثِينَ",
            transliteration = "Rabbi la tadharni fardan wa Anta khayrul-warithin",
            meaning = "My Lord, do not leave me alone without righteous support, and You are the best of inheritors.",
            source = "Surah Al-Anbiya 21:89",
            suggestedCount = 7
        ),
        97 to NameDua(
            arabic = "اللَّهُمَّ أَلْهِمْنِي رُشْدِي وَأَعِذْنِي مِنْ شَرِّ نَفْسِي",
            transliteration = "Allahumma alhimni rushdi wa a'idhni min sharri nafsi",
            meaning = "O Allah, inspire me with right guidance and protect me from the lower impulses of my own self.",
            source = "Sunan At-Tirmidhi 3483",
            suggestedCount = 7
        ),
        98 to NameDua(
            arabic = "رَبَّنَا أَفْرِغْ عَلَيْنَا صَبْرًا وَثَبِّتْ أَقْدَامَنَا",
            transliteration = "Rabbana afrigh 'alayna sabran wa thabbit aqdamana",
            meaning = "Our Lord, pour upon us steady patience and make our feet firm.",
            source = "Surah Al-Baqarah 2:250",
            suggestedCount = 7
        ),
        99 to NameDua(
            arabic = "لَا إِلَهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ",
            transliteration = "La ilaha illa Anta Subhanaka inni kuntu minaz-zalimin",
            meaning = "There is no deity except You; exalted are You above all imperfection. Indeed, I have been among the wrongdoers.",
            source = "Surah Al-Anbiya 21:87",
            suggestedCount = 33
        )
    )

    private fun categoryDua(category: NameCategory): NameDua = when (category) {
        NameCategory.MERCY_LOVE -> NameDua(
            arabic = "رَبَّنَا وَسِعْتَ كُلَّ شَيْءٍ رَّحْمَةً وَعِلْمًا فَاغْفِرْ لِلَّذِينَ تَابُوا وَاتَّبَعُوا سَبِيلَكَ",
            transliteration = "Rabbana wasi'ta kulla shay'in rahmatan wa 'ilman faghfir lilladhina tabu wattaba'u sabilak",
            meaning = "Our Lord, You have encompassed all things in mercy and knowledge, so forgive those who repent and follow Your path.",
            source = "Surah Ghafir 40:7",
            suggestedCount = 7
        )
        NameCategory.MAJESTY_POWER -> NameDua(
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الثَّبَاتَ فِي الْأَمْرِ وَالْعَزِيمَةَ عَلَى الرُّشْدِ",
            transliteration = "Allahumma inni as'alukath-thabata fil-amri wal-'azimata 'alar-rushd",
            meaning = "O Allah, I ask You for steadfastness in every affair and firm resolve upon right guidance.",
            source = "Sunan An-Nasa'i 1304",
            suggestedCount = 7
        )
        NameCategory.WISDOM_LIGHT -> NameDua(
            arabic = "اللَّهُمَّ أَرِنَا الْحَقَّ حَقًّا وَارْزُقْنَا اتِّبَاعَهُ، وَأَرِنَا الْبَاطِلَ بَاطِلًا وَارْزُقْنَا اجْتِنَابَهُ",
            transliteration = "Allahumma arinal-haqqa haqqan warzuqnattiba'ahu, wa arinal-batila batilan warzuqnajtinabah",
            meaning = "O Allah, show us truth clearly as truth and grant us the grace to follow it, and show us falsehood clearly and keep us away from it.",
            source = "Prophetic Wisdom Du'a",
            suggestedCount = 7
        )
        NameCategory.PROVISION_CARE -> NameDua(
            arabic = "اللَّهُمَّ بَارِكْ لَنَا فِيمَا رَزَقْتَنَا وَقِنَا عَذَابَ النَّارِ",
            transliteration = "Allahumma barik lana fima razaqtana wa qina 'adhaban-nar",
            meaning = "O Allah, bless us in whatever You have provided for us and protect us from hardship.",
            source = "Sunan At-Tirmidhi 3455",
            suggestedCount = 7
        )
        NameCategory.FORGIVENESS_PEACE -> NameDua(
            arabic = "رَبَّنَا اغْفِرْ لَنَا ذُنُوبَنَا وَإِسْرَافَنَا فِي أَمْرِنَا وَثَبِّتْ أَقْدَامَنَا",
            transliteration = "Rabbanaghfir lana dhunubana wa israfana fi amrina wa thabbit aqdamana",
            meaning = "Our Lord, forgive our sins and our excesses in our affairs, and make our footsteps firm.",
            source = "Surah Ali 'Imran 3:147",
            suggestedCount = 7
        )
        NameCategory.PROTECTION_WITNESS -> NameDua(
            arabic = "اللَّهُمَّ احْفَظْنِي مِنْ بَيْنِ يَدَيَّ وَمِنْ خَلْفِي وَعَنْ يَمِينِي وَعَنْ شِمَالِي وَمِنْ فَوْقِي",
            transliteration = "Allahummahfazni min bayni yadayya wa min khalfi wa 'an yamini wa 'an shimali wa min fawqi",
            meaning = "O Allah, guard me from in front of me, behind me, my right, my left, and above me.",
            source = "Sunan Abi Dawud 5074",
            suggestedCount = 7
        )
    }

    fun duaForName(name: AllahName): NameDua {
        return specificByNumber[name.number] ?: categoryDua(name.category)
    }
}
