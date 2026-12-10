package com.xinistar.gamebar.domain.model

enum class DndMode(val code: Int) {
    OFF(0), PRIORITY(1), TOTAL_SILENCE(2);

    companion object {
        fun fromCode(code: Int): DndMode = entries.firstOrNull { it.code == code } ?: OFF
    }
}
