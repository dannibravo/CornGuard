package com.cornguard.app.ui.scan

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ManualCaptureOfferTest {

    private val corn = CaptureDecision.Decision(CaptureHint.READY, canCapture = true, cornDetected = true)
    private val notCorn = CaptureDecision.Decision(CaptureHint.NOT_CORN, canCapture = false, cornDetected = false)

    @Test
    fun `offered after the needed not-corn checks in a row`() {
        val offer = ManualCaptureOffer(3)
        assertFalse(offer.onCheck(notCorn))
        assertFalse(offer.onCheck(notCorn))
        assertTrue(offer.onCheck(notCorn))
    }

    @Test
    fun `a corn check starts the count again`() {
        val offer = ManualCaptureOffer(3)
        offer.onCheck(notCorn)
        offer.onCheck(notCorn)
        assertFalse(offer.onCheck(corn))
        assertFalse(offer.onCheck(notCorn))
        assertFalse(offer.onCheck(notCorn))
        assertTrue(offer.onCheck(notCorn))
    }

    @Test
    fun `stays offered once shown, so the button does not flicker`() {
        val offer = ManualCaptureOffer(1)
        assertTrue(offer.onCheck(notCorn))
        assertTrue(offer.onCheck(corn))
        assertTrue(offer.onCheck(notCorn))
    }

    @Test
    fun `reset hides it until the count is reached again`() {
        val offer = ManualCaptureOffer(2)
        offer.onCheck(notCorn)
        assertTrue(offer.onCheck(notCorn))
        offer.reset()
        assertFalse(offer.onCheck(notCorn))
        assertTrue(offer.onCheck(notCorn))
    }
}
