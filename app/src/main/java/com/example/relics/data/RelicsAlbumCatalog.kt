package com.example.relics.data

import androidx.compose.runtime.Immutable
import com.example.relics.model.CardRarity
import com.example.relics.model.CurrencyType
import com.example.relics.model.PackType

@Immutable
data class AlbumSetSpec(
    val setId: String,
    val order: Int,
    val titleAr: String,
    val titleEn: String,
    val iconAssetPath: String,
    val rewardRa: Int = 450,
    val rewardRs: Int = 20
)

@Immutable
data class AlbumCardSpec(
    val cardId: String,
    val setId: String,
    val slot: Int,
    val rarity: CardRarity,
    val nameAr: String,
    val nameEn: String,
    val loreAr: String,
    val loreEn: String,
    val assetPath: String,
    val hasAnimatedGlow: Boolean = rarity == CardRarity.LEGENDARY || rarity == CardRarity.ROYAL
)

@Immutable
data class AlbumPackSpec(
    val packType: PackType,
    val titleAr: String,
    val titleEn: String,
    val cardCount: Int,
    val guaranteedMinRarity: CardRarity,
    val currency: CurrencyType,
    val price: Int,
    val closedAssetPath: String,
    val openingAssetPath: String,
    val openedAssetPath: String
)

object RelicsAlbumCatalog {
    const val SEASON_ID = "season_01_save_the_king"
    const val DAILY_TRADE_CAP = 5

    fun duplicateShardsGain(rarity: CardRarity): Int = when (rarity) {
        CardRarity.COMMON -> 5
        CardRarity.RARE -> 12
        CardRarity.EPIC -> 25
        CardRarity.LEGENDARY -> 50
        CardRarity.ROYAL -> 90
    }

    fun craftCostShards(rarity: CardRarity): Int = when (rarity) {
        CardRarity.COMMON -> 20
        CardRarity.RARE -> 45
        CardRarity.EPIC -> 90
        CardRarity.LEGENDARY -> 180
        CardRarity.ROYAL -> 350
    }

    fun frameLayerPath(rarity: CardRarity): String =
        "relics_album/frames/${rarity.name.lowercase()}/frame_${rarity.name.lowercase()}.png"

    val CARD_BACK_ASSET_PATH = "relics_album/card_backs/card_back_royal.png"

    val PACKS: List<AlbumPackSpec> = listOf(
        AlbumPackSpec(
            packType = PackType.BRONZE,
            titleAr = "حزمة برونزية",
            titleEn = "Bronze Pack",
            cardCount = 3,
            guaranteedMinRarity = CardRarity.COMMON,
            currency = CurrencyType.RA,
            price = 250,
            closedAssetPath = "relics_album/packs/pack_bronze_closed.png",
            openingAssetPath = "relics_album/packs/pack_bronze_opening.png",
            openedAssetPath = "relics_album/packs/pack_bronze_opened.png"
        ),
        AlbumPackSpec(
            packType = PackType.SILVER,
            titleAr = "حزمة فضية",
            titleEn = "Silver Pack",
            cardCount = 5,
            guaranteedMinRarity = CardRarity.RARE,
            currency = CurrencyType.RA,
            price = 600,
            closedAssetPath = "relics_album/packs/pack_silver_closed.png",
            openingAssetPath = "relics_album/packs/pack_silver_opening.png",
            openedAssetPath = "relics_album/packs/pack_silver_opened.png"
        ),
        AlbumPackSpec(
            packType = PackType.ROYAL,
            titleAr = "حزمة ملكية",
            titleEn = "Royal Pack",
            cardCount = 7,
            guaranteedMinRarity = CardRarity.EPIC,
            currency = CurrencyType.RS,
            price = 65,
            closedAssetPath = "relics_album/packs/pack_royal_closed.png",
            openingAssetPath = "relics_album/packs/pack_royal_opening.png",
            openedAssetPath = "relics_album/packs/pack_royal_opened.png"
        ),
        AlbumPackSpec(
            packType = PackType.LEGENDS,
            titleAr = "حزمة الأساطير",
            titleEn = "Legends Pack",
            cardCount = 5,
            guaranteedMinRarity = CardRarity.LEGENDARY,
            currency = CurrencyType.RS,
            price = 110,
            closedAssetPath = "relics_album/packs/pack_legends_closed.png",
            openingAssetPath = "relics_album/packs/pack_legends_opening.png",
            openedAssetPath = "relics_album/packs/pack_legends_opened.png"
        )
    )

    val SETS: List<AlbumSetSpec> = listOf(
        AlbumSetSpec("set_01", 1, "العرش الملكي", "The Royal Throne", "relics_album/set_icons/set_01_icon.png"),
        AlbumSetSpec("set_02", 2, "حراس المملكة", "Guardians of the Kingdom", "relics_album/set_icons/set_02_icon.png"),
        AlbumSetSpec("set_03", 3, "أسرار القلعة", "Castle Secrets", "relics_album/set_icons/set_03_icon.png"),
        AlbumSetSpec("set_04", 4, "الآثار الملكية القديمة", "Ancient Royal Relics", "relics_album/set_icons/set_04_icon.png"),
        AlbumSetSpec("set_05", 5, "مخلوقات الظلال", "Creatures of Shadow", "relics_album/set_icons/set_05_icon.png"),
        AlbumSetSpec("set_06", 6, "كنوز المملكة", "Kingdom Treasures", "relics_album/set_icons/set_06_icon.png"),
        AlbumSetSpec("set_07", 7, "الأراضي الشمالية", "Northern Lands", "relics_album/set_icons/set_07_icon.png"),
        AlbumSetSpec("set_08", 8, "الغابة المسحورة", "Enchanted Forest", "relics_album/set_icons/set_08_icon.png"),
        AlbumSetSpec("set_09", 9, "الأسلحة الأسطورية", "Legendary Weapons", "relics_album/set_icons/set_09_icon.png"),
        AlbumSetSpec("set_10", 10, "السلالة الملكية", "The Royal Bloodline", "relics_album/set_icons/set_10_icon.png"),
        AlbumSetSpec("set_11", 11, "حرب الإنقاذ", "The Rescue War", "relics_album/set_icons/set_11_icon.png"),
        AlbumSetSpec("set_12", 12, "السر الأخير", "The Final Secret", "relics_album/set_icons/set_12_icon.png")
    )

    private val rawCardEntries: List<Triple<String, Pair<String, String>, Pair<String, String>>> = listOf(
        // Set 01: The Royal Throne
        Triple("set_01", "تاج الفجر الذهبي" to "Crown of Golden Dawn", "تاج الملوك الذي يُضاء عند الفجر ليحرس المملكة." to "Forged in dawnfire to watch over the realm."),
        Triple("set_01", "عرش العقيق" to "Garnet Sovereign Seat", "مقعد الحكم المنحوت من حجر العقيق الملكي." to "Carved from deep crimson royal garnet stone."),
        Triple("set_01", "راية الأسد الأبدي" to "Banner of the Eternal Lion", "راية الشرف التي لم تنكسر في الحصار." to "Honor standard unbroken across seven sieges."),
        Triple("set_01", "صولجان البلاط" to "High Court Scepter", "رمز القيادة الحكيمة في قاعة العرش." to "Symbol of wise command in the throne hall."),
        Triple("set_01", "ختم المرسوم الأعظم" to "Grand Decree Seal", "الختم الذهبي الذي تُصدَّق به المعاهدات." to "Golden signet sealing every royal treaty."),
        Triple("set_01", "قلب العرش النابض" to "Beating Heart of the Throne", "جوهرة العرش السرية التي تحفظ قوة الملك." to "The throne's hidden gem guarding the King's soul."),

        // Set 02: Guardians of the Kingdom
        Triple("set_02", "فارس البوابة الأولى" to "Gatewarden Paladin", "الحارس الصامد عند أسوار القلعة الخارجية." to "Steadfast defender of the outer bastion gates."),
        Triple("set_02", "حارسة البرج الشرقي" to "Eastern Spire Sentinel", "ترقب الأفق بحثاً عن أي غزاة ليليين." to "Watches the eastern horizon through midnight mists."),
        Triple("set_02", "نقيب الحرس الفضي" to "Silverguard Captain", "يقود فيالق الدفاع عند كل نداء إنقاذ." to "Leads the silver legions at every rescue call."),
        Triple("set_02", "كاهن الدرع المقدس" to "Runeshield Keeper", "يمنح دروع القلعة حماية من اللهب." to "Wards the citadel shields against siege fire."),
        Triple("set_02", "ساحرة الفجر الأزرق" to "Sapphire Dawn Mage", "تحول الشرار السحري إلى عاصفة واقية." to "Shapes arcane sparks into protective tempests."),
        Triple("set_02", "قائد الحرس الملكي" to "Grand Royal Commander", "الحامي الأوفى الذي أقسم على إنقاذ الملك." to "Sworn champion vowed to rescue the Sovereign."),

        // Set 03: Castle Secrets
        Triple("set_03", "مفتاح الممر المخفي" to "Hidden Passage Key", "يفتح السراديب السرية أسفل القلعة." to "Unlocks forgotten corridors beneath the keep."),
        Triple("set_03", "فانوس السرداب" to "Catacomb Lantern", "لا ينطفئ نوره مهما اشتدت الرياح." to "Its azure flame endures every cavern gale."),
        Triple("set_03", "مكتبة الأسرار" to "Archive of Whispers", "مخطوطات قديمة تروي أسرار التأسيس." to "Ancient scrolls telling of the castle's founding."),
        Triple("set_03", "ساعة البندول السحرية" to "Arcane Pendulum Clock", "تقيس نبض السحر داخل الأبراج العالية." to "Measures the pulse of magic inside high spires."),
        Triple("set_03", "مرآة الكشف" to "Mirror of True Sight", "تكشف الممرات الوهمية والأفخاخ." to "Reveals illusionary walls and hidden traps."),
        Triple("set_03", "غرفة القلب المحصنة" to "Sanctum of the Vault", "أعمق حجرة سرية خُبئ فيها أمل الملك." to "The deepest chamber guarding the King's hope."),

        // Set 04: Ancient Royal Relics
        Triple("set_04", "كأس الخلود" to "Chalice of Eternity", "كأس بلوري يعيد الهمة لأبطال الإنقاذ." to "Crystal chalice restoring strength to heroes."),
        Triple("set_04", "بوصلة الأسلاف" to "Ancestral Star Compass", "تشير دائماً نحو الكنز الأقدم." to "Points unerringly toward ancient vaults."),
        Triple("set_04", "سوار الياقوت القديم" to "Elder Ruby Bracer", "منقوش برموز الملوك الأوائل." to "Engraved with sigils of the founding kings."),
        Triple("set_04", "جرّة الأطياف" to "Vessel of Starlight", "تحتجز ضوء القمر لإنارة المعارك." to "Holds captured moonlight for night battles."),
        Triple("set_04", "لوح النبوءة" to "Prophecy Tablet", "حجر منقوش ينبئ بيوم خلاص الملك." to "Carved stone foretelling the King's rescue."),
        Triple("set_04", "جوهرة العصر الذهبي" to "Relic of the First Era", "أعظم أثر صُمم في فجر السلالة." to "Greatest artifact forged at the dawn of the line."),

        // Set 05: Creatures of Shadow
        Triple("set_05", "خفاش السرداب" to "Crypt Wing", "يجوب الأبراج المهجورة عند الغسق." to "Haunts abandoned belfries after twilight."),
        Triple("set_05", "ذئب الضباب" to "Mistfang Wolf", "صياد صامت يتحرك بين الأشواك." to "Silent hunter stalking the obsidian thickets."),
        Triple("set_05", "حارس الفحم المشتعل" to "Cinder Gargoyle", "تمثال حجري يستيقظ عند الخطر." to "Stone sentinel awakening at the sound of battle."),
        Triple("set_05", "أفعى السم الأزرق" to "Cobalt Viper", "تراوغ الأقفال وتحرس صناديق الظل." to "Coils around locked chests in the shadow hall."),
        Triple("set_05", "تنين الرماد" to "Ashen Drake", "ينفث جمراً يحاصر مداخل القلعة." to "Breathes hot embers across the outer bridges."),
        Triple("set_05", "لورد الظلال المتوّج" to "Crowned Shadow Sovereign", "قائد القوى التي تحاول إيقاف حملة الإنقاذ." to "Master of the dark siege blocking the rescue."),

        // Set 06: Kingdom Treasures
        Triple("set_06", "كيس الدنانير الذهبية" to "Treasury Coin Pouch", "محمل بقطع RA المصكوكة حديثاً." to "Brimming with freshly minted RA royal gold."),
        Triple("set_06", "عقد الزمرد النفيس" to "Emerald Royal Necklace", "هدية ملكية لا تُقدر بثمن." to "Priceless emerald jewel from the palace vault."),
        Triple("set_06", "صندوق الياقوت المقفل" to "Locked Ruby Coffer", "يحتاج لمفاتيح خاصة لفتحه في الساحة." to "Requires master keys to open in the arena."),
        Triple("set_06", "تمثال العنقاء الذهبي" to "Golden Phoenix Idol", "يرمز إلى النهوض بعد كل هزيمة." to "Symbol of rising victorious from any trial."),
        Triple("set_06", "خزنة التاج الماسي" to "Diamond Crown Strongbox", "تضم جواهر RS النادرة والمحفوظة." to "Guards rare RS gems inside reinforced steel."),
        Triple("set_06", "تاج الكنز الإمبراطوري" to "Imperial Hoard Crown", "ذروة ثروات القصر المفقودة." to "Pinnacle of the lost royal treasury."),

        // Set 07: Northern Lands
        Triple("set_07", "تلة الصقيع" to "Frostcrest Ridge", "قمم جليدية تتلألأ تحت الشفق القطبي." to "Glacial peaks shimmering beneath polar lights."),
        Triple("set_07", "منارة الشمال" to "Northwatch Beacon", "ترشد القوافل وسط العواصف الثلجية." to "Guides rescue convoys through howling blizzards."),
        Triple("set_07", "دب الجليد المدرّع" to "Armored Frostbear", "مخلوق قوي يحرس المعابر المتجمدة." to "Mighty beast guarding the frozen passes."),
        Triple("set_07", "بلورة الشفق" to "Aurora Crystal", "تخزن ألوان السماء الشمالية داخلها." to "Captures the dancing ribbons of aurora sky."),
        Triple("set_07", "سفينة الفايكنج الملكية" to "Royal Longship", "شقت البحار المتجمدة لإغاثة القصر." to "Sailed icy seas bringing northern aid."),
        Triple("set_07", "عاصفة القلب القطبي" to "Glacial Heart Tempest", "سحر جليدي يُجمّد جيوش العدو." to "Primal frost magic halting advancing foes."),

        // Set 08: Enchanted Forest
        Triple("set_08", "زهرة القمر المضيئة" to "Luminous Moonbloom", "تتفتح ليلاً لتكشف المسارات الآمنة." to "Blooms at midnight to light safe forest paths."),
        Triple("set_08", "حارس السنديان" to "Oakheart Warden", "شجرة عملاقة تحمي مداخل الوادي الأخضر." to "Ancient treant shielding the emerald glade."),
        Triple("set_08", "أيل الزمرد" to "Emerald Stag", "يركض بسرعة البرق حاملاً رسائل الملك." to "Swift stag carrying royal dispatches."),
        Triple("set_08", "فانوس الجنيات" to "Sylvan Wisp Lantern", "تنسج أرواح الغابة نورها لإرشاد الأبطال." to "Woodland wisps weaving light for travelers."),
        Triple("set_08", "بركة الشفاء القديمة" to "Fountain of Renewal", "مياه صافية تزيل التعب واللعنات." to "Pure waters cleansing curses from the tired."),
        Triple("set_08", "روح الغابة العليا" to "Sovereign of the Canopy", "حامية الحياة في قلب الغابة المسحورة." to "Eternal spirit ruling the enchanted canopy."),

        // Set 09: Legendary Weapons
        Triple("set_09", "خنجر العاصفة" to "Tempest Dagger", "خفيف وسريع كالريح بين الجواهر." to "Swift as gale winds slicing through barriers."),
        Triple("set_09", "قوس النجوم" to "Starlight Longbow", "سهامه المضيئة لا تخطئ الهدف أبداً." to "Luminous arrows that never miss their mark."),
        Triple("set_09", "مطرقة القلعة الكبرى" to "Great Siege Hammer", "تحطم الصخور والأقفال بضربة واحدة." to "Shatters stone barriers in a single strike."),
        Triple("set_09", "فأس البرق الذهبي" to "Stormforged Battleaxe", "يستدعي الرعد عند ملامسة الدروع." to "Calls down thunder upon every shield impact."),
        Triple("set_09", "رمح الفجر المشتعل" to "Sunfire Lance", "يخترق صفوف الظلال بضوء ساطع." to "Pierces shadow lines with blazing dawnfire."),
        Triple("set_09", "سيف إنقاذ الملك" to "Blade of the King's Rescue", "السيف الملكي الأعظم الذي حرر العرش." to "The supreme royal sword that freed the throne."),

        // Set 10: The Royal Bloodline
        Triple("set_10", "الأمير الشجاع" to "Prince of the Bastion", "تقدم الصفوف لجمع شمل المملكة." to "Stepped forward to rally the divided realm."),
        Triple("set_10", "أميرة الزمرد" to "Emerald Princess", "قادت فرق الاستطلاع عبر الغابات." to "Led scouting corps through the wild woods."),
        Triple("set_10", "الأمير الحكيم" to "Scholar Regent", "فك رموز الخرائط والأسرار المفقودة." to "Deciphered lost maps and fortress secrets."),
        Triple("set_10", "ملكة النور" to "Queen of Radiance", "ثبّتت القلعة بصبرها وحكمتها." to "Anchored the citadel with unwavering wisdom."),
        Triple("set_10", "الجد المؤسس" to "Founding Patriarch", "من بنى الأسوار التي صمدت لقرون." to "Builder of walls that stood for centuries."),
        Triple("set_10", "الملك المنقَذ" to "The Rescued Sovereign", "عودة الملك إلى عرشه مكللاً بالمجد." to "The King restored to the throne in triumph."),

        // Set 11: The Rescue War
        Triple("set_11", "نفير الحشد" to "Warhorn of Unity", "صوته جمع كل التحالفات في ساعة واحدة." to "Its call united every clan in a single hour."),
        Triple("set_11", "منجنيق التحرير" to "Liberation Trebuchet", "فتح الثغرة الأولى في حصار الظلام." to "Breached the first wall of the dark siege."),
        Triple("set_11", "كسر الطوق الحديدي" to "Breaking the Iron Ring", "اندفاع الفرسان عبر بوابة النار." to "Cavalry surge bursting through the gate of flame."),
        Triple("set_11", "حصار القلعة المشتعلة" to "Siege of the Burning Keep", "أشرس معركة لإطفاء نيران البرج." to "Fiercest battle to douse the burning towers."),
        Triple("set_11", "تحالف الممالك السبع" to "Pact of Seven Crowns", "اتحد ملوك السلالات لإنقاذ العرش." to "Seven rulers joined shields to save the throne."),
        Triple("set_11", "النصر الحاسم" to "The Decisive Triumph", "لحظة رفع الراية الذهبية فوق القصر." to "The moment gold banners rose over the palace."),

        // Set 12: The Final Secret
        Triple("set_12", "الشظية الأولى" to "The First Shard", "جزء من القوة الكامنة تحت غرفة العرش." to "Fragment of power sleeping beneath the throne."),
        Triple("set_12", "مخطوطة البوابة" to "Cipher of the Vault Gate", "تشير إلى ختم لا يفتحه إلا سبعة أبطال." to "Describes a seal opened only by united heroes."),
        Triple("set_12", "نجمة التوازن" to "Star of Equilibrium", "تحفظ توازن RS و RA في أرجاء المملكة." to "Balances RS and RA energy across the kingdom."),
        Triple("set_12", "القبة النجمية الخفية" to "Hidden Celestial Dome", "مرصد قديم يراقب المواسم القادمة." to "Ancient observatory watching future seasons."),
        Triple("set_12", "قلب الأثر الأسمى" to "Heart of the Supreme Relic", "ينبض بطاقة كل أثر جُمع في الموسم." to "Pulses with every relic restored this season."),
        Triple("set_12", "عهد الموسم الثاني" to "Oath of Season Two", "بوابة السر الأخير الذي يمهد للمغامرة التالية." to "The final secret unveiling the next great chapter.")
    )

    val CARDS: List<AlbumCardSpec> = run {
        val raritiesPattern = listOf(
            CardRarity.COMMON,
            CardRarity.COMMON,
            CardRarity.RARE,
            CardRarity.EPIC,
            CardRarity.LEGENDARY,
            CardRarity.ROYAL
        )
        rawCardEntries.mapIndexed { globalIdx, entry ->
            val setIdx = globalIdx / 6
            val slot = (globalIdx % 6) + 1
            val setId = entry.first
            val rarity = if (setIdx >= 10 && slot == 5) CardRarity.LEGENDARY else raritiesPattern[slot - 1]
            val cardId = "${setId}_c0$slot"
            AlbumCardSpec(
                cardId = cardId,
                setId = setId,
                slot = slot,
                rarity = rarity,
                nameAr = entry.second.first,
                nameEn = entry.second.second,
                loreAr = entry.third.first,
                loreEn = entry.third.second,
                assetPath = "relics_album/album/cards/$setId/$cardId.png"
            )
        }
    }

    val CARDS_BY_ID: Map<String, AlbumCardSpec> = CARDS.associateBy { it.cardId }

    fun cardsForSet(setId: String): List<AlbumCardSpec> = CARDS.filter { it.setId == setId }
}
