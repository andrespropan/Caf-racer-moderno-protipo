package com.example

import com.example.audio.EngineCombustionProfile
import com.example.data.model.EngineType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lightweight JVM smoke test for the procedural engine profile. */
class ExampleRobolectricTest {

    @Test
    fun singleCylinderFourStrokeUsesOneIgnitionPer720DegreeCycle() {
        val profile = EngineCombustionProfile.forEngine(EngineType.SINGLE_4T)

        assertEquals(720f, profile.cycleDegrees, 0.001f)
        assertEquals(listOf(720f), profile.firingIntervalsDegrees())
        assertTrue(profile.pulseEnvelope(0.0, 3000.0) > 0.99)
    }
}
