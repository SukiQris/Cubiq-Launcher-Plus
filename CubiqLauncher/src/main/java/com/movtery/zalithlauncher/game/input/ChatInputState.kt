package com.movtery.zalithlauncher.game.input

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import net.kdt.pojavlaunch.LwjglGlfwKeycode

/**
 * Tracks whether the in-game chat is open, so the game view can be lifted above the soft keyboard
 * only while typing in chat.
 */
object ChatInputState {
    private val _isOpen = MutableStateFlow(false)
    val isOpen: StateFlow<Boolean> = _isOpen

    /**
     * T or / pressed from a control button or hardware key opens chat. Keys typed through the
     * soft keyboard are ignored, so text fields such as signs or anvils never count as chat.
     */
    @JvmStatic
    fun onKey(keycode: Int, isDown: Boolean, fromSoftKeyboard: Boolean) {
        if (!isDown) return
        when (keycode) {
            LwjglGlfwKeycode.GLFW_KEY_T.toInt(), LwjglGlfwKeycode.GLFW_KEY_SLASH.toInt() ->
                if (!fromSoftKeyboard) _isOpen.value = true
            LwjglGlfwKeycode.GLFW_KEY_ENTER.toInt(), LwjglGlfwKeycode.GLFW_KEY_KP_ENTER.toInt(),
            LwjglGlfwKeycode.GLFW_KEY_ESCAPE.toInt() -> _isOpen.value = false
        }
    }
}
