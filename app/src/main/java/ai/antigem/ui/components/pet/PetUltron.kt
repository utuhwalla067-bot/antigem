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
 * ULTRON: a heavy grey-and-red pixel robot with red eyes, armored shoulder pads, stompy boots and a glowing red
 * chest core. Its core flares while the agent works. Signature move: "Overdrive Surge" (growls, charges up the
 * core, then blasts red energy in every direction).
 */
internal class UltronArt(d: Float, palette: Int) : PetArt(d) {
    private val ink: Color
    private val armor: Color
    private val armorLight: Color
    private val armorBright: Color
    private val core: Color
    private val coreLight: Color
    private val glow: Color
    private val visor: Color
    private val u = 0.12f * r

    private val headSp: PixelSprite
    private val torsoSp: PixelSprite
    private val armSp: PixelSprite
    private val padSp: PixelSprite
    private val legSp: PixelSprite

    private val coreOuter = Path().apply {
        moveTo(-0.23f * r, 0.12f * r)
        lineTo(0.23f * r, 0.12f * r)
        lineTo(0f, 0.48f * r)
        close()
    }
    private val coreInner = Path().apply {
        moveTo(-0.11f * r, 0.19f * r)
        lineTo(0.11f * r, 0.19f * r)
        lineTo(0f, 0.36f * r)
        close()
    }

    init {
        when (palette) {
            1 -> { ink = Color(0xFF170F08); armor = Color(0xFF8A6A3E); armorLight = Color(0xFFB99257); armorBright = Color(0xFFE0BE7E); core = Color(0xFFFF5A1F); coreLight = Color(0xFFFFC06B); glow = Color(0xFFFF7A2E); visor = Color(0xFF120B06) }
            2 -> { ink = Color(0xFF090A14); armor = Color(0xFF2E3350); armorLight = Color(0xFF4D5680); armorBright = Color(0xFF8A96C2); core = Color(0xFF9D4DFF); coreLight = Color(0xFFE0B3FF); glow = Color(0xFFB96BFF); visor = Color(0xFF06060E) }
            3 -> { ink = Color(0xFF071019); armor = Color(0xFF2C4A66); armorLight = Color(0xFF4E80A8); armorBright = Color(0xFF9BC4E0); core = Color(0xFF22D3EE); coreLight = Color(0xFFCFFAFE); glow = Color(0xFF67E8F9); visor = Color(0xFF050D14) }
            else -> { ink = Color(0xFF101017); armor = Color(0xFF5E5B6E); armorLight = Color(0xFF9596A8); armorBright = Color(0xFFC5C8D7); core = Color(0xFFF90101); coreLight = Color(0xFFFC7B76); glow = Color(0xFFFB3937); visor = Color(0xFF0C0A12) }
        }
        val pal = mapOf(
            'N' to ink, 'G' to armor, 'L' to armorLight, 'S' to armorBright, 'K' to visor, 'R' to core,
            'C' to coreLight, 'E' to glow
        )
        headSp = PixelSprite(HEAD, pal)
        torsoSp = PixelSprite(TORSO, pal)
        armSp = PixelSprite(ARM, pal)
        padSp = PixelSprite(PADS, pal)
        legSp = PixelSprite(LEG, pal)
    }

    override val face = FaceSpec(
        eyeY = -0.328f, eyeDX = 0.30f, eyeW = 0.15f, eyeH = 0.14f, mouthY = -0.10f, mouthScale = 1f,
        cheekY = -0.24f, cheekDX = 0.55f, plainEyes = true, headTop = -1.3f, pupil = glow, tongue = coreLight, ink = ink
    )
    override val heartColor = Color(0xFFFF6B81)
    override val sparkleColor get() = coreLight
    override val zColor get() = core
    override val starColor get() = coreLight

    // ---- behaviour ----

    override val specialDur = 2.2f

    override fun specialStart(s: PetSim) {
        s.say(s.lines.special(), 1.8f)
    }

    override fun specialMood(s: PetSim): Mood = if (s.trickT > 1.35f) Mood.HAPPY else Mood.ANGRY

    override fun specialTick(s: PetSim, prev: Float, t: Float) {
        if (crossed(prev, t, 0.25f) || crossed(prev, t, 0.65f) || crossed(prev, t, 1.05f)) {
            s.light()
            s.fxBurst(FX_RED, 3, s.x, s.y - s.r * 0.25f, 150f, 0.6f, 5.5f)
        }
        if (crossed(prev, t, 0.45f)) s.fxBurst(FX_EMBER, 5, s.x, s.y - s.r * 0.25f, 120f, 0.7f, 4f, gravity = 180f)
        if (crossed(prev, t, 1.35f)) {
            s.jump(240f)
            s.squash.vel -= 5f
            s.light()
            s.fxBurst(FX_RED, 8, s.x, s.y - s.r * 0.2f, 210f, 0.8f, 6f)
            s.fxBurst(FX_EMBER, 8, s.x, s.y - s.r * 0.2f, 170f, 0.9f, 4.2f, gravity = 200f)
            s.burst(P_SPARKLE, 4)
        }
    }

    override fun workTick(s: PetSim) {
        s.fx(
            FX_EMBER, s.x + (Random.nextFloat() - 0.5f) * s.r * 1.1f, s.y - s.r * 0.9f,
            (Random.nextFloat() - 0.5f) * 26f, -36f, 1.3f, 3.6f, slow = true
        )
    }

    override fun celebrate(s: PetSim) {
        s.fxBurst(FX_RED, 7, s.x, s.y - s.r * 0.3f, 170f, 0.8f, 5.2f, upBias = 30f)
        s.fxBurst(FX_EMBER, 5, s.x, s.y - s.r * 0.3f, 150f, 0.9f, 4f, gravity = 180f)
    }

    override fun crumbs(s: PetSim) {
        s.fxBurst(FX_EMBER, 4, s.x, s.y + s.hop, 100f, 0.5f, 3.4f)
    }

    override fun angryTick(s: PetSim) {
        s.fxBurst(FX_RED, 3, s.x, s.y - s.r * 1.1f, 120f, 0.6f, 4.8f)
    }

    // ---- drawing ----

    override fun DrawScope.drawFx(variant: Int, alpha: Float) {
        when (variant) {
            FX_RED -> {
                drawPath(bolt, glow.copy(alpha = alpha))
                drawPath(boltInner, coreLight.copy(alpha = alpha))
            }
            FX_EMBER -> {
                drawRect(core.copy(alpha = alpha * 0.4f), topLeft = Offset(-0.85f, -0.85f), size = Size(1.7f, 1.7f))
                drawRect(glow.copy(alpha = alpha), topLeft = Offset(-0.5f, -0.5f), size = Size(1.0f, 1.0f))
                drawRect(coreLight.copy(alpha = alpha), topLeft = Offset(-0.2f, -0.2f), size = Size(0.4f, 0.4f))
            }
            else -> drawPath(sparkle, sparkleColor.copy(alpha = alpha))
        }
    }

    override fun DrawScope.drawTreat() {
        // a glowing power cell
        drawRoundRect(Color(0xFF1E1A22), topLeft = Offset(-0.46f, -0.72f), size = Size(0.92f, 1.44f), cornerRadius = CornerRadius(0.16f))
        drawRoundRect(ink, topLeft = Offset(-0.46f, -0.72f), size = Size(0.92f, 1.44f), cornerRadius = CornerRadius(0.16f), style = unitOutline)
        drawRoundRect(ink, topLeft = Offset(-0.18f, -0.92f), size = Size(0.36f, 0.26f), cornerRadius = CornerRadius(0.06f))
        drawRoundRect(core, topLeft = Offset(-0.30f, -0.42f), size = Size(0.60f, 0.40f), cornerRadius = CornerRadius(0.08f))
        drawRoundRect(core, topLeft = Offset(-0.30f, 0.06f), size = Size(0.60f, 0.30f), cornerRadius = CornerRadius(0.08f))
        drawRoundRect(coreLight, topLeft = Offset(-0.30f, 0.44f), size = Size(0.60f, 0.16f), cornerRadius = CornerRadius(0.06f))
    }

    override fun DrawScope.drawCharacter(s: PetSim, mood: Mood) {
        val t = s.animT
        drawLegs(s)
        drawArms(s, mood)
        for (side in 0..1) {
            val sgn = if (side == 0) -1f else 1f
            padSp.draw(this, sgn * 0.76f * r, -0.04f * r, u)
        }
        torsoSp.draw(this, 0f, 0.30f * r, u)
        drawCore(s, mood, t)
        val hc = -0.52f * r
        headSp.draw(this, 0f, hc, u)
        drawUltronFace(s, mood, t, hc)
    }

    private fun DrawScope.drawLegs(s: PetSim) {
        val t = s.animT
        for (side in 0..1) {
            val sgn = if (side == 0) -1f else 1f
            val lift = if (s.trick == Trick.WANDER) max(0f, sin(t * 9f + side * PI_F)) * 0.11f * r else 0f
            val dangle = if (s.held) 0.07f * r else 0f
            val swing = s.legs.v + if (s.held) sin(t * 9f + side * PI_F) * 6f else 0f
            withTransform({
                translate(sgn * 0.34f * r, 0.84f * r + dangle - lift)
                rotate(swing, Offset(0f, -0.25f * r))
            }) {
                legSp.draw(this, 0f, 0f, u)
            }
        }
    }

    private fun DrawScope.drawArms(s: PetSim, mood: Mood) {
        val charge = if (s.trick == Trick.SPECIAL) sin(min(1f, s.trickT / 1.35f) * PI_F) else 0f
        for (side in 0..1) {
            val sgn = if (side == 0) -1f else 1f
            val ang = armAngle(s, mood, side) - 78f * charge
            withTransform({
                translate(sgn * 0.74f * r, 0.14f * r)
                scale(sgn, 1f, Offset.Zero)
                rotate(-ang, Offset.Zero)
            }) {
                armSp.draw(this, 0f, 0.27f * r, u)
            }
        }
    }

    private fun DrawScope.drawCore(s: PetSim, mood: Mood, t: Float) {
        val pulse = when {
            s.trick == Trick.SPECIAL -> 0.8f + 0.2f * sin(t * 24f)
            s.agentWorking -> 0.62f + 0.38f * sin(t * 8f)
            mood == Mood.THINKING -> 0.55f + 0.35f * sin(t * 7f)
            mood == Mood.ANGRY -> 0.85f + 0.15f * sin(t * 12f)
            mood == Mood.SLEEP -> 0.15f
            else -> 0.42f + 0.16f * sin(t * 2.6f)
        }
        drawCircle(
            core, radius = (0.24f + 0.2f * pulse) * r, center = Offset(0f, 0.31f * r),
            alpha = (0.12f + 0.24f * pulse).coerceAtMost(0.5f)
        )
        drawPath(coreOuter, core)
        drawPath(coreInner, coreLight.copy(alpha = 0.65f + 0.35f * pulse))
        if (s.trick == Trick.SPECIAL && s.trickT < 1.35f) {
            val k = (s.trickT / 1.35f).coerceIn(0f, 1f)
            drawCircle(coreLight, radius = (0.24f + 0.4f * k) * r, center = Offset(0f, 0.30f * r), alpha = (0.42f * (1f - k) + 0.12f))
        }
    }

    private fun DrawScope.drawUltronFace(s: PetSim, mood: Mood, t: Float, hc: Float) {
        val ey = hc + 1.6f * u
        val ex = 2.5f * u
        val my = hc + 3.5f * u
        val lx = s.lookX * 0.5f * u
        val ly = s.lookY * 0.38f * u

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
                    pixelBlock(glow, x + lx, ey + ly, u, 2.8f, 2.7f, alpha = 0.26f)
                    pixelBlock(glow, x + lx, ey + ly, u, 2.2f, 2.2f)
                    pixelBlock(coreLight, x + lx - 0.3f * u, ey + ly - 0.35f * u, u, 0.85f, 0.8f)
                }
                Mood.ANGRY -> {
                    drawLine(
                        core, Offset(x - sgn * 1.35f * u, ey - 1.65f * u), Offset(x + sgn * 1.1f * u, ey - 0.75f * u),
                        strokeWidth = 0.72f * u, cap = StrokeCap.Round
                    )
                    pixelBlock(glow, x, ey + 0.25f * u, u, 2.3f, 1.3f)
                    pixelBlock(coreLight, x - 0.35f * u, ey + 0.1f * u, u, 0.6f, 0.5f)
                }
                Mood.SLEEP -> pixelBlock(glow, x, ey + 0.25f * u, u, 2.2f, 0.4f, alpha = 0.5f)
                Mood.DIZZY -> {
                    drawLine(coreLight, Offset(x - 0.9f * u, ey - 0.9f * u), Offset(x + 0.9f * u, ey + 0.9f * u), strokeWidth = 0.65f * u, cap = StrokeCap.Round)
                    drawLine(coreLight, Offset(x + 0.9f * u, ey - 0.9f * u), Offset(x - 0.9f * u, ey + 0.9f * u), strokeWidth = 0.65f * u, cap = StrokeCap.Round)
                }
                else -> {
                    val narrow = mood == Mood.THINKING
                    val open = (1f - s.blink) * (1f - s.yawn * 0.35f)
                    val lyy = ly - if (narrow) 0.15f * u else 0f
                    if (open < 0.35f) {
                        pixelBlock(glow, x, ey + lyy, u, 2.2f, 0.4f)
                    } else {
                        val h = if (narrow) 1.1f else 1.55f
                        pixelBlock(glow, x + lx, ey + lyy, u, 2.9f, h + 0.8f, alpha = 0.24f)
                        pixelBlock(glow, x + lx, ey + lyy, u, 2.2f, h)
                        pixelBlock(coreLight, x + lx - 0.35f * u, ey + lyy - 0.25f * u, u, 0.7f, 0.55f)
                    }
                }
            }
        }

        val open = max(s.yawn, s.mouthOpen)
        when {
            open > 0.1f -> {
                val h = 1.0f + 1.7f * open
                pixelBlock(glow, 0f, my + 0.42f * open * u, u, 1.8f, h)
                pixelBlock(coreLight, 0f, my + 0.42f * open * u + 0.4f * h * u, u, 0.75f, 0.36f * h)
            }
            mood == Mood.HAPPY || mood == Mood.LOVE -> {
                pixelBlock(glow, -1.15f * u, my - 0.15f * u, u, 1.0f, 0.95f)
                pixelBlock(glow, 0f, my + 0.45f * u, u, 2.3f, 0.8f)
                pixelBlock(glow, 1.15f * u, my - 0.15f * u, u, 1.0f, 0.95f)
            }
            mood == Mood.SURPRISED -> pixelBlock(coreLight, 0f, my, u, 1.3f, 1.5f)
            mood == Mood.ANGRY -> {
                pixelBlock(core, -1.0f * u, my, u, 0.9f, 0.6f)
                pixelBlock(core, 0f, my + 0.5f * u, u, 0.9f, 0.6f)
                pixelBlock(core, 1.0f * u, my, u, 0.9f, 0.6f)
            }
            mood == Mood.SLEEP -> pixelBlock(glow, 0f, my, u, 1.4f, 0.4f, alpha = 0.5f)
            mood == Mood.THINKING -> pixelBlock(glow, -0.4f * u, my, u, 1.6f, 0.4f)
            else -> {
                pixelBlock(glow, 0f, my, u, 2.2f, 0.65f)
                pixelBlock(visor, 0f, my, u, 1.4f, 0.25f)
            }
        }

        if (mood == Mood.THINKING) {
            for (k in 0..2) {
                pixelBlock(coreLight, (1.6f + k * 1.5f) * u, hc - 7.2f * u - k * 0.35f * u, u, 0.75f, 0.75f, alpha = 0.85f)
            }
        }
        if (mood == Mood.ANGRY) angerMark(core, 0.98f * r, -1.02f * r, 0.14f * r)
        if (mood == Mood.DIZZY) {
            for (i in 0..2) {
                val o = t * 4f + i * 2.094f
                unit(cos(o) * 0.95f * r, -1.25f * r + sin(o) * 0.22f * r, 0.13f * r) {
                    drawPath(star, starColor)
                    drawPath(star, ink, style = unitOutline)
                }
            }
        }
        if (mood == Mood.SLEEP) pixelZ(glow, 0.98f * r, -1.1f * r, 0.085f * r, alpha = 0.7f)
    }

    private companion object {
        const val FX_RED = 1
        const val FX_EMBER = 2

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
        val boltInner = Path().apply {
            moveTo(0.12f, -0.62f)
            lineTo(-0.22f, 0.02f)
            lineTo(0.02f, 0.02f)
            lineTo(-0.08f, 0.62f)
            lineTo(0.28f, -0.08f)
            lineTo(0.08f, -0.08f)
            close()
        }

        val HEAD = listOf(
            ".NN..........NN.",
            ".GGN........NGG.",
            ".GGN........NGG.",
            ".NNNNNNNNNNNNNN.",
            "NGGGGGGGGGGGGGGN",
            "NGLLLLLLLLLLLLGN",
            "NGGKKKKKKKKKKGGN",
            "NGGKKKKKKKKKKGGN",
            "NGGKKKKKKKKKKGGN",
            ".NGGKKKKKKKKGGN.",
            ".NGGGGGGGGGGGGN.",
            "..NNNNNNNNNNNN.."
        )
        val TORSO = listOf(
            "..NNNNNNNNNN..",
            ".NGGGGGGGGGGN.",
            "NGGLLLLLLLLGGN",
            "NGGLLKKKKLLGGN",
            "NGGLLKKKKLLGGN",
            "NGGLLLKKLLLGGN",
            ".NGGLLLLLLGGN.",
            "..NGGGGGGGGN..",
            "...NNNNNNNN..."
        )
        val ARM = listOf(
            ".NN.",
            "NGGN",
            "NGGN",
            "NRRN",
            ".NN."
        )
        val PADS = listOf(
            ".NNNN.",
            "NGGGGN",
            "NGLLGN",
            "NGRRGN",
            ".NNNN."
        )
        val LEG = listOf(
            ".NNN.",
            "NGGGN",
            "NGGGN",
            "NGGGN",
            "NRRRN",
            ".NNN."
        )
    }
}
