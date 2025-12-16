package com.example.myapplication.presentation.createannouncement

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.model.AnnouncementData
import com.example.myapplication.presentation.bottomnav.BottomNavItem
import com.example.myapplication.presentation.bottomnav.BottomNavigationBar
import com.example.myapplication.ui.theme.GreyText
import com.example.myapplication.ui.theme.LightGrey
import com.example.myapplication.ui.theme.PrimaryBlue
import android.app.DatePickerDialog
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun CreateAnnouncementScreen(
    announcementId: Int? = null,
    onBackClick: () -> Unit = {},
    onSaveSuccess: () -> Unit = {},
    onBottomNavClick: (BottomNavItem) -> Unit = {},
    viewModel: CreateAnnouncementViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current

    androidx.compose.runtime.LaunchedEffect(announcementId) {
        announcementId?.let { viewModel.loadAnnouncement(it) }
    }

    val calendar = remember { Calendar.getInstance() }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    
    // Update calendar dengan tanggal yang sudah ada
    androidx.compose.runtime.LaunchedEffect(uiState.publicationDate) {
        if (uiState.publicationDate.isNotEmpty()) {
            try {
                val parsedDate = dateFormat.parse(uiState.publicationDate)
                parsedDate?.let {
                    calendar.time = it
                }
            } catch (e: Exception) {
                android.util.Log.e("CreateAnnouncementScreen", "Error parsing date: ${e.message}")
            }
        }
    }
    
    val datePickerDialog = remember(uiState.publicationDate) {
        // Update calendar sebelum membuat dialog
        val dialogCalendar = Calendar.getInstance()
        if (uiState.publicationDate.isNotEmpty()) {
            try {
                val parsedDate = dateFormat.parse(uiState.publicationDate)
                parsedDate?.let {
                    dialogCalendar.time = it
                }
            } catch (e: Exception) {
                android.util.Log.e("CreateAnnouncementScreen", "Error parsing date in remember: ${e.message}")
            }
        }
        
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                dialogCalendar.set(year, month, dayOfMonth)
                val selectedDate = dateFormat.format(dialogCalendar.time)
                android.util.Log.d("CreateAnnouncementScreen", "Date selected: $selectedDate")
                viewModel.updatePublicationDate(selectedDate)
            },
            dialogCalendar.get(Calendar.YEAR),
            dialogCalendar.get(Calendar.MONTH),
            dialogCalendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val file = File(context.cacheDir, "attachment_${System.currentTimeMillis()}.pdf")
            context.contentResolver.openInputStream(it)?.use { inputStream ->
                file.outputStream().use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            viewModel.setAttachmentFile(file)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.Black
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = if (announcementId == null) "Buat Pengumuman" else "Edit Pengumuman",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More",
                        tint = Color.Black
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Judul Pengumuman",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )

                OutlinedTextField(
                    value = uiState.title,
                    onValueChange = viewModel::updateTitle,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Masukkan judul pengumuman...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = LightGrey,
                        unfocusedContainerColor = LightGrey,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Text(
                    text = "Deskripsi Pengumuman",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )

                OutlinedTextField(
                    value = uiState.description,
                    onValueChange = viewModel::updateDescription,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    placeholder = { Text("Tulis deskripsi pengumuman di sini...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = LightGrey,
                        unfocusedContainerColor = LightGrey,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    ),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 10
                )

                Text(
                    text = "${uiState.description.length}/500 karakter",
                    fontSize = 12.sp,
                    color = GreyText,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )

                Text(
                    text = "Lampiran File (Opsional)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )

                if (uiState.attachmentFile == null && uiState.attachmentUrl == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(2.dp, Color(0xFFE0E0E0), RoundedCornerShape(12.dp))
                            .clickable { filePickerLauncher.launch("*/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Upload,
                                contentDescription = "Upload",
                                tint = PrimaryBlue,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Upload File",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = PrimaryBlue
                            )
                            Text(
                                text = "PDF, DOC, JPG, PNG (Max 5MB)",
                                fontSize = 12.sp,
                                color = GreyText
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(onClick = { filePickerLauncher.launch("*/*") }) {
                                Text("Pilih File", color = PrimaryBlue)
                            }
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFF5F5F5)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AttachFile,
                                contentDescription = "File",
                                tint = Color.Red,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = uiState.attachmentFile?.name ?: "File",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black
                                )
                                Text(
                                    text = "${(uiState.attachmentFile?.length() ?: 0) / 1024 / 1024} MB",
                                    fontSize = 12.sp,
                                    color = GreyText
                                )
                            }
                            IconButton(onClick = { viewModel.removeAttachment() }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove",
                                    tint = Color.Red
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Pengaturan Publikasi",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notification",
                            tint = PrimaryBlue,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kirim Notifikasi",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Black
                            )
                            Text(
                                text = "Notifikasi ke semua pengguna",
                                fontSize = 12.sp,
                                color = GreyText
                            )
                        }
                        Switch(
                            checked = uiState.sendNotification,
                            onCheckedChange = viewModel::updateSendNotification,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = PrimaryBlue
                            )
                        )
                    }
                }

                Text(
                    text = "Jadwal Publikasi",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = !uiState.isScheduled,
                        onClick = { viewModel.updateIsScheduled(false) }
                    )
                    Text(
                        text = "Posting sekarang",
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = uiState.isScheduled,
                        onClick = { viewModel.updateIsScheduled(true) }
                    )
                    Text(
                        text = "Jadwalkan posting",
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                }

                if (uiState.isScheduled) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tanggal Publikasi",
                        fontSize = 12.sp,
                        color = GreyText
                    )
                    OutlinedTextField(
                        value = if (uiState.publicationDate.isNotEmpty()) {
                            try {
                                val date = dateFormat.parse(uiState.publicationDate)
                                SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(date ?: Calendar.getInstance().time)
                            } catch (e: Exception) {
                                uiState.publicationDate
                            }
                        } else {
                            ""
                        },
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { 
                                android.util.Log.d("CreateAnnouncementScreen", "Date picker field clicked")
                                datePickerDialog.show()
                            },
                        placeholder = { Text("Pilih tanggal") },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Calendar",
                                tint = GreyText
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = LightGrey,
                            unfocusedContainerColor = LightGrey,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Preview Pengumuman",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF5F5F5)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = uiState.title.ifEmpty { "Judul Pengumuman" },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.description.ifEmpty { "Deskripsi pengumuman..." },
                            fontSize = 14.sp,
                            color = Color.Black,
                            maxLines = 3,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.RemoveRedEye,
                                contentDescription = "Views",
                                tint = GreyText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "0 views",
                                fontSize = 12.sp,
                                color = GreyText
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Icon(
                                imageVector = Icons.Default.AttachFile,
                                contentDescription = "Attachments",
                                tint = GreyText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${if (uiState.attachmentFile != null || uiState.attachmentUrl != null) 1 else 0} file",
                                fontSize = 12.sp,
                                color = GreyText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { viewModel.saveDraft(onSaveSuccess) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE0E0E0)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Simpan Draft",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black
                        )
                    }

                    Button(
                        onClick = { viewModel.postAnnouncement(announcementId, onSaveSuccess) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryBlue
                        ),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !uiState.isLoading && !uiState.isUploading
                    ) {
                        if (uiState.isLoading || uiState.isUploading) {
                            Text(
                                text = if (uiState.isUploading) "Mengupload..." else "Loading...",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Posting",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = "Post",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                uiState.errorMessage?.let { error ->
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = error,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        BottomNavigationBar(
            currentRoute = BottomNavItem.HOME,
            onItemClick = onBottomNavClick,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

}

