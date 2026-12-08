package com.aether.client.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.client.core.LanguagePref
import com.aether.client.core.Strings
import com.aether.client.ui.components.RustClientLogo
import com.aether.client.ui.components.GhostButton
import com.aether.client.ui.components.PrimaryButton
import com.aether.client.ui.components.SegmentedControl
import com.aether.client.ui.theme.AetherPalette
import com.aether.client.ui.theme.LocalDesign
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(strings: Strings, onDone: () -> Unit) {
    val reveal = remember { Animatable(0f) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        reveal.animateTo(1f, tween(650))
        progress.animateTo(1f, tween(700, easing = LinearEasing))
        delay(80)
        onDone()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF2B1245), AetherPalette.Background),
                    radius = 900f,
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .scale(0.85f + 0.15f * reveal.value)
                    .alpha(reveal.value)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.04f)),
                contentAlignment = Alignment.Center,
            ) {
                RustClientLogo(size = 62.dp)
            }
            Spacer(Modifier.height(26.dp))
            Text(
                text = strings.t("app.name"),
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                letterSpacing = 4.sp,
                modifier = Modifier.alpha(reveal.value),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.t("splash.tagline").uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = AetherPalette.SoftViolet.copy(alpha = reveal.value),
                letterSpacing = 3.sp,
            )
            Spacer(Modifier.height(44.dp))
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(AetherPalette.SurfaceHighlight),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.value)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(AetherPalette.SoftViolet, LocalDesign.current.accent),
                            ),
                        ),
                )
            }
        }
        Text(
            text = "v${com.aether.client.BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.labelSmall,
            color = AetherPalette.TextMuted,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
                .alpha(reveal.value),
        )
    }
}

private data class OnboardingPage(
    val icon: ImageVector,
    val titleKey: String,
    val bodyKey: String,
)

private val pages = listOf(
    OnboardingPage(Icons.Rounded.Bolt, "onboarding.1.title", "onboarding.1.body"),
    OnboardingPage(Icons.Rounded.Dashboard, "onboarding.2.title", "onboarding.2.body"),
    OnboardingPage(Icons.Rounded.Speed, "onboarding.3.title", "onboarding.3.body"),
    OnboardingPage(Icons.Rounded.Language, "onboarding.4.title", "onboarding.4.body"),
)

@Composable
fun OnboardingScreen(
    strings: Strings,
    language: String,
    onLanguageChange: (String) -> Unit,
    onFinish: () -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val accent = LocalDesign.current.accent

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 40.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RustClientLogo(size = 26.dp)
            Spacer(Modifier.width(10.dp))
            Text(
                strings.t("app.name"),
                style = MaterialTheme.typography.titleMedium,
                letterSpacing = 4.sp,
                color = Color.White,
            )
            Spacer(Modifier.weight(1f))
            GhostButton(text = strings.t("onboarding.skip"), onClick = onFinish)
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { index ->
            val page = pages[index]
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 30.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(accent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    androidx.compose.material3.Icon(
                        page.icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(38.dp),
                    )
                }
                Spacer(Modifier.height(30.dp))
                Text(
                    text = strings.t(page.titleKey),
                    style = MaterialTheme.typography.headlineLarge,
                    color = AetherPalette.TextPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = strings.t(page.bodyKey),
                    style = MaterialTheme.typography.bodyLarge,
                    color = AetherPalette.TextMuted,
                    textAlign = TextAlign.Center,
                )

                if (index == pages.lastIndex) {
                    Spacer(Modifier.height(30.dp))
                    Text(
                        strings.t("onboarding.language_pick").uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = AetherPalette.TextMuted,
                        letterSpacing = 1.4.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    SegmentedControl(
                        options = listOf(
                            LanguagePref.SYSTEM to strings.t("language.system"),
                            LanguagePref.TURKISH to "Türkçe",
                            LanguagePref.ENGLISH to "English",
                        ),
                        selected = language,
                        onSelect = onLanguageChange,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 30.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(pages.size) { index ->
                val active = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .height(6.dp)
                        .width(if (active) 22.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (active) accent else AetherPalette.SurfaceHighlight),
                )
            }
        }

        PrimaryButton(
            text = if (pagerState.currentPage == pages.lastIndex) {
                strings.t("onboarding.start")
            } else {
                strings.t("action.next")
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 30.dp)
                .padding(bottom = 34.dp),
            onClick = {
                if (pagerState.currentPage == pages.lastIndex) {
                    onFinish()
                } else {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                }
            },
        )
    }
}
