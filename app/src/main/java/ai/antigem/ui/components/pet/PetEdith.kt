package ai.antigem.ui.components.pet

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * EDITH: a cheerful pixel tech genius with a high pink bun, cyan glasses and a blue jumpsuit. Her heads-up glasses
 * flash and scan while the agent works. Signature move: "Heads-Up Scan" (a scan line sweeps the glasses, target
 * reticles lock on, then a happy hop).
 */
internal class EdithArt(d: Float, palette: Int) : PetArt(d) {
    private val ink: Color
    private val hair: Color
    private val hairDark: Color
    private val cyan: Color
    private val cyanLight: Color
    private val skin: Color
    private val suit: Color
    private val suitDark: Color
    private val eye: Color
    private val blush = Color(0xFFFF7DA8)
    private val pinkSpark = Color(0xFFFF8FD8)
    private val u = 0.108f * r

    private val cupcakeWrapper = Path()
    private val headSp: PixelSprite
    private val torsoSp: PixelSprite
    private val armSp: PixelSprite
    private val legSp: PixelSprite

    init {
        when (palette) {
            1 -> { ink = Color(0xFF1B0B3B); hair = Color(0xFFB26BFF); hairDark = Color(0xFF7E3FD6); cyan = Color(0xFFFF8FD8); cyanLight = Color(0xFFFFD1EF); skin = Color(0xFFF7EEE8); suit = Color(0xFF5B4FE8); suitDark = Color(0xFF1E1656); eye = Color(0xFF1B0A2E) }
            2 -> { ink = Color(0xFF2A1A05); hair = Color(0xFFFFC94D); hairDark = Color(0xFFD99A1E); cyan = Color(0xFF02BBFE); cyanLight = Color(0xFF6DF0FA); skin = Color(0xFFF7EEE8); suit = Color(0xFF0B3C7A); suitDark = Color(0xFF0B1E4B); eye = Color(0xFF1B1206) }
            3 -> { ink = Color(0xFF05221E); hair = Color(0xFF4FE3B0); hairDark = Color(0xFF1FA682); cyan = Color(0xFF8AF7FC); cyanLight = Color(0xFFD6F8FF); skin = Color(0xFFF7EEE8); suit = Color(0xFF0F8A82); suitDark = Color(0xFF07403E); eye = Color(0xFF06201C) }
            else -> { ink = Color(0xFF140B3A); hair = Color(0xFFFA26B8); hairDark = Color(0xFFC4149B); cyan = Color(0xFF02BBFE); cyanLight = Color(0xFF6DF0FA); skin = Color(0xFFF7EEE8); suit = Color(0xFF0B7FE8); suitDark = Color(0xFF0B1E6B); eye = Color(0xFF1B0A2E) }
        }
        val pal = mapOf(
            'N' to ink, 'P' to hair, 'M' to hairDark, 'C' to cyan, 'T' to cyanLight, 'W' to skin,
            'B' to suit, 'D' to suitDark, 'K' to eye
        )
        headSp = PixelSprite(HEAD, pal)
        torsoSp = PixelSprite(TORSO, pal)
        armSp = PixelSprite(ARM, pal)
        legSp = PixelSprite(LEG, pal)
    }

    override val face = FaceSpec(
        eyeY = -0.15f, eyeDX = 0.216f, eyeW = 0.11f, eyeH = 0.14f, mouthY = 0.087f, mouthScale = 1f,
        cheekY = -0.02f, cheekDX = 0.34f, plainEyes = true, headTop = -1.25f, pupil = eye, tongue = pinkSpark, ink = ink
    )
    override val sparkleColor get() = cyanLight
    override val zColor get() = cyan

    // ---- behaviour ----

    override val specialDur = 2.1f

    override fun specialStart(s: PetSim) {
        s.say(s.lines.special(), 1.8f)
    }

    override fun specialMood(s: PetSim): Mood = when {
        s.trickT > 1.35f -> Mood.HAPPY
        s.trickT > 0.25f -> Mood.THINKING
        else -> Mood.NORMAL
    }

    override fun specialTick(s: PetSim, prev: Float, t: Float) {
        if (crossed(prev, t, 0.25f) || crossed(prev, t, 0.65f) || crossed(prev, t, 1.05f)) {
            s.light()
            s.fxBurst(FX_GLASS, 4, s.x, s.y - s.r * 0.35f, 150f, 0.7f, 4.5f)
        }
        if (crossed(prev, t, 0.5f)) s.fxBurst(FX_TARGET, 3, s.x, s.y - s.r * 0.2f, 130f, 0.7f, 5f)
        if (crossed(prev, t, 0.95f)) s.fxBurst(FX_TARGET, 3, s.x, s.y - s.r * 0.2f, 130f, 0.7f, 5f)
        if (crossed(prev, t, 1.35f)) {
            s.jump(230f)
            s.squash.vel -= 3f
            s.light()
            s.fxBurst(FX_TARGET, 6, s.x, s.y - s.r * 0.2f, 190f, 0.8f, 5f)
            s.fxBurst(FX_GLASS, 4, s.x, s.y - s.r * 0.2f, 180f, 0.7f, 4.5f)
            s.burst(P_SPARKLE, 6)
        }
    }

    override fun workTick(s: PetSim) {
        s.fx(
            FX_GLASS, s.x + (Random.nextFloat() - 0.5f) * s.r * 1.5f, s.y - s.r * 1.2f,
            (Random.nextFloat() - 0.5f) * 24f, -34f, 1.2f, 3.6f, spin = 120f, slow = true
        )
    }

    override fun celebrate(s: PetSim) {
        s.fxBurst(FX_TARGET, 5, s.x, s.y - s.r * 0.3f, 170f, 0.8f, 4.8f, upBias = 30f)
        s.fxBurst(FX_GLASS, 4, s.x, s.y - s.r * 0.3f, 160f, 0.7f, 4.6f)
    }

    override fun crumbs(s: PetSim) {
        s.fxBurst(FX_GLASS, 4, s.x, s.y + s.hop, 100f, 0.5f, 3.2f)
    }

    override fun angryTick(s: PetSim) {
        s.fxBurst(FX_PINK, 3, s.x, s.y - s.r * 1.1f, 110f, 0.6f, 4.2f)
    }

    // ---- drawing ----

    override fun DrawScope.drawFx(variant: Int, alpha: Float) {
        when (variant) {
            FX_TARGET -> {
                drawRect(cyan.copy(alpha = alpha), topLeft = Offset(-0.7f, -0.7f), size = Size(1.4f, 1.4f), style = Stroke(width = 0.24f))
                drawRect(cyanLight.copy(alpha = alpha), topLeft = Offset(-0.24f, -0.24f), size = Size(0.48f, 0.48f))
            }
            FX_PINK -> drawPath(sparkle, pinkSpark.copy(alpha = alpha))
            FX_GLASS -> {
                drawPath(sparkle, cyanLight.copy(alpha = alpha))
                drawRect(cyan.copy(alpha = alpha * 0.8f), topLeft = Offset(-0.18f, -0.18f), size = Size(0.36f, 0.36f))
            }
            else -> drawPath(sparkle, sparkleColor.copy(alpha = alpha))
        }
    }

    override fun DrawScope.drawTreat() {
        // a little cupcake
        cupcakeWrapper.reset()
        cupcakeWrapper.moveTo(-0.55f, 0.05f)
        cupcakeWrapper.lineTo(0.55f, 0.05f)
        cupcakeWrapper.lineTo(0.4f, 0.95f)
        cupcakeWrapper.lineTo(-0.4f, 0.95f)
        cupcakeWrapper.close()
        drawPath(cupcakeWrapper, cyan)
        drawPath(cupcakeWrapper, ink, style = unitOutline)
        drawCircle(Color(0xFFFFF6FB), radius = 0.36f, center = Offset(-0.3f, -0.15f))
        drawCircle(Color(0xFFFFF6FB), radius = 0.4f, center = Offset(0.26f, -0.18f))
        drawCircle(Color(0xFFFFF6FB), radius = 0.32f, center = Offset(0f, -0.5f))
        drawCircle(ink, radius = 0.4f, center = Offset(0.26f, -0.18f), style = unitOutline)
        drawCircle(ink, radius = 0.36f, center = Offset(-0.3f, -0.15f), style = unitOutline)
        drawCircle(ink, radius = 0.32f, center = Offset(0f, -0.5f), style = unitOutline)
        drawCircle(hair, radius = 0.16f, center = Offset(0f, -0.86f))
        drawCircle(ink, radius = 0.16f, center = Offset(0f, -0.86f), style = unitOutline)
    }

    override fun DrawScope.drawCharacter(s: PetSim, mood: Mood) {
        val t = s.animT
        drawLegs(s)
        drawArms(s, mood)
        torsoSp.draw(this, 0f, 0.44f * r, u)
        val hc = -0.42f * r
        headSp.draw(this, 0f, hc, u)
        drawEdithFace(s, mood, t, hc)
    }

    private fun DrawScope.drawLegs(s: PetSim) {
        val t = s.animT
        for (side in 0..1) {
            val sgn = if (side == 0) -1f else 1f
            val lift = if (s.trick == Trick.WANDER) max(0f, sin(t * 11f + side * PI_F)) * 0.09f * r else 0f
            val dangle = if (s.held) 0.07f * r else 0f
            val swing = s.legs.v + if (s.held) sin(t * 9f + side * PI_F) * 7f else 0f
            withTransform({
                translate(sgn * 0.25f * r, 0.90f * r + dangle - lift)
                rotate(swing, Offset(0f, -0.2f * r))
            }) {
                legSp.draw(this, 0f, 0f, u)
            }
        }
    }

    private fun DrawScope.drawArms(s: PetSim, mood: Mood) {
        val scan = if (s.trick == Trick.SPECIAL) sin(min(1f, s.trickT / 1.4f) * PI_F) else 0f
        for (side in 0..1) {
            val sgn = if (side == 0) -1f else 1f
            val ang = armAngle(s, mood, side) - 42f * scan
            withTransform({
                translate(sgn * 0.60f * r, 0.30f * r)
                scale(sgn, 1f, Offset.Zero)
                rotate(-ang, Offset.Zero)
            }) {
                armSp.draw(this, 0f, 0.27f * r, u)
            }
        }
    }

    private fun DrawScope.drawEdithFace(s: PetSim, mood: Mood, t: Float, hc: Float) {
        val ey = hc + 2.5f * u
        val ex = 2.0f * u
        val my = hc + 4.7f * u
        val lx = s.lookX * 0.45f * u
        val ly = s.lookY * 0.35f * u
        val scanning = s.trick == Trick.SPECIAL && s.trickT < 1.4f
        val angryRed = Color(0xFFFF3B6B)

        // blush
        val blushA = when (mood) {
            Mood.HAPPY, Mood.LOVE -> 0.6f
            Mood.ANGRY -> 0f
            else -> 0.32f
        }
        if (blushA > 0f) {
            for (side in 0..1) {
                val sgn = if (side == 0) -1f else 1f
                pixelBlock(blush, sgn * 3.3f * u, ey + 2.15f * u, u, 0.9f, 0.45f, alpha = blushA)
            }
        }

        // glasses lens tint behind the eyes
        val tint = if (scanning || mood == Mood.THINKING) 0.32f + 0.10f * sin(t * 9f) else 0.19f
        for (side in 0..1) {
            val sgn = if (side == 0) -1f else 1f
            drawRect(cyanLight.copy(alpha = tint), topLeft = Offset(sgn * ex - 1.55f * u, ey - 1.4f * u), size = Size(3.1f * u, 2.8f * u))
        }

        // eyes
        for (side in 0..1) {
            val sgn = if (side == 0) -1f else 1f
            val x = sgn * ex
            when (mood) {
                Mood.HAPPY -> drawArc(
                    eye, startAngle = 180f, sweepAngle = 180f, useCenter = false,
                    topLeft = Offset(x - 0.95f * u, ey - 0.75f * u), size = Size(1.9f * u, 1.5f * u),
                    style = Stroke(width = 0.5f * u, cap = StrokeCap.Round)
                )
                Mood.LOVE -> pixelHeart(heartColor, x + lx * 0.5f, ey, 0.42f * u)
                Mood.SURPRISED -> {
                    pixelBlock(eye, x + lx, ey + ly, u, 1.05f, 1.7f)
                    pixelBlock(Color.White, x + lx - 0.2f * u, ey + ly - 0.45f * u, u, 0.34f, 0.42f)
                }
                Mood.ANGRY -> {
                    drawLine(
                        eye, Offset(x - sgn * 1.0f * u, ey - 1.25f * u), Offset(x + sgn * 0.85f * u, ey - 0.75f * u),
                        strokeWidth = 0.42f * u, cap = StrokeCap.Round
                    )
                    pixelBlock(eye, x + lx, ey + 0.2f * u + ly, u, 0.95f, 1.15f)
                    pixelBlock(Color.White, x + lx - 0.2f * u, ey + ly, u, 0.28f, 0.32f)
                }
                Mood.SLEEP -> drawLine(
                    eye, Offset(x - 0.85f * u, ey + 0.1f * u), Offset(x + 0.85f * u, ey + 0.1f * u),
                    strokeWidth = 0.42f * u, cap = StrokeCap.Round
                )
                Mood.DIZZY -> {
                    drawLine(eye, Offset(x - 0.75f * u, ey - 0.75f * u), Offset(x + 0.75f * u, ey + 0.75f * u), strokeWidth = 0.42f * u, cap = StrokeCap.Round)
                    drawLine(eye, Offset(x + 0.75f * u, ey - 0.75f * u), Offset(x - 0.75f * u, ey + 0.75f * u), strokeWidth = 0.42f * u, cap = StrokeCap.Round)
                }
                else -> {
                    val open = (1f - s.blink) * (1f - s.yawn * 0.3f)
                    val lyy = ly - if (mood == Mood.THINKING) 0.2f * u else 0f
                    if (open < 0.35f) {
                        drawLine(
                            eye, Offset(x - 0.75f * u, ey + lyy), Offset(x + 0.75f * u, ey + lyy),
                            strokeWidth = 0.42f * u, cap = StrokeCap.Round
                        )
                    } else {
                        pixelBlock(eye, x + lx, ey + lyy, u, 0.9f, 1.5f * (0.72f + 0.28f * open))
                        pixelBlock(Color.White, x + lx - 0.2f * u, ey + lyy - 0.42f * u, u, 0.33f, 0.4f)
                    }
                }
            }
        }

        // scan beam sweeping across the lenses during Heads-Up Scan
        if (scanning) {
            val p = (s.trickT / 1.4f).coerceIn(0f, 1f)
            val sy = ey - 1.4f * u + p * 2.8f * u
            drawRect(cyanLight.copy(alpha = 0.2f), topLeft = Offset(-3.4f * u, sy - 0.3f * u), size = Size(6.8f * u, 0.6f * u))
            drawLine(Color.White.copy(alpha = 0.9f), Offset(-3.1f * u, sy), Offset(3.1f * u, sy), strokeWidth = 0.3f * u, cap = StrokeCap.Round)
        }

        // pixel glasses frame
        for (side in 0..1) {
            val sgn = if (side == 0) -1f else 1f
            val gx = sgn * ex
            pixelBlock(cyan, gx, ey - 1.62f * u, u, 3.7f, 0.45f)
            pixelBlock(cyan, gx, ey + 1.62f * u, u, 3.7f, 0.45f)
            pixelBlock(cyan, gx - 1.85f * u, ey, u, 0.45f, 3.7f)
            pixelBlock(cyan, gx + 1.85f * u, ey, u, 0.45f, 3.7f)
            pixelBlock(cyan, sgn * 3.95f * u, ey, u, 0.75f, 0.4f)
        }
        pixelBlock(cyan, 0f, ey, u, 0.9f, 0.4f)

        // mouth
        val open = max(s.yawn, s.mouthOpen)
        when {
            open > 0.1f -> {
                val h = 0.6f + 1.6f * open
                pixelBlock(eye, 0f, my + 0.35f * open * u, u, 1.25f, h)
                pixelBlock(Color(0xFFFF7A9A), 0f, my + 0.35f * open * u + 0.5f * h * u, u, 0.65f, 0.32f * h)
            }
            mood == Mood.HAPPY || mood == Mood.LOVE -> {
                pixelBlock(eye, -0.85f * u, my - 0.15f * u, u, 0.75f, 0.55f)
                pixelBlock(eye, 0f, my + 0.32f * u, u, 1.7f, 0.55f)
                pixelBlock(eye, 0.85f * u, my - 0.15f * u, u, 0.75f, 0.55f)
            }
            mood == Mood.SURPRISED -> pixelBlock(eye, 0f, my, u, 0.9f, 1.1f)
            mood == Mood.ANGRY -> {
                pixelBlock(eye, -0.9f * u, my + 0.3f * u, u, 0.8f, 0.4f)
                pixelBlock(eye, 0f, my - 0.1f * u, u, 1.2f, 0.4f)
                pixelBlock(eye, 0.9f * u, my + 0.3f * u, u, 0.8f, 0.4f)
            }
            mood == Mood.SLEEP -> pixelBlock(eye, 0f, my, u, 1.0f, 0.35f, alpha = 0.6f)
            mood == Mood.THINKING -> pixelBlock(eye, -0.3f * u, my, u, 1.0f, 0.35f)
            else -> {
                pixelBlock(eye, -0.75f * u, my - 0.05f * u, u, 0.65f, 0.38f)
                pixelBlock(eye, 0f, my + 0.25f * u, u, 1.0f, 0.38f)
                pixelBlock(eye, 0.75f * u, my - 0.05f * u, u, 0.65f, 0.38f)
            }
        }

        // thinking dots
        if (mood == Mood.THINKING) {
            for (k in 0..2) {
                pixelBlock(cyan, (2.3f + k * 1.5f) * u, hc - 8.1f * u - k * 0.3f * u, u, 0.75f, 0.75f)
            }
        }
        if (mood == Mood.ANGRY) angerMark(angryRed, 0.95f * r, -1.02f * r, 0.13f * r)
        if (mood == Mood.DIZZY) {
            for (i in 0..2) {
                val o = t * 4f + i * 2.094f
                unit(cos(o) * 0.9f * r, -1.22f * r + sin(o) * 0.22f * r, 0.13f * r) {
                    drawPath(star, starColor)
                    drawPath(star, ink, style = unitOutline)
                }
            }
        }
        if (mood == Mood.SLEEP) pixelZ(cyan, 0.95f * r, -1.05f * r, 0.08f * r, alpha = 0.8f)
    }

    private companion object {
        const val FX_GLASS = 1
        const val FX_TARGET = 2
        const val FX_PINK = 3

        val HEAD = listOf(
            "......NNNN......",
            ".....NPPPPN.....",
            "....NPPPPPPN....",
            "....NPTTTTPN....",
            "....NPPPPPPN....",
            "...NNPPPPPPNN...",
            "..NMPPPPPPPPMN..",
            ".NPPPPPPPPPPPPN.",
            ".NPPPWWWWWWPPPN.",
            ".NPPWWWWWWWWPPN.",
            ".NPWWWWWWWWWWPN.",
            ".NPWWWWWWWWWWPN.",
            "..NPWWWWWWWWPN..",
            "...NNWWWWWWNN...",
            ".....NNNNNN....."
        )
        val TORSO = listOf(
            ".NNNNNNNNNN.",
            "NBBBBTTBBBBN",
            "NBBBBTTBBBBN",
            "NBTTBBBBTTBN",
            "NBBBBBBBBBBN",
            "NNBBBBBBBBNN",
            ".NNNNNNNNNN."
        )
        val ARM = listOf(
            ".NN.",
            "NBBN",
            "NBBN",
            "NWWN",
            ".NN."
        )
        val LEG = listOf(
            "NBBN",
            "NBBN",
            "NBBN",
            "NBBN",
            "NTTN"
        )
    }
}
