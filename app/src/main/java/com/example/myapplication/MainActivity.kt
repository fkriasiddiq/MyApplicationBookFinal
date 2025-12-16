package com.example.myapplication

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.myapplication.data.datasource.initializeSupabase
import com.example.myapplication.data.datasource.supabase
import com.example.myapplication.data.repository.SignInRepository
import com.example.myapplication.data.model.Announcement
import com.example.myapplication.data.model.QuickAction
import com.example.myapplication.presentation.addbook.AddBookScreen
import com.example.myapplication.presentation.bottomnav.BottomNavItem
import com.example.myapplication.presentation.emailverification.EmailVerificationScreen
import com.example.myapplication.presentation.home.HomeScreen
import com.example.myapplication.presentation.createannouncement.CreateAnnouncementScreen
import com.example.myapplication.presentation.createdamagereport.CreateDamageReportScreen
import com.example.myapplication.presentation.damagereport.DamageReportScreen
import com.example.myapplication.presentation.detailbook.DetailBookScreen
import com.example.myapplication.presentation.detaildamagereport.DetailDamageReportScreen
import com.example.myapplication.presentation.editaccount.EditAccountScreen
import com.example.myapplication.presentation.editbook.EditBookScreen
import com.example.myapplication.presentation.manageannouncement.ManageAnnouncementScreen
import com.example.myapplication.presentation.managebook.ManageBookScreen
import com.example.myapplication.presentation.managecategory.ManageCategoryScreen
import com.example.myapplication.presentation.profile.ProfileScreen
import com.example.myapplication.presentation.search.SearchScreen
import com.example.myapplication.presentation.signin.SignInScreen
import com.example.myapplication.presentation.signup.SignUpScreen
import com.example.myapplication.presentation.success.SuccessScreen
import com.example.myapplication.ui.theme.MyApplicationTheme

enum class Screen {
    SIGN_IN,
    SIGN_UP,
    EMAIL_VERIFICATION,
    SUCCESS,
    HOME,
    ADD_BOOK,
    SEARCH,
    MANAGE_BOOK,
    EDIT_BOOK,
    MANAGE_CATEGORY,
    MANAGE_ANNOUNCEMENT,
    CREATE_ANNOUNCEMENT,
    PROFILE,
    EDIT_ACCOUNT,
    DAMAGE_REPORT,
    CREATE_DAMAGE_REPORT,
    DETAIL_BOOK,
    DETAIL_DAMAGE_REPORT
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize Supabase dengan context untuk session persistence
        if (!com.example.myapplication.data.datasource.isSupabaseInitialized()) {
            com.example.myapplication.data.datasource.initializeSupabase(this)
        }
        
        handleDeepLink(intent)
        setContent {
            MyApplicationTheme {
                val signInRepository = remember { SignInRepository() }
                var currentScreen by remember { mutableStateOf<Screen?>(null) }
                var userEmail by remember { mutableStateOf("") }
                var selectedBookId by remember { mutableStateOf<Int?>(null) }
                var selectedAnnouncementId by remember { mutableStateOf<Int?>(null) }
                var selectedDamageReportId by remember { mutableStateOf<Int?>(null) }

                LaunchedEffect(Unit) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        val isSignedIn = signInRepository.isSignedIn()
                        currentScreen = if (isSignedIn) Screen.HOME else Screen.SIGN_IN
                    }
                }

                if (currentScreen == null) {
                    return@MyApplicationTheme
                }

                when (currentScreen!!) {
                    Screen.SIGN_IN -> {
                        SignInScreen(
                            onBackClick = { finish() },
                            onSignInSuccess = {
                                currentScreen = Screen.HOME
                            },
                            onForgotPasswordClick = {},
                            onSignUpClick = {
                                currentScreen = Screen.SIGN_UP
                            }
                        )
                    }
                    Screen.SIGN_UP -> {
                        SignUpScreen(
                            onBackClick = {
                                currentScreen = Screen.SIGN_IN
                            },
                            onSignUpSuccess = { email ->
                                currentScreen = Screen.SUCCESS
                            },
                            onSignInClick = {
                                currentScreen = Screen.SIGN_IN
                            },
                            onTermsClick = {}
                        )
                    }
                    Screen.EMAIL_VERIFICATION -> {
                        val emailVerificationViewModel = androidx.lifecycle.viewmodel.compose.viewModel<com.example.myapplication.presentation.emailverification.EmailVerificationViewModel>()
                        LaunchedEffect(userEmail) {
                            if (userEmail.isNotBlank()) {
                                emailVerificationViewModel.setEmail(userEmail)
                            }
                        }
                        EmailVerificationScreen(
                            onBackClick = {
                                currentScreen = Screen.SIGN_UP
                            },
                            onContinueClick = {
                                currentScreen = Screen.SIGN_IN
                            },
                            viewModel = emailVerificationViewModel
                        )
                    }
                    Screen.SUCCESS -> {
                        SuccessScreen(
                            onContinueClick = {
                                currentScreen = Screen.SIGN_IN
                            }
                        )
                    }
                    Screen.HOME -> {
                        var refreshHomeTrigger by remember { mutableStateOf(0) }
                        HomeScreen(
                            onProfileClick = {
                                currentScreen = Screen.PROFILE
                            },
                            onQuickActionClick = { action ->
                                when (action.id) {
                                    "1" -> currentScreen = Screen.ADD_BOOK
                                    "2" -> currentScreen = Screen.MANAGE_BOOK
                                    "3" -> currentScreen = Screen.MANAGE_CATEGORY
                                    "4" -> currentScreen = Screen.DAMAGE_REPORT
                                    "5" -> currentScreen = Screen.MANAGE_ANNOUNCEMENT
                                    else -> android.util.Log.d("MainActivity", "Quick action clicked: ${action.title}")
                                }
                            },
                            onAnnouncementClick = { announcement ->
                                android.util.Log.d("MainActivity", "Announcement clicked: ${announcement.title}")
                            },
                            onBottomNavClick = { item ->
                                when (item) {
                                    BottomNavItem.HOME -> currentScreen = Screen.HOME
                                    BottomNavItem.ADD -> currentScreen = Screen.ADD_BOOK
                                    BottomNavItem.SEARCH -> currentScreen = Screen.SEARCH
                                    BottomNavItem.PROFILE -> currentScreen = Screen.PROFILE
                                    BottomNavItem.ALERT -> currentScreen = Screen.DAMAGE_REPORT
                                    else -> android.util.Log.d("MainActivity", "Bottom nav clicked: $item")
                                }
                            }
                        )
                    }
                    Screen.ADD_BOOK -> {
                        var refreshTrigger by remember { mutableStateOf(0) }
                        AddBookScreen(
                            onBackClick = {
                                refreshTrigger++
                                currentScreen = Screen.HOME
                            },
                            onAddSuccess = {
                                refreshTrigger++
                                currentScreen = Screen.HOME
                            },
                            onBottomNavClick = { item ->
                                when (item) {
                                    BottomNavItem.HOME -> currentScreen = Screen.HOME
                                    BottomNavItem.ADD -> currentScreen = Screen.ADD_BOOK
                                    BottomNavItem.SEARCH -> currentScreen = Screen.SEARCH
                                    BottomNavItem.PROFILE -> currentScreen = Screen.PROFILE
                                    BottomNavItem.ALERT -> currentScreen = Screen.DAMAGE_REPORT
                                    else -> android.util.Log.d("MainActivity", "Bottom nav clicked: $item")
                                }
                            }
                        )
                    }
                    Screen.SEARCH -> {
                        SearchScreen(
                            onBackClick = {
                                currentScreen = Screen.HOME
                            },
                            onBookClick = { book ->
                                selectedBookId = book.id
                                currentScreen = Screen.DETAIL_BOOK
                            },
                            onBottomNavClick = { item ->
                                when (item) {
                                    BottomNavItem.HOME -> currentScreen = Screen.HOME
                                    BottomNavItem.ADD -> currentScreen = Screen.ADD_BOOK
                                    BottomNavItem.SEARCH -> currentScreen = Screen.SEARCH
                                    BottomNavItem.PROFILE -> currentScreen = Screen.PROFILE
                                    BottomNavItem.ALERT -> currentScreen = Screen.DAMAGE_REPORT
                                    else -> android.util.Log.d("MainActivity", "Bottom nav clicked: $item")
                                }
                            }
                        )
                    }
                    Screen.MANAGE_BOOK -> {
                        var refreshManageBookTrigger by remember { mutableStateOf(0) }
                        ManageBookScreen(
                            refreshKey = refreshManageBookTrigger,
                            onBackClick = {
                                currentScreen = Screen.HOME
                            },
                            onBookClick = { book ->
                                selectedBookId = book.id
                                currentScreen = Screen.EDIT_BOOK
                            },
                            onBottomNavClick = { item ->
                                when (item) {
                                    BottomNavItem.HOME -> currentScreen = Screen.HOME
                                    BottomNavItem.ADD -> currentScreen = Screen.ADD_BOOK
                                    BottomNavItem.SEARCH -> currentScreen = Screen.SEARCH
                                    BottomNavItem.PROFILE -> currentScreen = Screen.PROFILE
                                    else -> android.util.Log.d("MainActivity", "Bottom nav clicked: $item")
                                }
                            }
                        )
                    }
                    Screen.EDIT_BOOK -> {
                        selectedBookId?.let { bookId ->
                            var refreshManageBookTrigger by remember { mutableStateOf(0) }
                            EditBookScreen(
                                bookId = bookId,
                                onBackClick = {
                                    refreshManageBookTrigger++
                                    currentScreen = Screen.MANAGE_BOOK
                                },
                                onUpdateSuccess = {
                                    refreshManageBookTrigger++
                                    currentScreen = Screen.MANAGE_BOOK
                                },
                                onBottomNavClick = { item ->
                                    when (item) {
                                        BottomNavItem.HOME -> currentScreen = Screen.HOME
                                        BottomNavItem.ADD -> currentScreen = Screen.ADD_BOOK
                                        BottomNavItem.SEARCH -> currentScreen = Screen.SEARCH
                                        BottomNavItem.PROFILE -> currentScreen = Screen.PROFILE
                                        BottomNavItem.ALERT -> currentScreen = Screen.DAMAGE_REPORT
                                        else -> android.util.Log.d("MainActivity", "Bottom nav clicked: $item")
                                    }
                                }
                            )
                        }
                    }
                    Screen.DETAIL_BOOK -> {
                        selectedBookId?.let { bookId ->
                            DetailBookScreen(
                                bookId = bookId,
                                onBackClick = {
                                    currentScreen = Screen.SEARCH
                                },
                                onBottomNavClick = { item ->
                                    when (item) {
                                        BottomNavItem.HOME -> currentScreen = Screen.HOME
                                        BottomNavItem.ADD -> currentScreen = Screen.ADD_BOOK
                                        BottomNavItem.SEARCH -> currentScreen = Screen.SEARCH
                                        BottomNavItem.PROFILE -> currentScreen = Screen.PROFILE
                                        BottomNavItem.ALERT -> currentScreen = Screen.DAMAGE_REPORT
                                        else -> android.util.Log.d("MainActivity", "Bottom nav clicked: $item")
                                    }
                                }
                            )
                        }
                    }
                    Screen.DETAIL_BOOK -> {
                        selectedBookId?.let { bookId ->
                            DetailBookScreen(
                                bookId = bookId,
                                onBackClick = {
                                    currentScreen = Screen.SEARCH
                                },
                                onBottomNavClick = { item ->
                                    when (item) {
                                        BottomNavItem.HOME -> currentScreen = Screen.HOME
                                        BottomNavItem.ADD -> currentScreen = Screen.ADD_BOOK
                                        BottomNavItem.SEARCH -> currentScreen = Screen.SEARCH
                                        BottomNavItem.PROFILE -> currentScreen = Screen.PROFILE
                                        BottomNavItem.ALERT -> currentScreen = Screen.DAMAGE_REPORT
                                        else -> android.util.Log.d("MainActivity", "Bottom nav clicked: $item")
                                    }
                                }
                            )
                        }
                    }
                    Screen.MANAGE_CATEGORY -> {
                        ManageCategoryScreen(
                            onBackClick = {
                                currentScreen = Screen.HOME
                            },
                            onBottomNavClick = { item ->
                                when (item) {
                                    BottomNavItem.HOME -> currentScreen = Screen.HOME
                                    BottomNavItem.ADD -> currentScreen = Screen.ADD_BOOK
                                    BottomNavItem.SEARCH -> currentScreen = Screen.SEARCH
                                    BottomNavItem.PROFILE -> currentScreen = Screen.PROFILE
                                    BottomNavItem.ALERT -> currentScreen = Screen.DAMAGE_REPORT
                                    else -> android.util.Log.d("MainActivity", "Bottom nav clicked: $item")
                                }
                            }
                        )
                    }
                    Screen.MANAGE_ANNOUNCEMENT -> {
                        var refreshAnnouncementTrigger by remember { mutableStateOf(0) }
                        ManageAnnouncementScreen(
                            refreshKey = refreshAnnouncementTrigger,
                            onBackClick = {
                                currentScreen = Screen.HOME
                            },
                            onAddClick = {
                                selectedAnnouncementId = null
                                currentScreen = Screen.CREATE_ANNOUNCEMENT
                            },
                            onEditClick = { announcement ->
                                selectedAnnouncementId = announcement.id
                                currentScreen = Screen.CREATE_ANNOUNCEMENT
                            },
                            onBottomNavClick = { item ->
                                when (item) {
                                    BottomNavItem.HOME -> currentScreen = Screen.HOME
                                    BottomNavItem.ADD -> currentScreen = Screen.ADD_BOOK
                                    BottomNavItem.SEARCH -> currentScreen = Screen.SEARCH
                                    BottomNavItem.PROFILE -> currentScreen = Screen.PROFILE
                                    BottomNavItem.ALERT -> currentScreen = Screen.DAMAGE_REPORT
                                    else -> android.util.Log.d("MainActivity", "Bottom nav clicked: $item")
                                }
                            }
                        )
                    }
                    Screen.CREATE_ANNOUNCEMENT -> {
                        var refreshAnnouncementTrigger by remember { mutableStateOf(0) }
                        CreateAnnouncementScreen(
                            announcementId = selectedAnnouncementId,
                            onBackClick = {
                                refreshAnnouncementTrigger++
                                currentScreen = Screen.MANAGE_ANNOUNCEMENT
                            },
                            onSaveSuccess = {
                                refreshAnnouncementTrigger++
                                currentScreen = Screen.MANAGE_ANNOUNCEMENT
                            },
                            onBottomNavClick = { item ->
                                when (item) {
                                    BottomNavItem.HOME -> currentScreen = Screen.HOME
                                    BottomNavItem.ADD -> currentScreen = Screen.ADD_BOOK
                                    BottomNavItem.SEARCH -> currentScreen = Screen.SEARCH
                                    BottomNavItem.PROFILE -> currentScreen = Screen.PROFILE
                                    BottomNavItem.ALERT -> currentScreen = Screen.DAMAGE_REPORT
                                    else -> android.util.Log.d("MainActivity", "Bottom nav clicked: $item")
                                }
                            }
                        )
                    }
                    Screen.PROFILE -> {
                        var refreshProfileTrigger by remember { mutableStateOf(0) }
                        ProfileScreen(
                            refreshKey = refreshProfileTrigger,
                            onBackClick = {},
                            onEditAccountClick = {
                                currentScreen = Screen.EDIT_ACCOUNT
                            },
                            onLogoutSuccess = {
                                currentScreen = Screen.SIGN_IN
                            },
                            onProfileUpdated = {
                                refreshProfileTrigger++
                            },
                            onBottomNavClick = { item ->
                                when (item) {
                                    BottomNavItem.HOME -> currentScreen = Screen.HOME
                                    BottomNavItem.ADD -> currentScreen = Screen.ADD_BOOK
                                    BottomNavItem.SEARCH -> currentScreen = Screen.SEARCH
                                    BottomNavItem.PROFILE -> currentScreen = Screen.PROFILE
                                    BottomNavItem.ALERT -> currentScreen = Screen.DAMAGE_REPORT
                                    else -> android.util.Log.d("MainActivity", "Bottom nav clicked: $item")
                                }
                            }
                        )
                    }
                    Screen.DAMAGE_REPORT -> {
                        var refreshDamageReportTrigger by remember { mutableStateOf(0) }
                        DamageReportScreen(
                            refreshKey = refreshDamageReportTrigger,
                            onBackClick = {
                                currentScreen = Screen.HOME
                            },
                            onAddClick = {
                                currentScreen = Screen.CREATE_DAMAGE_REPORT
                            },
                            onReportClick = { report ->
                                selectedDamageReportId = report.id
                                currentScreen = Screen.DETAIL_DAMAGE_REPORT
                            },
                            onBottomNavClick = { item ->
                                when (item) {
                                    BottomNavItem.HOME -> currentScreen = Screen.HOME
                                    BottomNavItem.ADD -> currentScreen = Screen.ADD_BOOK
                                    BottomNavItem.SEARCH -> currentScreen = Screen.SEARCH
                                    BottomNavItem.PROFILE -> currentScreen = Screen.PROFILE
                                    BottomNavItem.ALERT -> currentScreen = Screen.DAMAGE_REPORT
                                    else -> android.util.Log.d("MainActivity", "Bottom nav clicked: $item")
                                }
                            }
                        )
                    }
                    Screen.DETAIL_DAMAGE_REPORT -> {
                        selectedDamageReportId?.let { reportId ->
                            DetailDamageReportScreen(
                                reportId = reportId,
                                onBackClick = {
                                    currentScreen = Screen.DAMAGE_REPORT
                                },
                                onBottomNavClick = { item ->
                                    when (item) {
                                        BottomNavItem.HOME -> currentScreen = Screen.HOME
                                        BottomNavItem.ADD -> currentScreen = Screen.ADD_BOOK
                                        BottomNavItem.SEARCH -> currentScreen = Screen.SEARCH
                                        BottomNavItem.PROFILE -> currentScreen = Screen.PROFILE
                                        BottomNavItem.ALERT -> currentScreen = Screen.DAMAGE_REPORT
                                        else -> android.util.Log.d("MainActivity", "Bottom nav clicked: $item")
                                    }
                                }
                            )
                        }
                    }
                    Screen.CREATE_DAMAGE_REPORT -> {
                        var refreshDamageReportTrigger by remember { mutableStateOf(0) }
                        CreateDamageReportScreen(
                            onBackClick = {
                                refreshDamageReportTrigger++
                                currentScreen = Screen.DAMAGE_REPORT
                            },
                            onSubmitSuccess = {
                                refreshDamageReportTrigger++
                                currentScreen = Screen.DAMAGE_REPORT
                            },
                            onBottomNavClick = { item ->
                                when (item) {
                                    BottomNavItem.HOME -> currentScreen = Screen.HOME
                                    BottomNavItem.ADD -> currentScreen = Screen.ADD_BOOK
                                    BottomNavItem.SEARCH -> currentScreen = Screen.SEARCH
                                    BottomNavItem.PROFILE -> currentScreen = Screen.PROFILE
                                    BottomNavItem.ALERT -> currentScreen = Screen.DAMAGE_REPORT
                                    else -> android.util.Log.d("MainActivity", "Bottom nav clicked: $item")
                                }
                            }
                        )
                    }
                    Screen.EDIT_ACCOUNT -> {
                        var refreshProfileTrigger by remember { mutableStateOf(0) }
                        EditAccountScreen(
                            onBackClick = {
                                currentScreen = Screen.PROFILE
                            },
                            onUpdateSuccess = {
                                refreshProfileTrigger++
                                currentScreen = Screen.PROFILE
                            },
                            onBottomNavClick = { item ->
                                when (item) {
                                    BottomNavItem.HOME -> currentScreen = Screen.HOME
                                    BottomNavItem.ADD -> currentScreen = Screen.ADD_BOOK
                                    BottomNavItem.SEARCH -> currentScreen = Screen.SEARCH
                                    BottomNavItem.PROFILE -> currentScreen = Screen.PROFILE
                                    else -> android.util.Log.d("MainActivity", "Bottom nav clicked: $item")
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent?.let { handleDeepLink(it) }
    }

    private fun handleDeepLink(intent: Intent) {
        val data: Uri? = intent.data
        if (data != null) {
            val accessToken = data.fragment?.substringAfter("access_token=")?.substringBefore("&")
            if (accessToken != null) {
                android.util.Log.d("MainActivity", "Access token received from deep link - email is verified!")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SignInPreview() {
    MyApplicationTheme {
        SignInScreen()
    }
}