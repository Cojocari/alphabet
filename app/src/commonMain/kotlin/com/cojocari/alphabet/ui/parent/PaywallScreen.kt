package com.cojocari.alphabet.ui.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.platform.appVersionName
import com.cojocari.alphabet.platform.isDebugBuild
import com.cojocari.alphabet.audio.LocalSfx
import com.cojocari.alphabet.billing.BuyProblem
import com.cojocari.alphabet.billing.LocalBilling
import com.cojocari.alphabet.i18n.Strings
import com.cojocari.alphabet.data.LocalProgress
import com.cojocari.alphabet.i18n.LocalLanguage
import com.cojocari.alphabet.ui.components.Celebration
import com.cojocari.alphabet.ui.components.FeltColors
import com.cojocari.alphabet.ui.components.FeltHupi
import com.cojocari.alphabet.ui.components.FeltPicture
import com.cojocari.alphabet.ui.components.FeltStar
import com.cojocari.alphabet.ui.components.LinenBackground
import com.cojocari.alphabet.ui.components.stitchedBorder
import com.cojocari.alphabet.ui.components.TopBar
import com.cojocari.alphabet.ui.components.bouncyClick
import com.cojocari.alphabet.ui.theme.Ink

/**
 * The purchase screen, for grown-ups (reached through the parental gate): what's
 * included, one clear price button, restore, and a thank-you once bought.
 */
@Composable
fun PaywallScreen(onBack: () -> Unit) {
    val progress = LocalProgress.current
    val billing = LocalBilling.current
    val sfx = LocalSfx.current
    val t = LocalLanguage.current.strings
    var message by remember { mutableStateOf<String?>(null) }
    var celebrate by remember { mutableIntStateOf(0) }

    // Celebrate the moment the purchase goes through.
    var wasPremium by remember { mutableStateOf(progress.premium) }
    LaunchedEffect(progress.premium) {
        if (progress.premium && !wasPremium) {
            celebrate++
            sfx.fanfare()
        }
        wasPremium = progress.premium
    }

    LinenBackground(Modifier.fillMaxSize()) {
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            TopBar(onBack = onBack)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .shadow(12.dp, RoundedCornerShape(36.dp))
                        .clip(RoundedCornerShape(36.dp))
                        .background(FeltColors.Cream)
                        .stitchedBorder(FeltColors.LinenDark, corner = 36.dp, inset = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Header
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(FeltColors.Coral)
                            .stitchedBorder(FeltColors.StitchCream, corner = 36.dp, inset = 7.dp)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FeltStar(Modifier.size(44.dp))
                            FeltHupi(Modifier.size(96.dp))
                            FeltPicture("🎁", 52.dp)
                        }
                        if (progress.premium) FeltStar(Modifier.size(48.dp)) else Text(
                            t.unlockTitle,
                            fontSize = 32.sp,
                            lineHeight = 38.sp, // "Deblochează toate jocurile" wraps on phones; the lines overlapped
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Column(
                        modifier = Modifier.padding(28.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        if (progress.premium) {
                            Text(t.unlocked, fontSize = 20.sp, color = Ink, textAlign = TextAlign.Center)
                            BigButton(t.backHome, FeltColors.Sky, onClick = onBack)
                        } else {
                            t.paywallFeatures.forEach { line ->
                                Text(line, fontSize = 19.sp, color = Ink)
                            }
                            Text(
                                t.paywallOnce,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = FeltColors.Mint,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                            BigButton(
                                t.unlockButton(billing.price),
                                FeltColors.Mint,
                                icon = "🔑",
                            ) {
                                message = null
                                if (!billing.buy()) message = t.buyProblemText(billing.problem)
                            }
                            (message ?: billing.problem?.let(t::buyProblemText))?.let {
                                Text(it, fontSize = 14.sp, color = Color(0xFFE63946))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                                TextButton(onClick = { billing.restore() }) { Text(t.restore) }
                            }
                            Text("👨‍👩‍👧 " + t.familyNote, fontSize = 13.sp, color = Ink.copy(alpha = 0.7f))
                            if (isDebugBuild) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(t.devUnlock, fontSize = 13.sp, color = Ink, modifier = Modifier.weight(1f))
                                    Switch(progress.premium, onCheckedChange = { progress.updatePremium(it) })
                                }
                            }
                        }
                    }
                }
                Text("🔒 ${t.privacy}", fontSize = 13.sp, color = Ink, modifier = Modifier.padding(start = 20.dp, top = 20.dp, end = 20.dp))
                TextButton(onClick = { openWebPage(t.privacyPolicyUrl) }, modifier = Modifier.padding(bottom = 12.dp)) {
                    Text(t.privacyPolicy, fontSize = 14.sp)
                }
            }
        }
        Celebration(trigger = celebrate)
    }
    }
}

/** The message under the Unlock button when the purchase sheet couldn't open. */
internal fun Strings.buyProblemText(problem: BuyProblem?): String =
    if (problem == BuyProblem.Blocked) purchasesBlocked else unlockUnavailable

@Composable
private fun BigButton(text: String, color: Color, icon: String? = null, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(30.dp))
            .clip(RoundedCornerShape(30.dp))
            .background(color)
            .stitchedBorder(FeltColors.StitchCream, corner = 30.dp, inset = 5.dp)
            .bouncyClick(onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (icon != null) FeltPicture(icon, 32.dp)
            Text(text, fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color.White, textAlign = TextAlign.Center)
        }
    }
}
