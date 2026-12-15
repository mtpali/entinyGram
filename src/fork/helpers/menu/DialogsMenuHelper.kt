package desu.inugram.helpers.menu

import desu.inugram.InuConfig
import desu.inugram.helpers.dialogs.MainTabsHelper

object DialogsMenuHelper {
    @JvmStatic
    fun isEnabled(item: DialogsMenuConfig.Item): Boolean {
        return InuConfig.DIALOGS_MENU_ITEMS.value.firstOrNull { it.item == item }?.enabled ?: true
    }

    @JvmStatic
    fun useNewsChannelButton(): Boolean {
        if (InuConfig.CLASSIC_CHANNEL_BUTTON.value) return false
        if (!MainTabsHelper.isHidden && MainTabsMenuConfig.Item.FEED in MainTabsHelper.enabledOrder()) return true
        val drawer = InuConfig.NAVIGATION_DRAWER.value
        if (drawer && InuConfig.DRAWER_MENU_ITEMS.value.any { it.enabled && it.item == DrawerMenuConfig.Item.NEWS }) return true
        return !InuConfig.HIDE_DIALOGS_MENU.value &&
            InuConfig.DIALOGS_MENU_ITEMS.value.any { it.enabled && it.item == DialogsMenuConfig.Item.FEED }
    }

    fun isAvailable(item: DialogsMenuConfig.Item, walletAvailable: Boolean, proxyVisible: Boolean): Boolean {
        if (!item.isFeatureOn) return false
        return when (item) {
            DialogsMenuConfig.Item.WALLET -> walletAvailable
            DialogsMenuConfig.Item.PROXY -> proxyVisible
            else -> true
        }
    }

    @JvmStatic
    fun hasMainItems(walletAvailable: Boolean, proxyVisible: Boolean): Boolean {
        return InuConfig.DIALOGS_MENU_ITEMS.value.any { entry ->
            entry.enabled && isAvailable(entry.item, walletAvailable, proxyVisible)
        }
    }
}
