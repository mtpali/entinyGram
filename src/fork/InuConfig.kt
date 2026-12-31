package desu.inugram

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import desu.inugram.helpers.ProcessTextConfig
import desu.inugram.helpers.ReleaseDefaultsFreeze
import desu.inugram.helpers.chat.DoubleTapActionHelper
import desu.inugram.helpers.chat.PinnedReactionsHelper
import desu.inugram.helpers.dialogs.LinkedChatsHelper
import desu.inugram.helpers.font.FontConfig
import desu.inugram.helpers.menu.ChatMenuConfig
import desu.inugram.helpers.menu.DialogsMenuConfig
import desu.inugram.helpers.menu.DrawerMenuConfig
import desu.inugram.helpers.menu.MainTabsMenuConfig
import desu.inugram.helpers.menu.MessageMenuConfig
import desu.inugram.helpers.menu.ProfileInfoMenuConfig
import desu.inugram.helpers.menu.ProfileMenuConfig
import desu.inugram.ui.FormattingPopupConfig

object InuConfig {
    private const val PREFS_NAME = "inugram"

    lateinit var prefs: SharedPreferences
    private val _items = mutableListOf<Item<*>>()
    val items: List<Item<*>> get() = _items

    @JvmField val WARN_LINK_MISMATCH = BoolItem("warn_link_mismatch", false)
    @JvmField val BURN_MESSAGE = BoolItem("burn_message", false)
    @JvmField val CHAT_LIST_SENDER_AVATAR = BoolItem("chat_list_sender_avatar", false)
    @JvmField val TRANSFER_PROGRESS_TEXT = BoolItem("transfer_progress_text", false)
    @JvmField val PLAY_VIDEO_FILES = BoolItem("play_video_files", false)
    @JvmField val SMART_LONG_CAPTIONS = BoolItem("smart_long_captions", false)
    @JvmField val MARKDOWN_LINKS = BoolItem("markdown_links", false)
    @JvmField val CHAT_KEEP_POSITION_ON_REPLY = BoolItem("chat_keep_position_on_reply", false)
    @JvmField val CONFIRM_BOT_COMMANDS = BoolItem("confirm_bot_commands", false)
    @JvmField val MEMBER_MESSAGES_MENU = BoolItem("member_messages_menu", false)
    @JvmField val CALL_INSIGHTS = BoolItem("call_insights", false)
    @JvmField val ASK_VOICE_CHAT_IDENTITY = BoolItem("ask_voice_chat_identity", false)
    @JvmField val DISABLE_CALL_DEBUG_UPLOAD = BoolItem("disable_call_debug_upload", false)
    @JvmField val AUTO_INSTANT_VIEW = BoolItem("auto_instant_view", false)
    @JvmField val PROFILE_RESTRICTIONS = BoolItem("profile_restrictions", false)
    @JvmField val MUTE_CAMERA_SHUTTER = BoolItem("mute_camera_shutter", false)
    @JvmField val SEARCH_JOINED_CHANNELS = BoolItem("search_joined_channels", false)
    @JvmField val SKIP_DELETED_BOT_MESSAGES = BoolItem("skip_deleted_bot_messages", false)
    @JvmField val SHARED_MEDIA_RANGE = BoolItem("shared_media_range", false)
    @JvmField val ARCHIVE_FILES_SETTLED = BoolItem("archive_files_settled", false, exportable = false)
    @JvmField val CONTACT_PHOTO_QUALITY = IntItem("contact_photo_quality", 0)
    @JvmField val SAVE_CONTACT_PHOTOS = BoolItem("save_contact_photos", false)
    @JvmField val READ_NOTIFICATIONS = BoolItem("read_notifications", false)
    @JvmField val GROUP_READ_NOTIFICATIONS = BoolItem("group_read_notifications", false)
    @JvmField val READ_NOTIFICATIONS_PICKED = BoolItem("read_notifications_picked", false)
    @JvmField val NOTIFY_ON_READ = BoolItem("notify_on_read", false)
    @JvmField val STRICT_DOWNLOADS = BoolItem("strict_downloads", false)
    @JvmField val RENAME_DOCUMENTS = BoolItem("rename_documents", false)
    @JvmField val PASTE_PHOTO_IN_EDIT = BoolItem("paste_photo_in_edit", false)
    @JvmField val OFFLINE_AFTER_BACKGROUND_SEND = BoolItem("offline_after_background_send", false)
    @JvmField val GHOST_LOCKS = StringSetItem("ghost_locks")

    @JvmField val BEST_STORY_PLAYBACK = BoolItem("best_story_playback", false)
    @JvmField val FORWARD_COMMENT_AFTER = BoolItem("forward_comment_after", false)
    @JvmField val CHANNEL_BOTTOM_DISCUSS = BoolItem("channel_bottom_discuss", false)
    @JvmField val COLLAPSE_LONG_MESSAGES = BoolItem("collapse_long_messages", false)
    @JvmField val LOCAL_PROFILE_PHOTOS = BoolItem("local_profile_photos", false)
    @JvmField val ADVANCED_GLOBAL_SEARCH = BoolItem("advanced_global_search", false)
    @JvmField val SEARCH_SERVER_FILTERS = BoolItem("search_server_filters", false)
    @JvmField val INCOGNITO_KEYBOARD = BoolItem("incognito_keyboard", false)
    @JvmField val ANONYMOUS_FILE_NAMES = BoolItem("anonymous_file_names", false)
    @JvmField val HIDE_RECENTS_PREVIEW = BoolItem("hide_recents_preview", false)
    @JvmField val FORMATTING_POPUP_TEXT = BoolItem("formatting_popup_text", false)
    @JvmField val MESSAGE_MENU_CARDS = BoolItem("message_menu_cards", false)
    @JvmField val KEEP_DELETED_NOTIFICATIONS = BoolItem("keep_deleted_notifications", false)
    @JvmField val DISABLE_DELETED_REPLIES = BoolItem("disable_deleted_replies", false)
    @JvmField val QUOTE_DELETED_REPLIES = BoolItem("quote_deleted_replies", false)
    @JvmField val OPEN_UNAVAILABLE_CHATS = BoolItem("open_unavailable_chats", false)
    @JvmField val COPY_USERNAME_AS_HANDLE = BoolItem("copy_username_as_handle", false)
    @JvmField val TRANSLATE_SHEET_SWITCHER = BoolItem("translate_sheet_switcher", false)
    @JvmField val RESYNC_ON_RECONNECT = BoolItem("resync_on_reconnect", false)
    @JvmField val BEST_STORY_POSTS = BoolItem("best_story_posts", false)
    @JvmField val MATH_FORMULAS = BoolItem("math_formulas", false)

    fun load(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        FontConfig.register() // entiny: ensure config items register before load
        ReleaseDefaultsFreeze.applyIfNeeded(context, prefs)
        if (!prefs.contains(HIDE_DIALOGS_MENU.key) && (prefs.contains("drawer_keep_options_menu") || prefs.contains(NAVIGATION_DRAWER.key))) {
            val old = prefs.all
            val hidden = old[NAVIGATION_DRAWER.key] == true && old["drawer_keep_options_menu"] != true
            prefs.edit { putBoolean(HIDE_DIALOGS_MENU.key, hidden).remove("drawer_keep_options_menu") }
        }
        ConfigSanitizer.loadAll(prefs, _items)
        desu.inugram.helpers.vibration.HapticFeedbackConstants.sync()
    }

    // entiny: flush pending async apply() writes before exitProcess(0) kills QueuedWork
    fun flush() {
        if (::prefs.isInitialized) prefs.edit(commit = true) {}
    }

    @JvmField
    val USE_TELEGRAM_FEED = BoolItem("use_telegram_feed", false)

    @JvmField
    val FEED_ENABLED = BoolItem("feed_enabled", false)

    @JvmField
    val FEED_EXCLUDED_CHANNELS = StringSetItem("feed_excluded_channels", emptySet())

    @JvmField
    val FEED_INCLUDE_ARCHIVED = BoolItem("feed_include_archived", false)

    @JvmField
    val FEED_NEWEST_ON_TOP = BoolItem("feed_newest_on_top", false)

    @JvmField
    val FEED_MARK_READ_ON_SCROLL = BoolItem("feed_mark_read_on_scroll", true)

    @JvmField
    val FEED_WIDE_POSTS = BoolItem("feed_wide_posts", false)

    @JvmField
    val FEED_UNREAD_COUNTER = BoolItem("feed_unread_counter", false)

    @JvmField
    val FEED_CATEGORIES = StringItem("feed_categories", "{}")

    val RELEASE1_DEFAULTS_FROZEN = BoolItem("entiny_release1_defaults_frozen", false, exportable = false)

    enum class PrefType { BOOL, INT, LONG, FLOAT, STRING, STRING_SET }

    abstract class Item<T>(val key: String, val default: T, val exportable: Boolean = true) {
        @Volatile
        private var currentValue: T = default

        abstract val prefType: PrefType

        open var value: T
            get() = currentValue
            set(v) {
                currentValue = v
                saveAsync()
            }

        init {
            _items.add(this)
        }

        fun reset() {
            currentValue = default
        }

        fun load(prefs: SharedPreferences) {
            currentValue = read(prefs)
        }

        // entiny: save() uses commit=true for atomic write; unsafeSet stages writes without commit
        fun save() {
            prefs.edit(commit = true) { write() }
        }

        fun saveAsync() {
            prefs.edit(commit = false) { write() }
        }

        // entiny: unsafeSet stages value+editor for batched writes without commit
        fun unsafeSet(value: T, editor: SharedPreferences.Editor) {
            currentValue = value
            editor.write()
        }

        protected abstract fun read(prefs: SharedPreferences): T
        protected abstract fun SharedPreferences.Editor.write()
    }

    open class BoolItem(key: String, default: Boolean, exportable: Boolean = true) :
        Item<Boolean>(key, default, exportable) {
        override val prefType = PrefType.BOOL
        override fun read(prefs: SharedPreferences): Boolean = prefs.getBoolean(key, default)
        override fun SharedPreferences.Editor.write() {
            putBoolean(key, value)
        }

        fun toggle(): Boolean {
            val new = !this.value
            this.value = new
            return new
        }
    }

    open class IntItem(key: String, default: Int, exportable: Boolean = true) : Item<Int>(key, default, exportable) {
        override val prefType = PrefType.INT
        override fun read(prefs: SharedPreferences): Int = prefs.getInt(key, default)
        override fun SharedPreferences.Editor.write() {
            putInt(key, value)
        }
    }

    class ReactionsInRowItem : IntItem("reactions_in_row", 8) {
        // entiny: more columns than the screen holds shrinks emoji in the picker into dots
        fun maxFit(): Int {
            val dm = android.content.res.Resources.getSystem().displayMetrics
            val minDp = minOf(dm.widthPixels, dm.heightPixels) / dm.density
            return ((minDp - 12f) / 36f).toInt().coerceAtLeast(6)
        }

        override var value: Int
            get() = super.value.coerceIn(6, maxFit())
            set(v) {
                super.value = v
            }
    }

    class FloatItem(key: String, default: Float, exportable: Boolean = true) : Item<Float>(key, default, exportable) {
        override val prefType = PrefType.FLOAT
        override fun read(prefs: SharedPreferences): Float = prefs.getFloat(key, default)
        override fun SharedPreferences.Editor.write() {
            putFloat(key, value)
        }
    }

    class StringItem(key: String, default: String, exportable: Boolean = true, private val allowed: Set<String>? = null) :
        Item<String>(key, default, exportable) {
        override val prefType = PrefType.STRING
        override fun read(prefs: SharedPreferences): String =
            prefs.getString(key, default)?.takeIf { allowed == null || it in allowed } ?: default
        override fun SharedPreferences.Editor.write() {
            putString(key, value)
        }
    }

    open class StringSetItem(key: String, default: Set<String> = emptySet(), exportable: Boolean = true) :
        Item<Set<String>>(key, default, exportable) {
        override val prefType = PrefType.STRING_SET
        override fun read(prefs: SharedPreferences): Set<String> =
            prefs.getStringSet(key, default)?.toSet() ?: default
        override fun SharedPreferences.Editor.write() {
            putStringSet(key, value)
        }
    }

    class LongItem(key: String, default: Long, exportable: Boolean = true) : Item<Long>(key, default, exportable) {
        override val prefType = PrefType.LONG
        override fun read(prefs: SharedPreferences): Long = prefs.getLong(key, default)
        override fun SharedPreferences.Editor.write() {
            putLong(key, value)
        }
    }

    @JvmField
    val HIDE_STORIES = BoolItem("hide_stories", false)

    @JvmField
    val HIDE_STORY_AVATARS = BoolItem("hide_story_avatars", false)

    @JvmField
    val DISABLE_OVERSCROLL_STORY = BoolItem("disable_overscroll_story", false)

    @JvmField
    val POLL_PREVIEW = BoolItem("poll_preview", false)

    @JvmField
    val SHOW_SECONDS = BoolItem("show_seconds", false)

    @JvmField
    val HIDE_REPLY_BACKGROUND = BoolItem("hide_reply_background", false)

    @JvmField
    val DISABLE_REPLY_CUSTOM_COLORS = BoolItem("disable_reply_custom_colors", false)

    @JvmField
    val HIDE_REPLY_BACKGROUND_EMOJI = BoolItem("hide_reply_background_emoji", false)

    @JvmField
    val DISABLE_ROUNDING = BoolItem("disable_rounding", true)

    @JvmField
    val HIDE_DIVIDERS = BoolItem("hide_dividers", false)
    @JvmField val COMPACT_SETTINGS = BoolItem("compact_settings", false)

    @JvmField
    val AVATAR_CORNERS = FloatItem("avatar_corners", 28.0f)

    @JvmField
    val CHAT_LIST_AVATAR_PERCENT = IntItem("chat_list_avatar_percent", 100)

    @JvmField
    val UNIFIED_AVATAR_RADIUS = BoolItem("unified_avatar_radius", false)

    // entiny: snapshot of theme state before Monet was enabled
    @JvmField
    val MONET_PREV = StringItem("monet_prev", "", exportable = false)

    @JvmField
    val MONET_STYLE = IntItem("monet_style", 0)

    class PredictiveBackModeItem : IntItem("predictive_back_mode", MATERIAL3) {
        companion object {
            const val OFF = 0
            const val STOCK = 1
            const val MATERIAL3 = 2
        }
    }

    @JvmField
    val PREDICTIVE_BACK_MODE = PredictiveBackModeItem()

    class TabletModeItem : IntItem("tablet_mode", AUTO, exportable = false) {
        companion object {
            const val AUTO = 0
            const val ON = 1
            const val OFF = 2
        }
    }

    @JvmField
    val TABLET_MODE = TabletModeItem()

    class ClockFormatItem : IntItem("clock_format", SYSTEM) {
        companion object {
            const val SYSTEM = 0
            const val TWELVE_HOUR = 1
            const val TWENTY_FOUR_HOUR = 2
        }
    }

    @JvmField
    val CLOCK_FORMAT = ClockFormatItem()

    @JvmField
    val SHOW_SPOILERS_DIRECTLY = BoolItem("show_spoilers_directly", false)

    @JvmField
    val HDR_IMAGES = BoolItem("hdr_images", false, exportable = false)

    class TextSpoilerModeItem : IntItem("text_spoiler_mode", SIMPLE) {
        companion object {
            const val DEFAULT = 0
            const val SIMPLE = 1
            const val EPSTEIN = 2
        }
    }

    @JvmField
    val TEXT_SPOILER_MODE = TextSpoilerModeItem()

    @JvmField
    val SPOILER_EXTEND_TO_LINE_END = BoolItem("spoiler_extend_to_line_end", false)

    @JvmField
    val LINK_PREVIEW_SPOILER = BoolItem("link_preview_spoiler", true)

    @JvmField
    val DISABLE_LINK_PREVIEWS = BoolItem("disable_link_previews", false)

    class MediaSpoilerModeItem : IntItem("media_spoiler_mode", PILL) {
        companion object {
            const val TELEGRAM = 0
            const val PILL = 1
            const val CIRCLE = 2
        }
    }

    @JvmField
    val MEDIA_SPOILER_MODE = MediaSpoilerModeItem()

    class BlockedMessagesModeItem : IntItem("blocked_messages_mode", OFF) {
        companion object {
            const val OFF = 0
            const val SPOILER = 1
            const val HIDE = 2
        }
    }

    @JvmField
    val BLOCKED_MESSAGES_MODE = BlockedMessagesModeItem()

    @JvmField
    val BLOCKED_MESSAGES_HIDE_REPLIES = BoolItem("blocked_messages_hide_replies", false)

    @JvmField
    val SHADOW_BAN = BoolItem("shadow_ban", false)

    class AttachCameraModeItem : IntItem("attach_camera_mode", INSTANT) {
        companion object {
            const val INSTANT = 0
            const val STATIC = 1
            const val FAB = 2
            const val TAB = 3
        }
    }

    @JvmField
    val ATTACH_CAMERA_MODE = AttachCameraModeItem()

    @JvmField
    val GIF_SEEKBAR = BoolItem("gif_seekbar", true)

    @JvmField
    val ALTERNATIVE_GIF_BEHAVIOR = BoolItem("alternative_gif_behavior", false)

    @JvmField
    val PLAY_ORIGINAL_VIDEO = BoolItem("play_original_video", false)

    @JvmField
    val PLAY_ORIGINAL_VIDEO_INLINE = BoolItem("play_original_video_inline", false)

    @JvmField
    val SLEEP_TIMER_END_OF_TRACK = BoolItem("sleep_timer_end_of_track", false)

    @JvmField
    val SHORTER_SWIPE_GESTURES = BoolItem("shorter_swipe_gestures", false)

    @JvmField
    val REPLY_SWIPE_BOTH_WAYS = BoolItem("reply_swipe_both_ways", false)

    @JvmField
    val DISABLE_VIDEO_MESSAGE_AUTOPLAY = BoolItem("disable_video_message_autoplay", false)

    @JvmField
    val SEND_MP4_DOCUMENT_AS_VIDEO = BoolItem("send_mp4_document_as_video", true)

    @JvmField
    val BYPASS_GIF_RESTRICTIONS = BoolItem("bypass_gif_restrictions", false)

    @JvmField
    val KEEP_CHATS_IN_STACK = BoolItem("keep_chats_in_stack", false)

    @JvmField
    val SORT_ALBUMS_BY_SIZE = BoolItem("sort_albums_by_size", true)

    @JvmField
    val ATTACH_CAMERA_SQUARE = BoolItem("attach_camera_square", true)

    @JvmField
    val ATTACH_CAMERA_MIRROR_FRONT = BoolItem("attach_camera_mirror_front", false)

    @JvmField
    val ATTACH_SAVED_MESSAGES = BoolItem("attach_saved_messages", false)

    @JvmField
    val VIEWER_FORCE_ROTATION = BoolItem("viewer_force_rotation", false)

    @JvmField
    val ATTACH_CAMERA_RESOLUTION = IntItem("attach_camera_resolution", 0)

    @JvmField
    val ATTACH_HIDDEN = StringSetItem("attach_hidden", emptySet())

    @JvmField
    val DOWNLOAD_DIRECTORY = "Telegram"

    @JvmField
    val SAVE_FILENAME_DATE = BoolItem("save_filename_date", false)

    @JvmField
    val AUTO_DISABLE_PROXY_ON_VPN = BoolItem("auto_disable_proxy_on_vpn", false)

    @JvmField
    val PROXY_SUPPRESSED_BY_VPN = BoolItem("proxy_suppressed_by_vpn", false, exportable = false)

    @JvmField
    val PROXY_LIST_TOOLS = BoolItem("proxy_list_tools", false)

    @JvmField
    val PROXY_LIST_MENU = BoolItem("proxy_list_menu", false)

    @JvmField
    val PROXY_SORT_BY_DATE = BoolItem("proxy_sort_by_date", false)

    @JvmField
    val PROXY_CONNECT_CHOICE = BoolItem("proxy_connect_choice", false)

    @JvmField
    val PROXY_LINK_ALERT = BoolItem("proxy_link_alert", false)

    @JvmField
    val PROXY_AGGRESSIVE_ROTATION = BoolItem("proxy_aggressive_rotation", false)

    @JvmField
    val ANTICENSOR_WS_TUNNEL = BoolItem("anticensor_ws_tunnel", false, exportable = false)

    @JvmField
    val ANTICENSOR_WS_SECRET = StringItem("anticensor_ws_secret", "", exportable = false)

    @JvmField
    val ANTICENSOR_WS_PORT = IntItem("anticensor_ws_port", 0, exportable = false)

    @JvmField
    val LEAK_GUARD = BoolItem("leak_guard", false)

    @JvmField
    val SHOW_ALL_RECENT_STICKERS = BoolItem("show_all_recent_stickers", true)

    @JvmField
    val UNLIMITED_FAVORITE_STICKERS = BoolItem("unlimited_favorite_stickers", false)

    @JvmField
    val UNLIMITED_PINNED_CHATS = BoolItem("unlimited_pinned_chats", false)

    @JvmField
    val UNLIMITED_FOLDER_CHATS = BoolItem("unlimited_folder_chats", false)

    @JvmField
    val ADD_TO_FOLDER_IN_FOLDER = BoolItem("add_to_folder_in_folder", true)

    @JvmField
    val ADD_TO_FOLDER_IN_CHAT = BoolItem("add_to_folder_in_chat", false)

    @JvmField
    val SYSTEM_FOLDERS_STATE = StringItem("system_folders_state", "")

    @JvmField
    val LOCAL_FOLDERS = BoolItem("local_folders", false)

    @JvmField
    val HIDE_TRENDING_STICKERS = BoolItem("hide_trending_stickers", true)

    @JvmField
    val NAVIGATION_DRAWER = BoolItem("navigation_drawer", false)

    @JvmField
    val DRAWER_BACK_GESTURE = BoolItem("drawer_back_gesture", false)

    @JvmField
    val BOTTOM_TABS_SHOW_TITLES = BoolItem("bottom_tabs_show_titles", true)

    @JvmField
    val HIDE_DIALOGS_MENU = BoolItem("hide_dialogs_menu", false)

    @JvmField
    val DRAWER_BOTTOM_ACCOUNTS = BoolItem("drawer_bottom_accounts", false)

    @JvmField
    val DRAWER_FLOATING = BoolItem("drawer_floating", false)

    @JvmField
    val DRAWER_ITEMS_AT_BOTTOM = BoolItem("drawer_items_at_bottom", false)

    @JvmField
    val SHOW_DRAWER_ACCOUNTS = BoolItem("show_drawer_accounts", true)

    @JvmField
    val DRAWER_SHOW_BADGE = BoolItem("drawer_show_badge", false)

    @JvmField
    val DRAWER_MENU_ITEMS = DrawerMenuConfig("drawer_menu_items")

    @JvmField
    val BOTTOM_TABS_HIDE = BoolItem("bottom_tabs_hide", false)

    @JvmField
    val BOTTOM_TABS_COMPACT_MODE = BoolItem("bottom_tabs_hide_compact_mode", false)

    @JvmField
    val BOTTOM_TABS_V2 = BoolItem("bottom_tabs_v2", false)

    @JvmField
    val BOTTOM_TABS_LIFT = IntItem("bottom_tabs_lift", 0)

    val START_TAB = IntItem("start_tab", 0)

    @JvmField
    val BOTTOM_TABS_ORDER = MainTabsMenuConfig("bottom_tabs_order")

    @JvmField val BOTTOM_TABS_HIDE_TOP_SEARCH = BoolItem("bottom_tabs_hide_top_search", false)
    @JvmField val BOTTOM_TABS_SEARCH_SEPARATE = BoolItem("bottom_tabs_search_separate", false)
    @JvmField val BOTTOM_TABS_HIDE_ON_SCROLL = BoolItem("bottom_tabs_hide_on_scroll", false)
    @JvmField val BOTTOM_TABS_DISABLE_PROFILE_SWIPE = BoolItem("bottom_tabs_disable_profile_swipe", false)
    @JvmField val BOTTOM_TABS_HIDE_BADGES = BoolItem("bottom_tabs_hide_badges", false)
    @JvmField val BOTTOM_TABS_HIDE_PROFILE_AVATAR = BoolItem("bottom_tabs_hide_profile_avatar", false)
    @JvmField val BOTTOM_TABS_HIDE_FADE = BoolItem("bottom_tabs_hide_fade", false)
    @JvmField val BOTTOM_TABS_WIDTH = IntItem("bottom_tabs_width", 0)

    @JvmField
    val DIALOGS_FAB_HIDE = BoolItem("dialogs_fab_hide", false)

    @JvmField
    val DIALOGS_FAB_MAIN_ACTION = IntItem("dialogs_fab_main_action", 0)

    @JvmField
    val DIALOGS_FAB_SECONDARY_ACTION = IntItem("dialogs_fab_secondary_action", 2)

    @JvmField
    val DIALOGS_FAB_HIDE_ON_SCROLL = BoolItem("dialogs_fab_hide_on_scroll", true)

    @JvmField
    val HIDE_DIALOG_PREVIEW = BoolItem("hide_dialog_preview", false)
    @JvmField
    val DIALOGS_FAB_LEFT_SIDE = BoolItem("dialogs_fab_left_side", false)

    @JvmField
    val HIDE_KEYBOARD_ON_SCROLL = BoolItem("hide_keyboard_on_scroll", true)

    @JvmField
    val KEEP_KEYBOARD_WHILE_TYPING = BoolItem("keep_keyboard_while_typing", false)

    @JvmField
    val DISABLE_PULL_TO_NEXT = BoolItem("disable_pull_to_next", true)

    @JvmField
    val DISABLE_SENSITIVE = BoolItem("disable_sensitive", false)

    @JvmField
    val DISABLE_CHAT_BACKGROUNDS = BoolItem("disable_chat_backgrounds", false)

    @JvmField
    val DISABLE_CHAT_THEMES = BoolItem("disable_chat_themes", false)

    @JvmField
    val DISABLE_BG_PARALLAX = BoolItem("disable_bg_parallax", true)

    @JvmField
    val DISABLE_SWIPE_TO_UNARCHIVE = BoolItem("disable_swipe_to_unarchive", true)

    @JvmField
    val DISABLE_SWIPE_TO_HIDE_GENERAL_TOPIC = BoolItem("disable_swipe_to_hide_general_topic", true)

    @JvmField
    val DISABLE_CONTACTS_PERMISSION_NAG = BoolItem("disable_contacts_permission_nag", false)

    @JvmField
    val DISABLE_LOCKSCREEN_PERMISSION_NAG = BoolItem("disable_lockscreen_permission_nag", false)

    class PullDownActionItem : IntItem("pull_down_action", REVEAL_ARCHIVE) {
        companion object {
            const val DISABLED = 0
            const val REVEAL_ARCHIVE = 1
            const val OPEN_ARCHIVE = 2
            const val SAVED_MESSAGES = 3
            const val SEARCH = 4
        }
    }

    @JvmField
    val PULL_DOWN_ACTION = PullDownActionItem()

    @JvmField
    val CHAT_ALWAYS_SHOW_DOWN = BoolItem("chat_always_show_down", true)

    @JvmField
    val CHAT_TWO_FINGER_SELECT = BoolItem("chat_two_finger_select", true)

    @JvmField
    val CHAT_REMEMBER_ALL_REPLIES = BoolItem("chat_remember_all_replies", true)

    @JvmField
    val INSTANT_MARK_REACTIONS_READ = BoolItem("instant_mark_reactions_read", false)

    @JvmField
    val DISABLE_BOT_DRAFT_TOP = BoolItem("disable_bot_draft_top", true)

    @JvmField
    val MENTION_SEPARATOR = StringItem("mention_separator", "")

    @JvmField
    val MENTION_SEPARATOR_FOR_BOTS = BoolItem("mention_separator_for_bots", false)

    @JvmField
    val HIDE_BOTTOM_BAR_JOINED = BoolItem("hide_bottom_bar_joined", false)

    @JvmField
    val CLASSIC_CHANNEL_BUTTON = BoolItem("classic_channel_button", false)

    @JvmField
    val HIDE_BOTTOM_BAR_NON_JOINED = BoolItem("hide_bottom_bar_non_joined", false)

    @JvmField
    val HIDE_BOTTOM_BAR_NON_JOINED_GROUPS = BoolItem("hide_bottom_bar_non_joined_groups", false)

    @JvmField
    val HIDE_BOTTOM_BAR_REPLIES = BoolItem("hide_bottom_bar_replies", false)

    @JvmField
    val HIDE_BOTTOM_BAR_PINNED = BoolItem("hide_bottom_bar_pinned", false)

    @JvmField
    val HIDE_BOT_SLASH_GROUPS = BoolItem("hide_bot_slash_groups", true)

    @JvmField
    val HIDE_BOT_SLASH_BOTS = BoolItem("hide_bot_slash_bots", false)

    @JvmField
    val HIDE_BOT_WEBVIEW_INPUT = BoolItem("hide_bot_webview_input", false)

    @JvmField
    val HIDE_SEND_AS_PICKER = BoolItem("hide_send_as_picker", false)

    @JvmField
    val SEND_TO_DISCUSS_WITHOUT_JOIN = BoolItem("send_to_discuss_without_join", true)

    val TYPING_SPOOF_CHATS = StringSetItem("typing_spoof_chats", exportable = false)

    @JvmField
    val CHAT_SNOWFLAKES = BoolItem("chat_snowflakes", false)

    @JvmField
    val ACTION_BAR_SNOWFLAKES = BoolItem("action_bar_snowflakes", false)

    @JvmField
    val LOGS_REDACT = BoolItem("logs_redact", true)

    @JvmField
    val CONFIRM_SEND_VOICE = BoolItem("confirm_send_voice", false)

    @JvmField
    val STREAM_VOICE_MESSAGES = BoolItem("stream_voice_messages", false)

    @JvmField
    val VOICE_ENHANCE = BoolItem("voice_enhance", false)

    @JvmField
    val CONFIRM_SEND_STICKER = BoolItem("confirm_send_sticker", false)

    @JvmField
    val CONFIRM_SEND_GIF = BoolItem("confirm_send_gif", false)

    @JvmField
    val HIDE_BOT_WEBVIEW_DIALOGS = BoolItem("hide_bot_webview_dialogs", true)

    @JvmField
    val HIDE_RICH_EDITOR_BUTTON = BoolItem("hide_rich_editor_button", false)

    @JvmField
    val HIDE_REPOST_TO_STORY = BoolItem("hide_repost_to_story", true)

    @JvmField
    val HIDE_PAID_REACTION_UPSELL = BoolItem("hide_paid_reaction_upsell", true)

    @JvmField
    val HIDE_CAPTION_LIMIT_UPSELL = BoolItem("hide_caption_limit_upsell", false)

    @JvmField
    val HIDE_ATTACH_PREMIUM_BADGES = BoolItem("hide_attach_premium_badges", false)

    @JvmField
    val HIDE_EMOJI_PREMIUM_UPSELL = BoolItem("hide_emoji_premium_upsell", false)

    @JvmField
    val HIDE_HASHTAG_SUGGESTIONS = BoolItem("hide_hashtag_suggestions", true)

    @JvmField
    val HIDE_GIFT_BUTTON_INPUT = BoolItem("hide_gift_button_input", false)

    @JvmField
    val HIDE_GIFT_CARDS_IN_CHAT = BoolItem("hide_gift_cards_in_chat", false)

    @JvmField
    val HIDE_GIVEAWAYS = BoolItem("hide_giveaways", false)

    @JvmField
    val HIDE_CHANNEL_RECOMMENDATIONS = BoolItem("hide_channel_recommendations", false)

    @JvmField
    val DISABLE_CALL_RATING = BoolItem("disable_call_rating", false)

    @JvmField
    val HIDE_GROUP_STICKER_PACK = BoolItem("hide_group_sticker_pack", false)

    @JvmField
    val DISABLE_PROFILE_SCROLL_SNAP = BoolItem("disable_profile_scroll_snap", true)

    @JvmField
    val REDUCE_PROFILE_MOTION = BoolItem("reduce_profile_motion", true)

    @JvmField
    val PROFILE_PREFER_MEDIA_TAB = BoolItem("profile_prefer_media_tab", true)

    @JvmField
    val SHOW_PROFILE_GIFT_BUTTON = BoolItem("show_profile_gift_button", false)

    @JvmField
    val HIDE_PROFILE_BALANCE = BoolItem("hide_profile_balance", false)

    @JvmField
    val DISABLE_MOTION_PHOTOS = BoolItem("disable_motion_photos", true)

    @JvmField
    val DISABLE_VOLUME_PLAY_VIDEO = BoolItem("disable_volume_play_video", true)

    @JvmField
    val DISABLE_QUICK_SHARE = BoolItem("disable_quick_share", true)

    @JvmField
val MEMORY_TRIM = BoolItem("memory_trim", true)

    @JvmField
    val USE_SYSTEM_EMOJI = BoolItem("use_system_emoji", false)

    @JvmField
    val QUIET_VOICE_WHEN_LOCKED = BoolItem("quiet_voice_when_locked", false)

    @JvmField
    val OPTIMIZED_ATTACHMENT_MENU = BoolItem("optimized_attachment_menu", true)

    @JvmField
    val HIDE_CHANNEL_SHARE_BUTTON = BoolItem("hide_channel_share_button", false)

    @JvmField
    val SIDE_BUTTON_ACTION = IntItem("side_button_action", 0)

    @JvmField
    val HIDE_PROFILE_STORY_BUTTON = BoolItem("hide_profile_story_button", false)

    @JvmField
    val HIDE_PROFILE_GIFT_BUTTON = BoolItem("hide_profile_gift_button", false)

    @JvmField
    val HIDE_PROFILE_LIVE_ACTIONS_BUTTON = BoolItem("hide_profile_live_actions_button", false)

    @JvmField
    val HIDE_PREMIUM_BADGE = BoolItem("hide_premium_badge", false)

    @JvmField
    val HIDE_COLLECTIBLE_STATUS = BoolItem("hide_collectible_status", false)

    @JvmField
    val HIDE_STARS_RATING = BoolItem("hide_stars_rating", false)

    @JvmField
    val HIDE_VERIFICATION_BADGE = BoolItem("hide_verification_badge", false)

    @JvmField
    val HIDE_PROFILE_COLORFUL_BACKGROUND = BoolItem("hide_profile_colorful_background", false)

    @JvmField
    val HIDE_GIFTS_AROUND_AVATAR = BoolItem("hide_gifts_around_avatar", false)

    @JvmField
    val HIDE_PROFILE_GIFTS_TAB = BoolItem("hide_profile_gifts_tab", false)

    @JvmField
    val HIDE_PROFILE_STORIES_TAB = BoolItem("hide_profile_stories_tab", false)

    @JvmField
    val HIDE_SIMILAR_CHANNELS_TAB = BoolItem("hide_similar_channels_tab", false)

    @JvmField
    val HIDE_PROFILE_ICONS = BoolItem("hide_profile_icons", false)

    @JvmField
    val DISABLE_PROFILE_MUSIC_AUTOPLAY = BoolItem("disable_profile_music_autoplay", true)

    @JvmField
    val DISABLE_NEXT_AUDIO_PRELOAD = BoolItem("disable_next_audio_preload", false)

    @JvmField
    val DISABLE_NEXT_MUSIC_AUTOPLAY = BoolItem("disable_next_music_autoplay", false)

    @JvmField
    val DISABLE_NEXT_VOICE_AUTOPLAY = BoolItem("disable_next_voice_autoplay", false)

    @JvmField
    val REMEMBER_SHORT_POSITION = BoolItem("remember_short_position", false)

    @JvmField
    val DISABLE_ANIMATED_AVATARS = BoolItem("disable_animated_avatars", false)

    @JvmField
    val HIDE_REACTIONS_ENTRY = BoolItem("hide_reactions_entry", false)

    @JvmField
    val HIDE_SUGGESTION_BIRTHDAY_SETUP = BoolItem("hide_suggestion_birthday_setup", false)

    @JvmField
    val HIDE_SUGGESTION_BIRTHDAY_CONTACTS = BoolItem("hide_suggestion_birthday_contacts", false)

    @JvmField
    val HIDE_SUGGESTION_PASSWORD = BoolItem("hide_suggestion_password", false)

    @JvmField
    val HIDE_SUGGESTION_PHONE = BoolItem("hide_suggestion_phone", false)

    @JvmField
    val HIDE_SUGGESTION_PREMIUM = BoolItem("hide_suggestion_premium", true)

    @JvmField
    val HIDE_SUGGESTION_CUSTOM = BoolItem("hide_suggestion_custom", false)

    @JvmField
    val HIDE_PROXY_SPONSOR_CHAT = BoolItem("hide_proxy_sponsor_chat", true)

    @JvmField
    val HIDE_BUSINESS_BOT_BANNER = BoolItem("hide_business_bot_banner", false)

    @JvmField
    val HIDE_PSA_PROMO_CHAT = BoolItem("hide_psa_promo_chat", false)

    @JvmField
    val HIDE_GIFT_AUCTIONS_HINT = BoolItem("hide_gift_auctions_hint", false)

    @JvmField
    val HIDE_CACHE_HINT = BoolItem("hide_cache_hint", false)

    @JvmField
    val DELETE_FOR_BOTH_MESSAGES = BoolItem("delete_for_both_messages", true)

    @JvmField
    val DELETE_FOR_BOTH_DMS = BoolItem("delete_for_both_dms", false)

    @JvmField
    val DELETE_FOR_BOTH_GROUPS = BoolItem("delete_for_both_groups", false)

    @JvmField
    val DOUBLE_TAP_ACTION_INCOMING = IntItem("double_tap_action_incoming", 1)

    @JvmField
    val DOUBLE_TAP_ACTION_OUTGOING = IntItem("double_tap_action_outgoing", 1)

    @JvmField
    val DOUBLE_TAP_ACTION_CHANNEL = IntItem("double_tap_action_channel", DoubleTapActionHelper.INHERIT_INCOMING)

    @JvmField
    val DOUBLE_TAP_DELAY = IntItem("double_tap_delay", 220)

    @JvmField
    val STICKER_SIZE = FloatItem("sticker_size", 14.0f)

    @JvmField
    val STICKER_SHAPE = IntItem("sticker_shape", 0)

    @JvmField
    val SMALL_GIFS = BoolItem("small_gifs", false)

    class FoldersDisplayModeItem : IntItem("folders_display_mode", TITLES) {
        companion object {
            const val TITLES = 1
            const val TITLES_AND_ICONS = 2
            const val ICONS_ONLY = 3
        }
    }

    @JvmField
    val FOLDERS_DISPLAY_MODE = FoldersDisplayModeItem()

    class FoldersUnreadCounterModeItem : IntItem("folders_unread_counter_mode", REGULAR) {
        companion object {
            const val HIDE = 0
            const val REGULAR = 1
            const val EXCLUDE_MUTED = 2
            const val EXCLUDE_MUTED_NON_DMS = 3
        }
    }

    @JvmField
    val FOLDERS_UNREAD_COUNTER_MODE = FoldersUnreadCounterModeItem()

    @JvmField
    val HIDE_ALL_CHATS_TAB = BoolItem("hide_all_chats_tab", true)

    @JvmField
    val REMEMBER_SELECTED_FOLDER = BoolItem("remember_selected_folder", false)

    @JvmField
    val FOLDERS_INFINITE_SWIPE = BoolItem("folders_infinite_swipe", false)

    @JvmField
    val FOLDER_GROUPS = BoolItem("folder_groups", false)

    @JvmField
    val TAB_INDICATOR_STROKE = BoolItem("tab_indicator_stroke", false)

    @JvmField
    val HIDE_ARCHIVE_FROM_CHAT_LIST = BoolItem("hide_archive_from_chat_list", false)

    @JvmField
    val UNREAD_CHATS_FIRST = BoolItem("unread_chats_first", false)

    @JvmField
    val UNREAD_CHATS_FIRST_PINNED = BoolItem("unread_chats_first_pinned", false)

    @JvmField
    val UNREAD_CHATS_ALPHABETICAL = BoolItem("unread_chats_alphabetical", false)

    @JvmField
    val SHOW_ONLINE_INDICATOR = BoolItem("show_online_indicator", true)

    @JvmField
    val FOLDER_TABS_AT_BOTTOM = BoolItem("folder_tabs_at_bottom", false)

    @JvmField
    val SUGGEST_FOLDER_AFTER_JOIN = BoolItem("suggest_folder_after_join", false)

    class CommunityDisplayModeItem : IntItem("community_display_mode", REGULAR) {
        companion object {
            const val REGULAR = 1
            const val LONG_TAP = 2
            const val INVISIBLE = 3
        }
    }

    @JvmField
    val COMMUNITY_DISPLAY_MODE = CommunityDisplayModeItem()

    class DialogsTitleTextItem : IntItem("dialogs_title_text", ENTINYGRAM) {
        companion object {
            const val ENTINYGRAM = 1
            const val USERNAME = 2
            const val FIRST_NAME = 3
            const val CHATS = 4
            const val FOLDER = 5
            const val CUSTOM = 6
        }
    }

    @JvmField
    val DIALOGS_TITLE_TEXT = DialogsTitleTextItem()

    @JvmField
    val DIALOGS_TITLE_TEXT_CUSTOM_TEXT = StringItem("dialogs_title_text_custom_text", "")

    @JvmField
    val DIALOGS_TITLE_TEXT_OVERRIDE_ARCHIVE = BoolItem("dialogs_title_text_override_archive", false)

    class StickerTimeModeItem : IntItem("sticker_time_mode", SHOW) {
        companion object {
            const val SHOW = 1;
            const val HIDE_TIME = 2;
            const val HIDE_INCOMING = 3;
            const val HIDE_FULL = 4;
        }

        fun isHideTime(): Boolean = value == HIDE_TIME
        fun isHideIncoming(): Boolean = value == HIDE_INCOMING
        fun isHideFull(): Boolean = value == HIDE_FULL
    }

    @JvmField
    val STICKER_TIME_MODE = StickerTimeModeItem()

    @JvmField
    val CALL_CONFIRMATION = BoolItem("call_confirmation", true)

    @JvmField
    val HD_BLUETOOTH_CALL_AUDIO = BoolItem("hd_bluetooth_call_audio", true)

    @JvmField
    val CALL_ROTATION = BoolItem("call_rotation", false)

    @JvmField
    val DISABLE_CALL_PROXIMITY = BoolItem("disable_call_proximity", false)

    @JvmField
    val FORCE_RELAY_CALLS = BoolItem("force_relay_calls", false)

    @JvmField
    val PRESENCE_LOGGER_NOTIFY = BoolItem("presence_logger_notify", false)

    class PresenceLogsTtlItem : IntItem("presence_logs_ttl", NEVER) {
        companion object {
            const val NEVER = 0
            const val ONE_DAY = 1
            const val ONE_WEEK = 7
            const val ONE_MONTH = 30
        }
    }

    @JvmField
    val PRESENCE_LOGS_TTL = PresenceLogsTtlItem()

    @JvmField
    val CONFIRM_INTERNAL_LINKS = BoolItem("confirm_internal_links", false)

    @JvmField
    val SKIP_LINK_CONFIRM = BoolItem("skip_link_confirm", false)

    @JvmField
    val DISABLE_BROWSER_SWIPE_COLLAPSE = BoolItem("disable_browser_swipe_collapse", true)

    @JvmField
    val CONFIRM_REACTION_NON_MEMBER = BoolItem("confirm_reaction_non_member", false)

    @JvmField
    val HIDE_REACTIONS_DISPLAY = BoolItem("hide_reactions_display", false)

    @JvmField
    val HIDE_REACTIONS_SET = BoolItem("hide_reactions_set", false)

    @JvmField
    val HIDE_REACTIONS_BADGES = BoolItem("hide_reactions_badges", false)

    @JvmField
    val HIDE_CALL_ACTION_BUTTON = BoolItem("hide_call_action_button", true)

    class ProfileIdModeItem : IntItem("profile_id_mode", BOT_API_ID) {
        companion object {
            const val OFF = 0
            const val BOT_API_ID = 2
        }
    }

    @JvmField
    val PROFILE_ID_MODE = ProfileIdModeItem()

    @JvmField
    val SHOW_PROFILE_REG_DATE = BoolItem("show_profile_reg_date", true)

    @JvmField
    val PHONE_COUNTRY = BoolItem("phone_country", false)

    // entiny: brings back the accounts list on the settings screen that customizable-settings-rows hid
    @JvmField
    val SETTINGS_SHOW_ACCOUNTS = BoolItem("settings_show_accounts", true)

    @JvmField
    val DISABLE_CHAT_BUBBLES = BoolItem("disable_chat_bubbles", true)

    @JvmField
    val WEB_PREVIEW_REPLACEMENTS_ENABLED = BoolItem("web_preview_replacements_enabled", true)

    @JvmField
    val WEB_PREVIEW_REPLACEMENTS = StringItem("web_preview_replacements", "")

    @JvmField
    val WEB_PREVIEW_REPLACE_ON_PASTE = BoolItem("web_preview_replace_on_paste", false)

    @JvmField
    val STRIP_TRACKING_PARAMS_ON_OPEN = BoolItem("strip_tracking_params", true)

    @JvmField
    val STRIP_TRACKING_PARAMS_ON_PASTE = BoolItem("strip_tracking_params_on_paste", true)

    @JvmField
    val RESOLVE_TRACKABLE_REDIRECTS = BoolItem("resolve_trackable_redirects", false)

    @JvmField
    val DISABLE_INTRO_STICKER = BoolItem("disable_intro_sticker", true)

    @JvmField
    val DISABLE_DRAFT_UPLOAD = BoolItem("disable_draft_upload", false)

    @JvmField
    val DISABLE_TELEMETRY = BoolItem("disable_telemetry", true)

    @JvmField
    val COMPACT_MODE_CHANNELS = BoolItem("compact_mode_channels", false)

    @JvmField
    val COMPACT_MODE_GROUPS = BoolItem("compact_mode_groups", false)

    @JvmField
    val COMPACT_MODE_DMS = BoolItem("compact_mode_dms", false)

    @JvmField
    val WIDE_CHANNEL_POSTS = BoolItem("wide_channel_posts", false)

    @JvmField
    val WIDE_CHANNEL_POSTS_INSET = FloatItem("wide_channel_posts_inset", 8.0f)

    @JvmField
    val DONT_AUTOPLAY_WIDGETS = BoolItem("dont_autoplay_widgets", true)

    // entiny: 1=Front, 2=Rear, 3=Ask
    @JvmField
    val ROUND_DEFAULT_CAMERA = IntItem("round_default_camera", 1)

    @JvmField
    val ROUND_RECORDER_MIRROR_FRONT = BoolItem("round_recorder_mirror_front", false)

    @JvmField
    val ROUND_RECORDER_ZOOM_SLIDER = BoolItem("round_recorder_zoom_slider", true)

    @JvmField
    val ROUND_RECORDER_DUAL_CAMERA = BoolItem("round_recorder_dual_camera", true)

    @JvmField
    val ROUND_AUDIO_BITRATE = IntItem("round_audio_bitrate", 0)

    @JvmField
    val ROUND_AUDIO_SOURCE = IntItem("round_audio_source", 0)

    @JvmField
    val NON_ISLAND_FOLDERS_BAR = BoolItem("non_island_folders_bar", false)

    @JvmField
    val NON_ISLAND_SHARED_MEDIA_TABS = BoolItem("non_island_shared_media_tabs", false)

    @JvmField
    val NON_ISLAND_GLOBAL_SEARCH = BoolItem("non_island_global_search", false)

    @JvmField
    val NON_ISLAND_CHAT_ELEMENTS = BoolItem("non_island_chat_elements", false)

    @JvmField
    val NON_ISLAND_HEADERS = BoolItem("non_island_headers", false)

    @JvmField
    val NON_ISLAND_PHOTO_VIEWER = BoolItem("non_island_photo_viewer", false)

    @JvmField
    val HIDE_FADE_VIEW = BoolItem("hide_fade_view", false)

    @JvmField
    val DISABLE_SCRIM_BLUR = BoolItem("disable_scrim_blur", false)

    @JvmField
    val SCRIM_BLUR_STRENGTH = IntItem("scrim_blur_strength", 100)

    @JvmField
    val DISABLE_GLASS_GLARE = BoolItem("disable_glass_glare", false)

    @JvmField
    val GLASS_GLARE_SOLID = BoolItem("glass_glare_solid", false)

    @JvmField
    val LIQUID_GLASS_ANGLE = IntItem("liquid_glass_angle", 0)

    @JvmField
    val LIQUID_GLASS_INTENSITY = IntItem("liquid_glass_intensity", 75)

    @JvmField
    val LIQUID_GLASS_TINT = IntItem("liquid_glass_tint", 100)

    @JvmField
    val LIQUID_GLASS_BLUR = IntItem("liquid_glass_blur", 100)

    @JvmField
    val NICHE_SETTINGS_UNLOCKED = BoolItem("niche_settings_unlocked", false)

    @JvmField
    val IOS_BOTTOM_BAR_TRANSPARENCY = IntItem("ios_bottom_bar_transparency", 0)
    const val IOS_BOTTOM_BAR_MAX_TRANSPARENCY = 75

    @JvmField
    val REDUCE_MENU_MOTION = BoolItem("reduce_menu_motion", true)

    @JvmField
    val PROFILE_PHOTO_GRADIENT_FADE = BoolItem("profile_photo_gradient_fade", false)

    @JvmField
    val SIMPLE_ATTACH_POPUP_ANIMATION = BoolItem("simple_attach_popup_animation", false)

    @JvmField
    val KEEP_SCREEN_ON_RECORDING = BoolItem("keep_screen_on_recording", false)

    @JvmField
    val CHAT_VOICE_IN_ATTACH = BoolItem("chat_voice_in_attach", false)

    @JvmField
    val CHAT_VIEWS_BOTTOM = BoolItem("chat_views_bottom", false)

    @JvmField
    val DISABLE_CHAT_TITLE_PHONE = BoolItem("disable_chat_title_phone", true)

    @JvmField
    val SEARCH_FROM_GLOBAL = BoolItem("search_from_global", true)

    @JvmField
    val HIDE_MY_PHONE_NUMBER = BoolItem("hide_my_phone_number", true)

    @JvmField
    val HIDE_SYSTEM_ACCOUNT = BoolItem("hide_system_account", false)

    @JvmField
    val NO_JOINED_NOTIFICATIONS = BoolItem("no_joined_notifications", false)

    @JvmField
    val CHAT_PREVIEW_BUTTONS = BoolItem("chat_preview_buttons", false)

    @JvmField
    val VOICE_SKIP_IN_SESSION = BoolItem("voice_skip_in_session", false)

    @JvmField
    val PINNED_JUMP_RETURN = BoolItem("pinned_jump_return", false)

    @JvmField
    val REACTIONS_IN_ROW = ReactionsInRowItem()

    @JvmField
    val CHAT_INPUT_MAX_LINES = IntItem("chat_input_max_lines", 8)

    @JvmField
    val CURRENCY_LENS = BoolItem("currency_lens", false)

    @JvmField
    val CURRENCY_LENS_TARGET = StringItem("currency_lens_target", "AUTO")

    @JvmField
    val CHAT_INPUT_TEXT_SIZE = IntItem("chat_input_text_size", 18)

    @JvmField
    val MESSAGE_TIME_SIZE = IntItem("message_time_size", 12)

    val SYSTEM_MESSAGE_FONT_SCALE = BoolItem("system_message_font_scale", false)

    @JvmField
    val COMPACT_INPUT_SIZE = BoolItem("compact_input_size", false)

    @JvmField
    val ACTION_BUTTON_STYLE = IntItem("action_button_style", 0)

    @JvmField
    val REACTION_BAR_BELOW = BoolItem("reaction_bar_below", false)

    @JvmField
    val ZALGO_FILTER = BoolItem("zalgo_filter", false)

    @JvmField
    val LOCAL_REACTIONS = BoolItem("local_reactions", false)

    @JvmField
    val PINNED_REACTIONS_ENABLED = BoolItem("pinned_reactions_enabled", false)

    @JvmField
    val PINNED_REACTIONS = PinnedReactionsHelper.ConfigItem("pinned_reactions")

    @JvmField
    val OLD_MENTION_INDICATOR = BoolItem("old_mention_indicator", true)

    @JvmField
    val SHOW_FORWARD_TIME = BoolItem("show_forward_time", true)

    class ForwardHeaderModeItem : IntItem("forward_header_mode", REGULAR) {
        companion object {
            const val REGULAR = 0
            const val ICON = 1
            const val COMPACT = 2
        }
    }

    @JvmField
    val FORWARD_HEADER_MODE = ForwardHeaderModeItem()

    @JvmField
    val COMPACT_EDITED = BoolItem("compact_edited", false)

    class EditedMessageDateModeItem : IntItem("edited_message_date_mode", TELEGRAM) {
        companion object {
            const val TELEGRAM = 0
            const val EDIT_DATE = 1
            const val SEND_DATE = 2
        }
    }

    @JvmField
    val EDITED_MESSAGE_DATE_MODE = EditedMessageDateModeItem()

    @JvmField
    val SHOW_FORWARDS_COUNT = BoolItem("show_forwards_count", false)

    @JvmField
    val SHOW_MEDIA_SIZE = BoolItem("show_media_size", false)

    @JvmField
    val FORWARD_PRO_EDITOR_MAX_LINES = IntItem("forward_pro_editor_max_lines", 10)

    @JvmField
    val FORWARD_PRO = BoolItem("forward_pro", false)

    // Forward Pro quick toggles remembered between forwards
    val FORWARD_PRO_SILENT = BoolItem("forward_pro_silent", false)
    val FORWARD_PRO_HIDE_CAPTION = BoolItem("forward_pro_hide_caption", false)
    val FORWARD_PRO_SHOW_SENDER = BoolItem("forward_pro_show_sender", false)

    @JvmField
    val BUBBLE_TAILS = BoolItem("bubble_tails", true)

    @JvmField
    val INTERACTIVE_CHAT_PREVIEW = BoolItem("disable_chat_preview_expand", true)

    @JvmField
    val FORMATTING_POPUP = BoolItem("formatting_popup", true)

    @JvmField
    val SUGGEST_CUSTOM_EMOJI_AFTER = BoolItem("suggest_custom_emoji_after", true)

    class TextClassifierModeItem : IntItem("text_classifier_mode", IMPROVED) {
        companion object {
            const val NATIVE = 1
            const val IMPROVED = 2
            const val OFF = 3
        }
    }

    @JvmField
    val TEXT_CLASSIFIER_MODE = TextClassifierModeItem()

    @JvmField
    val SELECTION_PROCESS_TEXT = BoolItem("selection_process_text", true)

    @JvmField
    val SELECTION_PROCESS_TEXT_ITEMS = ProcessTextConfig("selection_process_text_items")

    @JvmField
    val FORMATTING_POPUP_ITEMS = FormattingPopupConfig("formatting_popup_items")

    @JvmField
    val MESSAGE_MENU_ITEMS = MessageMenuConfig("message_menu_items")

    @JvmField
    val MESSAGE_MENU_BOTTOM_ROW = BoolItem("message_menu_bottom_row", false)

    @JvmField
    val MESSAGE_MENU_QUICK_ACTIONS_TOP = BoolItem("message_menu_quick_actions_top", false)

    @JvmField
    val CHAT_MENU_ITEMS = ChatMenuConfig("chat_menu_items")

    @JvmField
    val PROFILE_SETTINGS_ROWS = ProfileMenuConfig("profile_settings_rows")

    @JvmField
    val PROFILE_INFO_ROWS = ProfileInfoMenuConfig("profile_info_rows")

    @JvmField
    val DIALOGS_MENU_ITEMS = DialogsMenuConfig("dialogs_menu_items")

    @JvmField
    val HIDDEN_MENU_ITEMS = StringSetItem("hidden_menu_actions")

    class ForwardLongTapItem : IntItem("forward_long_tap_action", OFF) {
        companion object {
            const val OFF = 0
            const val WITHOUT_AUTHOR = 2
            const val WITHOUT_CAPTION = 3
        }
    }

    @JvmField
    val FORWARD_LONG_TAP_ACTION = ForwardLongTapItem()

    class ReplyLongTapItem : IntItem("reply_long_tap_action", OFF) {
        companion object {
            const val OFF = 0
            const val REPLY_IN = 2
            const val REPLY_IN_DMS = 3
        }
    }

    @JvmField
    val REPLY_LONG_TAP_ACTION = ReplyLongTapItem()

    class RepeatModeItem : IntItem("repeat_mode", COPY) {
        companion object {
            const val COPY = 0
            const val FORWARD = 1
        }
    }

    @JvmField
    val REPEAT_MODE = RepeatModeItem()

    @JvmField
    val ANIMATION_SPEED = FloatItem("animation_speed", 1.0f)

    @JvmField
    val SPRING_ANIMATIONS = BoolItem("spring_animations", false)

    @JvmField
    val DIALOG_AVATAR_OPENS_PROFILE = BoolItem("dialog_avatar_opens_profile", false)

    @JvmField
    val ALWAYS_SHOW_DOWNLOADS = BoolItem("always_show_downloads", false)

    @JvmField
    val CLOWN_AVATAR_BLOCKED = BoolItem("clown_avatar_blocked", false)

    @JvmField
    val CLOWN_AVATAR_BLOCKED_ME = BoolItem("clown_avatar_blocked_me", false)

    @JvmField
    val CLOWN_AVATAR_EMOJI = IntItem("clown_avatar_emoji", 0)

    @JvmField
    val HIDE_DOWNLOADS_BUTTON = BoolItem("hide_downloads_button", false)

    @JvmField
    val UNREAD_BADGE_ON_BACK_BUTTON = BoolItem("unread_badge_on_back_button", false)

    @JvmField
    val SAVE_SELF_DESTRUCT_MEDIA = BoolItem("save_self_destruct_media", false)

    @JvmField
    val SAVE_SELF_DESTRUCT_TEXT = BoolItem("save_self_destruct_text", false)

    @JvmField
    val SAVE_VIEW_ONCE_MEDIA = BoolItem("save_view_once_media", false)

    @JvmField
    val VIEW_ONCE_SHOW_NORMAL = BoolItem("view_once_show_normal", false)

    @JvmField
    val ONE_TIME_PEEK = BoolItem("one_time_peek", false)

    @JvmField
    val AUTO_SAVE_ONE_TIME = BoolItem("auto_save_one_time", false)

    @JvmField
    val SAVE_TIMED_MESSAGES = BoolItem("save_timed_messages", false)

    @JvmField
    val SAVE_ANY_STORY = BoolItem("save_any_story", false)

    @JvmField
    val SAVE_SELECTED_FILES = BoolItem("save_selected_files", false)

    @JvmField
    val LOCAL_MESSAGE_EDIT = BoolItem("local_message_edit", false)

    @JvmField
    val AUTO_SAVE_STORIES = BoolItem("auto_save_stories", false)

    @JvmField
    val SAVE_DELETED_MESSAGES = BoolItem("save_deleted_messages", false)

    @JvmField
    val SAVE_DELETED_PRIVATE = BoolItem("save_deleted_private", false)

    @JvmField
    val SAVE_DELETED_GROUPS = BoolItem("save_deleted_groups", false)

    @JvmField
    val SAVE_DELETED_CHANNELS = BoolItem("save_deleted_channels", false)

    @JvmField
    val SAVE_DELETED_BOTS = BoolItem("save_deleted_bots", false)

    @JvmField
    val SAVE_DELETED_SECRET = BoolItem("save_deleted_secret", false)

    @JvmField
    val SAVE_DELETED_OWN = BoolItem("save_deleted_own", false)

    @JvmField
    val KEEP_REMOVED_CHATS = BoolItem("keep_removed_chats", false)

    @JvmField
    val ALLOW_FORWARD_RESTRICTED = BoolItem("allow_forward_restricted", false)

    @JvmField
    val ALLOW_SCREENSHOTS = BoolItem("allow_screenshots", false)

    @JvmField
    val FORCE_NO_VIBRATION = object : BoolItem("force_no_vibration", false) {
        override var value: Boolean
            get() = super.value
            set(v) {
                super.value = v
                desu.inugram.helpers.vibration.HapticFeedbackConstants.sync()
            }
    }

    @JvmField
    val SUPPRESS_SCREENSHOT_NOTIFICATION = BoolItem("suppress_screenshot_notification", false)

    @JvmField
    val HIDE_SPONSORED_MESSAGES = BoolItem("hide_sponsored_messages", true)

    @JvmField
    val SAVE_EDITED_MESSAGES = BoolItem("save_edited_messages", false)

    @JvmField
    val ARCHIVE_SCOPE_MODE = IntItem("archive_scope_mode", 0)

    @JvmField
    val ARCHIVE_SCOPE_NEVER = StringItem("archive_scope_never", "")

    @JvmField
    val ARCHIVE_SCOPE_ONLY = StringItem("archive_scope_only", "")

    @JvmField
    val ARCHIVE_SCOPE_MIGRATED = BoolItem("archive_scope_migrated", false)

    @JvmField
    val ARCHIVE_MEDIA_QUOTA_GB = IntItem("archive_media_quota_gb", desu.inugram.helpers.archive.ArchiveFiles.PAUSE)

    @JvmField
    val ARCHIVE_MEDIA_SPACE_OFFER_SHOWN = BoolItem("archive_media_space_offer_shown", false, exportable = false)

    // entiny: set once a deleted message's file is kept in place; protection then outlives the toggles
    @JvmField
    val ARCHIVE_KEPT_MEDIA_PRESENT = BoolItem("archive_kept_media_present", false, exportable = false)

    @JvmField
    val ARCHIVE_SCOPE_KINDS_MIGRATED = BoolItem("archive_scope_kinds_migrated", false)

    @JvmField
    val ARCHIVE_SCOPE_DELETED = StringItem("archive_scope_deleted", "")

    @JvmField
    val ARCHIVE_SCOPE_EDITED = StringItem("archive_scope_edited", "")

    @JvmField
    val ARCHIVE_MEDIA_ENABLED = BoolItem("archive_media_enabled", true)

    @JvmField
    val ARCHIVE_MEDIA_LIMIT_WIFI = IntItem("archive_media_limit_wifi", 0)

    @JvmField
    val ARCHIVE_MEDIA_LIMIT_MOBILE = IntItem("archive_media_limit_mobile", 0)

    @JvmField
    val ARCHIVE_MEDIA_PUBLIC = BoolItem("archive_media_public", false)

    @JvmField
    val SHOW_EDIT_HISTORY_DIFF = BoolItem("show_edit_history_diff", true)


    @JvmField
    val SAVE_LAST_SEEN = BoolItem("save_confirmed_last_seen", false)

    @JvmField
    val SAVE_USER_INFO = BoolItem("save_user_info", false)

    @JvmField
    val SAVE_READ_TIME = BoolItem("save_read_time", false)

    @JvmField
    val SHOW_MUTUAL_CONTACT_ICON = BoolItem("show_mutual_contact_icon", true)

    @JvmField
    val SHOW_MUTUAL_CONTACT_IN_CHATS = BoolItem("show_mutual_contact_in_chats", true)

    @JvmField
    val MUTUAL_CONTACT_ICON_LEFT = BoolItem("mutual_contact_icon_left", false)

    class DeletedMessagesTtlItem : IntItem("deleted_messages_ttl", NEVER) {
        companion object {
            const val NEVER = 0
            const val ONE_DAY = 1
            const val ONE_WEEK = 7
            const val ONE_MONTH = 30
        }
    }

    @JvmField
    val DELETED_MESSAGES_TTL = DeletedMessagesTtlItem()

    @JvmField
    val REGEX_FILTER_ENABLED = BoolItem("regex_filter_enabled", false)

    @JvmField
    val REGEX_FILTERS_JSON = StringItem("regex_filters_json", "[]")

    @JvmField
    val REGEX_FILTER_EXCLUSIONS_JSON = StringItem("regex_filter_exclusions_json", "[]")

    @JvmField
    val REGEX_FILTER_HIDE_REPLIES = BoolItem("regex_filter_hide_replies", false)

    @JvmField
    val REGEX_FILTER_BUTTONS = BoolItem("regex_filter_buttons", false)

    class RegexFilterModeItem : IntItem("regex_filter_mode", HIDE) {
        companion object {
            const val HIDE = 0
            const val SPOILER = 1
        }
    }

    @JvmField
    val REGEX_FILTER_MODE = RegexFilterModeItem()

    class NotificationIconItem : IntItem("notification_icon", TELEGRAM) {
        override fun read(prefs: SharedPreferences): Int =
            if (prefs.getInt(key, default) == TELEGRAM) TELEGRAM else NAGRAMXF

        companion object {
            const val TELEGRAM = 0
            const val NAGRAMXF = 1
        }
    }

    @JvmField
    val FORCE_LTR = BoolItem("force_ltr", false)

    @JvmField
    val NOTIFICATION_ICON = NotificationIconItem()

    class MapProviderItem : IntItem("map_provider", OSM_LITE) {
        companion object {
            const val GOOGLE = 0
            const val OSM_LITE = 2 // osmdroid raster renderer (pure java, no native libs)
        }
    }

    @JvmField
    val MAP_PROVIDER = MapProviderItem()

    class MapPreviewProviderItem : IntItem("map_preview_provider", DEFAULT) {
        companion object {
            const val DEFAULT = 0
            const val TELEGRAM = 1
            const val GOOGLE = 2
            const val DISABLED = 4
        }
    }

    @JvmField
    val MAP_PREVIEW_PROVIDER = MapPreviewProviderItem()

    @JvmField
    val EXTRA_DEBUG_LOGS = BoolItem("extra_debug_logs", false, exportable = false)

    // entiny: push through a UnifiedPush distributor (ntfy etc.) instead of Firebase
    @JvmField
    val UNIFIED_PUSH = BoolItem("unified_push", false)
    val UNIFIED_PUSH_GATEWAY = StringItem("unified_push_gateway", "https://p2p.belloworld.it/", exportable = false)

    @JvmField
    val FOREGROUND_PUSH_SERVICE = BoolItem("foreground_push_service", false)

    @JvmField
    val DEVICE_SPOOF = BoolItem("device_spoof", false)

    @JvmField
    val DEVICE_SPOOF_PRESET = StringItem("device_spoof_preset", "oneplus_13r")

    @JvmField
    val DEVICE_SPOOF_MODEL = StringItem("device_spoof_model", "")

    @JvmField
    val DEVICE_SPOOF_SYSTEM = StringItem("device_spoof_system", "")

    @JvmField
    val DEVICE_SPOOF_APP = StringItem("device_spoof_app", "")

    @JvmField
    val DEVICE_SPOOF_HIDE_TZ = BoolItem("device_spoof_hide_tz", false)

    @JvmField
    val DEVICE_SPOOF_HIDE_INSTALLER = BoolItem("device_spoof_hide_installer", false)

    @JvmField
    val VOICE_HINT_SHOWN = BoolItem("voice_hint_shown", false, exportable = false)

    @JvmField
    val MINIMIZE_STICKERS_CREATOR = BoolItem("minimize_stickers_creator", true, exportable = false)

    @JvmField
    val LAST_EXIT_REASON_MS = LongItem("last_exit_reason_ms", 0L, exportable = false)
    val CLOUD_SYNC_ACCOUNT_ID = LongItem("cloud_sync_account_id", 0L, exportable = false)

    @JvmField
    val CLOUD_SYNC_AUTO = BoolItem("cloud_sync_auto", false, exportable = false)

    @JvmField
    val CLOUD_SYNC_AUTO_USER_SET = BoolItem("cloud_sync_auto_user_set", false, exportable = false)

    @JvmField
    val EVENT_LOG_CHAR_DIFF = BoolItem("event_log_char_diff", true)

    @JvmField
    val IN_PLACE_TRANSLATION = BoolItem("in_place_translation", true)

    @JvmField
    val TRANSLATE_WEB_PREVIEWS = BoolItem("translate_web_previews", true)

    @JvmField
    val KEEP_ORIGINAL_AFTER_TRANSLATION = BoolItem("keep_original_after_translation", false)

    @JvmField
    val TRANSLATE_AUTO_DETECT_LANG = BoolItem("translate_auto_detect_lang", true)

    // entiny: keep global target language separate so per-dialog translations do not overwrite user preference
    @JvmField
    val TRANSLATE_TARGET_LANGUAGE = StringItem("translate_target_language", "")

    @JvmField
    val FORCE_TRANSLATE = BoolItem("force_translate", false)

    @JvmField
    val AUTO_TRANSLATE_ALL = BoolItem("auto_translate_all", false)

    @JvmField
    val TRANSLATE_OUTGOING = BoolItem("translate_outgoing", false)

    @JvmField
    val INPUT_TRANSLATE = BoolItem("input_translate", false)

    @JvmField
    val TRANSLATE_ON_SEND = BoolItem("translate_on_send", false)

    // empty: the same language as incoming translations
    @JvmField
    val INPUT_TRANSLATE_LANGUAGE = StringItem("input_translate_language", "")

    @JvmField
    val TRANSLATE_IN_SEND_PREVIEW = BoolItem("translate_in_send_preview", false)

    @JvmField
    val TRANSLATE_PROVIDER = IntItem("translate_provider", 0)

    @JvmField
    val TRANSLATE_AUTO_FALLBACK = BoolItem("translate_auto_fallback", true)

    @JvmField
    val TRANSLATE_NEW_GOOGLE = BoolItem("translate_new_google", false)

    // entiny: skip stock 6-message detection sample threshold so translate banner shows on first detected foreign message
    @JvmField
    val INSTANT_TRANSLATE_BANNER = BoolItem("instant_translate_banner", true)

    @JvmField
    val IGNORE_TRANSLATIONS_DISABLED = BoolItem("ignore_translations_disabled", false)

    @JvmField
    val TRANSLATE_DEEPL_KEY = StringItem("translate_deepl_key", "", exportable = false)

    @JvmField
    val TRANSLATE_MICROSOFT_KEY = StringItem("translate_microsoft_key", "", exportable = false)

    @JvmField
    val TRANSLATE_MICROSOFT_REGION = StringItem("translate_microsoft_region", "", exportable = false)

    @JvmField
    val TRANSLATE_LLM_URL = StringItem("translate_llm_url", "", exportable = false)

    @JvmField
    val TRANSLATE_LLM_KEY = StringItem("translate_llm_key", "", exportable = false)

    @JvmField
    val TRANSLATE_LLM_MODEL = StringItem("translate_llm_model", "")

    @JvmField
    val TRANSLATE_LLM_PROMPT = StringItem("translate_llm_prompt", "")

    @JvmField
    val TRANSLATE_LLM_CONTEXT = IntItem("translate_llm_context", 0)

    @JvmField
    val TRANSLATE_LLM_TEMPERATURE = FloatItem("translate_llm_temperature", 0.3f)


    @JvmField
    val ACCOUNT_ORDER = StringItem("account_order", "", exportable = false)

    @JvmField
    val LINKED_CHATS = BoolItem("linked_chats", false)

    @JvmField
    val LINKED_CHATS_LIST = LinkedChatsHelper.LinksItem()

    @JvmField
    val ACCOUNT_SWITCH_SHORTCUT = BoolItem("account_switch_shortcut", false)

    @JvmField
    val BOOKMARKS_ENABLED = BoolItem("bookmarks_enabled", false)

    @JvmField
    val CHAT_EXPORT = BoolItem("chat_export", false)

    @JvmField
    val NOTIFY_BELL_IN_MENU = BoolItem("notify_bell_in_menu", false)

    @JvmField
    val CHAT_EXPORT_HTML = BoolItem("chat_export_html", true)

    @JvmField
    val CHAT_EXPORT_MEDIA = IntItem("chat_export_media", 0x7F)

    @JvmField
    val CHAT_EXPORT_SIZE_LIMIT = IntItem("chat_export_size_limit", 100)

    @JvmField
    val FASTER_DOWNLOADS = BoolItem("faster_downloads", true)

    @JvmField
    val CLEAN_MEDIA_METADATA = BoolItem("clean_media_metadata", false)

    @JvmField
    val ALWAYS_SEND_VIDEOS_HD = BoolItem("always_send_videos_hd", false)

    @JvmField
    val SEND_VIDEO_2K = BoolItem("send_video_2k", false)

    @JvmField
    val PREVIEW_PRIVATE_CHANNELS = BoolItem("preview_private_channels", false)

    @JvmField
    val CALCULATOR = BoolItem("calculator", false)

    @JvmField
    val STREAMER_MODE = BoolItem("streamer_mode", false)

    @JvmField
    val MERGE_MESSAGES = BoolItem("merge_messages", false)

    @JvmField
    val MESSAGE_SHOT = BoolItem("message_shot", false)

    @JvmField
    val FASTER_UPLOADS = BoolItem("faster_uploads", true)

    @JvmField
    val BIOMETRIC_CONFIRM_DELETE_CHAT = BoolItem("biometric_confirm_delete_chat", false)

    @JvmField
    val BIOMETRIC_CONFIRM_LOGOUT = BoolItem("biometric_confirm_logout", false)

    @JvmField
    val BIOMETRIC_REQUIRE_CONFIRMATION_PASSCODE = BoolItem("biometric_require_confirmation_passcode", true)

    @JvmField
    val BIOMETRIC_REQUIRE_CONFIRMATION_BOTS = BoolItem("biometric_require_confirmation_bots", true)

    @JvmField
    val BIOMETRIC_REQUIRE_CONFIRMATION_ACTIONS = BoolItem("biometric_require_confirmation_actions", false)

    @JvmField
    val BIOMETRIC_ALLOW_DEVICE_CREDENTIAL = BoolItem("biometric_allow_device_credential", false)

    // entiny: run-records are non-exportable so restoring a backup cannot re-arm the migration
    @JvmField
    val GHOST_MASTER_FLAG_MIGRATED = BoolItem("ghost_master_flag_migrated", false, exportable = false)

    @JvmField
    val GHOST_MODE_ENABLED_MIGRATED = BoolItem("ghost_mode_enabled_migrated", false, exportable = false)

    @JvmField
    val GHOST_MODE_ENABLED = BoolItem("ghost_mode_enabled", false)

    @JvmField
    val GHOST_HIDE_READ = BoolItem("ghost_hide_read", false)

    @JvmField
    val GHOST_READ_ON_SEND = BoolItem("ghost_read_on_send", true)

    @JvmField
    val GHOST_MARK_READ_LOCALLY = BoolItem("ghost_mark_read_locally", true)

    @JvmField
    val GHOST_HIDE_SEEN_MENTIONS = BoolItem("ghost_hide_seen_mentions", false)

    @JvmField
    val GHOST_HIDE_VOICE_READ = BoolItem("ghost_hide_voice_read", false)

    @JvmField
    val GHOST_HIDE_STORY_READ = BoolItem("ghost_hide_story_read", false)

    @JvmField
    val GHOST_HIDE_POST_VIEWS = BoolItem("ghost_hide_post_views", false)

    @JvmField
    val GHOST_HIDE_TYPING = BoolItem("ghost_hide_typing", false)

    @JvmField
    val GHOST_LIVE_ANONYMOUS = BoolItem("ghost_live_anonymous", false)

    class GhostLiveFallbackItem : IntItem("ghost_live_fallback", ASK) {
        companion object {
            const val ASK = 0
            const val JOIN = 1
            const val SKIP = 2
        }
    }

    @JvmField
    val GHOST_LIVE_FALLBACK = GhostLiveFallbackItem()

    class GhostPresenceModeItem : IntItem("ghost_presence_mode", NORMAL) {
        companion object {
            const val NORMAL = 0
            const val HIDDEN = 1
            const val DELAYED = 2
        }
    }

    @JvmField
    val GHOST_PRESENCE_MODE = GhostPresenceModeItem()

    class GhostSilentModeItem : IntItem("ghost_silent_send", OFF) {
        companion object {
            const val OFF = 0
            const val GHOST = 1
            const val ALWAYS = 2
        }
    }

    @JvmField
    val GHOST_SILENT_SEND = GhostSilentModeItem()

    @JvmField
    val GHOST_STORY_ALERT = BoolItem("ghost_story_alert", false)

    @JvmField
    val GHOST_SCHEDULE_SEND = BoolItem("ghost_schedule_send", false)

    @JvmField
    val GHOST_HIDE_APP_BAR_ICON = BoolItem("ghost_hide_app_bar_icon", false)

    @JvmField
    val GHOST_HIDE_DIALOG_LIST_ICON = BoolItem("ghost_hide_dialog_list_icon", false)

    @JvmField
    val GHOST_MODE_LAUNCHER_SHORTCUT = BoolItem("ghost_mode_launcher_shortcut", false)

    // entiny: per-chat overrides as "dialogId:read:typing[:live]" (0 default, 1 always, 2 never)
    val GHOST_CHAT_OVERRIDES = StringSetItem("ghost_chat_overrides", emptySet())

    // entiny: which chat types global ghost mode covers; ghost chats ignore these
    val GHOST_SCOPE_USERS = BoolItem("ghost_scope_users", true)
    val GHOST_SCOPE_GROUPS = BoolItem("ghost_scope_groups", true)
    val GHOST_SCOPE_CHANNELS = BoolItem("ghost_scope_channels", true)

    @JvmField
    val HIDE_DEV_BADGES = BoolItem("hide_dev_badges", false)

    @JvmField
    val SETTINGS_WEB_LINKS = BoolItem("settings_web_links", false)

    @JvmField
    val DELETED_MESSAGES_TRANSPARENT = BoolItem("deleted_messages_transparent", false)

    @JvmField
    val DELETED_MARK_COLOR = IntItem("deleted_mark_color", 0)

    class DeletedMarkStyleItem : IntItem("deleted_mark_style", TRASH_BIN) {
        companion object {
            const val NOTHING = 0
            const val TRASH_BIN = 1
            const val CROSS = 2
            const val EYE_CROSSED = 3
            const val TRASH_BIN_OUTLINE = 4
            const val TEXT = 5
        }
    }

    @JvmField
    val DELETED_MARK_STYLE = DeletedMarkStyleItem()

    @JvmField
    val OPEN_BY_USER_ID = BoolItem("open_by_user_id", true)

    val SELECTION_TOP_NO_QUOTE = BoolItem("selection_top_no_quote", false)

    @JvmField
    val SELECTION_BOTTOM_NO_QUOTE = BoolItem("selection_bottom_no_quote", false)

    @JvmField
    val ENABLE_LOCAL_SPEECH_TO_TEXT = BoolItem("enable_local_speech_to_text", false)



    @JvmField
    val HIDE_DONATE_CARD = BoolItem("hide_donate_card", false, exportable = false)

    @JvmField
    val MASK_SERVER_APP_NAME = BoolItem("mask_server_app_name", true)

    @JvmField
    val NOTIF_CHANNEL_SYNC = BoolItem("notif_channel_sync", true)

    @JvmField
    val PER_CHAT_NOTIF_CHANNELS = BoolItem("per_chat_notif_channels", false)

    val CURRENCY_LENS_RATE_CACHE = StringItem("currency_lens_rate_cache", "", exportable = false)

    val CURRENCY_LENS_RATE_CACHE_TIME = LongItem("currency_lens_rate_cache_time", 0L, exportable = false)
}
