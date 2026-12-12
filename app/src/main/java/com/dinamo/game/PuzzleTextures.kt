package com.dinamo.game

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

class PuzzleTextures {
    var tileBase: Bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    var straight: Bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    var straightPowered: Bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    var corner: Bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    var cornerPowered: Bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    var tJunction: Bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    var tJunctionPowered: Bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    var cross: Bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    var crossPowered: Bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    var source: Bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    var sourcePowered: Bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    var sink: Bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    var sinkPowered: Bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    var sinkRotor: Bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    var block: Bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)

    private val size = 24

    private data class Palette(
        val plate: Int,
        val border: Int,
        val pipeEdge: Int,
        val pipeFill: Int,
        val coreOff: Int,
        val coreOn: Int,
        val accent: Int
    )

    private fun getPalette(theme: GameTheme): Palette {
        return when (theme) {
            GameTheme.DMG -> Palette(
                plate = Color.rgb(52, 104, 86),       // #346856
                border = Color.rgb(8, 24, 32),        // #081820
                pipeEdge = Color.rgb(8, 24, 32),
                pipeFill = Color.rgb(136, 192, 112),  // #88c070
                coreOff = Color.rgb(8, 24, 32),
                coreOn = Color.rgb(224, 248, 208),   // #e0f8d0
                accent = Color.rgb(224, 248, 208)
            )
            GameTheme.POCKET -> Palette(
                plate = Color.rgb(85, 85, 85),
                border = Color.BLACK,
                pipeEdge = Color.BLACK,
                pipeFill = Color.rgb(170, 170, 170),
                coreOff = Color.BLACK,
                coreOn = Color.WHITE,
                accent = Color.WHITE
            )
            GameTheme.GBC -> Palette(
                plate = Color.rgb(24, 36, 60),
                border = Color.rgb(11, 18, 32),
                pipeEdge = Color.BLACK,
                pipeFill = Color.rgb(248, 184, 0),    // Gold
                coreOff = Color.rgb(10, 16, 29),
                coreOn = Color.rgb(0, 240, 255),      // Cyan plasma
                accent = Color.rgb(248, 88, 152)
            )
            GameTheme.ARCADE -> Palette(
                plate = Color.rgb(28, 22, 48),
                border = Color.rgb(13, 10, 23),
                pipeEdge = Color.BLACK,
                pipeFill = Color.rgb(248, 88, 120),   // Magenta
                coreOff = Color.rgb(18, 11, 34),
                coreOn = Color.rgb(255, 238, 0),      // Yellow
                accent = Color.CYAN
            )
        }
    }

    fun generate(theme: GameTheme) {
        val pal = getPalette(theme)
        val paint = Paint().apply { isAntiAlias = false }

        fun createDrawing(draw: (Canvas) -> Unit): Bitmap {
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            draw(c)
            return bmp
        }

        fun drawBase(c: Canvas) {
            paint.color = pal.plate
            paint.style = Paint.Style.FILL
            c.drawRect(1f, 1f, (size - 1).toFloat(), (size - 1).toFloat(), paint)

            paint.color = pal.border
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1f
            c.drawRect(0.5f, 0.5f, size - 0.5f, size - 0.5f, paint)

            paint.style = Paint.Style.FILL
            c.drawRect(2f, 2f, 4f, 4f, paint)
            c.drawRect((size - 4).toFloat(), 2f, (size - 2).toFloat(), 4f, paint)
            c.drawRect(2f, (size - 4).toFloat(), 4f, (size - 2).toFloat(), paint)
            c.drawRect((size - 4).toFloat(), (size - 4).toFloat(), (size - 2).toFloat(), (size - 2).toFloat(), paint)
        }

        val mid = size / 2f
        val pipeW = 8f
        val coreW = 4f
        val hp = pipeW / 2f
        val hc = coreW / 2f

        tileBase = createDrawing { c -> drawBase(c) }

        straight = createDrawing { c ->
            drawBase(c)
            paint.color = pal.pipeEdge
            c.drawRect(mid - hp - 1, 0f, mid + hp + 1, size.toFloat(), paint)
            paint.color = pal.pipeFill
            c.drawRect(mid - hp, 0f, mid + hp, size.toFloat(), paint)
            paint.color = pal.coreOff
            c.drawRect(mid - hc, 0f, mid + hc, size.toFloat(), paint)
        }

        straightPowered = createDrawing { c ->
            drawBase(c)
            paint.color = pal.pipeEdge
            c.drawRect(mid - hp - 1, 0f, mid + hp + 1, size.toFloat(), paint)
            paint.color = pal.pipeFill
            c.drawRect(mid - hp, 0f, mid + hp, size.toFloat(), paint)
            paint.color = pal.coreOn
            c.drawRect(mid - hc, 0f, mid + hc, size.toFloat(), paint)
        }

        corner = createDrawing { c ->
            drawBase(c)
            paint.color = pal.pipeEdge
            c.drawRect(mid - hp - 1, 0f, mid + hp + 1, mid + hp + 1, paint)
            c.drawRect(mid - hp - 1, mid - hp - 1, size.toFloat(), mid + hp + 1, paint)
            paint.color = pal.pipeFill
            c.drawRect(mid - hp, 0f, mid + hp, mid + hp, paint)
            c.drawRect(mid - hp, mid - hp, size.toFloat(), mid + hp, paint)
            paint.color = pal.coreOff
            c.drawRect(mid - hc, 0f, mid + hc, mid + hc, paint)
            c.drawRect(mid - hc, mid - hc, size.toFloat(), mid + hc, paint)
        }

        cornerPowered = createDrawing { c ->
            drawBase(c)
            paint.color = pal.pipeEdge
            c.drawRect(mid - hp - 1, 0f, mid + hp + 1, mid + hp + 1, paint)
            c.drawRect(mid - hp - 1, mid - hp - 1, size.toFloat(), mid + hp + 1, paint)
            paint.color = pal.pipeFill
            c.drawRect(mid - hp, 0f, mid + hp, mid + hp, paint)
            c.drawRect(mid - hp, mid - hp, size.toFloat(), mid + hp, paint)
            paint.color = pal.coreOn
            c.drawRect(mid - hc, 0f, mid + hc, mid + hc, paint)
            c.drawRect(mid - hc, mid - hc, size.toFloat(), mid + hc, paint)
        }

        tJunction = createDrawing { c ->
            drawBase(c)
            paint.color = pal.pipeEdge
            c.drawRect(mid - hp - 1, 0f, mid + hp + 1, size.toFloat(), paint)
            c.drawRect(mid - hp, mid - hp - 1, size.toFloat(), mid + hp + 1, paint)
            paint.color = pal.pipeFill
            c.drawRect(mid - hp, 0f, mid + hp, size.toFloat(), paint)
            c.drawRect(mid - hp, mid - hp, size.toFloat(), mid + hp, paint)
            paint.color = pal.coreOff
            c.drawRect(mid - hc, 0f, mid + hc, size.toFloat(), paint)
            c.drawRect(mid - hc, mid - hc, size.toFloat(), mid + hc, paint)
        }

        tJunctionPowered = createDrawing { c ->
            drawBase(c)
            paint.color = pal.pipeEdge
            c.drawRect(mid - hp - 1, 0f, mid + hp + 1, size.toFloat(), paint)
            c.drawRect(mid - hp, mid - hp - 1, size.toFloat(), mid + hp + 1, paint)
            paint.color = pal.pipeFill
            c.drawRect(mid - hp, 0f, mid + hp, size.toFloat(), paint)
            c.drawRect(mid - hp, mid - hp, size.toFloat(), mid + hp, paint)
            paint.color = pal.coreOn
            c.drawRect(mid - hc, 0f, mid + hc, size.toFloat(), paint)
            c.drawRect(mid - hc, mid - hc, size.toFloat(), mid + hc, paint)
        }

        cross = createDrawing { c ->
            drawBase(c)
            paint.color = pal.pipeEdge
            c.drawRect(mid - hp - 1, 0f, mid + hp + 1, size.toFloat(), paint)
            c.drawRect(0f, mid - hp - 1, size.toFloat(), mid + hp + 1, paint)
            paint.color = pal.pipeFill
            c.drawRect(mid - hp, 0f, mid + hp, size.toFloat(), paint)
            c.drawRect(0f, mid - hp, size.toFloat(), mid + hp, paint)
            paint.color = pal.coreOff
            c.drawRect(mid - hc, 0f, mid + hc, size.toFloat(), paint)
            c.drawRect(0f, mid - hc, size.toFloat(), mid + hc, paint)
        }

        crossPowered = createDrawing { c ->
            drawBase(c)
            paint.color = pal.pipeEdge
            c.drawRect(mid - hp - 1, 0f, mid + hp + 1, size.toFloat(), paint)
            c.drawRect(0f, mid - hp - 1, size.toFloat(), mid + hp + 1, paint)
            paint.color = pal.pipeFill
            c.drawRect(mid - hp, 0f, mid + hp, size.toFloat(), paint)
            c.drawRect(0f, mid - hp, size.toFloat(), mid + hp, paint)
            paint.color = pal.coreOn
            c.drawRect(mid - hc, 0f, mid + hc, size.toFloat(), paint)
            c.drawRect(0f, mid - hc, size.toFloat(), mid + hc, paint)
        }

        source = createDrawing { c ->
            drawBase(c)
            paint.color = pal.pipeFill
            c.drawRect(mid, mid - 3f, size.toFloat(), mid + 3f, paint)
            c.drawCircle(mid - 2f, mid, 7f, paint)
            paint.color = pal.coreOff
            c.drawCircle(mid - 2f, mid, 4f, paint)
        }

        sourcePowered = createDrawing { c ->
            drawBase(c)
            paint.color = pal.pipeFill
            c.drawRect(mid, mid - 3f, size.toFloat(), mid + 3f, paint)
            c.drawCircle(mid - 2f, mid, 7f, paint)
            paint.color = pal.coreOn
            c.drawRect(mid, mid - 1f, size.toFloat(), mid + 1f, paint)
            c.drawCircle(mid - 2f, mid, 4f, paint)
        }

        sink = createDrawing { c ->
            drawBase(c)
            paint.color = pal.pipeFill
            c.drawRect(0f, mid - 3f, mid, mid + 3f, paint)
            c.drawRect(mid - 6f, mid - 6f, mid + 6f, mid + 6f, paint)
            paint.color = pal.coreOff
            c.drawRect(mid - 4f, mid - 4f, mid + 4f, mid + 4f, paint)
        }

        sinkPowered = createDrawing { c ->
            drawBase(c)
            paint.color = pal.pipeFill
            c.drawRect(0f, mid - 3f, mid, mid + 3f, paint)
            c.drawRect(mid - 6f, mid - 6f, mid + 6f, mid + 6f, paint)
            paint.color = pal.accent
            c.drawRect(mid - 4f, mid - 4f, mid + 4f, mid + 4f, paint)
            paint.color = pal.coreOn
            c.drawRect(0f, mid - 1f, mid, mid + 1f, paint)
        }

        sinkRotor = createDrawing { c ->
            paint.color = pal.coreOn
            c.drawRect(mid - 1f, mid - 5f, mid + 1f, mid + 5f, paint)
            c.drawRect(mid - 5f, mid - 1f, mid + 5f, mid + 1f, paint)
            paint.color = pal.accent
            c.drawRect(mid - 1.5f, mid - 1.5f, mid + 1.5f, mid + 1.5f, paint)
        }

        block = createDrawing { c ->
            drawBase(c)
            paint.color = pal.pipeEdge
            c.drawRect(4f, 4f, size - 4f, size - 4f, paint)
        }
    }
}
