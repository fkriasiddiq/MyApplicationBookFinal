package com.example.myapplication.presentation.home

import androidx.compose.material.icons.rounded.Person
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.model.AnnouncementData
import com.example.myapplication.data.model.QuickAction
import com.example.myapplication.presentation.bottomnav.BottomNavItem
import com.example.myapplication.presentation.bottomnav.BottomNavigationBar
import com.example.myapplication.ui.theme.GreyText
import com.example.myapplication.ui.theme.PrimaryBlue
import com.example.myapplication.ui.components.AnnouncementCardSkeleton
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun HomeScreen(
    onProfileClick: () -> Unit = {},
    onQuickActionClick: (QuickAction) -> Unit = {},
    onAnnouncementClick: (AnnouncementData) -> Unit = {},
    onBottomNavClick: (BottomNavItem) -> Unit = {},
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadAnnouncements()
    }

    val quickActions = listOf(
        QuickAction(
            id = "1",
            title = "Tambah Buku",
            description = "Tambahkan buku baru ke database Perpustakaan",
            iconRes = 0
        ),
        QuickAction(
            id = "2",
            title = "Kelola Detail Buku",
            description = "Atur dan perbarui informasi lengkap setiap buku",
            iconRes = 0
        ),
        QuickAction(
            id = "3",
            title = "Kelola Kategori Buku",
            description = "Tambahkan atau ubah kategori koleksi buku perpustakaan",
            iconRes = 0
        ),
        QuickAction(
            id = "4",
            title = "Kelola Kerusakan Buku",
            description = "Tambahkan, ubah, atau kelola data kerusakan buku",
            iconRes = 0
        ),
        QuickAction(
            id = "5",
            title = "Kelola Pengumuman",
            description = "Kelola konten pengumuman penting dan jadwalkan tanggal penerbitan yang efektif",
            iconRes = 0
        )
    )

    // LAYOUT UTAMA
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White) // Background layar putih bersih
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 100.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                HeaderSection(
                    username = uiState.username,
                    onProfileClick = onProfileClick
                )
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                // BANNER SECTION ANDA (TETAP DIPERTAHANKAN)
                BannerSection()
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                SectionHeader(
                    title = "Pengumuman Perpustakaan",
                    subtitle = "Kelola konten pengumuman penting"
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (uiState.isLoading) {
                items(2) {
                    AnnouncementCardSkeleton()
                    Spacer(modifier = Modifier.height(12.dp))
                }
            } else if (uiState.announcements.isEmpty()) {
                item {
                    Text(
                        text = "Belum ada pengumuman",
                        color = GreyText,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
            } else {
                items(uiState.announcements) { announcement ->
                    AnnouncementCard(
                        announcement = announcement,
                        onClick = { onAnnouncementClick(announcement) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                SectionHeader(
                    title = "Quick Action",
                    subtitle = "Akses cepat untuk mengelola fitur utama perpustakaan",
                    onMenuClick = {}
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }

            items(quickActions) { action ->
                // MENGGUNAKAN DESAIN KARTU QUICK ACTION YANG DISESUAIKAN
                QuickActionCard(
                    action = action,
                    onClick = { onQuickActionClick(action) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        BottomNavigationBar(
            currentRoute = BottomNavItem.HOME,
            onItemClick = onBottomNavClick,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun HeaderSection(
    username: String,
    onProfileClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Selamat datang,",
                fontSize = 14.sp,
                color = GreyText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = username,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64B5F6)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "👋",
                    fontSize = 24.sp
                )
            }
        }

        // --- BAGIAN PROFILE PICTURE YANG DIPERBAIKI ---
        Box(
            modifier = Modifier
                .size(48.dp)
                // 1. Clip ke bentuk lingkaran
                .clip(CircleShape)
                // 2. Beri warna background (Biru Muda biar elegan)
                .background(Color(0xFFE3F2FD)) 
                .clickable(onClick = onProfileClick),
            contentAlignment = Alignment.Center
        ) {
            // 3. Gunakan ICON VEKTOR bawaan Android (Pasti tajam)
            Icon(
                imageVector = Icons.Rounded.Person, 
                contentDescription = "Profile",
                // Warna Icon (Biru Tua/Primary agar kontras dengan background)
                tint = PrimaryBlue, 
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

// --- BANNER SECTION ANDA (TIDAK DIUBAH) ---
@Composable
fun BannerSection() {
    val listState = rememberLazyListState()
    val currentPage by remember {
        derivedStateOf {
            if (listState.layoutInfo.visibleItemsInfo.isEmpty()) {
                0
            } else {
                listState.layoutInfo.visibleItemsInfo.first().index
            }
        }
    }

    Column {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE8F4F8)
            )
        ) {
            LazyRow(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                items(3) { index ->
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillParentMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = com.example.myapplication.R.drawable.image_container),
                            contentDescription = "Banner ${index + 1}",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .size(if (currentPage == index) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (currentPage == index) Color.Black else GreyText
                        )
                )
                if (index < 2) {
                    Spacer(modifier = Modifier.width(6.dp))
                }
            }
        }
    }
}
// ------------------------------------------

@Composable
fun SectionHeader(
    title: String,
    subtitle: String,
    onMenuClick: (() -> Unit)? = null
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = GreyText
                )
            }
            onMenuClick?.let {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menu",
                    tint = GreyText,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable(onClick = it)
                )
            }
        }
    }
}

// --- DESAIN KARTU PENGUMUMAN BARU (SESUAI GAMBAR) ---
@Composable
fun AnnouncementCard(
    announcement: AnnouncementData,
    onClick: () -> Unit
) {
    val backgroundColor = when (announcement.id?.rem(2)) {
        0 -> 0xFFDCFCE7
        else -> 0xFFFFF9C4
    }
    
    val iconColor = when (announcement.id?.rem(2)) {
        0 -> Color(0xFF2E7D32)
        else -> Color(0xFFF57F17)
    }
    
    val formattedDate = formatDate(announcement.publicationDate)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp), // Sudut lebih bulat
        colors = CardDefaults.cardColors(
            containerColor = Color.White // KARTU BERWARNA PUTIH
        ),
        // Tambahkan border tipis agar terlihat rapi
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp) // Flat design
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                // BOX ICON BERWARNA
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(backgroundColor)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (announcement.id?.rem(2) == 0) Icons.Default.CheckCircle else Icons.Default.Book,
                        contentDescription = "Icon",
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = announcement.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1565C0) // Judul Biru Tua
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = announcement.description,
                        fontSize = 12.sp,
                        color = GreyText,
                        lineHeight = 18.sp,
                        maxLines = 2 // Batasi deskripsi agar rapi
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // FOOTER: Tanggal dan Badge Status di Kanan Bawah
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End, // Rata Kanan
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = "Date",
                    tint = GreyText,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = formattedDate,
                    fontSize = 12.sp,
                    color = GreyText
                )
                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .background(
                            Color(0xFFDCFCE7),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Aktif",
                        fontSize = 11.sp,
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// --- DESAIN KARTU QUICK ACTION BARU (SESUAI GAMBAR) ---
@Composable
fun QuickActionCard(
    action: QuickAction,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp), // Sudut lebih bulat
        colors = CardDefaults.cardColors(
            containerColor = Color.White // Kartu Putih
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Box Icon Biru Muda Konsisten
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE3F2FD)), // Biru muda
                contentAlignment = Alignment.Center
            ) {
                val icon = when (action.id) {
                    "1" -> Icons.Default.Book
                    "2" -> Icons.Default.Settings
                    "3" -> Icons.Default.Category
                    "4" -> Icons.Default.Refresh
                    "5" -> Icons.Default.Notifications
                    else -> Icons.Default.Book
                }
                Icon(
                    imageVector = icon,
                    contentDescription = action.title,
                    tint = PrimaryBlue, // Icon Biru
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = action.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0D47A1) // Judul Biru Tua
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = action.description,
                    fontSize = 11.sp, // Ukuran deskripsi lebih kecil
                    color = GreyText,
                    maxLines = 1 // Satu baris saja
                )
            }

            // Icon Panah Biru
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "Navigate",
                tint = PrimaryBlue,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

fun formatDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("d MMM yyyy", Locale("id", "ID"))
        val date = inputFormat.parse(dateString)
        date?.let { outputFormat.format(it) } ?: dateString
    } catch (e: Exception) {
        dateString
    }
}