package org.example.musklytrainwithmekmp

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.example.musklytrainwithmekmp.screens.GoalsScreen
import org.example.musklytrainwithmekmp.screens.Home_Screen
import org.example.musklytrainwithmekmp.screens.OnboardingScreen
import org.example.musklytrainwithmekmp.screens.RoutineSelectionScreen
import org.example.musklytrainwithmekmp.screens.Shop_Screen
import org.example.musklytrainwithmekmp.screens.TipsScreen
import org.example.musklytrainwithmekmp.screens.TrainScreen
import org.example.musklytrainwithmekmp.theme.Muskly_TrainWithMeThemeDesktop

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Muskly_TrainWithMe_KMP") {
        Muskly_TrainWithMeThemeDesktop {
            AppNavigation()
        }
    }
}

private enum class AppRoute(val label: String) {
    Home("Home"),
    Train("Train"),
    Tips("Tips"),
    Goals("Goals"),
    Shop("Shop"),
}

@Composable
private fun AppNavigation() {
    val repository = remember { UserDataRepository() }
    val appViewModel = remember { AppViewModel(repository) }
    val onboardingViewModel = remember { OnboardingViewModel() }
    val stage by appViewModel.stage.collectAsState()
    val profile by appViewModel.profile.collectAsState()
    val routineSelectionViewModel = remember(profile) {
        profile?.let { RoutineSelectionViewModel(repository, it) }
    }
    LaunchedEffect(Unit) { appViewModel.initialize() }

    if (stage != AppStage.Main) {
        when (stage) {
            AppStage.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading your profile…")
            }
            AppStage.Onboarding -> OnboardingScreen(onboardingViewModel, appViewModel::onboardingCompleted)
            AppStage.RoutineSelection -> routineSelectionViewModel?.let { selectionViewModel ->
                RoutineSelectionScreen(selectionViewModel, appViewModel::routineSelected)
            }
            AppStage.Main -> Unit
        }
        return
    }

    var selectedRoute by rememberSaveable { mutableStateOf(AppRoute.Home) }
    val stateHolder = rememberSaveableStateHolder()
    val trainViewModel = remember(repository) { TrainViewModel(repository) }
    val homeViewModel = remember(repository) { HomeViewModel(repository) }
    val tipsViewModel = remember { TipsViewModel() }
    val goalsViewModel = remember { GoalsViewModel() }
    val shopViewModel = remember(repository) { ShopViewModel(repository) }

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            stateHolder.SaveableStateProvider(selectedRoute.name) {
                when (selectedRoute) {
                    AppRoute.Home -> Home_Screen(homeViewModel)
                    AppRoute.Train -> TrainScreen(viewModel = trainViewModel)
                    AppRoute.Tips -> TipsScreen(viewModel = tipsViewModel)
                    AppRoute.Goals -> GoalsScreen(
                        viewModel = goalsViewModel,
                        onRewardEarned = shopViewModel::addCoins,
                    )
                    AppRoute.Shop -> Shop_Screen(viewModel = shopViewModel)
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppRoute.entries.forEach { route ->
                    val selected = route == selectedRoute
                    val icon = when (route) {
                        AppRoute.Home -> Icons.Default.Home
                        AppRoute.Train -> Icons.Default.Person
                        AppRoute.Tips -> Icons.AutoMirrored.Filled.List
                        AppRoute.Goals -> Icons.Default.Star
                        AppRoute.Shop -> Icons.Default.ShoppingCart
                    }

                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedRoute = route }
                            .padding(horizontal = 14.dp, vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = route.label,
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = route.label,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }
    }
}
