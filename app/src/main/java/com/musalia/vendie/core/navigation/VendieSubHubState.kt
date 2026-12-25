package com.musalia.vendie.core.navigation

data class VendieSubHubState(
    val currentRoute: VendieSubRoute = VendieSubRoute.MORE_HUB
) {
    val canGoBack: Boolean
        get() = currentRoute != VendieSubRoute.MORE_HUB

    fun open(route: VendieSubRoute): VendieSubHubState =
        copy(currentRoute = route)

    fun goBack(): VendieSubHubState =
        copy(currentRoute = VendieSubRoute.MORE_HUB)
}