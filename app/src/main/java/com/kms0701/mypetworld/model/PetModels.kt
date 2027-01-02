package com.kms0701.mypetworld.model

enum class PetSpecies(
    val displayName: String,
    val eggTitle: String,
    val eggSubtitle: String,
    val defaultName: String,
    val emoji: String,
    val suggestedNames: List<String>
) {
    PUPPY(
        displayName = "골든 강아지",
        eggTitle = "크림 점박이 알",
        eggSubtitle = "따뜻하고 포근한 온기가 느껴져요",
        defaultName = "초코",
        emoji = "🐶",
        suggestedNames = listOf("초코", "보리", "콩이", "두부", "몽이")
    ),
    CORGI(
        displayName = "웰시코기",
        eggTitle = "카라멜 식빵 알",
        eggSubtitle = "통통하고 활발한 기운이 넘쳐요",
        defaultName = "식빵이",
        emoji = "🐕",
        suggestedNames = listOf("식빵이", "코기", "호두", "쿠키", "땅콩")
    ),
    KITTY(
        displayName = "치즈 고양이",
        eggTitle = "복숭아 줄무늬 알",
        eggSubtitle = "살랑살랑 부드럽게 흔들려요",
        defaultName = "모찌",
        emoji = "🐱",
        suggestedNames = listOf("모찌", "나비", "치즈", "루나", "젤리")
    ),
    TUXEDO_CAT(
        displayName = "턱시도 고양이",
        eggTitle = "별빛 밤하늘 알",
        eggSubtitle = "반짝이는 눈빛이 숨어 있어요",
        defaultName = "까미",
        emoji = "🐈‍⬛",
        suggestedNames = listOf("까미", "오레오", "별이", "턱시", "네로")
    ),
    BUNNY(
        displayName = "토끼",
        eggTitle = "라벤더 하트 알",
        eggSubtitle = "달콤하고 포근한 향기가 나요",
        defaultName = "루비",
        emoji = "🐰",
        suggestedNames = listOf("루비", "솜이", "달이", "토토", "구름")
    ),
    HAMSTER(
        displayName = "햄스터",
        eggTitle = "해바라기씨 알",
        eggSubtitle = "사각사각 작은 소리가 들려요",
        defaultName = "햄찌",
        emoji = "🐹",
        suggestedNames = listOf("햄찌", "토리", "알밤", "푸딩", "방울")
    ),
    PANDA(
        displayName = "판다",
        eggTitle = "대나무 숲 알",
        eggSubtitle = "느긋하고 둥글둥글한 느낌이에요",
        defaultName = "바오",
        emoji = "🐼",
        suggestedNames = listOf("바오", "판판", "대나무", "둥이", "만두")
    ),
    FOX(
        displayName = "사막여우",
        eggTitle = "노을빛 주황 알",
        eggSubtitle = "복슬복슬한 꼬리가 살짝 보여요",
        defaultName = "여울",
        emoji = "🦊",
        suggestedNames = listOf("여울", "노을", "아롱", "루피", "자몽")
    ),
    PENGUIN(
        displayName = "아기 펭귄",
        eggTitle = "빙하 물방울 알",
        eggSubtitle = "시원하고 상쾌한 바람이 불어요",
        defaultName = "핑구",
        emoji = "🐧",
        suggestedNames = listOf("핑구", "뽀삐", "빙수", "아이스", "펭이")
    ),
    CHICK(
        displayName = "병아리",
        eggTitle = "햇살 노랑 알",
        eggSubtitle = "삐약삐약 귀여운 울음소리가 나요",
        defaultName = "삐약이",
        emoji = "🐣",
        suggestedNames = listOf("삐약이", "노랑이", "레몬", "병알", "햇살")
    )
}

enum class GrowthStage(
    val displayName: String,
    val minLevel: Int,
    val description: String,
    val badgeEmoji: String
) {
    BABY("아기", 1, "갓 알에서 깨어난 보들보들 아기 시절이에요.", "🍼"),
    CHILD("어린이", 3, "호기심이 가득하고 활발한 어린이로 자랐어요!", "🌱"),
    TEEN("청소년", 6, "눈빛이 반짝반짝! 씩씩한 청소년 펫이에요.", "⭐"),
    ADULT("성체", 9, "사랑으로 가득 자란 멋진 성체 펫이에요!", "👑"),
    LEGEND("전설", 15, "무지개빛 날개와 축복이 깃든 전설의 펫이에요!", "🌟");

    companion object {
        fun fromLevel(level: Int): GrowthStage = when {
            level >= LEGEND.minLevel -> LEGEND
            level >= ADULT.minLevel -> ADULT
            level >= TEEN.minLevel -> TEEN
            level >= CHILD.minLevel -> CHILD
            else -> BABY
        }
    }
}

enum class PetMood(val label: String, val emoji: String) {
    SICK("아파요! 치료가 필요해요", "🤒"),
    SLEEPING("꿀잠 자는 중", "💤"),
    HUNGRY("배가 고파요", "🍽️"),
    DIRTY("목욕하고 싶어요", "🫧"),
    SLEEPY("졸려요", "🥱"),
    HAPPY("최고로 행복해요!", "🥰"),
    CALM("기분이 좋아요", "😊")
}

enum class CareEffectType {
    NONE, EATING, BATHING, PETTING, SLEEPING, LEVEL_UP
}

enum class AccessorySlot(val label: String) {
    HAT("모자"),
    FACE("얼굴"),
    NECK("목/장식")
}

data class FoodItem(
    val id: String,
    val name: String,
    val emoji: String,
    val price: Int,
    val hungerGain: Int,
    val happinessGain: Int,
    val expGain: Int,
    val description: String,
    val isUnlimited: Boolean = false
)

data class AccessoryItem(
    val id: String,
    val name: String,
    val emoji: String,
    val slot: AccessorySlot,
    val price: Int,
    val description: String
)

data class RoomTheme(
    val id: String,
    val name: String,
    val emoji: String,
    val price: Int,
    val description: String
)

enum class MiniGameKind(val label: String) {
    MEMORY("카드 뒤집기"),
    NUMBER_GUESS("숫자 맞히기"),
    FRUIT_CATCH("과일 잡기"),
    OBSTACLE_DODGE("장애물 피하기")
}

data class PetState(
    val id: String,
    val species: PetSpecies,
    val name: String,
    val level: Int = 1,
    val exp: Int = 0,
    val hunger: Int = 80,
    val cleanliness: Int = 85,
    val energy: Int = 85,
    val happiness: Int = 80,
    val isSleeping: Boolean = false,
    val isSick: Boolean = false,
    val intelligence: Int = 5,
    val focus: Int = 5,
    val agility: Int = 5,
    val stamina: Int = 5,
    val equippedHatId: String? = null,
    val equippedFaceId: String? = null,
    val equippedNeckId: String? = null
) {
    val growthStage: GrowthStage get() = GrowthStage.fromLevel(level)
    val expToNextLevel: Int get() = 40 + (level - 1) * 25
    val codexKey: String get() = codexKeyFor(species, growthStage)
    val coinBonusPercent: Int get() = (level / 3) * 5

    // Capped 12-15% fair gameplay assists derived from pet stats
    val memoryPreviewBonusPercent: Int get() = ((intelligence / 100f) * 15f).toInt().coerceIn(0, 15)
    val numberRewardBonusPercent: Int get() = ((focus / 100f) * 15f).toInt().coerceIn(0, 15)
    val fruitBasketBonusPercent: Int get() = ((agility / 100f) * 12f).toInt().coerceIn(0, 12)
    val dodgeJumpBonusPercent: Int get() = ((stamina / 100f) * 12f).toInt().coerceIn(0, 12)

    val title: String
        get() = when {
            level >= 15 -> "🌟 전설의 수호자"
            level >= 9 -> "👑 최고의 파트너"
            level >= 5 -> "💛 단짝 친구"
            level >= 3 -> "🌱 호기심 탐험가"
            else -> "🐣 새싹 친구"
        }

    val mood: PetMood
        get() = when {
            isSick -> PetMood.SICK
            isSleeping -> PetMood.SLEEPING
            hunger < 30 -> PetMood.HUNGRY
            cleanliness < 30 -> PetMood.DIRTY
            energy < 25 -> PetMood.SLEEPY
            happiness >= 80 && hunger >= 60 && cleanliness >= 60 -> PetMood.HAPPY
            else -> PetMood.CALM
        }

    companion object {
        fun codexKeyFor(species: PetSpecies, stage: GrowthStage): String =
            "${species.name}_${stage.name}"
    }
}

data class MissionItem(
    val id: String,
    val title: String,
    val emoji: String,
    val current: Int,
    val target: Int,
    val rewardExp: Int,
    val rewardCoins: Int,
    val claimed: Boolean
) {
    val isCompleted: Boolean get() = current >= target
}

data class AchievementItem(
    val id: String,
    val title: String,
    val emoji: String,
    val description: String,
    val current: Int,
    val target: Int,
    val rewardCoins: Int,
    val unlocked: Boolean,
    val claimed: Boolean
)

data class LevelUpEvent(
    val petName: String,
    val oldLevel: Int,
    val newLevel: Int,
    val coinsBonus: Int,
    val evolvedTo: GrowthStage?,
    val milestoneGiftText: String?,
    val newTitle: String
)

data class GameSaveState(
    val pets: List<PetState> = emptyList(),
    val activePetId: String? = null,
    val coins: Int = 150,
    val foodInventory: Map<String, Int> = mapOf(
        "apple_snack" to 3,
        "strawberry_cake" to 1
    ),
    val ownedAccessories: Set<String> = emptySet(),
    val ownedRooms: Set<String> = setOf("sunny_room"),
    val selectedRoomId: String = "sunny_room",
    val unlockedCodex: Set<String> = emptySet(),
    val soundEnabled: Boolean = true,
    val bestFruitScore: Int = 0,
    val bestDodgeScore: Int = 0,
    val bestMemoryMoves: Int = 0,
    val memoryClears: Int = 0,
    val numberGuessWins: Int = 0,
    val bestNumberRound: Int = 0,
    val totalMiniGamesPlayed: Int = 0,
    val totalMiniGameCoinsEarned: Int = 0,
    val totalMiniGameExpEarned: Int = 0,
    val claimedAchievementIds: Set<String> = emptySet(),
    val expBoostCharges: Int = 0,
    val medicineCount: Int = 1,
    val careStreak: Int = 0,
    val missionFeedCount: Int = 0,
    val missionPetCount: Int = 0,
    val missionGameCount: Int = 0,
    val claimedMissionIds: Set<String> = emptySet(),
    val lastPetRewardMillis: Long = 0L,
    val lastSleepRewardMillis: Long = 0L,
    val lastEmergencyCureMillis: Long = 0L,
    val claimedMiniGameSessionIds: List<String> = emptyList(),
    val lastSavedAtMillis: Long = 0L
) {
    val activePet: PetState?
        get() = pets.firstOrNull { it.id == activePetId } ?: pets.firstOrNull()

    val achievements: List<AchievementItem>
        get() {
            val base = listOf(
                AchievementItem(
                    id = "ach_memory_genius",
                    title = "기억력 천재",
                    emoji = "🧠",
                    description = "카드 뒤집기 5회 클리어",
                    current = memoryClears.coerceAtMost(5),
                    target = 5,
                    rewardCoins = 100,
                    unlocked = memoryClears >= 5,
                    claimed = "ach_memory_genius" in claimedAchievementIds
                ),
                AchievementItem(
                    id = "ach_number_doctor",
                    title = "숫자 박사",
                    emoji = "🔢",
                    description = "숫자 맞히기 ROUND 5 도달",
                    current = bestNumberRound.coerceAtMost(5),
                    target = 5,
                    rewardCoins = 120,
                    unlocked = bestNumberRound >= 5,
                    claimed = "ach_number_doctor" in claimedAchievementIds
                ),
                AchievementItem(
                    id = "ach_fruit_master",
                    title = "과일 마스터",
                    emoji = "🍎",
                    description = "과일 잡기 350점 달성",
                    current = bestFruitScore.coerceAtMost(350),
                    target = 350,
                    rewardCoins = 120,
                    unlocked = bestFruitScore >= 350,
                    claimed = "ach_fruit_master" in claimedAchievementIds
                ),
                AchievementItem(
                    id = "ach_dodge_master",
                    title = "회피의 달인",
                    emoji = "🚀",
                    description = "장애물 피하기 600점 달성",
                    current = bestDodgeScore.coerceAtMost(600),
                    target = 600,
                    rewardCoins = 150,
                    unlocked = bestDodgeScore >= 600,
                    claimed = "ach_dodge_master" in claimedAchievementIds
                )
            )
            val unlockedBaseCount = base.count { it.unlocked }
            val champion = AchievementItem(
                id = "ach_champion",
                title = "미니게임 챔피언",
                emoji = "🏆",
                description = "위 4종 업적 모두 달성",
                current = unlockedBaseCount,
                target = 4,
                rewardCoins = 300,
                unlocked = unlockedBaseCount == 4,
                claimed = "ach_champion" in claimedAchievementIds
            )
            return base + champion
        }

    val missions: List<MissionItem>
        get() = listOf(
            MissionItem(
                id = "mission_feed",
                title = "먹이 3번 주기",
                emoji = "🍎",
                current = missionFeedCount.coerceAtMost(3),
                target = 3,
                rewardExp = 40,
                rewardCoins = 45,
                claimed = "mission_feed" in claimedMissionIds
            ),
            MissionItem(
                id = "mission_pet",
                title = "쓰다듬기 5번 하기",
                emoji = "❤️",
                current = missionPetCount.coerceAtMost(5),
                target = 5,
                rewardExp = 35,
                rewardCoins = 40,
                claimed = "mission_pet" in claimedMissionIds
            ),
            MissionItem(
                id = "mission_game",
                title = "미니게임 2번 플레이",
                emoji = "🎮",
                current = missionGameCount.coerceAtMost(2),
                target = 2,
                rewardExp = 55,
                rewardCoins = 65,
                claimed = "mission_game" in claimedMissionIds
            )
        )
}

object GameCatalog {
    val foods: List<FoodItem> = listOf(
        FoodItem(
            id = "basic_kibble",
            name = "기본 영양 사료",
            emoji = "🥣",
            price = 0,
            hungerGain = 22,
            happinessGain = 6,
            expGain = 10,
            description = "언제든 줄 수 있는 든든한 기본 사료",
            isUnlimited = true
        ),
        FoodItem(
            id = "apple_snack",
            name = "아삭아삭 사과",
            emoji = "🍎",
            price = 20,
            hungerGain = 30,
            happinessGain = 14,
            expGain = 18,
            description = "새콤달콤한 건강 간식"
        ),
        FoodItem(
            id = "carrot_muffin",
            name = "꿀 당근 머핀",
            emoji = "🧁",
            price = 35,
            hungerGain = 40,
            happinessGain = 18,
            expGain = 24,
            description = "폭신하고 달콤한 수제 머핀"
        ),
        FoodItem(
            id = "strawberry_cake",
            name = "딸기 생크림 케이크",
            emoji = "🍰",
            price = 55,
            hungerGain = 55,
            happinessGain = 28,
            expGain = 36,
            description = "행복도와 경험치가 쑥쑥 오르는 특식!"
        ),
        FoodItem(
            id = "rainbow_macaron",
            name = "무지개 마카롱",
            emoji = "🌈",
            price = 90,
            hungerGain = 70,
            happinessGain = 40,
            expGain = 55,
            description = "마법처럼 반짝이는 최고급 디저트"
        )
    )

    val accessories: List<AccessoryItem> = listOf(
        // Hats
        AccessoryItem("hat_ribbon", "분홍 리본", "🎀", AccessorySlot.HAT, 60, "사랑스러운 파스텔 리본"),
        AccessoryItem("hat_beret", "화가 베레모", "🎨", AccessorySlot.HAT, 80, "멋쟁이 예술가 베레모"),
        AccessoryItem("hat_straw", "햇살 밀짚모자", "👒", AccessorySlot.HAT, 95, "피크닉에 딱 맞는 밀짚모자"),
        AccessoryItem("hat_crown", "황금 왕관", "👑", AccessorySlot.HAT, 160, "반짝반짝 빛나는 왕관"),
        AccessoryItem("hat_wizard", "별빛 마법 모자", "🧙", AccessorySlot.HAT, 180, "별이 수놓아진 마법사 모자"),
        // Face
        AccessoryItem("face_glasses", "동그란 안경", "👓", AccessorySlot.FACE, 70, "똑똑해 보이는 동그란 안경"),
        AccessoryItem("face_sunglasses", "멋쟁이 선글라스", "🕶️", AccessorySlot.FACE, 110, "시크한 여름 선글라스"),
        AccessoryItem("face_star_blush", "별빛 볼 스티커", "✨", AccessorySlot.FACE, 85, "볼 위에서 반짝이는 별 스티커"),
        // Neck
        AccessoryItem("neck_scarf", "포근한 빨간 스카프", "🧣", AccessorySlot.NECK, 75, "따뜻하고 귀여운 빨간 스카프"),
        AccessoryItem("neck_bowtie", "민트 나비넥타이", "🎀", AccessorySlot.NECK, 90, "단정한 민트 나비넥타이"),
        AccessoryItem("neck_bell", "황금 방울 목걸이", "🔔", AccessorySlot.NECK, 120, "딸랑딸랑 귀여운 방울 목걸이")
    )

    val rooms: List<RoomTheme> = listOf(
        RoomTheme("sunny_room", "포근한 햇살 방", "☀️", 0, "따뜻한 아침 햇살이 드는 기본 방"),
        RoomTheme("cloud_room", "파스텔 구름 방", "☁️", 100, "몽글몽글 하늘빛 구름이 떠다니는 방"),
        RoomTheme("forest_room", "숲속 오두막", "🌲", 130, "초록 나무와 풀내음이 가득한 아지트"),
        RoomTheme("sakura_room", "벚꽃 정원", "🌸", 160, "분홍빛 벚꽃잎이 흩날리는 봄 정원"),
        RoomTheme("beach_room", "햇살 해변", "🏖️", 180, "파란 바다와 야자수가 있는 휴양지"),
        RoomTheme("space_room", "별빛 우주 방", "🌌", 220, "반짝이는 별과 행성이 떠 있는 우주")
    )

    fun foodById(id: String): FoodItem? = foods.firstOrNull { it.id == id }
    fun accessoryById(id: String): AccessoryItem? = accessories.firstOrNull { it.id == id }
    fun roomById(id: String): RoomTheme = rooms.firstOrNull { it.id == id } ?: rooms.first()
}
