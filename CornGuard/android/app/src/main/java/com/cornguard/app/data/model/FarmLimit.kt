package com.cornguard.app.data.model

/**
 * How many farms one farmer account may register. KEEP IN SYNC with backend/convex/lib/farmLimit.ts,
 * which the server checks when a farm is saved.
 */
object FarmLimit {
    const val MAX = 10

    /** True when an account with [count] farms may not register another one. */
    fun isFull(count: Int): Boolean = count >= MAX
}
