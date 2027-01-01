package com.kms0701.mypetworld.model

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class PetTapMotion(
    val displayName: String,
    val emoji: String,
    val durationMs: Int = 760
) {
    JUMP_HIGH("깡충 하이 점프!", "🦘", 700),
    DOUBLE_HOP("톡톡 두 번 점프!", "🐰", 760),
    SPIN_360("빙글빙글 360도 회전!", "🌀", 780),
    WIGGLE_DANCE("신나는 좌우 댄스!", "💃", 860),
    HAPPY_SHAKE("기분 최고 부르르!", "🎉", 680),
    SQUISH_BOUNCE("말랑말랑 젤리 튕기기!", "🍡", 740),
    BACKFLIP("공중제비 턴!", "🤸", 820),
    HEART_FLOAT("하트 뿅뿅 둥실!", "💕", 860),
    SHY_BLUSH("수줍수줍 살랑!", "😳", 800),
    ZOOM_DASH("슝~ 좌우 질주!", "💨", 780),
    HEAD_TILT("갸우뚱 궁금해요!", "🤔", 820),
    BOW_GREET("공손하게 꾸벅 인사!", "🙇", 760),
    ROLL_OVER("데굴데굴 구르기!", "🛞", 860),
    MOONWALK("문워크 스텝!", "🕺", 860),
    SUPER_GROW("풍선처럼 빵빵!", "🎈", 760),
    TINY_PEEK("작아졌다가 까꿍!", "🫣", 780),
    WAVE_HELLO("반갑게 흔들흔들!", "👋", 780),
    STAR_BURST("별빛 팡팡 점프!", "⭐", 760),
    MUSIC_GROOVE("리듬 타기 둠칫!", "🎵", 860),
    TICKLE_GIGGLE("간지러워 까르르!", "😆", 740),
    DIZZY_WOBBLE("어질어질 흔들흔들!", "💫", 840),
    HERO_POSE("씩씩한 영웅 포즈!", "🦸", 820),
    RAINBOW_TWIRL("무지개빛 턴!", "🌈", 820),
    SNUGGLE_PURR("폭 안기기 애교!", "🥰", 840)
}

data class MotionTransform(
    val offsetX: Float = 0f,     // dp-scaled multiplier (-1..1)
    val offsetY: Float = 0f,     // dp-scaled multiplier (-1..1)
    val rotationZ: Float = 0f,   // degrees
    val scaleX: Float = 1f,
    val scaleY: Float = 1f
)

object PetMotionEvaluator {

    /**
     * Evaluates smooth GPU transform parameters for a given [motion] at normalized progress [p] in 0f..1f.
     */
    fun evaluate(motion: PetTapMotion, p: Float): MotionTransform {
        val t = p.coerceIn(0f, 1f)
        val pi = PI.toFloat()
        val bell = sin(t * pi) // 0 -> 1 -> 0

        return when (motion) {
            PetTapMotion.JUMP_HIGH -> {
                val y = -bell * 1.15f
                val sx = 1f - bell * 0.12f
                val sy = 1f + bell * 0.16f
                MotionTransform(offsetY = y, scaleX = sx, scaleY = sy)
            }

            PetTapMotion.DOUBLE_HOP -> {
                val hop = abs(sin(t * 2f * pi))
                MotionTransform(
                    offsetY = -hop * 0.78f,
                    scaleX = 1f - hop * 0.08f,
                    scaleY = 1f + hop * 0.12f
                )
            }

            PetTapMotion.SPIN_360 -> {
                MotionTransform(
                    offsetY = -bell * 0.45f,
                    rotationZ = t * 360f
                )
            }

            PetTapMotion.WIGGLE_DANCE -> {
                val wave = sin(t * 4f * pi) * (1f - t * 0.2f)
                MotionTransform(
                    offsetX = wave * 0.42f,
                    offsetY = -abs(wave) * 0.24f,
                    rotationZ = wave * 18f
                )
            }

            PetTapMotion.HAPPY_SHAKE -> {
                val jitter = sin(t * 10f * pi) * bell
                MotionTransform(
                    offsetX = jitter * 0.22f,
                    rotationZ = jitter * 9f,
                    scaleX = 1f + bell * 0.08f,
                    scaleY = 1f + bell * 0.08f
                )
            }

            PetTapMotion.SQUISH_BOUNCE -> {
                val jelly = sin(t * 3f * pi) * (1f - t * 0.35f)
                MotionTransform(
                    offsetY = if (jelly < 0f) -jelly * 0.22f else -jelly * 0.30f,
                    scaleX = 1f + jelly * 0.28f,
                    scaleY = 1f - jelly * 0.24f
                )
            }

            PetTapMotion.BACKFLIP -> {
                MotionTransform(
                    offsetY = -bell * 1.10f,
                    rotationZ = -t * 360f,
                    scaleX = 1f - bell * 0.08f,
                    scaleY = 1f + bell * 0.08f
                )
            }

            PetTapMotion.HEART_FLOAT -> {
                MotionTransform(
                    offsetX = sin(t * 2f * pi) * 0.16f,
                    offsetY = -bell * 0.72f,
                    rotationZ = sin(t * 2f * pi) * 8f,
                    scaleX = 1f + bell * 0.06f,
                    scaleY = 1f + bell * 0.06f
                )
            }

            PetTapMotion.SHY_BLUSH -> {
                MotionTransform(
                    offsetY = bell * 0.15f,
                    rotationZ = sin(t * 3f * pi) * 10f,
                    scaleX = 1f - bell * 0.10f,
                    scaleY = 1f - bell * 0.10f
                )
            }

            PetTapMotion.ZOOM_DASH -> {
                val dash = sin(t * 2f * pi)
                MotionTransform(
                    offsetX = dash * 1.05f,
                    rotationZ = dash * 16f,
                    scaleX = 1f + abs(dash) * 0.14f,
                    scaleY = 1f - abs(dash) * 0.10f
                )
            }

            PetTapMotion.HEAD_TILT -> {
                MotionTransform(
                    offsetX = bell * 0.12f,
                    rotationZ = bell * 24f
                )
            }

            PetTapMotion.BOW_GREET -> {
                MotionTransform(
                    offsetY = bell * 0.26f,
                    rotationZ = bell * 14f,
                    scaleX = 1f + bell * 0.12f,
                    scaleY = 1f - bell * 0.18f
                )
            }

            PetTapMotion.ROLL_OVER -> {
                val slide = sin(t * 2f * pi)
                MotionTransform(
                    offsetX = slide * 0.72f,
                    offsetY = bell * 0.12f,
                    rotationZ = slide * 360f
                )
            }

            PetTapMotion.MOONWALK -> {
                val glide = sin(t * 2f * pi)
                val step = abs(sin(t * 6f * pi))
                MotionTransform(
                    offsetX = -glide * 0.65f,
                    offsetY = -step * 0.18f,
                    rotationZ = -glide * 10f
                )
            }

            PetTapMotion.SUPER_GROW -> {
                MotionTransform(
                    offsetY = -bell * 0.18f,
                    scaleX = 1f + bell * 0.34f,
                    scaleY = 1f + bell * 0.34f
                )
            }

            PetTapMotion.TINY_PEEK -> {
                val scale = if (t < 0.55f) {
                    1f - sin((t / 0.55f) * pi) * 0.34f
                } else {
                    1f + sin(((t - 0.55f) / 0.45f) * pi) * 0.22f
                }
                MotionTransform(
                    offsetY = if (t < 0.55f) 0.22f * sin((t / 0.55f) * pi) else -0.30f * sin(((t - 0.55f) / 0.45f) * pi),
                    scaleX = scale,
                    scaleY = scale
                )
            }

            PetTapMotion.WAVE_HELLO -> {
                val wave = sin(t * 5f * pi) * bell
                MotionTransform(
                    offsetY = -bell * 0.36f,
                    rotationZ = wave * 20f
                )
            }

            PetTapMotion.STAR_BURST -> {
                MotionTransform(
                    offsetY = -bell * 0.85f,
                    rotationZ = sin(t * 2f * pi) * 14f,
                    scaleX = 1f + bell * 0.15f,
                    scaleY = 1f + bell * 0.15f
                )
            }

            PetTapMotion.MUSIC_GROOVE -> {
                val beat = abs(sin(t * 3f * pi))
                MotionTransform(
                    offsetX = sin(t * 3f * pi) * 0.25f,
                    offsetY = -beat * 0.32f,
                    rotationZ = sin(t * 3f * pi) * 14f,
                    scaleX = 1f + (1f - beat) * 0.12f,
                    scaleY = 1f - (1f - beat) * 0.10f
                )
            }

            PetTapMotion.TICKLE_GIGGLE -> {
                val giggle = sin(t * 8f * pi) * bell
                MotionTransform(
                    offsetY = -abs(giggle) * 0.28f,
                    rotationZ = giggle * 15f,
                    scaleX = 1f + giggle * 0.12f,
                    scaleY = 1f - giggle * 0.10f
                )
            }

            PetTapMotion.DIZZY_WOBBLE -> {
                MotionTransform(
                    offsetX = sin(t * 2f * pi) * 0.45f,
                    offsetY = (1f - cos(t * 4f * pi)) * -0.14f,
                    rotationZ = sin(t * 2f * pi) * 26f
                )
            }

            PetTapMotion.HERO_POSE -> {
                val lift = sin(t * pi)
                MotionTransform(
                    offsetY = -lift * 0.90f,
                    rotationZ = -lift * 8f,
                    scaleX = 1f + lift * 0.18f,
                    scaleY = 1f + lift * 0.20f
                )
            }

            PetTapMotion.RAINBOW_TWIRL -> {
                MotionTransform(
                    offsetX = sin(t * 2f * pi) * 0.32f,
                    offsetY = -bell * 0.78f,
                    rotationZ = t * 360f,
                    scaleX = 1f + bell * 0.12f,
                    scaleY = 1f + bell * 0.12f
                )
            }

            PetTapMotion.SNUGGLE_PURR -> {
                MotionTransform(
                    offsetY = bell * 0.18f,
                    rotationZ = sin(t * 2f * pi) * 12f,
                    scaleX = 1f + bell * 0.16f,
                    scaleY = 1f - bell * 0.12f
                )
            }
        }
    }
}
