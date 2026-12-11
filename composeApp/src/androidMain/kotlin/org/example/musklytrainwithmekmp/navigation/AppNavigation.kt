package org.example.musklytrainwithmekmp.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.example.musklytrainwithmekmp.AppStage
import org.example.musklytrainwithmekmp.AppViewModel
import org.example.musklytrainwithmekmp.GoalsViewModel
import org.example.musklytrainwithmekmp.HomeViewModel
import org.example.musklytrainwithmekmp.OnboardingViewModel
import org.example.musklytrainwithmekmp.RoutineSelectionViewModel
import org.example.musklytrainwithmekmp.ShopViewModel
import org.example.musklytrainwithmekmp.TipsViewModel
import org.example.musklytrainwithmekmp.TrainViewModel
import org.example.musklytrainwithmekmp.UserDataRepository
import org.example.musklytrainwithmekmp.screens.GoalsScreen
import org.example.musklytrainwithmekmp.screens.OnboardingScreen
import org.example.musklytrainwithmekmp.screens.RoutineSelectionScreen
import org.example.musklytrainwithmekmp.screens.TipsScreen
import org.example.musklytrainwithmekmp.screens.Home_Screen
import org.example.musklytrainwithmekmp.screens.Shop_Screen
import org.example.musklytrainwithmekmp.screens.TrainScreen

@Composable
fun AppNavigation() {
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
            AppStage.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                androidx.compose.material3.Text("Loading your profile…")
            }
            AppStage.Onboarding -> OnboardingScreen(onboardingViewModel, appViewModel::onboardingCompleted)
            AppStage.RoutineSelection -> routineSelectionViewModel?.let { selectionViewModel ->
                RoutineSelectionScreen(selectionViewModel, appViewModel::routineSelected)
            }
            AppStage.Main -> Unit
        }
        return
    }

    val stateHolder = rememberSaveableStateHolder()
    val trainViewModel = remember(repository) { TrainViewModel(repository) }
    val homeViewModel = remember(repository) { HomeViewModel(repository) }
    val tipsViewModel = remember { TipsViewModel() }
    val goalsViewModel = remember { GoalsViewModel() }
    val shopViewModel = remember(repository) { ShopViewModel(repository) }
    var selectedTab by rememberSaveable { mutableStateOf(NavRoutes.Home) }

    androidx.compose.foundation.layout.Column(Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            stateHolder.SaveableStateProvider(selectedTab.name) {
                when (selectedTab) {
                    NavRoutes.Home -> Home_Screen(homeViewModel)
                    NavRoutes.Train -> TrainScreen(trainViewModel)
                    NavRoutes.Tips -> TipsScreen(tipsViewModel)
                    NavRoutes.Goals -> GoalsScreen(goalsViewModel, shopViewModel::addCoins)
                    NavRoutes.Shop -> Shop_Screen(shopViewModel)
                }
            }
        }

        BottomNavigationBar(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it },
        )
    }
}
