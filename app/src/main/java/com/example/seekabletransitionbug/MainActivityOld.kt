package com.example.seekabletransitionbug

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.navigation3.scene.SceneInfo
import androidx.navigationevent.NavigationEventHistory
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.example.seekabletransitionbug.ui.theme.SeekabletransitionbugTheme


sealed interface Route

private data object RouteA : Route

private data object RouteB : Route

class MainActivityOld : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SeekabletransitionbugTheme {
                SharedTransitionLayout {

                    val backStack = remember { mutableStateListOf<Route>(RouteA) }

                    NavDisplay(
                        backStack = backStack,
                        onBack = { backStack.removeLastOrNull() },
                        entryProvider = { key ->
                            when (key) {
                                is RouteA -> NavEntry(key) {
                                    Scaffold(
                                        containerColor = Color.Transparent,
                                        bottomBar = {
                                            NavigationBar {
                                                NavigationBarItem(
                                                    modifier = Modifier
                                                        .sharedElement(
                                                            sharedContentState = rememberSharedContentState("a"),
                                                            animatedVisibilityScope = LocalNavAnimatedContentScope.current
                                                        ),
                                                    selected = true,
                                                    icon = {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Star,
                                                            contentDescription = null,
                                                        )
                                                    },
                                                    onClick = {},
                                                )
                                            }
                                        },
                                        content = { contentPadding ->
                                            Box(
                                                Modifier
                                                    .fillMaxSize()
                                                    .padding(contentPadding)
                                            ) {
                                                val animatedVisibilityScope =
                                                    LocalNavAnimatedContentScope.current
                                                val targetStateIsVisible =
                                                    animatedVisibilityScope.transition.targetState == EnterExitState.Visible

                                                val status by rememberNavigationEventStatus()
                                                val isSeeking = status is NavigationEventStatus.Seeking

                                                Box(
                                                    Modifier
                                                        .align(Alignment.Center)
                                                        .sharedElementWithCallerManagedVisibility(
                                                            sharedContentState = rememberSharedContentState(""),
                                                            visible = targetStateIsVisible && !isSeeking,
                                                        )
                                                        .background(Color.Yellow)
                                                        .fillMaxSize(0.5f)
                                                        .clickable {
                                                            backStack.add(RouteB)
                                                        }
                                                )
                                            }
                                        }
                                    )
                                }

                                is RouteB -> NavEntry(key) {
                                    val animatedVisibilityScope = LocalNavAnimatedContentScope.current
                                    val targetStateIsVisible =
                                        animatedVisibilityScope.transition.targetState == EnterExitState.Visible

                                    val status by rememberNavigationEventStatus()
                                    val isSeeking = status is NavigationEventStatus.Seeking

                                    val navigationEventDispatcher =
                                        LocalNavigationEventDispatcherOwner.current!!
                                            .navigationEventDispatcher

                                    var sizeFraction by remember {
                                        mutableFloatStateOf(1f)
                                    }

                                    LaunchedEffect(navigationEventDispatcher) {
                                        navigationEventDispatcher.transitionState.collect { state ->
                                            sizeFraction = when (state) {
                                                NavigationEventTransitionState.Idle -> sizeFraction
                                                is NavigationEventTransitionState.InProgress -> {
                                                   val new = 1 - state.latestEvent.progress
                                                    if(new < sizeFraction) new
                                                    else sizeFraction
                                                }
                                            }
                                        }
                                    }

                                    println("p: $sizeFraction")
                                    Scaffold(
                                        containerColor = Color.Transparent,
                                        content = { contentPadding ->
                                            Box(
                                                Modifier
                                                    .fillMaxSize()
                                                    .padding(contentPadding)
                                            ) {
                                                Box(
                                                    Modifier
                                                        .align(Alignment.Center)
                                                        .sharedElementWithCallerManagedVisibility(
                                                            sharedContentState = rememberSharedContentState(
                                                                ""
                                                            ),
                                                            visible = targetStateIsVisible || isSeeking,
                                                        )
                                                        .background(Color.Yellow)
                                                        .fillMaxSize(sizeFraction)

                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun rememberNavigationEventStatus(): State<NavigationEventStatus> {
    val navigationEventDispatcher = LocalNavigationEventDispatcherOwner.current!!
        .navigationEventDispatcher

    val lastSceneKey = remember {
        mutableStateOf<Any?>(null)
    }
    val navigationEventStatusState = remember {
        mutableStateOf<NavigationEventStatus>(NavigationEventStatus.Completed.Commited)
    }

    LaunchedEffect(navigationEventDispatcher) {
        navigationEventDispatcher.history.collect { history ->
            history.currentSceneKey?.let(lastSceneKey::value::set)
        }
    }

    LaunchedEffect(navigationEventDispatcher) {
        navigationEventDispatcher.transitionState.collect { transitionState ->
            navigationEventStatusState.value = when (transitionState) {
                NavigationEventTransitionState.Idle -> when (lastSceneKey.value) {
                    navigationEventDispatcher.history.value.currentSceneKey -> NavigationEventStatus.Completed.Cancelled
                    else -> NavigationEventStatus.Completed.Commited
                }

                is NavigationEventTransitionState.InProgress -> NavigationEventStatus.Seeking
            }
        }
    }
    return navigationEventStatusState
}

private val NavigationEventHistory.currentSceneKey
    get() = when (val navigationEventInfo = mergedHistory.getOrNull(currentIndex)) {
        is SceneInfo<*> -> navigationEventInfo.scene.key
        else -> null
    }

sealed class NavigationEventStatus {
    data object Seeking : NavigationEventStatus()
    sealed class Completed : NavigationEventStatus() {
        data object Commited : Completed()
        data object Cancelled : Completed()
    }
}
