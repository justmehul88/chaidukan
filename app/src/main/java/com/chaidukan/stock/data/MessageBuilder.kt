package com.chaidukan.stock.data

import java.util.Locale

/**
 * Builds the WhatsApp text: product name, dash, quantity. Example (numbered):
 *   1. panmasala - 02
 *   2. ginger - 01
 * The message language decides the digits (Gujarati digits for GU). Item names are written as typed.
 */
object MessageBuilder {
    fun build(items: List<Item>, style: MessageStyle, lang: Lang): String =
        items.filter { it.quantity > 0 }
            .mapIndexed { index, item ->
                val qty = digits(String.format(Locale.ROOT, "%02d", item.quantity), lang)
                when (style) {
                    MessageStyle.NUMBERED -> "${digits((index + 1).toString(), lang)}. ${item.name} - $qty"
                    MessageStyle.BULLETS -> "• ${item.name} - $qty"
                    MessageStyle.PLAIN -> "${item.name} - $qty"
                }
            }
            .joinToString("\n")

    private fun digits(text: String, lang: Lang): String =
        if (lang == Lang.GU) text.map { if (it in '0'..'9') '૦' + (it - '0') else it }.joinToString("") else text
}
