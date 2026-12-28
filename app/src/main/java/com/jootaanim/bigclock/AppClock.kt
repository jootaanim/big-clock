package com.jootaanim.bigclock

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 현재 시각 공급자.
 *
 * 시계·타이머가 이 시계만 보고 화면을 그린다. 테스트에서 [overrideNow] 나 [nowProvider] 를 바꿔
 * 시각을 주입할 수 있다.
 */
object AppClock {
    @Volatile
    var overrideNow: LocalDateTime? = null

    @Volatile
    var nowProvider: () -> LocalDateTime = { LocalDateTime.now() }

    fun now(): LocalDateTime = overrideNow ?: nowProvider()

    fun today(): LocalDate = now().toLocalDate()

    fun reset() {
        overrideNow = null
        nowProvider = { LocalDateTime.now() }
    }
}
