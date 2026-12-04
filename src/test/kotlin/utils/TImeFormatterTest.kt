package utils

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class TimeFormatterTest {

    @Nested
    inner class SubMinuteFormatting {
        @Test
        fun `zero nanoseconds formats as 00_000`() {
            assertEquals("00.000", formatCubeTime(0L))
        }

        @Test
        fun `sub-millisecond nanoseconds truncate down to 00_000`() {
            assertEquals("00.000", formatCubeTime(999_999L))
        }

        @Test
        fun `milliseconds only pad to three digits`() {
            assertEquals("00.005", formatCubeTime(5_000_000L))
            assertEquals("00.042", formatCubeTime(42_000_000L))
            assertEquals("00.999", formatCubeTime(999_000_000L))
        }

        @Test
        fun `single digit seconds pad with leading zero`() {
            // 1.322570649s from solves.json -> 1,322,570,649 ns
            assertEquals("01.322", formatCubeTime(1_322_570_649L))
            assertEquals("09.008", formatCubeTime(9_008_000_000L))
        }

        @Test
        fun `double digit seconds under one minute format without minutes prefix`() {
            // 11.483920115s from solves.json
            assertEquals("11.483", formatCubeTime(11_483_920_115L))
            // 42.659180447s from solves.json
            assertEquals("42.659", formatCubeTime(42_659_180_447L))
        }

        @Test
        fun `just under one minute formats as 59_999`() {
            assertEquals("59.999", formatCubeTime(59_999_999_999L))
        }
    }

    @Nested
    inner class MinuteAndOverFormatting {
        @Test
        fun `exact one minute switches to m_ss_SSS format`() {
            assertEquals("1:00.000", formatCubeTime(60_000_000_000L))
        }

        @Test
        fun `minutes with single digit seconds pad seconds to two digits`() {
            // 1m 5.007s = 65,007,000,000 ns
            assertEquals("1:05.007", formatCubeTime(65_007_000_000L))
            // 89.512340118s (5x5 solve) -> 1m 29.512s
            assertEquals("1:29.512", formatCubeTime(89_512_340_118L))
        }

        @Test
        fun `multi-minute solves format accurately`() {
            // 164.783019442s (6x6 solve) -> 2m 44.783s
            assertEquals("2:44.783", formatCubeTime(164_783_019_442L))
            // 248.194882109s (7x7 solve) -> 4m 08.194s
            assertEquals("4:08.194", formatCubeTime(248_194_882_109L))
        }

        @Test
        fun `double digit minutes do not truncate or wrap to hours`() {
            // 12m 34.567s = 754,567,000,000 ns
            assertEquals("12:34.567", formatCubeTime(754_567_000_000L))
        }
    }
}