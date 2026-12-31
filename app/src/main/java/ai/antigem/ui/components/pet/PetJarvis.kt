package ai.antigem.ui.components.pet

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * JARVIS: a blue-and-white pixel robot butler with a glowing cyan visor, twin ear antennas, a chest arc reactor and a
 * cape that sways when it moves. Signature move: "Arc Pulse" (charges the reactor, then fires rings of cyan energy).
 */
internal class JarvisArt(d: Float, palette: Int) : PetArt(d) {
    private val ink: Color
    private val white: Color
    private val accent: Color
    private val accentDark: Color
    private val glow: Color
    private val glowLight: Color
    private val visor: Color
    private val red = Color(0xFFFF4D5E)
    private val u = 0.125f * r

    private val headSp: PixelSprite
    private val torsoSp: PixelSprite
    private val armSp: PixelSprite
    private val legSp: PixelSprite
    private val capeSp: PixelSprite

    init {
        when (palette) {
            1 -> { ink = Color(0xFF2B1A05); white = Color(0xFFFFF8E1); accent = Color(0xFFB8860B); accentDark = Color(0xFF5C3D00); glow = Color(0xFF6FE7FF); glowLight = Color(0xFFD6F8FF); visor = Color(0xFF100C04) }
            2 -> { ink = Color(0xFF1A0A0D); white = Color(0xFFF2F2F4); accent = Color(0xFFB3122B); accentDark = Color(0xFF4A0A14); glow = Color(0xFFFFB020); glowLight = Color(0xFFFFE4A3); visor = Color(0xFF12060A) }
            3 -> { ink = Color(0xFF070B16); white = Color(0xFFAEBBDC); accent = Color(0xFF3A4A8C); accentDark = Color(0xFF141C3A); glow = Color(0xFF8A9BFF); glowLight = Color(0xFFDCE0FF); visor = Color(0xFF05070F) }
            else -> { ink = Color(0xFF0A1430); white = Color(0xFFF5F7FF); accent = Color(0xFF2652B5); accentDark = Color(0xFF182A5C); glow = Color(0xFF03F8FD); glowLight = Color(0xFF8AF7FC); visor = Color(0xFF061020) }
        }
        val pal = mapOf(
            'N' to ink, 'W' to white, 'B' to accent, 'D' to accentDark, 'C' to glow, 'T' to glowLight, 'K' to visor, 'E' to glow
        )
        headSp = PixelSprite(HEAD, pal)
        torsoSp = PixelSprite(TORSO, pal)
        armSp = PixelSprite(ARM, pal)
        legSp = PixelSprite(LEG, pal)
        capeSp = PixelSprite(CAPE, pal)
    }

    override val face = FaceSpec(
        eyeY = -0.3725f, eyeDX = 0.3125f, eyeW = 0.14f, eyeH = 0.14f, mouthY = -0.1225f, mouthScale = 1f,
        cheekY = -0.30f, cheekDX = 0.55f, plainEyes = true, headTop = -1.34f, pupil = glow, tongue = glowLight, ink = ink
    )
    override val sparkleColor get() = glow
    override val zColor get() = glow
    override val starColor get() = glow

    // ---- behaviour ----

    override val specialDur = 2.1f

    override fun specialStart(s: PetSim) {
        s.say(s.lines.special(), 1.8f)
    }

    override fun specialMood(s: PetSim): Mood = if (s.trickT > 1.35f) Mood.HAPPY else Mood.NORMAL

    override fun specialTick(s: PetSim, prev: Float, t: Float) {
        if (crossed(prev, t, 0.25f) || crossed(prev, t, 0.65f) || crossed(prev, t, 1.05f)) {
            s.light()
            s.fxBurst(FX_ORB, 3, s.x, s.y - s.r * 0.3f, 150f, 0.7f, 4.5f, upBias = 20f)
        }
        if (crossed(prev, t, 0.45f)) s.fxBurst(FX_ARC, 4, s.x, s.y, 180f, 0.5f, 5f)
        if (crossed(prev, t, 1.35f)) {
            s.jump(230f)
            s.squash.vel -= 4f
            s.light()
            s.fxBurst(FX_ORB, 7, s.x, s.y - s.r * 0.2f, 190f, 0.8f, 5f)
            s.fxBurst(FX_ARC, 5, s.x, s.y - s.r * 0.2f, 170f, 0.6f, 5f)
            s.burst(P_SPARKLE, 6)
        }
    }

    override fun workTick(s: PetSim) {
        s.fx(
            FX_ORB, s.x + (Random.nextFloat() - 0.5f) * s.r * 1.3f, s.y - s.r * 1.1f,
            (Random.nextFloat() - 0.5f) * 26f, -32f, 1.2f, 3.4f, slow = true
        )
    }

    override fun celebrate(s: PetSim) {
        s.fxBurst(FX_ORB, 6, s.x, s.y - s.r * 0.3f, 170f, 0.8f, 4.8f, upBias = 30f)
        s.fxBurst(FX_ARC, 3, s.x, s.y - s.r * 0.3f, 150f, 0.5f, 4.6f)
    }

    override fun crumbs(s: PetSim) {
        s.fxBurst(FX_ORB, 4, s.x, s.y + s.hop, 100f, 0.5f, 3.2f)
    }

    override fun angryTick(s: PetSim) {
        s.fxBurst(FX_RED, 3, s.x, s.y - s.r * 1.1f, 120f, 0.6f, 4.4f)
    }

    // ---- drawing ----

    override fun DrawScope.drawFx(variant: Int, alpha: Float) {
        when (variant) {
            FX_ORB -> {
                drawRect(glow.copy(alpha = alpha * 0.3f), topLeft = Offset(-0.95f, -0.95f), size = Size(1.9f, 1.9f))
                drawRect(glow.copy(alpha = alpha), topLeft = Offset(-0.55f, -0.55f), size = Size(1.1f, 1.1f))
                drawRect(glowLight.copy(alpha = alpha), topLeft = Offset(-0.24f, -0.24f), size = Size(0.48f, 0.48f))
            }
            FX_ARC -> drawPath(bolt, glowLight.copy(alpha = alpha))
            FX_RED -> drawPath(bolt, red.copy(alpha = alpha))
            else -> drawPath(sparkle, sparkleColor.copy(alpha = alpha))
        }
    }

    override fun DrawScope.drawTreat() {
        // a glowing power cell
        drawRoundRect(Color(0xFF12233D), topLeft = Offset(-0.46f, -0.72f), size = Size(0.92f, 1.44f), cornerRadius = CornerRadius(0.18f))
        drawRoundRect(ink, topLeft = Offset(-0.46f, -0.72f), size = Size(0.92f, 1.44f), cornerRadius = CornerRadius(0.18f), style = unitOutline)
        drawRoundRect(ink, topLeft = Offset(-0.18f, -0.92f), size = Size(0.36f, 0.26f), cornerRadius = CornerRadius(0.06f))
        drawRoundRect(glow, topLeft = Offset(-0.30f, -0.42f), size = Size(0.60f, 0.34f), cornerRadius = CornerRadius(0.08f))
        drawRoundRect(glow, topLeft = Offset(-0.30f, 0.02f), size = Size(0.60f, 0.34f), cornerRadius = CornerRadius(0.08f))
        drawRoundRect(glowLight, topLeft = Offset(-0.30f, 0.46f), size = Size(0.60f, 0.16f), cornerRadius = CornerRadius(0.06f))
    }

    override fun DrawScope.drawCharacter(s: PetSim, mood: Mood) {
        val t = s.animT
        drawCape(s)
        drawLegs(s)
        drawArms(s, mood)
        torsoSp.draw(this, 0f, 0.30f * r, u)
        drawReactor(s, mood, t)
        val hc = -0.56f * r
        headSp.draw(this, 0f, hc, u)
        drawAntennaGlow(s, mood, t, hc)
        drawJarvisFace(s, mood, t, hc)
    }

    private fun DrawScope.drawCape(s: PetSim) {
        val t = s.animT
        val sway = sin(t * 2.2f) * 0.04f + (s.antenna.v * 0.008f).coerceIn(-0.2f, 0.2f)
        withTransform({
            translate((-0.28f + sway) * r, 0.42f * r)
            rotate((s.antenna.v * 0.25f).coerceIn(-14f, 14f), Offset(0f, -0.45f * r))
        }) {
            capeSp.draw(this, 0f, 0f, u * 1.12f)
        }
    }

    private fun DrawScope.drawLegs(s: PetSim) {
        val t = s.animT
        for (side in 0..1) {
            val sgn = if (side == 0) -1f else 1f
            val lift = if (s.trick == Trick.WANDER) max(0f, sin(t * 11f + side * PI_F)) * 0.10f * r else 0f
            val dangle = if (s.held) 0.08f * r else 0f
            val swing = s.legs.v + if (s.held) sin(t * 9f + side * PI_F) * 7f else 0f
            withTransform({
                translate(sgn * 0.25f * r, 0.86f * r + dangle - lift)
                rotate(swing, Offset(0f, -0.2f * r))
            }) {
                legSp.draw(this, 0f, 0f, u)
            }
        }
    }

    private fun DrawScope.drawArms(s: PetSim, mood: Mood) {
        val charge = if (s.trick == Trick.SPECIAL) sin(min(1f, s.trickT / 1.35f) * PI_F) else 0f
        for (side in 0..1) {
            val sgn = if (side == 0) -1f else 1f
            val ang = armAngle(s, mood, side) - 105f * charge
            withTransform({
                translate(sgn * 0.60f * r, 0.03f * r)
                scale(sgn, 1f, Offset.Zero)
                rotate(-ang, Offset.Zero)
            }) {
                armSp.draw(this, 0f, 0.27f * r, u)
            }
        }
    }

    private fun DrawScope.drawReactor(s: PetSim, mood: Mood, t: Float) {
        val cy = 0.30f * r
        val pulse = when {
            s.trick == Trick.SPECIAL -> 0.75f + 0.25f * sin(t * 22f)
            s.agentWorking -> 0.6f + 0.4f * sin(t * 8f)
            mood == Mood.THINKING -> 0.6f + 0.35f * sin(t * 7f)
            mood == Mood.SLEEP -> 0.12f
            else -> 0.35f + 0.15f * sin(t * 2.4f)
        }
        drawCircle(
            glow, radius = (0.14f + 0.17f * pulse) * r, center = Offset(0f, cy),
            alpha = (0.10f + 0.24f * pulse).coerceAtMost(0.5f)
        )
        pixelBlock(glowLight, 0f, cy, u, 1.0f, 1.0f, alpha = 0.55f + 0.45f * pulse)
    }

    private fun DrawScope.drawAntennaGlow(s: PetSim, mood: Mood, t: Float, hc: Float) {
        val charging = s.trick == Trick.SPECIAL
        val blink = sin(t * 9f)
        val onLeft = when {
            charging -> true
            mood == Mood.THINKING -> blink > 0f
            s.agentWorking -> sin(t * 6f) > 0f
            mood == Mood.SLEEP -> false
            else -> true
        }
        val onRight = when {
            charging -> true
            mood == Mood.THINKING -> blink < 0f
            s.agentWorking -> sin(t * 6f) > 0f
            mood == Mood.SLEEP -> false
            else -> true
        }
        val tipY = hc - 5.3f * u
        for (side in 0..1) {
            val on = if (side == 0) onLeft else onRight
            if (!on) continue
            val x = (if (side == 0) -5.5f else 5.5f) * u
            val a = if (mood == Mood.SLEEP) 0.25f else 0.6f
            drawCircle(glow, radius = 0.19f * r, center = Offset(x, tipY), alpha = (0.22f + 0.1f * sin(t * 5f + side)) * a)
        }
    }

    private fun DrawScope.drawJarvisFace(s: PetSim, mood: Mood, t: Float, hc: Float) {
        val ey = hc + 1.5f * u
        val ex = 2.5f * u
        val my = hc + 3.5f * u
        val lx = s.lookX * 0.55f * u
        val ly = s.lookY * 0.4f * u

        for (side in 0..1) {
            val sgn = if (side == 0) -1f else 1f
            val x = sgn * ex
            when (mood) {
                Mood.HAPPY -> {
                    pixelBlock(glow, x - 1.1f * u, ey + 0.7f * u, u, 1.15f, 1.15f)
                    pixelBlock(glow, x, ey, u, 1.15f, 1.15f)
                    pixelBlock(glow, x + 1.1f * u, ey + 0.7f * u, u, 1.15f, 1.15f)
                }
                Mood.LOVE -> pixelHeart(heartColor, x + lx * 0.5f, ey, 0.62f * u)
                Mood.SURPRISED -> {
                    pixelBlock(glow, x + lx, ey + ly, u, 2.8f, 2.8f, alpha = 0.28f)
                    pixelBlock(glow, x + lx, ey + ly, u, 2.1f, 2.3f)
                    pixelBlock(glowLight, x + lx - 0.35f * u, ey + ly - 0.4f * u, u, 0.7f, 0.7f)
                }
                Mood.ANGRY -> {
                    drawLine(
                        red, Offset(x - sgn * 1.3f * u, ey - 1.6f * u), Offset(x + sgn * 1.1f * u, ey - 0.8f * u),
                        strokeWidth = 0.7f * u, cap = StrokeCap.Round
                    )
                    pixelBlock(red, x, ey + 0.25f * u, u, 2.2f, 1.15f)
                    pixelBlock(Color(0xFFFFD6D6), x - 0.3f * u, ey + 0.05f * u, u, 0.55f, 0.45f)
                }
                Mood.SLEEP -> pixelBlock(glow, x, ey + 0.25f * u, u, 2.2f, 0.4f, alpha = 0.5f)
                Mood.DIZZY -> {
                    drawLine(glow, Offset(x - 0.9f * u, ey - 0.9f * u), Offset(x + 0.9f * u, ey + 0.9f * u), strokeWidth = 0.65f * u, cap = StrokeCap.Round)
                    drawLine(glow, Offset(x + 0.9f * u, ey - 0.9f * u), Offset(x - 0.9f * u, ey + 0.9f * u), strokeWidth = 0.65f * u, cap = StrokeCap.Round)
                }
                else -> {
                    val thinking = mood == Mood.THINKING
                    val open = (1f - s.blink) * (1f - s.yawn * 0.35f)
                    val lyy = ly - if (thinking) 0.25f * u else 0f
                    if (open < 0.35f) {
                        pixelBlock(glow, x, ey + lyy, u, 2.2f, 0.4f)
                    } else {
                        val h = if (thinking) 1.6f else 2.1f
                        pixelBlock(glow, x + lx, ey + lyy, u, 2.9f, h + 0.8f, alpha = 0.26f)
                        pixelBlock(glow, x + lx, ey + lyy, u, 2.0f, h)
                        pixelBlock(glowLight, x + lx - 0.42f * u, ey + lyy - 0.48f * u, u, 0.68f, 0.68f)
                    }
                }
            }
        }

        val open = max(s.yawn, s.mouthOpen)
        when {
            open > 0.1f -> {
                val h = 0.9f + 1.8f * open
                pixelBlock(glow, 0f, my + 0.45f * open * u, u, 1.7f, h)
                pixelBlock(glowLight, 0f, my + 0.45f * open * u + 0.42f * h * u, u, 0.7f, 0.36f * h)
            }
            mood == Mood.HAPPY || mood == Mood.LOVE -> {
                pixelBlock(glow, -1.1f * u, my - 0.15f * u, u, 1.0f, 1.0f)
                pixelBlock(glow, 0f, my + 0.45f * u, u, 2.2f, 0.8f)
                pixelBlock(glow, 1.1f * u, my - 0.15f * u, u, 1.0f, 1.0f)
            }
            mood == Mood.SURPRISED -> pixelBlock(glowLight, 0f, my, u, 1.2f, 1.5f)
            mood == Mood.ANGRY -> {
                pixelBlock(red, -0.95f * u, my, u, 0.9f, 0.6f)
                pixelBlock(red, 0f, my + 0.5f * u, u, 0.9f, 0.6f)
                pixelBlock(red, 0.95f * u, my, u, 0.9f, 0.6f)
            }
            mood == Mood.SLEEP -> pixelBlock(glow, 0f, my, u, 1.4f, 0.4f, alpha = 0.5f)
            mood == Mood.THINKING -> pixelBlock(glow, -0.4f * u, my, u, 1.6f, 0.4f)
            else -> pixelBlock(glow, 0f, my, u, 1.8f, 0.45f)
        }

        // thinking dots above the helmet
        if (mood == Mood.THINKING) {
            for (k in 0..2) {
                pixelBlock(glowLight, (1.6f + k * 1.5f) * u, hc - 7.2f * u - k * 0.35f * u, u, 0.75f, 0.75f, alpha = 0.85f)
            }
        }
        if (mood == Mood.ANGRY) angerMark(red, 0.98f * r, -1.05f * r, 0.14f * r)
        if (mood == Mood.DIZZY) {
            for (i in 0..2) {
                val o = t * 4f + i * 2.094f
                unit(cos(o) * 0.95f * r, -1.29f * r + sin(o) * 0.22f * r, 0.13f * r) {
                    drawPath(star, starColor)
                    drawPath(star, ink, style = unitOutline)
                }
            }
        }
        if (mood == Mood.SLEEP) pixelZ(glow, 0.98f * r, -1.14f * r, 0.085f * r, alpha = 0.75f)

        // Arc Pulse: energy crackles around the visor while charging
        if (s.trick == Trick.SPECIAL && s.trickT < 1.35f) {
            val k = (s.trickT / 1.35f).coerceIn(0f, 1f)
            val a = 0.4f + 0.4f * sin(t * 26f)
            drawRect(glow.copy(alpha = 0.16f * a), topLeft = Offset(-0.62f * r, hc + 0.1f * r), size = Size(1.24f * r, 0.5f * r))
            for (i in 0..2) {
                val yy = hc + (0.4f + 0.6f * ((k + i / 3f) % 1f)) * u * 3f
                drawLine(glowLight.copy(alpha = 0.8f * a), Offset((-0.55f + 0.4f * i) * r, yy), Offset((0.1f + 0.35f * i) * r, yy), strokeWidth = 0.05f * r, cap = StrokeCap.Round)
            }
        }
    }

    private companion object {
        const val FX_ORB = 1
        const val FX_ARC = 2
        const val FX_RED = 3

        val HEAD = listOf(
            "..NN........NN..",
            "..CC........CC..",
            "..CB........BC..",
            "..NNNNNNNNNNNN..",
            ".NWWWWWWWWWWWWN.",
            ".NWWBBBBBBBBWWN.",
            ".NWKKKKKKKKKKWN.",
            ".NWKKKKKKKKKKWN.",
            ".NWKKKKKKKKKKWN.",
            "..NWKKKKKKKKWN..",
            "..NWWWWWWWWWWN..",
            "...NNNNNNNNNN..."
        )
        val TORSO = listOf(
            "...NNNNNN...",
            "..NWWWWWWN..",
            ".NWWBBBBWWN.",
            ".NWWBCTBWWN.",
            ".NWWBTCBWWN.",
            ".NWWBCCBWWN.",
            ".NWWWWWWWWN.",
            "..NWBBBBWN..",
            "...NNNNNN..."
        )
        val ARM = listOf(
            ".NN.",
            "NWWN",
            "NWBN",
            ".NWN",
            ".NN."
        )
        val LEG = listOf(
            "NWWN",
            "NWWN",
            "NBNN",
            "NCCN",
            "NNNN"
        )
        val CAPE = listOf(
            "..NNNN..",
            ".NBDDBN.",
            ".NBDDBN.",
            "NBBDDBN.",
            "NBDDDDBN",
            "NBDDDDBN",
            "NBDDDDBN",
            "NBDCCDBN",
            "NBCCCCBN",
            ".NNNNNN."
        )

        val bolt = Path().apply {
            moveTo(0.15f, -1f)
            lineTo(-0.45f, 0.1f)
            lineTo(-0.02f, 0.1f)
            lineTo(-0.2f, 1f)
            lineTo(0.5f, -0.2f)
            lineTo(0.06f, -0.2f)
            lineTo(0.3f, -1f)
            close()
        }
    }
}
