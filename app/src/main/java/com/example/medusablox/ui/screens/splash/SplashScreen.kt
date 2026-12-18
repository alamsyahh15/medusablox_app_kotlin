package com.example.medusablox.ui.screens.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medusablox.R
import com.example.medusablox.ui.common.appContainer
import com.example.medusablox.ui.components.ChristmasBackground
import com.example.medusablox.ui.components.Pill
import com.example.medusablox.ui.theme.Amber300
import com.example.medusablox.ui.theme.Muted
import com.example.medusablox.ui.theme.Muted2
import com.example.medusablox.ui.theme.Rose300
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onReady: () -> Unit) {
    val repository = appContainer().repository
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            coroutineScope {
                val minDelay = async { delay(1_100) }
                repository.ensureSeeded()
                minDelay.await()
            }
            onReady()
        } catch (e: Exception) {
            error = e.message ?: "Gagal menyiapkan database"
        }
    }

    ChristmasBackground {
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painterResource(R.drawable.logo_main),
                contentDescription = "MedusaBlox",
                modifier = Modifier.width(200.dp),
            )
            Pill("❄ Christmas Edition", Modifier.padding(top = 14.dp))
            Text(
                "Robux murah, cepat & aman 🎄",
                color = Muted,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (error == null) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .width(120.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = Amber300,
                    trackColor = Color.White.copy(alpha = 0.08f),
                )
                Text("Menyiapkan data lokal…", color = Muted2, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
            } else {
                Text(error.orEmpty(), color = Rose300, fontSize = 12.sp, textAlign = TextAlign.Center)
            }
        }
    }
}
