package desu.inugram.helpers.translate

import desu.inugram.InuConfig
import java.util.Collections
import java.util.WeakHashMap
import java.util.concurrent.ConcurrentHashMap
import org.telegram.messenger.MessageObject
import org.telegram.messenger.TranslateController
import org.telegram.messenger.UserConfig
import org.telegram.messenger.Utilities
import org.telegram.tgnet.InputSerializedData
import org.telegram.tgnet.RequestDelegate
import org.telegram.tgnet.RequestDelegateTimestamp
import org.telegram.tgnet.TLMethod
import org.telegram.tgnet.TLObject
import org.telegram.tgnet.TLRPC
import org.telegram.tlgen.*
import org.telegram.ui.NewsTranslator

/**
 * Answers translation requests with the provider the user picked instead of Telegram. Requests
 * keep their [org.telegram.tgnet.ConnectionsManager] token, so stock cancels them as it does any other.
 */
object TranslationProviderHelper {

    private class RichTranslationRequest(
        val messages: List<TLGen_RichMessage>,
        val languages: List<String?>,
        val toLanguage: String,
    ) : TLMethod<TLObject>() {
        override fun getName(): String = "inu.translateRichMessage"

        override fun deserializeResponseT(stream: InputSerializedData, constructor: Int, exception: Boolean): TLObject? = null
    }

    @JvmStatic
    fun setSourceLanguage(text: TLRPC.TL_textWithEntities, language: String?) {
    }

    /** [provider] overrides the user's choice for this request, empty for Telegram */
    @JvmStatic
    fun setRequestProvider(request: TLObject, provider: String?) {
    }

    @JvmStatic
    fun createRichRequest(message: TLGen_RichMessage, language: String?, toLanguage: String): TLMethod<*> =
        RichTranslationRequest(listOf(message), listOf(language), toLanguage)

    @JvmStatic
    fun createRichRequest(messages: List<MessageObject>, toLanguage: String): TLMethod<*> =
        RichTranslationRequest(
            messages.map { it.messageOwner.rich_message },
            messages.map { it.messageOwner.originalLanguage },
            toLanguage,
        )

    @JvmStatic
    fun isActive(): Boolean = isActive(null)

    /** [provider] as in [setRequestProvider] */
    @JvmStatic
    fun isActive(provider: String?): Boolean =
        false

    @JvmStatic
    fun canTranslateChats(account: Int): Boolean = isActive() || UserConfig.getInstance(account).isPremium

    @JvmStatic
    fun keepsNewsSettingsLocal(account: Int): Boolean = isActive() && !UserConfig.getInstance(account).isPremium

    @JvmStatic
    fun getCacheSuffix(): String = if (isActive()) "@${InuConfig.TRANSLATE_PROVIDER.value}" else ""

    @JvmStatic
    fun createTextRequest(
        messages: List<TLRPC.Message>,
        getLanguage: (TLRPC.Message) -> String?,
        toLanguage: String,
    ) = TLMethod_messages_translateText().apply {
        flags = flags or 2
        for (message in messages) {
            val source = TLRPC.TL_textWithEntities()
            source.text = message.message
            source.entities = message.entities ?: ArrayList()
            setSourceLanguage(source, getLanguage(message).takeIf { it != NewsTranslator.UNKNOWN })
            text.add(source)
        }
        to_lang = toLanguage
    }

    /** stageQueue, from `ConnectionsManager.sendRequestInternal` */
    @JvmStatic
    fun maybeTranslate(
        account: Int,
        token: Int,
        request: TLObject,
        onComplete: RequestDelegate?,
        onCompleteTimestamp: RequestDelegateTimestamp?,
    ): Boolean {
        return false
    }

    /** stageQueue, from `ConnectionsManager.cancelRequest`. False for a token this did not answer */
    @JvmStatic
    fun cancelRequest(account: Int, token: Int): Boolean {
        return false
    }

    private fun createError(text: String) = TLRPC.TL_error().apply {
        code = 400
        this.text = text
    }
}
