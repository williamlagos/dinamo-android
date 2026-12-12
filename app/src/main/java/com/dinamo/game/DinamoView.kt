package com.dinamo.game

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.math.min

enum class ActiveMode {
    PUZZLE,
    ARCADE
}

class DinamoView(context: Context) : SurfaceView(context), SurfaceHolder.Callback, Runnable {

    val puzzleEngine = PuzzleGameEngine(context)
    val arcadeEngine = GameEngine(context)
    var mode: ActiveMode = ActiveMode.PUZZLE

    @Volatile
    private var isRunning = false
    private var gameThread: Thread? = null

    private val dstRect = Rect()
    private val renderPaint = Paint().apply {
        isFilterBitmap = false
        isDither = false
    }

    init {
        holder.addCallback(this)
        isFocusable = true
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        isRunning = true
        gameThread = Thread(this, "DinamoGameLoop")
        gameThread?.start()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        val nativeW = if (mode == ActiveMode.PUZZLE) puzzleEngine.nativeWidth else arcadeEngine.nativeWidth
        val nativeH = if (mode == ActiveMode.PUZZLE) puzzleEngine.nativeHeight else arcadeEngine.nativeHeight

        val scaleX = width.toFloat() / nativeW
        val scaleY = height.toFloat() / nativeH
        val scale = min(scaleX, scaleY)

        val targetW = (nativeW * scale).toInt()
        val targetH = (nativeH * scale).toInt()

        val left = (width - targetW) / 2
        val top = (height - targetH) / 2

        dstRect.set(left, top, left + targetW, top + targetH)
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        isRunning = false
        try {
            gameThread?.join(500)
        } catch (e: InterruptedException) {
            // Thread join cleanup
        }
    }

    override fun run() {
        var lastTime = System.nanoTime()

        while (isRunning) {
            val now = System.nanoTime()
            val dt = ((now - lastTime) / 1_000_000_000.0f).coerceIn(0.001f, 0.05f)
            lastTime = now

            if (mode == ActiveMode.PUZZLE) {
                puzzleEngine.update(dt)
                puzzleEngine.render()
            } else {
                arcadeEngine.update(dt)
                arcadeEngine.render()
            }

            drawFrame()

            val elapsedMs = (System.nanoTime() - now) / 1_000_000
            val sleepMs = 16 - elapsedMs
            if (sleepMs > 0) {
                try {
                    Thread.sleep(sleepMs)
                } catch (e: InterruptedException) {
                    break
                }
            }
        }
    }

    private fun drawFrame() {
        var canvas: Canvas? = null
        try {
            canvas = holder.lockCanvas()
            if (canvas != null) {
                canvas.drawColor(Color.BLACK)
                val bmp = if (mode == ActiveMode.PUZZLE) puzzleEngine.virtualBitmap else arcadeEngine.virtualBitmap
                canvas.drawBitmap(bmp, null, dstRect, renderPaint)
            }
        } finally {
            if (canvas != null) {
                holder.unlockCanvasAndPost(canvas)
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val nativeW = if (mode == ActiveMode.PUZZLE) puzzleEngine.nativeWidth else arcadeEngine.nativeWidth
        val nativeH = if (mode == ActiveMode.PUZZLE) puzzleEngine.nativeHeight else arcadeEngine.nativeHeight

        val virtualX = (event.x - dstRect.left) / dstRect.width() * nativeW
        val virtualY = (event.y - dstRect.top) / dstRect.height() * nativeH

        if (mode == ActiveMode.PUZZLE) {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                return puzzleEngine.handleTouch(virtualX, virtualY)
            }
            return true
        }

        // Arcade Touch Controls
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (arcadeEngine.isGameOver) {
                    arcadeEngine.startNewGame()
                    return true
                }
                if (virtualY < 24f) {
                    arcadeEngine.cycleTheme()
                    return true
                }
                arcadeEngine.playerX = virtualX.coerceIn(10f, arcadeEngine.nativeWidth - 10f)
                arcadeEngine.isFiring = true
            }
            MotionEvent.ACTION_MOVE -> {
                arcadeEngine.playerX = virtualX.coerceIn(10f, arcadeEngine.nativeWidth - 10f)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                arcadeEngine.isFiring = false
            }
        }
        return true
    }
}
