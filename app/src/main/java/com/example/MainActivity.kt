package com.example

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppRootThemePreferences
import com.example.data.GeminiStudioRepository
import com.example.data.StudioCloudRepository
import com.example.data.ThemePreferencesRepository
import com.example.model.AppLanguage
import com.example.security.configureAppCheck
import com.example.security.configureAppCheckAsync
import com.example.security.hasDebugAppCheckIntentExtra
import com.example.ui.AuthScreen
import com.example.ui.StudioViewModel
import com.example.ui.StudioWorkspaceScreen
import com.example.ui.i18n.LocalStudioStrings
import com.example.ui.i18n.studioStringsFor
import com.example.ui.theme.AIStudioTheme
import com.example.ui.theme.StudioMotion
import com.example.ui.theme.ThemeMode
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Run App Check setup off the main thread so the first frame renders instantaneously.
        if (hasDebugAppCheckIntentExtra(intent)) {
            configureAppCheck(this, intent)
        } else {
            val appContext = applicationContext
            val launchIntent = intent
            lifecycleScope.launch {
                configureAppCheckAsync(appContext, launchIntent)
            }
        }

        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING)
        }

        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val themeRepo = remember(context) { ThemePreferencesRepository(context.applicationContext) }
            val rootPrefs by themeRepo.rootThemePreferences.collectAsStateWithLifecycle(initialValue = AppRootThemePreferences())
            val strings = remember(rootPrefs.appLanguage) { studioStringsFor(rootPrefs.appLanguage) }

            CompositionLocalProvider(LocalStudioStrings provides strings) {
                AIStudioTheme(
                    themeMode = rootPrefs.themeMode,
                    dynamicColor = rootPrefs.dynamicColorsEnabled
                ) {
                    AppContent(
                        themeRepo = themeRepo,
                        themeMode = rootPrefs.themeMode,
                        appLanguage = rootPrefs.appLanguage,
                        blurEnabled = rootPrefs.ambientBlurEnabled,
                        onSelectLanguage = { lang ->
                            scope.launch { themeRepo.setAppLanguage(lang) }
                        },
                        onChangeThemeMode = { mode ->
                            scope.launch { themeRepo.setThemeMode(mode) }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AppContent(
    themeRepo: ThemePreferencesRepository,
    themeMode: ThemeMode,
    appLanguage: AppLanguage,
    blurEnabled: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    onChangeThemeMode: (ThemeMode) -> Unit
) {
    val context = LocalContext.current
    val firebaseReady = remember(context) {
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (_: Throwable) {
            false
        }
    }

    if (!firebaseReady) {
        MissingFirebaseConfigScreen()
        return
    }

    val auth = remember { Firebase.auth }
    var currentUser by remember(auth) { mutableStateOf(auth.currentUser) }
    DisposableEffect(auth) {
        val listener = com.google.firebase.auth.FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }
    val user = currentUser

    AnimatedContent(
        targetState = user?.uid,
        transitionSpec = { StudioMotion.screenTransition },
        label = "authToWorkspaceTransition"
    ) { uid ->
        if (uid == null || user == null) {
            AuthScreen(
                appLanguage = appLanguage,
                blurEnabled = blurEnabled,
                onSelectLanguage = onSelectLanguage,
                onAuthSuccess = { currentUser = auth.currentUser }
            )
        } else {
            key(uid) {
                val studioViewModel: StudioViewModel = viewModel(
                    key = uid,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY]) {
                                "APPLICATION_KEY missing from CreationExtras"
                            }
                            val databaseId = app.getString(R.string.firestore_database_id)
                            val firestore = FirebaseFirestore.getInstance(databaseId)
                            StudioViewModel(
                                appContext = app.applicationContext,
                                cloudRepository = StudioCloudRepository(firestore),
                                geminiRepository = GeminiStudioRepository(),
                                prefsRepository = themeRepo,
                                currentUserId = uid
                            )
                        }
                    }
                )
                StudioWorkspaceScreen(
                    viewModel = studioViewModel,
                    currentUser = user,
                    themeMode = themeMode,
                    onChangeThemeMode = onChangeThemeMode
                )
            }
        }
    }
}

@Composable
private fun MissingFirebaseConfigScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_studio_mark),
                            contentDescription = "AI Studio",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column {
                        Text(
                            text = "AI Studio",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Требуется конфигурация Firebase",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "Этот APK был собран без файла app/google-services.json, поэтому сервисы Gemini, Cloud Firestore и Google Sign-In недоступны.\n\nЧтобы собрать рабочий APK на GitHub, добавьте содержимое google-services.json в секрет репозитория GOOGLE_SERVICES_JSON (Settings → Secrets and variables → Actions) и перезапустите сборку.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
    }
}
