@file:Suppress("DEPRECATION")

package desu.inugram.helpers.dialogs

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SimpleItemAnimator
import desu.inugram.InuConfig
import desu.inugram.helpers.InuPrefs
import desu.inugram.helpers.theme.MonetHelper
import desu.inugram.helpers.dialogs.DrawerHelper.setupMainFragment
import desu.inugram.helpers.menu.DialogsMenuConfig
import desu.inugram.helpers.menu.DialogsMenuHelper
import desu.inugram.helpers.menu.MenuItemVisibilityHelper
import desu.inugram.helpers.security.GhostHelper
import desu.inugram.ui.drawer.DrawerAccountsView
import desu.inugram.ui.drawer.DrawerLayoutAdapter
import desu.inugram.ui.drawer.DrawerProfileCell
import org.telegram.ui.Components.chat.layouts.ChatActivityFadeView
import desu.inugram.ui.drawer.DrawerSwipeController
import desu.inugram.ui.settings.InuSettingsActivity
import desu.inugram.ui.settings.GhostModeSettingsActivity
import desu.inugram.ui.drawer.DrawerSwitchCell
import desu.inugram.ui.drawer.DrawerThemeButton
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.AndroidUtilities.dp
import org.telegram.messenger.BuildVars
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.DialogObject
import org.telegram.messenger.FileLoader
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.MessagesController
import org.telegram.messenger.NotificationCenter
import org.telegram.messenger.R
import org.telegram.messenger.SharedConfig
import org.telegram.messenger.UserConfig
import org.telegram.tgnet.ConnectionsManager
import org.telegram.tgnet.TLRPC
import org.telegram.tgnet.tl.TL_stars
import org.telegram.ui.AccountFrozenAlert
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.ActionBar.DrawerLayoutContainer
import org.telegram.ui.ActionBar.INavigationLayout
import org.telegram.ui.ActionBar.MenuDrawable
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.ActionIntroActivity
import org.telegram.ui.CallLogActivity
import org.telegram.ui.ChannelCreateActivity
import org.telegram.ui.ChatActivity
import org.telegram.ui.Components.AnimatedEmojiDrawable
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.ItemOptions
import org.telegram.ui.Components.LayoutHelper
import org.telegram.ui.Components.RecyclerListView
import org.telegram.ui.ContactsActivity
import org.telegram.ui.DialogsActivity
import org.telegram.ui.GroupCreateActivity
import org.telegram.ui.LaunchActivity
import org.telegram.ui.MainTabsActivity
import org.telegram.ui.ProfileActivity
import org.telegram.ui.ProxyListActivity
import org.telegram.ui.SelectAnimatedEmojiDialog
import org.telegram.ui.SettingsActivity
import org.telegram.ui.ThemeActivity
import org.telegram.ui.Stars.StarGiftSheet
import org.telegram.ui.Stars.StarsController

@SuppressLint("StaticFieldLeak")
object DrawerHelper {

    private var adapter: DrawerLayoutAdapter? = null
    private var sideMenu: RecyclerListView? = null
    private var sideMenuContainer: FrameLayout? = null
    private var accountsView: DrawerAccountsView? = null
    private var themeButton: DrawerThemeButton? = null
    private var drawerColumn: LinearLayout? = null
    private var drawerCard: FrameLayout? = null
    private var fadeView: ChatActivityFadeView? = null
    private var themeObserver: NotificationCenter.NotificationCenterDelegate? = null
    private var destroyCallbacks: android.app.Application.ActivityLifecycleCallbacks? = null
    private var observedApp: android.app.Application? = null
    private var proxyObserver: NotificationCenter.NotificationCenterDelegate? = null
    private var menuDrawableRef: MenuDrawable? = null
    private var statusPopup: SelectAnimatedEmojiDialog.SelectAnimatedEmojiDialogWindow? = null

    @JvmStatic
    fun setupMainFragment(activity: LaunchActivity, layout: INavigationLayout, dlc: DrawerLayoutContainer) {
        layout.addFragmentToStack(MainTabsActivity())
        if (InuConfig.NAVIGATION_DRAWER.value) setup(activity, dlc, layout)
    }

    @JvmStatic
    fun ensureSetup(layout: INavigationLayout?) {
        if (!InuConfig.NAVIGATION_DRAWER.value || layout == null) return
        val dlc = layout.drawerLayoutContainer ?: return
        if (dlc.inu_drawer == null) {
            setup(dlc.context, dlc, layout)
        } else {
            notifyDataChanged()
            refreshUpdateState()
        }
    }

    @JvmStatic
    fun setEnabled(layout: INavigationLayout?, enabled: Boolean): Boolean {
        InuConfig.NAVIGATION_DRAWER.value = enabled
        if (enabled) ensureSetup(layout) else teardown(layout)
        return enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && InuConfig.DRAWER_BACK_GESTURE.value
    }

    @JvmStatic
    fun teardown(layout: INavigationLayout?) {
        val dlc = layout?.drawerLayoutContainer
        val controller = dlc?.inu_drawer
        if (controller != null) {
            controller.detach()
            dlc.inu_drawer = null
        }
        destroyCallbacks?.let { cb ->
            observedApp?.unregisterActivityLifecycleCallbacks(cb)
        }
        destroyCallbacks = null
        observedApp = null
        themeObserver?.let { obs ->
            NotificationCenter.getGlobalInstance().removeObserver(obs, NotificationCenter.didSetNewTheme)
            NotificationCenter.getGlobalInstance().removeObserver(obs, NotificationCenter.reloadInterface)
        }
        themeObserver = null
        proxyObserver?.let { obs ->
            NotificationCenter.getGlobalInstance().removeObserver(obs, NotificationCenter.proxySettingsChanged)
        }
        proxyObserver = null
        adapter = null
        sideMenu = null
        sideMenuContainer = null
        accountsView = null
        themeButton = null
        drawerColumn = null
        drawerCard = null
        fadeView = null
        menuDrawableRef = null
    }

    fun refreshUpdateState() {
        if (!InuConfig.NAVIGATION_DRAWER.value) return
        applyInsets()
        refreshMenuButton(false)
    }

    @JvmStatic
    fun setup(
        context: Context,
        drawerLayoutContainer: DrawerLayoutContainer,
        actionBarLayout: INavigationLayout,
    ) {
        val sm = object : RecyclerListView(context) {
            // the account block handles its own touches; selecting it as a row presses every account inside
            override fun allowSelectChildAtPosition(child: View) = child !is DrawerAccountsView
        }
        val accountsAtBottom = InuConfig.DRAWER_BOTTOM_ACCOUNTS.value
        val floating = isFloating
        sm.layoutManager = LinearLayoutManager(context).apply {
            reverseLayout = accountsAtBottom && InuConfig.DRAWER_ITEMS_AT_BOTTOM.value
        }
        val accounts = DrawerAccountsView(context, drawerLayoutContainer)
        accountsView = accounts
        val newAdapter = DrawerLayoutAdapter(context, if (accountsAtBottom) null else accounts) { itemId, switchView, checked ->
            when (itemId) {
                ITEM_NIGHT_MODE -> toggleNightMode(switchView, drawerLayoutContainer)
                ITEM_GHOST -> applyGhostEnabled(checked)
                else -> applyProxyEnabled(checked)
            }
        }
        adapter = newAdapter
        sideMenu = sm
        sm.adapter = newAdapter
        // the header is a single view instance, so it can't get a second holder for a change animation
        (sm.itemAnimator as? SimpleItemAnimator)?.supportsChangeAnimations = false
        sm.setVerticalScrollBarEnabled(false)
        sm.clipToPadding = false
        sm.setPadding(dp(12f), 0, dp(12f), 0)
        sm.setSelectorRadius(dp(24f))
        if (accountsAtBottom) {
            sm.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) = updateBottomFade()
            })
        }
        applySideMenuColors(sm)

        sm.setOnItemClickListener { view, position ->
            handleItemClick(position, view, drawerLayoutContainer, actionBarLayout, newAdapter)
        }

        // sized by the list alone: the fade takes all the height it is offered, which would stretch the floating card
        val menuFrame = object : FrameLayout(context) {
            override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                measureChild(sm, widthMeasureSpec, heightMeasureSpec)
                val width = resolveSize(sm.measuredWidth, widthMeasureSpec)
                val height = resolveSize(sm.measuredHeight, heightMeasureSpec)
                setMeasuredDimension(width, height)
                val exactW = MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY)
                val exactH = MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY)
                for (i in 0 until childCount) {
                    val child = getChildAt(i)
                    if (child === sm && sm.measuredWidth == width && sm.measuredHeight == height) continue
                    child.measure(exactW, exactH)
                }
            }
        }
        menuFrame.addView(sm, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        val fade = ChatActivityFadeView(context)
        fade.setupColorKey(Theme.key_chats_menuBackground)
        fade.setFadeHeightTop(dp(24f))
        fadeView = fade
        menuFrame.addView(fade, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

        val column = LinearLayout(context)
        column.orientation = LinearLayout.VERTICAL
        column.addView(menuFrame, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        if (accountsAtBottom) {
            column.addView(accounts, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
        drawerColumn = column

        val container = FrameLayout(context)
        sideMenuContainer = container
        val card = if (floating) FrameLayout(context) else null
        drawerCard = card
        if (card != null) {
            card.clipToOutline = true
            card.addView(column, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            container.addView(card, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM))
            container.setOnClickListener { drawerLayoutContainer.inu_drawer?.closeDrawer(false) }
        } else {
            container.addView(column, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        }
        applyDrawerBackground()
        if (!accountsAtBottom) {
            val buttonSize = dp(DrawerThemeButton.SIZE_DP.toFloat())
            val button = DrawerThemeButton(context, drawerLayoutContainer)
            themeButton = button
            container.addView(button, FrameLayout.LayoutParams(buttonSize, buttonSize, Gravity.LEFT or Gravity.BOTTOM))
        }
        applyInsets()
        container.setOnApplyWindowInsetsListener { _, insets ->
            applyInsets()
            insets
        }

        val width = minOf(
            dp(320f),
            minOf(AndroidUtilities.displaySize.x, AndroidUtilities.displaySize.y) - dp(56f)
        )

        val lp = FrameLayout.LayoutParams(width, ViewGroup.LayoutParams.MATCH_PARENT)
        val controller = DrawerSwipeController(drawerLayoutContainer)
        drawerLayoutContainer.inu_drawer = controller
        controller.setDrawerLayout(container, column, lp, floating)
        controller.setAllowOpenDrawer(true, false)

        installThemeObserver()
        installProxyObserver()
        installDestroyHook(context as? Activity, actionBarLayout)
    }

    private fun installDestroyHook(activity: Activity?, actionBarLayout: INavigationLayout) {
        destroyCallbacks?.let { cb -> observedApp?.unregisterActivityLifecycleCallbacks(cb) }
        destroyCallbacks = null
        observedApp = null
        val app = activity?.application ?: return
        val activityRef = java.lang.ref.WeakReference(activity)
        val layoutRef = java.lang.ref.WeakReference(actionBarLayout)
        val cb = object : android.app.Application.ActivityLifecycleCallbacks {
            override fun onActivityDestroyed(destroyed: Activity) {
                if (destroyed === activityRef.get()) teardown(layoutRef.get())
            }
            override fun onActivityCreated(a: Activity, s: android.os.Bundle?) {}
            override fun onActivityStarted(a: Activity) {}
            override fun onActivityResumed(a: Activity) {}
            override fun onActivityPaused(a: Activity) {}
            override fun onActivityStopped(a: Activity) {}
            override fun onActivitySaveInstanceState(a: Activity, s: android.os.Bundle) {}
        }
        destroyCallbacks = cb
        observedApp = app
        app.registerActivityLifecycleCallbacks(cb)
    }


    private val isFloating: Boolean
        get() = InuConfig.DRAWER_BOTTOM_ACCOUNTS.value && InuConfig.DRAWER_ITEMS_AT_BOTTOM.value && InuConfig.DRAWER_FLOATING.value

    private fun applyDrawerBackground() {
        val color = Theme.getColor(Theme.key_chats_menuBackground)
        val card = drawerCard
        if (card == null) {
            sideMenuContainer?.setBackgroundColor(color)
        } else {
            sideMenuContainer?.background = null
            card.background = Theme.createRoundRectDrawable(dp(FLOATING_CORNER_RADIUS_DP), color)
        }
    }

    @JvmStatic
    fun createMenuDrawable(): MenuDrawable = MenuDrawable().also {
        it.setRoundCap()
        refreshMenuButton(it, false)
    }

    @JvmStatic
    fun refreshMenuButton(drawable: MenuDrawable?, animated: Boolean) {
        if (drawable != null) menuDrawableRef = drawable
        val d = drawable ?: menuDrawableRef ?: return
        val type = MenuDrawable.TYPE_DEFAULT
        val downloadProgress = 0f
        d.setType(type, animated)
        d.setUpdateDownloadProgress(downloadProgress, animated)
    }

    private fun refreshMenuButton(animated: Boolean) {
        refreshMenuButton(null, animated)
    }

    private fun updateBottomFade() {
        val list = sideMenu ?: return
        fadeView?.setFadeZoneBottom(if (list.canScrollVertically(1)) dp(BOTTOM_ACCOUNTS_FADE_DP) else 0)
    }

    private fun applyInsets() {
        val updateBanner = if (SharedConfig.isAppUpdateAvailable()) dp(UPDATE_BANNER_HEIGHT_DP) else 0
        val statusBar = AndroidUtilities.statusBarHeight
        if (drawerCard != null) {
            val gap = dp(FLOATING_GAP_DP)
            val topPadding = dp(FLOATING_TOP_PADDING_DP)
            val bottomFade = dp(BOTTOM_ACCOUNTS_FADE_DP)
            sideMenuContainer?.setPadding(gap, statusBar + gap, 0, AndroidUtilities.navigationBarHeight + gap)
            sideMenu?.let { it.setPadding(it.paddingLeft, topPadding, it.paddingRight, 0) }
            fadeView?.setFadeHeightTop(topPadding)
            fadeView?.setFadeZoneTop(topPadding)
            fadeView?.setFadeHeightBottom(bottomFade)
            updateBottomFade()
            drawerColumn?.setPadding(0, 0, 0, dp(FLOATING_BOTTOM_PADDING_DP) + updateBanner)
            return
        }
        val bottomInset = AndroidUtilities.navigationBarHeight + updateBanner
        val accountsAtBottom = InuConfig.DRAWER_BOTTOM_ACCOUNTS.value
        fadeView?.setFadeZoneTop(statusBar)
        val buttonMargin = dp(THEME_BUTTON_MARGIN_DP)
        themeButton?.let { button ->
            val lp = button.layoutParams as FrameLayout.LayoutParams
            lp.leftMargin = buttonMargin
            lp.bottomMargin = bottomInset + buttonMargin
            button.layoutParams = lp
        }
        val bottomFade = if (accountsAtBottom) dp(BOTTOM_ACCOUNTS_FADE_DP) else bottomInset + dp(DrawerThemeButton.SIZE_DP.toFloat()) + buttonMargin * 2
        fadeView?.inu_setFadeHeightBottom(bottomFade, !accountsAtBottom)
        if (accountsAtBottom) updateBottomFade() else fadeView?.setFadeZoneBottom(bottomFade)
        sideMenu?.let {
            it.setPadding(it.paddingLeft, if (accountsAtBottom) statusBar + dp(8f) else statusBar, it.paddingRight, if (accountsAtBottom) 0 else bottomFade)
        }
        drawerColumn?.setPadding(0, 0, 0, if (accountsAtBottom) bottomInset else 0)
    }

    /** Tint for drawer surfaces that sit on the menu background (current account, theme button). */
    @JvmStatic
    fun getTonalColor(): Int = ColorUtils.blendARGB(
        Theme.getColor(Theme.key_chats_menuBackground),
        Theme.getColor(Theme.key_chats_menuItemText),
        0.08f,
    )

    private fun applySideMenuColors(sm: RecyclerListView) {
        val bg = Theme.getColor(Theme.key_chats_menuBackground)
        sm.setBackgroundColor(bg)
        sm.setGlowColor(bg)
        sm.setSelectorDrawableColor(Theme.getColor(Theme.key_listSelector))
    }

    private fun installThemeObserver() {
        if (themeObserver != null) return
        val obs = NotificationCenter.NotificationCenterDelegate { id, _, _ ->
            if (id == NotificationCenter.didSetNewTheme || id == NotificationCenter.reloadInterface) {
                refreshTheme()
            }
        }
        themeObserver = obs
        NotificationCenter.getGlobalInstance().addObserver(obs, NotificationCenter.didSetNewTheme)
        NotificationCenter.getGlobalInstance().addObserver(obs, NotificationCenter.reloadInterface)
    }

    private fun installProxyObserver() {
        if (proxyObserver != null) return
        val obs = NotificationCenter.NotificationCenterDelegate { id, _, _ ->
            if (id == NotificationCenter.proxySettingsChanged) {
                adapter?.notifyDataSetChanged()
            }
        }
        proxyObserver = obs
        NotificationCenter.getGlobalInstance().addObserver(obs, NotificationCenter.proxySettingsChanged)
    }

    fun toggleNightMode(source: View, drawerLayoutContainer: DrawerLayoutContainer, themeButton: DrawerThemeButton? = null) {
        if (DialogsActivity.switchingTheme) {
            adapter?.notifyDataSetChanged()
            return
        }
        DialogsActivity.switchingTheme = true
        val (target, toDark) = pickToggleTheme()
        val post = {
            val pos = IntArray(2)
            source.getLocationInWindow(pos)
            pos[0] += source.measuredWidth / 2
            pos[1] += source.measuredHeight / 2
            NotificationCenter.getGlobalInstance().postNotificationName(
                NotificationCenter.needSetDayNightTheme, target, false, pos, -1, toDark, themeButton,
            )
        }
        if (themeButton != null) themeButton.playSwitch(toDark, post) else post()
        val nav = drawerLayoutContainer.parentActionBarLayout
        Theme.turnOffAutoNight(nav?.lastFragment?.let { BulletinFactory.of(it) }) {
            drawerLayoutContainer.inu_drawer?.closeDrawer(false)
            nav.presentFragment(ThemeActivity(ThemeActivity.THEME_TYPE_NIGHT))
        }
    }

    private fun pickToggleTheme(): Pair<Theme.ThemeInfo?, Boolean> {
        val preferences = InuPrefs.of("themeconfig")
        if (MonetHelper.isMonetActive()) {
            val result = MonetHelper.getToggleTheme()
            val toDark = result?.toDark ?: !Theme.isCurrentThemeDark()
            val target = result?.themeInfo ?: if (toDark) {
                Theme.getTheme("Monet Dark") ?: Theme.getTheme("Dark Blue")
            } else {
                Theme.getTheme("Monet Light") ?: Theme.getTheme("Blue")
            }
            preferences.edit().putString(if (toDark) "lastDarkTheme" else "lastDayTheme", target.key).apply()
            return target to toDark
        }
        var dayThemeName = preferences.getString("lastDayTheme", "Blue")!!
        if (Theme.getTheme(dayThemeName)?.isDark != false || dayThemeName.startsWith("Monet")) dayThemeName = "Blue"
        var nightThemeName = preferences.getString("lastDarkTheme", "Dark Blue")!!
        if (Theme.getTheme(nightThemeName)?.isDark != true || nightThemeName.startsWith("Monet")) nightThemeName = "Dark Blue"
        val activeTheme = Theme.getActiveTheme()
        if (dayThemeName == nightThemeName) {
            if (activeTheme.isDark || dayThemeName == "Dark Blue" || dayThemeName == "Night") {
                dayThemeName = "Blue"
            } else {
                nightThemeName = "Dark Blue"
            }
        }
        val toDark = dayThemeName == activeTheme.key
        return Theme.getTheme(if (toDark) nightThemeName else dayThemeName) to toDark
    }

    private fun applyProxyEnabled(enabled: Boolean) {
        val proxy = if (enabled) SharedConfig.currentProxy else null
        MessagesController.getGlobalMainSettings().edit()
            .putBoolean("proxy_enabled", enabled && proxy != null)
            .apply()
        if (proxy != null) {
            ConnectionsManager.setProxySettings(true, proxy.settings)
        } else {
            ConnectionsManager.setProxySettings(false, null)
        }
        NotificationCenter.getGlobalInstance()
            .postNotificationName(NotificationCenter.proxySettingsChanged)
    }

    private fun applyGhostEnabled(enabled: Boolean) {
        GhostHelper.setGhostMode(enabled)
        adapter?.notifyDataSetChanged()
        val lastFragment = LaunchActivity.instance?.actionBarLayout?.lastFragment
        if (lastFragment is DialogsActivity) {
            lastFragment.updateStatus(UserConfig.getInstance(lastFragment.currentAccount).currentUser, true)
        }
        if (lastFragment != null) {
            val str = getString(if (enabled) R.string.InuGhostEnabled else R.string.InuGhostDisabled)
            BulletinFactory.of(lastFragment).createImageBulletin(R.drawable.inu_ghost, str).show()
        }
    }

    // entiny: rebuilds only the drawer rows so no fragment views get recreated
    fun reloadItems() = refreshTheme()

    private fun refreshTheme() {
        applyDrawerBackground()
        sideMenu?.let { applySideMenuColors(it) }
        adapter?.notifyDataSetChanged()
        accountsView?.refresh()
        // entiny: sync sunDrawable frame on theme change because static drawable persists across rebinding
        themeButton?.updateSunDrawable(Theme.isCurrentThemeDark())
        themeButton?.updateColors()
        fadeView?.updateColors()
    }

    fun dismissStatusPopup() {
        statusPopup?.dismiss()
        statusPopup = null
    }

    fun showSelectStatusDialog(cell: DrawerProfileCell, drawerLayoutContainer: DrawerLayoutContainer) {
        if (statusPopup != null || SharedConfig.appLocked) return
        val fragment = drawerLayoutContainer.parentActionBarLayout?.lastFragment ?: return
        val account = UserConfig.selectedAccount
        val user = UserConfig.getInstance(account).getCurrentUser() ?: return
        val scrimDrawable = cell.status
        scrimDrawable.play()
        cell.getEmojiStatusLocation(AndroidUtilities.rectTmp2)
        val upwards = InuConfig.DRAWER_BOTTOM_ACCOUNTS.value
        val yoff = if (upwards) {
            // SelectAnimatedEmojiDialog's own max height
            val popupHeight = minOf(dp(410f - 16 - 64), (AndroidUtilities.displaySize.y * .75f).toInt())
            // the dialog draws its emoji copy topPaddingDp / 2 above its bottom edge
            AndroidUtilities.rectTmp2.centerY() + dp(12f) - popupHeight - cell.height
        } else {
            -(cell.height - AndroidUtilities.rectTmp2.centerY()) - dp(16f)
        }
        var xoff = AndroidUtilities.rectTmp2.centerX()
        (cell.context as? Activity)?.window?.decorView?.rootWindowInsets?.let {
            xoff -= it.stableInsetLeft
        }
        val popupLayout = object : SelectAnimatedEmojiDialog(
            fragment,
            cell.context,
            true,
            xoff,
            if (upwards) SelectAnimatedEmojiDialog.TYPE_EMOJI_STATUS_TOP else SelectAnimatedEmojiDialog.TYPE_EMOJI_STATUS,
            true,
            null,
            if (upwards) 24 else 16,
        ) {
            override fun onSettings() {
                drawerLayoutContainer.inu_drawer?.closeDrawer(false)
            }

            override fun willApplyEmoji(
                view: View?,
                documentId: Long?,
                document: TLRPC.Document?,
                gift: TL_stars.TL_starGiftUnique?,
                until: Int?,
            ): Boolean {
                if (gift != null) {
                    val savedStarGift = StarsController.getInstance(account).findUserStarGift(gift.id)
                    return savedStarGift == null || MessagesController.getGlobalMainSettings().getInt("statusgiftpage", 0) >= 2
                }
                return true
            }

            override fun onEmojiSelected(
                emojiView: View?,
                documentId: Long?,
                document: TLRPC.Document?,
                gift: TL_stars.TL_starGiftUnique?,
                until: Int?,
            ) {
                val emojiStatus: TLRPC.EmojiStatus
                if (documentId == null) {
                    emojiStatus = TLRPC.TL_emojiStatusEmpty()
                } else if (gift != null) {
                    val savedStarGift = StarsController.getInstance(account).findUserStarGift(gift.id)
                    if (savedStarGift != null && MessagesController.getGlobalMainSettings().getInt("statusgiftpage", 0) < 2) {
                        MessagesController.getGlobalMainSettings().edit()
                            .putInt("statusgiftpage", MessagesController.getGlobalMainSettings().getInt("statusgiftpage", 0) + 1)
                            .apply()
                        StarGiftSheet(cell.context, account, UserConfig.getInstance(account).getClientUserId(), null)
                            .set(savedStarGift, null)
                            .setupWearPage()
                            .show()
                        dismissStatusPopup()
                        return
                    }
                    val status = TLRPC.TL_inputEmojiStatusCollectible()
                    status.collectible_id = gift.id
                    if (until != null) {
                        status.flags = status.flags or 1
                        status.until = until
                    }
                    emojiStatus = status
                } else {
                    val status = TLRPC.TL_emojiStatus()
                    status.document_id = documentId
                    if (until != null) {
                        status.flags = status.flags or 1
                        status.until = until
                    }
                    emojiStatus = status
                }
                MessagesController.getInstance(account).updateEmojiStatus(emojiStatus, gift)
                dismissStatusPopup()
            }
        }
        if (DialogObject.getEmojiStatusUntil(user.emoji_status) > 0) {
            popupLayout.setExpireDateHint(DialogObject.getEmojiStatusUntil(user.emoji_status))
        }
        val giftId = (user.emoji_status as? TLRPC.TL_emojiStatusCollectible)?.collectible_id
        popupLayout.setSelected(giftId ?: (scrimDrawable.drawable as? AnimatedEmojiDrawable)?.documentId)
        popupLayout.setSaveState(2)
        popupLayout.setScrimDrawable(scrimDrawable, cell.getEmojiStatusDrawableParent())
        val popup = object : SelectAnimatedEmojiDialog.SelectAnimatedEmojiDialogWindow(
            popupLayout,
            LayoutHelper.WRAP_CONTENT,
            LayoutHelper.WRAP_CONTENT,
        ) {
            override fun dismiss() {
                super.dismiss()
                statusPopup = null
            }
        }
        statusPopup = popup
        popup.showAsDropDown(cell, 0, yoff, Gravity.TOP)
        popup.dimBehind()
    }

    @JvmStatic
    fun handleItemClick(
        position: Int,
        view: View,
        drawerLayoutContainer: DrawerLayoutContainer,
        nav: INavigationLayout,
        adapter: DrawerLayoutAdapter,
    ) {
        val account = UserConfig.selectedAccount
        val close = { drawerLayoutContainer.inu_drawer?.closeDrawer(false) }

        adapter.getAttachMenuBot(position)?.let { bot ->
            val activity = LaunchActivity.instance ?: return
            LaunchActivity.showAttachMenuBot(activity, account, bot, null, true)
            close()
            return
        }

        val itemId = adapter.getId(position)
        // RecyclerListView reports clicks on rows its adapter marks disabled too (header, dividers)
        if (itemId == -1) return

        when (itemId) {
            ITEM_MY_PROFILE -> {
                openMyProfile(drawerLayoutContainer)
            }

            ITEM_NEW_GROUP -> {
                if (MessagesController.getInstance(account).isFrozen) {
                    AccountFrozenAlert.show(account)
                } else {
                    nav.presentFragment(GroupCreateActivity(Bundle()))
                    close()
                }
            }

            ITEM_NEW_CHANNEL -> {
                // mirrors the "New Channel" row in ContactsActivity
                if (MessagesController.getInstance(account).isFrozen) {
                    AccountFrozenAlert.show(account)
                } else {
                    val preferences = MessagesController.getGlobalMainSettings()
                    nav.presentFragment(ChannelCreateActivity(Bundle().apply { putInt("step", 0) }))
                    close()
                }
            }

            ITEM_NEW_MESSAGE -> {
                // swapped in for New Group when the FAB has no New Message action
                val top = nav.lastFragment
                val dialogs = if (top is MainTabsActivity) top.currentVisibleFragment else top
                (dialogs as? DialogsActivity)?.openWriteContacts()
                close()
            }

            ITEM_CONTACTS -> {
                val args = Bundle()
                args.putBoolean("needPhonebook", true)
                nav.presentFragment(ContactsActivity(args))
                close()
            }

            ITEM_CALLS -> {
                nav.presentFragment(CallLogActivity())
                close()
            }

            ITEM_SAVED_MESSAGES -> {
                // entiny: ChatActivity expects user_id parameter for bots instead of dialog_id
                val args = Bundle()
                args.putLong("user_id", UserConfig.getInstance(account).getClientUserId())
                nav.presentFragment(ChatActivity(args))
                close()
            }

            ITEM_ARCHIVE -> {
                val args = Bundle()
                args.putInt("folderId", 1)
                nav.presentFragment(DialogsActivity(args))
                close()
            }

            ITEM_SETTINGS -> {
                nav.presentFragment(SettingsActivity())
                close()
            }

            DrawerLayoutAdapter.ITEM_ENTINY_SETTINGS -> {
                nav.presentFragment(InuSettingsActivity())
                close()
            }


            DrawerLayoutAdapter.ITEM_RESTART_APP -> {
                close()
                LaunchActivity.instance?.let { desu.inugram.helpers.InuUtils.restartApp(it) }
            }

            ITEM_NIGHT_MODE -> (view as? DrawerSwitchCell)?.toggle()

            ITEM_PROXY -> {
                nav.presentFragment(ProxyListActivity())
                close()
            }

            ITEM_GHOST -> {
                nav.presentFragment(GhostModeSettingsActivity())
                close()
            }

            DrawerLayoutAdapter.ITEM_NEWS -> {
                nav.presentFragment(org.telegram.ui.NewsActivity().apply { inu_standalone = true })
                close()
            }

            ITEM_FEED -> {
                nav.presentFragment(desu.inugram.helpers.feed.FeedHelper.openFeed())
                close()
            }

            DrawerLayoutAdapter.ITEM_BOOKMARKS -> {
                if (InuConfig.BOOKMARKS_ENABLED.value) nav.presentFragment(desu.inugram.ui.BookmarksManagerActivity())
                close()
            }

            else -> close()
        }
    }

    fun openMyProfile(drawerLayoutContainer: DrawerLayoutContainer) {
        val args = Bundle()
        args.putLong("user_id", UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId())
        args.putBoolean("my_profile", true)
        drawerLayoutContainer.parentActionBarLayout.presentFragment(ProfileActivity(args))
        drawerLayoutContainer.inu_drawer?.closeDrawer(false)
    }

    private const val THEME_BUTTON_MARGIN_DP = 16f
    private const val UPDATE_BANNER_HEIGHT_DP = 44f
    private const val FLOATING_GAP_DP = 8f
    private const val FLOATING_CORNER_RADIUS_DP = 28f
    private const val FLOATING_TOP_PADDING_DP = 16f
    // the bottom switcher's divider brings its own top padding, so the list ends flush and only fades over the last row's blank edge
    private const val BOTTOM_ACCOUNTS_FADE_DP = 8f
    // the account switcher's side padding is 12, the card's round corners make an equal gap below look smaller
    private const val FLOATING_BOTTOM_PADDING_DP = 14f
    private const val ITEM_MY_PROFILE = 16
    private const val ITEM_NEW_GROUP = 2
    private const val ITEM_NEW_MESSAGE = 17
    private const val ITEM_CONTACTS = 6
    private const val ITEM_CALLS = 10
    private const val ITEM_SAVED_MESSAGES = 11
    private const val ITEM_SETTINGS = 8
    private const val ITEM_PROXY = DrawerLayoutAdapter.ITEM_PROXY
    private const val ITEM_NIGHT_MODE = DrawerLayoutAdapter.ITEM_NIGHT_MODE
    private const val ITEM_ARCHIVE = DrawerLayoutAdapter.ITEM_ARCHIVE
    private const val ITEM_GHOST = DrawerLayoutAdapter.ITEM_GHOST
    private const val ITEM_FEED = DrawerLayoutAdapter.ITEM_FEED
    private const val ITEM_NEW_CHANNEL = DrawerLayoutAdapter.ITEM_NEW_CHANNEL

    @JvmStatic
    fun notifyDataChanged() {
        adapter?.notifyDataSetChanged()
        accountsView?.refresh()
    }


    /** Old Layout back-button hook: toggles the side drawer. Returns false if unavailable. */
    @JvmStatic
    fun toggleDrawer(parentLayout: INavigationLayout?): Boolean {
        val controller = parentLayout?.drawerLayoutContainer?.inu_drawer ?: return false
        if (controller.isDrawerOpened) controller.closeDrawer(false) else controller.openDrawer(false)
        return true
    }

    @JvmStatic
    fun addDialogsActivityOptions(
        instance: DialogsActivity,
        io: ItemOptions,
        stockItems: Map<DialogsMenuConfig.Item, Runnable>,
        show: Runnable,
    ) {
        val walletAvailable = DialogsMenuConfig.Item.WALLET in stockItems
        val proxyVisible = DialogsMenuConfig.Item.PROXY in stockItems
        for (entry in InuConfig.DIALOGS_MENU_ITEMS.value) {
            val available = DialogsMenuHelper.isAvailable(entry.item, walletAvailable, proxyVisible)
            if (!available || !MenuItemVisibilityHelper.registerOrdered(
                    InuConfig.DIALOGS_MENU_ITEMS, entry.item, 0, entry.item.label, entry.item.iconRes,
                )
            ) continue
            when (entry.item) {
                DialogsMenuConfig.Item.MY_PROFILE -> io.add(R.drawable.left_status_profile, getString(R.string.MyProfile)) {
                    instance.presentFragment(ProfileActivity(Bundle().apply {
                        putLong("user_id", UserConfig.getInstance(instance.currentAccount).getClientUserId())
                        putBoolean("my_profile", true)
                    }))
                }
                DialogsMenuConfig.Item.CONTACTS -> io.add(R.drawable.msg_contacts, getString(R.string.Contacts)) {
                    instance.presentFragment(ContactsActivity(Bundle().apply { putBoolean("needPhonebook", true) }))
                }
                DialogsMenuConfig.Item.CALLS -> io.add(R.drawable.msg_calls, getString(R.string.Calls)) {
                    instance.presentFragment(CallLogActivity())
                }
                DialogsMenuConfig.Item.ARCHIVE -> io.add(R.drawable.msg_archive, getString(R.string.ArchivedChats)) {
                    instance.presentFragment(DialogsActivity(Bundle().apply { putInt("folderId", 1) }))
                }
                DialogsMenuConfig.Item.BOOKMARKS -> if (entry.item.isFeatureOn) {
                    io.add(R.drawable.msg_fave, getString(R.string.InuBookmarks)) {
                        if (InuConfig.BOOKMARKS_ENABLED.value) instance.presentFragment(desu.inugram.ui.BookmarksManagerActivity())
                    }
                }
                DialogsMenuConfig.Item.CLEAR_CACHE -> io.add(R.drawable.entiny_trash, getString(R.string.InuClearCache)) {
                    showClearCacheOptions(instance)
                }
                DialogsMenuConfig.Item.FEED -> io.add(R.drawable.msg_channel, getString(R.string.InuFeed)) {
                    instance.presentFragment(desu.inugram.helpers.feed.FeedHelper.openFeed())
                }
                DialogsMenuConfig.Item.GHOST_MODE -> {
                    val isGhostOn = GhostHelper.isGhostActive()
                    io.add(if (isGhostOn) R.drawable.inu_ghost_filled else R.drawable.inu_ghost, getString(R.string.InuGhostMode)) {
                        val isGhost = GhostHelper.toggleGhostMode()
                        instance.updateStatus(UserConfig.getInstance(instance.currentAccount).currentUser, true)
                        BulletinFactory.of(instance).createImageBulletin(if (isGhost) R.drawable.inu_ghost_filled else R.drawable.inu_ghost, getString(if (isGhost) R.string.InuGhostEnabled else R.string.InuGhostDisabled)).show()
                    }
                }
                DialogsMenuConfig.Item.RESTART_APP -> io.add(R.drawable.msg_retry, getString(R.string.InuRestartApp)) {
                    instance.parentActivity?.let { desu.inugram.helpers.InuUtils.restartApp(it) }
                }
                DialogsMenuConfig.Item.SETTINGS -> io.add(R.drawable.msg_settings_old, getString(R.string.Settings)) {
                    instance.presentFragment(SettingsActivity())
                }
                else -> stockItems[entry.item]?.run()
            }
        }
        io.inu_markConfiguredRows()

        show.run()
    }


    private fun showClearCacheOptions(instance: DialogsActivity) {
        ItemOptions.makeOptions(instance, instance.getActionBar())
            .add(R.drawable.msg_filled_storageusage, getString(R.string.StorageUsage)) {
                instance.presentFragment(org.telegram.ui.CacheControlActivity())
            }
            .add(R.drawable.entiny_trash, getString(R.string.InuClearDeletedCache)) {
                confirmClearDeletedMessagesCache(instance)
            }
            .show()
    }

    private fun confirmClearDeletedMessagesCache(instance: DialogsActivity) {
        val context = instance.parentActivity ?: return
        AlertDialog.Builder(context, instance.getResourceProvider())
            .setTitle(getString(R.string.InuClearDeletedCache))
            .setMessage(getString(R.string.InuClearDeletedCacheAlert))
            .setPositiveButton(getString(R.string.ClearButton).uppercase()) { _, _ ->
                val account = instance.currentAccount
                desu.inugram.helpers.archive.ArchiveCache.clearCache(account, null) {
                    BulletinFactory.of(instance)
                        .createSimpleBulletin(R.raw.ic_delete, getString(R.string.InuClearDeletedCacheDone))
                        .show()
                }
            }
            .setNegativeButton(getString(R.string.Cancel), null)
            .makeRed(AlertDialog.BUTTON_POSITIVE)
            .show()
    }
}
