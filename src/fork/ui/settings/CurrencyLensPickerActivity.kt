package desu.inugram.ui.settings

import android.content.Context
import android.view.View
import desu.inugram.helpers.InuUtils
import desu.inugram.helpers.currency.CurrencyFormats
import org.telegram.messenger.LocaleController
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.BaseFragment
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.Locale

// entiny: full-screen searchable currency picker; replaces the old chained RadioItemOptions modals for rate pairs.
class CurrencyLensPickerActivity : SettingsPageActivity() {

    var currentCode: String = ""

    private val codesById = HashMap<Int, String>()
    private var query: String = ""

    override fun getTitle(): CharSequence = LocaleController.getString(R.string.InuCurrencyLensTarget)

    override fun createView(context: Context): View {
        return super.createView(context).also {
            addSearch {
                query = it
                // entiny: ids regenerate per filter pass -- animated diff would crossfade the whole list on every keystroke
                listView?.adapter?.update(false)
            }
        }
    }

    private fun allCodes(): List<String> = CurrencyFormats.getTargetCurrencies("").toList()

    private fun labelFor(code: String): CharSequence = CurrencyFormats.getTargetCurrencyLabel(code)

    private fun matches(code: String): Boolean {
        if (query.isEmpty()) return true
        val haystack = code.lowercase(Locale.getDefault()) + " " + labelFor(code).toString().lowercase(Locale.getDefault())
        return haystack.contains(query)
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        codesById.clear()
        for (code in allCodes()) {
            if (!matches(code)) continue
            val id = InuUtils.generateId()
            codesById[id] = code
            val label = labelFor(code)
            val value = if (code == CurrencyFormats.AUTO) null else code
            items.add(UItem.asRadio(id, label, value).also { it.checked = code == currentCode })
        }
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        val code = codesById[item.id] ?: return
        val callback = onPicked
        onPicked = null
        finishFragment()
        callback?.invoke(code)
    }

    companion object {

        // entiny: transient hand-off only; both picker and caller live in the same UI stack
        var onPicked: ((String) -> Unit)? = null

        @JvmStatic
        fun present(from: BaseFragment, current: String?, onPicked: (String) -> Unit) {
            val picker = CurrencyLensPickerActivity().apply {
                currentCode = current.orEmpty()
            }
            Companion.onPicked = onPicked
            from.presentFragment(picker)
        }
    }
}
