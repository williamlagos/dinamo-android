package com.dinamo.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.math.abs
import kotlin.math.min

class PuzzleGameEngine(private val context: Context) {
    val nativeWidth = 160
    val nativeHeight = 144
    private val baseTileSize = 24

    val virtualBitmap: Bitmap = Bitmap.createBitmap(nativeWidth, nativeHeight, Bitmap.Config.ARGB_8888)
    private val virtualCanvas = Canvas(virtualBitmap)

    val gridEngine = PuzzleGridEngine()
    private val textures = PuzzleTextures()
    private val sound = SoundEngine()

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    var currentTheme = GameTheme.DMG
        private set

    private var currentLevelIndex = 0
    private val levels = PuzzleLevels.all

    private val textPaint = Paint().apply {
        isAntiAlias = false
        typeface = Typeface.MONOSPACE
        textSize = 7f
    }

    private val subTextPaint = Paint().apply {
        isAntiAlias = false
        typeface = Typeface.MONOSPACE
        textSize = 6f
    }

    private val bannerPaint = Paint().apply {
        isAntiAlias = false
    }

    private val tileMatrix = Matrix()
    private val rotorMatrix = Matrix()
    private var rotorAngle = 0f
    private var lastPoweredCount = 0

    init {
        textures.generate(currentTheme)
        loadLevel(0)
    }

    fun setTheme(theme: GameTheme) {
        currentTheme = theme
        textures.generate(theme)
    }

    fun cycleTheme() {
        val next = when (currentTheme) {
            GameTheme.DMG -> GameTheme.POCKET
            GameTheme.POCKET -> GameTheme.GBC
            GameTheme.GBC -> GameTheme.ARCADE
            GameTheme.ARCADE -> GameTheme.DMG
        }
        setTheme(next)
    }

    fun loadLevel(index: Int) {
        currentLevelIndex = index.coerceIn(0, levels.size - 1)
        gridEngine.loadLevel(levels[currentLevelIndex], autoShuffle = true)
        lastPoweredCount = gridEngine.updateFlow().second
    }

    fun nextLevel() {
        loadLevel((currentLevelIndex + 1) % levels.size)
    }

    fun prevLevel() {
        loadLevel((currentLevelIndex - 1 + levels.size) % levels.size)
    }

    fun reset() {
        gridEngine.reset()
        sound.playPipeRotate()
    }

    fun shuffle() {
        gridEngine.shuffle()
        sound.playPipeRotate()
    }

    fun handleTouch(virtualX: Float, virtualY: Float): Boolean {
        if (gridEngine.isSolved) {
            nextLevel()
            return true
        }

        // Tap top HUD to cycle themes
        if (virtualY < 18f) {
            cycleTheme()
            return true
        }

        val rows = gridEngine.rows
        val cols = gridEngine.cols

        val availW = nativeWidth - 8f
        val availH = nativeHeight - 28f
        val maxW = availW / cols
        val maxH = availH / rows
        val scale = min(maxW / baseTileSize, maxH / baseTileSize).coerceAtMost(1f)
        val effectiveSize = baseTileSize * scale

        val totalW = cols * effectiveSize
        val totalH = rows * effectiveSize

        val startX = (nativeWidth - totalW) / 2f
        val startY = 24f + (availH - totalH) / 2f

        if (virtualX in startX..(startX + totalW) && virtualY in startY..(startY + totalH)) {
            val col = ((virtualX - startX) / effectiveSize).toInt().coerceIn(0, cols - 1)
            val row = ((virtualY - startY) / effectiveSize).toInt().coerceIn(0, rows - 1)

            if (gridEngine.rotateCell(row, col, clockwise = true)) {
                triggerHaptic(isClick = true)
                sound.playPipeRotate()

                val flow = gridEngine.updateFlow()
                if (flow.second > lastPoweredCount) {
                    sound.playPipeConnect(flow.second)
                }
                lastPoweredCount = flow.second

                if (gridEngine.isSolved) {
                    triggerHaptic(isClick = false)
                    sound.playDinamoPower()
                }
                return true
            }
        }
        return false
    }

    private fun triggerHaptic(isClick: Boolean) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val effect = if (isClick) {
                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                } else {
                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
                }
                v.vibrate(effect)
            } else {
                v.vibrate(VibrationEffect.createOneShot(if (isClick) 20L else 80L, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } catch (_: SecurityException) {
            // Gracefully ignore if vibration permission is unavailable
        }
    }

    fun update(dt: Float) {
        // Interpolate tile rotations
        for (r in 0 until gridEngine.rows) {
            for (c in 0 until gridEngine.cols) {
                val cell = gridEngine.cells[r][c]
                val diff = cell.targetAngle - cell.currentAngle
                if (abs(diff) > 0.5f) {
                    cell.currentAngle += diff * min(1f, 15f * dt)
                } else {
                    cell.currentAngle = cell.targetAngle
                }
            }
        }

        // Spin turbine rotor when solved
        if (gridEngine.isSolved) {
            rotorAngle = (rotorAngle + 360f * dt) % 360f
        }
    }

    fun render() {
        val bgColor = when (currentTheme) {
            GameTheme.DMG -> Color.rgb(8, 24, 32)
            GameTheme.POCKET -> Color.BLACK
            GameTheme.GBC -> Color.rgb(4, 8, 20)
            GameTheme.ARCADE -> Color.rgb(7, 7, 20)
        }
        val textColor = when (currentTheme) {
            GameTheme.DMG -> Color.rgb(224, 248, 208)
            GameTheme.POCKET -> Color.WHITE
            GameTheme.GBC -> Color.rgb(248, 216, 0)
            GameTheme.ARCADE -> Color.CYAN
        }

        virtualCanvas.drawColor(bgColor)

        // Draw HUD
        textPaint.color = textColor
        virtualCanvas.drawText("LV ${currentLevelIndex + 1}: ${gridEngine.levelName}", 4f, 8f, textPaint)

        val movesStr = "MV ${gridEngine.moveCount}/${gridEngine.parMoves}"
        val movesW = textPaint.measureText(movesStr)
        virtualCanvas.drawText(movesStr, nativeWidth - 4f - movesW, 8f, textPaint)

        val flow = gridEngine.updateFlow()
        val pwrStr = if (flow.first) "PWR: 1.21 GW [MAX]" else "PWR: ${flow.third * 10} kW"
        subTextPaint.color = textColor
        virtualCanvas.drawText(pwrStr, 4f, 17f, subTextPaint)

        // Render Grid
        val rows = gridEngine.rows
        val cols = gridEngine.cols

        val availW = nativeWidth - 8f
        val availH = nativeHeight - 28f
        val maxW = availW / cols
        val maxH = availH / rows
        val scale = min(maxW / baseTileSize, maxH / baseTileSize).coerceAtMost(1f)
        val effectiveSize = baseTileSize * scale

        val totalW = cols * effectiveSize
        val totalH = rows * effectiveSize

        val startX = (nativeWidth - totalW) / 2f
        val startY = 24f + (availH - totalH) / 2f

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cell = gridEngine.cells[r][c]
                val tileX = startX + c * effectiveSize
                val tileY = startY + r * effectiveSize

                // Draw base plate
                tileMatrix.reset()
                tileMatrix.postScale(scale, scale)
                tileMatrix.postTranslate(tileX, tileY)
                virtualCanvas.drawBitmap(textures.tileBase, tileMatrix, null)

                // Draw pipe with rotation
                val pipeBmp = getTextureForCell(cell)
                tileMatrix.reset()
                tileMatrix.postTranslate(-baseTileSize / 2f, -baseTileSize / 2f)
                tileMatrix.postRotate(cell.currentAngle)
                tileMatrix.postScale(scale, scale)
                tileMatrix.postTranslate(tileX + effectiveSize / 2f, tileY + effectiveSize / 2f)
                virtualCanvas.drawBitmap(pipeBmp, tileMatrix, null)

                // Draw spinning rotor on sink
                if (cell.isSink) {
                    rotorMatrix.reset()
                    rotorMatrix.postTranslate(-baseTileSize / 2f, -baseTileSize / 2f)
                    rotorMatrix.postRotate(rotorAngle)
                    rotorMatrix.postScale(scale, scale)
                    rotorMatrix.postTranslate(tileX + effectiveSize / 2f, tileY + effectiveSize / 2f)
                    virtualCanvas.drawBitmap(textures.sinkRotor, rotorMatrix, null)
                }
            }
        }

        // Draw Victory Banner
        if (gridEngine.isSolved) {
            val boxW = 140f
            val boxH = 46f
            val boxX = (nativeWidth - boxW) / 2f
            val boxY = (nativeHeight - boxH) / 2f

            bannerPaint.color = Color.argb(240, 8, 24, 32)
            bannerPaint.style = Paint.Style.FILL
            virtualCanvas.drawRoundRect(RectF(boxX, boxY, boxX + boxW, boxY + boxH), 4f, 4f, bannerPaint)

            bannerPaint.color = textColor
            bannerPaint.style = Paint.Style.STROKE
            bannerPaint.strokeWidth = 1.5f
            virtualCanvas.drawRoundRect(RectF(boxX, boxY, boxX + boxW, boxY + boxH), 4f, 4f, bannerPaint)

            textPaint.color = textColor
            val t1 = "DINAMO ONLINE!"
            val t1W = textPaint.measureText(t1)
            virtualCanvas.drawText(t1, (nativeWidth - t1W) / 2f, boxY + 14f, textPaint)

            val rating = if (gridEngine.moveCount <= gridEngine.parMoves) "★★★ PAR MASTER" else "★☆☆ POWERED"
            val t2W = subTextPaint.measureText(rating)
            virtualCanvas.drawText(rating, (nativeWidth - t2W) / 2f, boxY + 26f, subTextPaint)

            val prompt = "TAP: NEXT LEVEL"
            val t3W = subTextPaint.measureText(prompt)
            virtualCanvas.drawText(prompt, (nativeWidth - t3W) / 2f, boxY + 38f, subTextPaint)
        }
    }

    private fun getTextureForCell(cell: PuzzleCell): Bitmap {
        return when (cell.type) {
            PipeType.STRAIGHT -> if (cell.isPowered) textures.straightPowered else textures.straight
            PipeType.CORNER -> if (cell.isPowered) textures.cornerPowered else textures.corner
            PipeType.T_JUNCTION -> if (cell.isPowered) textures.tJunctionPowered else textures.tJunction
            PipeType.CROSS -> if (cell.isPowered) textures.crossPowered else textures.cross
            PipeType.SOURCE -> if (cell.isPowered) textures.sourcePowered else textures.source
            PipeType.SINK -> if (cell.isPowered) textures.sinkPowered else textures.sink
            PipeType.BLOCK -> textures.block
        }
    }
}
