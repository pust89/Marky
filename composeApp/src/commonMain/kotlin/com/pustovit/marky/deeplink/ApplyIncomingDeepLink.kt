package com.pustovit.marky.deeplink

internal fun applyIncomingDeepLink(
    raw: String?,
    selectTab: (MarkyTab) -> Unit,
    handleDeepLink: (String) -> Boolean,
    openNotes: () -> Unit,
) {
    if (raw == null) return
    val address = normalizeMarkyAddress(raw)
    selectTab(tabOfMarkyAddress(address))
    val handled = handleDeepLink(address)
    selectTab(MarkyTab.Notes)
    if (!handled) openNotes()
}
