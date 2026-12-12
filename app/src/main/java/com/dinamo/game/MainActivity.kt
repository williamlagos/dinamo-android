package com.dinamo.game

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var dinamoView: DinamoView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        dinamoView = DinamoView(this)
        setContentView(dinamoView)

        hideSystemUI()
    }

    override fun onResume() {
        super.onResume()
        hideSystemUI()
    }

    private fun hideSystemUI() {
        window.decorView.post {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                window.insetsController?.let { controller ->
                    controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                    controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                }
            } else {
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        or View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                )
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        // Toggle game mode via M key
        if (keyCode == KeyEvent.KEYCODE_M) {
            dinamoView.mode = if (dinamoView.mode == ActiveMode.PUZZLE) ActiveMode.ARCADE else ActiveMode.PUZZLE
            return true
        }

        if (dinamoView.mode == ActiveMode.PUZZLE) {
            when (keyCode) {
                KeyEvent.KEYCODE_R -> {
                    dinamoView.puzzleEngine.reset()
                    return true
                }
                KeyEvent.KEYCODE_S -> {
                    dinamoView.puzzleEngine.shuffle()
                    return true
                }
                KeyEvent.KEYCODE_N, KeyEvent.KEYCODE_SPACE -> {
                    dinamoView.puzzleEngine.nextLevel()
                    return true
                }
                KeyEvent.KEYCODE_P -> {
                    dinamoView.puzzleEngine.prevLevel()
                    return true
                }
                KeyEvent.KEYCODE_T, KeyEvent.KEYCODE_BUTTON_X -> {
                    dinamoView.puzzleEngine.cycleTheme()
                    return true
                }
                KeyEvent.KEYCODE_1 -> {
                    dinamoView.puzzleEngine.setTheme(GameTheme.DMG)
                    return true
                }
                KeyEvent.KEYCODE_2 -> {
                    dinamoView.puzzleEngine.setTheme(GameTheme.POCKET)
                    return true
                }
                KeyEvent.KEYCODE_3 -> {
                    dinamoView.puzzleEngine.setTheme(GameTheme.GBC)
                    return true
                }
                KeyEvent.KEYCODE_4 -> {
                    dinamoView.puzzleEngine.setTheme(GameTheme.ARCADE)
                    return true
                }
            }
        } else {
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_A -> {
                    dinamoView.arcadeEngine.moveLeft = true
                    return true
                }
                KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_D -> {
                    dinamoView.arcadeEngine.moveRight = true
                    return true
                }
                KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_ENTER -> {
                    if (dinamoView.arcadeEngine.isGameOver) {
                        dinamoView.arcadeEngine.startNewGame()
                    } else {
                        dinamoView.arcadeEngine.isFiring = true
                    }
                    return true
                }
                KeyEvent.KEYCODE_BUTTON_X, KeyEvent.KEYCODE_T -> {
                    dinamoView.arcadeEngine.cycleTheme()
                    return true
                }
                KeyEvent.KEYCODE_1 -> {
                    dinamoView.arcadeEngine.setTheme(GameTheme.DMG)
                    return true
                }
                KeyEvent.KEYCODE_2 -> {
                    dinamoView.arcadeEngine.setTheme(GameTheme.POCKET)
                    return true
                }
                KeyEvent.KEYCODE_3 -> {
                    dinamoView.arcadeEngine.setTheme(GameTheme.GBC)
                    return true
                }
                KeyEvent.KEYCODE_4 -> {
                    dinamoView.arcadeEngine.setTheme(GameTheme.ARCADE)
                    return true
                }
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (dinamoView.mode == ActiveMode.ARCADE) {
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_A -> {
                    dinamoView.arcadeEngine.moveLeft = false
                    return true
                }
                KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_D -> {
                    dinamoView.arcadeEngine.moveRight = false
                    return true
                }
                KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_ENTER -> {
                    dinamoView.arcadeEngine.isFiring = false
                    return true
                }
            }
        }
        return super.onKeyUp(keyCode, event)
    }
}
