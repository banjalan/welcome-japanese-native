package com.welcomejapanese.app

object RustCore {
    init {
        System.loadLibrary("welcome_core")
    }

    external fun checkStroke(userPoints: FloatArray, guidePoints: FloatArray): Int
    external fun calcLevel(xp: Int): Int
    external fun rankTier(xp: Int): String
    external fun secondsUntilReset(nowUnixSec: Long, period: Int): Long
    external fun engineStatus(): String
}
