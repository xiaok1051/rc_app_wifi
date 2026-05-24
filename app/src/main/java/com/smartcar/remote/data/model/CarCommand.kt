package com.smartcar.remote.data.model

enum class CarCommand(val code: Char) {
    STOP('1'),
    FORWARD('2'),
    BACKWARD('3'),
    TURN_LEFT('4'),
    TURN_RIGHT('5');

    companion object {
        fun fromCode(code: Char): CarCommand? = entries.find { it.code == code }
    }
}

enum class Direction {
    UP, DOWN, LEFT, RIGHT
}
