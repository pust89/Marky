package com.pustovit.marky.deeplink

private val markyDeeplinkRelay = DeeplinkRelay()

/** Shells pass the raw string here. Parsing and navigation stay in [MarkyDeeplinkHandler]. */
fun submitMarkyDeeplink(raw: String) {
    markyDeeplinkRelay.submit(raw)
}

internal fun attachMarkyDeeplinkHandler(handler: MarkyDeeplinkHandler): () -> Unit =
    markyDeeplinkRelay.attach(handler)

/**
 * Holds the active handler. A string that arrives before the graph is up waits,
 * then the handler opens it once.
 */
internal class DeeplinkRelay {
    private var handler: MarkyDeeplinkHandler? = null
    private val pending = mutableListOf<String>()

    fun submit(raw: String) {
        val current = handler
        if (current == null) {
            pending += raw
        } else {
            current.open(raw)
        }
    }

    fun attach(handler: MarkyDeeplinkHandler): () -> Unit {
        this.handler = handler
        val queued = pending.toList()
        pending.clear()
        queued.forEach { raw -> handler.open(raw) }
        return {
            if (this.handler === handler) this.handler = null
        }
    }
}
