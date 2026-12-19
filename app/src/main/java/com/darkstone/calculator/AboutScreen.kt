package com.darkstone.calculator

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.security.MessageDigest

@Composable
fun AboutScreen(
    versionName: String,
    versionCode: Long,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val signature = remember { signingCertificateSha256(context) }
    val scheme = MaterialTheme.colorScheme

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { ScreenTopBar("Hakkında", onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(8.dp))

            // Büyük logo + arkasında yumuşak bir ışıma
            Box(
                modifier = Modifier
                    .size(196.dp)
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    scheme.primary.copy(alpha = 0.35f),
                                    scheme.tertiary.copy(alpha = 0.10f),
                                    Color.Transparent,
                                ),
                                center = center,
                                radius = size.minDimension / 2,
                            ),
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.about_logo),
                    contentDescription = "Darkstone Calc logosu",
                    modifier = Modifier
                        .size(164.dp)
                        .clip(CircleShape)
                        .border(1.dp, GlassBorder, CircleShape),
                )
            }

            Spacer(Modifier.height(12.dp))
            Text("Darkstone Calc", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Surface(shape = CircleShape, color = GlassFill) {
                Text(
                    text = "Sürüm $versionName ($versionCode)",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = scheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "Günlük hesaplarınız, birim dönüşümleri ve finans işlemleri için " +
                    "hızlı ve güvenli bir yardımcı. Hiçbir izin istemez, verilerinizi " +
                    "cihazınızdan dışarı göndermez.",
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 460.dp),
            )
            Spacer(Modifier.height(24.dp))

            Surface(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = GlassFill,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                ) {
                    InfoRow("Paket adı", "com.darkstone.calculator")
                    InfoDivider()
                    InfoRow("İzinler", "Yok")
                    InfoDivider()
                    InfoRow("Veri toplama", "Yok")
                    InfoDivider()
                    InfoRow("Teknoloji", "Kotlin · Jetpack Compose · Material 3")
                    if (signature != null) {
                        InfoDivider()
                        InfoRow("İmza sertifikası SHA-256", signature, monospace = true)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "© 2026 Darkstone",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, monospace: Boolean = false) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = if (monospace) {
                MaterialTheme.typography.bodySmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                )
            } else {
                MaterialTheme.typography.bodyMedium
            },
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun InfoDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
    )
}

/** Yüklü APK'nın imza sertifikasının SHA-256 parmak izi (mağaza doğrulaması için). */
private fun signingCertificateSha256(context: Context): String? {
    return runCatching {
        val packageManager = context.packageManager
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageManager.getPackageInfo(
                context.packageName,
                PackageManager.GET_SIGNING_CERTIFICATES,
            ).signingInfo?.apkContentsSigners
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(
                context.packageName,
                PackageManager.GET_SIGNATURES,
            ).signatures
        }
        val certificate = signatures?.firstOrNull()?.toByteArray() ?: return@runCatching null
        MessageDigest.getInstance("SHA-256")
            .digest(certificate)
            .joinToString(":") { byte -> "%02X".format(byte) }
    }.getOrNull()
}
