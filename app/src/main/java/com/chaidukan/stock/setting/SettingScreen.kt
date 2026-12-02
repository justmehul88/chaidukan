package com.chaidukan.stock.setting

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chaidukan.stock.data.Item
import com.chaidukan.stock.data.Lang
import com.chaidukan.stock.data.MessageBuilder
import com.chaidukan.stock.data.MessageStyle
import com.chaidukan.stock.data.SettingsRepository
import com.chaidukan.stock.ui.Green
import com.chaidukan.stock.ui.Ink
import com.chaidukan.stock.ui.Line
import com.chaidukan.stock.ui.LocalStrings
import com.chaidukan.stock.ui.Placeholder

private val sampleItems = listOf(
    Item(id = 1, name = "panmasala", quantity = 2),
    Item(id = 2, name = "ginger", quantity = 1),
)

@Composable
fun SettingScreen() {
    val s = LocalStrings.current
    val repo = SettingsRepository.get(LocalContext.current)
    val settings by repo.settings.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        Text(
            text = s.setting,
            color = Ink,
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
        )
        HorizontalDivider(color = Line)

        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            CategorySection()
            Section(s.messageStyle) {
                Choice(s.styleNumbered, settings.messageStyle == MessageStyle.NUMBERED) {
                    repo.setMessageStyle(MessageStyle.NUMBERED)
                }
                Choice(s.styleBullets, settings.messageStyle == MessageStyle.BULLETS) {
                    repo.setMessageStyle(MessageStyle.BULLETS)
                }
                Choice(s.stylePlain, settings.messageStyle == MessageStyle.PLAIN) {
                    repo.setMessageStyle(MessageStyle.PLAIN)
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Placeholder,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(s.preview, color = Color(0xFF9A9CA5), fontSize = 13.sp)
                        Text(
                            MessageBuilder.build(sampleItems, settings.messageStyle, settings.messageLanguage),
                            color = Ink,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
            HorizontalDivider(color = Line)
            Section(s.appLanguage) {
                Choice("English", settings.appLanguage == Lang.EN) { repo.setAppLanguage(Lang.EN) }
                Choice("ગુજરાતી", settings.appLanguage == Lang.GU) { repo.setAppLanguage(Lang.GU) }
            }
            HorizontalDivider(color = Line)
            Section(s.messageLanguage) {
                Choice("English", settings.messageLanguage == Lang.EN) { repo.setMessageLanguage(Lang.EN) }
                Choice("ગુજરાતી", settings.messageLanguage == Lang.GU) { repo.setMessageLanguage(Lang.GU) }
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(Modifier.padding(top = 16.dp, bottom = 8.dp)) {
        Text(
            title,
            color = Ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
        )
        content()
    }
}

@Composable
private fun Choice(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = Green),
        )
        Text(label, color = Ink, fontSize = 16.sp)
    }
}
