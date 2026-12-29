package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PublicRecapResponse
import com.example.ui.components.ColoredIconBadge
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentRose
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.NavyMidnight
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.StatusVerified

@Composable
fun CoverScreen(
    isLoggedIn: Boolean,
    companyName: String,
    publicRecap: PublicRecapResponse?,
    onEnter: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyMidnight)
            .testTag("cover_screen")
    ) {
        // User-supplied engineering background photo
        Image(
            painter = painterResource(id = R.drawable.bg_cover_engineering),
            contentDescription = "Latar belakang teknik sipil dan proyek konstruksi",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Atmospheric gradient scrim so the scene shines while text stays razor sharp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to NavyMidnight.copy(alpha = 0.72f),
                            0.32f to NavyMidnight.copy(alpha = 0.25f),
                            0.56f to NavyMidnight.copy(alpha = 0.68f),
                            0.82f to NavyMidnight.copy(alpha = 0.90f),
                            1.0f to NavyMidnight.copy(alpha = 0.97f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Brand Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        color = NavyMidnight.copy(alpha = 0.45f),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_icon_fg),
                            contentDescription = "Logo ARSIP-MAPRO",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }
                    Column {
                        Text(
                            text = "ARSIP-MAPRO",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Arsip Management Proyek",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFD6E6FF)
                        )
                    }
                }

                Surface(
                    color = StatusVerified.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(99.dp),
                    border = BorderStroke(1.dp, StatusVerified.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = Color(0xFF86EFAC),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Portal Rekanan",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFDCFCE7)
                        )
                    }
                }
            }

            // Bottom Hero Content Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    color = SkyCyan.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(99.dp),
                    border = BorderStroke(1.dp, SkyCyan.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = if (isLoggedIn && companyName.isNotBlank()) {
                            "Selamat datang kembali · $companyName"
                        } else {
                            "DINAS PUPR · PORTAL RESMI REKANAN"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFBAE6FD),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Text(
                    text = "Kelola Arsip Kontrak & Pencairan SP2D Lebih Terpadu",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Text(
                    text = "Pantau kelengkapan dokumen wajib, status verifikasi admin, notifikasi revisi, dan unduh berkas SP2D langsung dari perangkat Anda.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD6E4FA)
                )

                // Colorful Feature Chips Grid (2x2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CoverFeatureChip(
                            icon = Icons.Default.FolderZip,
                            title = "Arsip Digital",
                            subtitle = "Terstruktur & Aman",
                            tint = AccentCyan,
                            modifier = Modifier.weight(1f)
                        )
                        CoverFeatureChip(
                            icon = Icons.Default.AssignmentTurnedIn,
                            title = "Ceklist Wajib",
                            subtitle = "Verifikasi Instan",
                            tint = AccentEmerald,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CoverFeatureChip(
                            icon = Icons.Default.AccountBalanceWallet,
                            title = "SP2D & Termin",
                            subtitle = "Pantau Pencairan",
                            tint = AccentAmber,
                            modifier = Modifier.weight(1f)
                        )
                        CoverFeatureChip(
                            icon = Icons.Default.NotificationsActive,
                            title = "Notifikasi Live",
                            subtitle = "Revisi & Catatan",
                            tint = AccentRose,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Optional compact recap highlight when live data already arrived
                if (publicRecap != null && publicRecap.total > 0) {
                    Surface(
                        color = Color.White.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CoverStat("Rekanan", publicRecap.total.toString(), AccentCyan)
                            CoverStat("Aktif", publicRecap.aktif.toString(), AccentEmerald)
                            CoverStat("Rata-rata", "${publicRecap.rata}%", AccentAmber)
                        }
                    }
                }

                Button(
                    onClick = onEnter,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CobaltPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("cover_enter_button")
                ) {
                    Text(
                        text = if (isLoggedIn) "Masuk ke Dashboard" else "Masuk ke Portal Rekanan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(10.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = "Akses aman khusus rekanan terdaftar menggunakan email & token 6 digit",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFB3C7E8),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun CoverFeatureChip(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = NavyMidnight.copy(alpha = 0.58f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ColoredIconBadge(
                icon = icon,
                tint = tint,
                size = 34.dp,
                iconSize = 18.dp,
                cornerRadius = 10.dp,
                containerAlpha = 0.22f
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFCBD9F2),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CoverStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFD6E4FA)
        )
    }
}
