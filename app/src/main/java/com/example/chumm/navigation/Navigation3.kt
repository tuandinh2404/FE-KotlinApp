//package com.example.diaryday.navigation
//
//import android.net.Uri
//import android.util.Log
//import androidx.compose.animation.EnterTransition
//import androidx.compose.animation.ExitTransition
//import androidx.compose.animation.ExperimentalSharedTransitionApi
//import androidx.compose.animation.SharedTransitionLayout
//import androidx.compose.animation.core.tween
//import androidx.compose.animation.slideInHorizontally
//import androidx.compose.animation.slideInVertically
//import androidx.compose.animation.slideOutHorizontally
//import androidx.compose.animation.slideOutVertically
//import androidx.compose.animation.togetherWith
//import androidx.compose.material3.Scaffold
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.derivedStateOf
//import androidx.compose.runtime.mutableStateListOf
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.setValue
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.snapshots.SnapshotStateList
//import androidx.compose.ui.Modifier
//import androidx.hilt.navigation.compose.hiltViewModel
//import androidx.lifecycle.SavedStateHandle
//import androidx.lifecycle.viewmodel.CreationExtras
//import androidx.lifecycle.viewmodel.compose.viewModel
//import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
//import androidx.navigation3.runtime.NavKey
//import androidx.navigation3.runtime.entry
//import androidx.navigation3.runtime.entryProvider
//import androidx.navigation3.runtime.rememberSavedStateNavEntryDecorator
//import androidx.navigation3.ui.LocalNavAnimatedContentScope
//import androidx.navigation3.ui.NavDisplay
//import androidx.navigation3.ui.rememberSceneSetupNavEntryDecorator
//import com.example.diaryday.features.posts.ui.CustomGallery
//import com.example.diaryday.features.feed.data.DTO.GetPostsItem
//import com.example.diaryday.features.feed.ui.CenterScreen
//import com.example.diaryday.features.feed.ui.FeedDetailScreen
//import com.example.diaryday.features.posts.PostsViewModel
//import com.example.diaryday.features.posts.ui.CreatePostScreen
//import com.example.diaryday.features.profile.ui.ProfileScreen
//import com.google.gson.Gson
//import com.google.gson.reflect.TypeToken
//import kotlinx.serialization.Serializable
//import kotlinx.serialization.Serializer
//
//@Serializable data object Feed: NavKey
//
//@Serializable data object CreatePost: NavKey
//
//@Serializable data object ProfileScreen: NavKey
//
////------------------------------------------------
//@Serializable
//data class FeedDetail(
//    val postId:Int,
//    val mediaListJson: String,
//    val StartIndex: Int
//): NavKey
//
//@Serializable
// object CustomGallery : NavKey
//
//
//@OptIn(ExperimentalSharedTransitionApi::class)
//@Composable
//fun Navigation3() {
//    val nav3viewModel = viewModel<NavViewModel>()
//    val TopLevelBackStack = nav3viewModel.bottomBarBackStack.value
//
//    val showBottomBar by remember(TopLevelBackStack.backStack.lastOrNull()) {
//        derivedStateOf {
//            val screenWithBottomBar = listOf(Feed, ProfileScreen)
//            val currentActualScreenKey = TopLevelBackStack.backStack.lastOrNull()
//            val shouldShow = currentActualScreenKey in screenWithBottomBar
//            shouldShow
//        }
//    }
//
//    SharedTransitionLayout {
//        val sharedTransitionScopeInstance = this
//
//        Scaffold(
//                bottomBar = {
//                    if (showBottomBar) {
//                        BottomNavigationBar(
//                            modifier = Modifier,
//                            TopLevelBackStack
//                        )
//                    }
//                }
//        ) { paddingValues ->
//
//            NavDisplay(
//                backStack = TopLevelBackStack.backStack,
//                entryDecorators = listOf(
//                    rememberSceneSetupNavEntryDecorator(),
//                    rememberSavedStateNavEntryDecorator(),
//                    rememberViewModelStoreNavEntryDecorator()
//                ),
//                onBack = { TopLevelBackStack.removeLast() },
//                entryProvider = entryProvider {
//
//                    entry<Feed>(
//                        metadata = NavDisplay.transitionSpec {
//                            EnterTransition.None togetherWith ExitTransition.None
//                        } + NavDisplay.popTransitionSpec {
//                            EnterTransition.None togetherWith ExitTransition.None
//                        } + NavDisplay.predictivePopTransitionSpec {
//                            EnterTransition.None togetherWith ExitTransition.None
//                        }
//                    ) {
//                        CenterScreen(
//                            sharedTransitionScope = sharedTransitionScopeInstance,
//                            animatedContentScope = LocalNavAnimatedContentScope.current,
//                            mainBackStack = TopLevelBackStack
//                        )
//                    }
//
//                    entry<FeedDetail> { entry ->
//                        val mediaList: List<GetPostsItem> = Gson().fromJson(
//                            Uri.decode(entry.mediaListJson),
//                            object : TypeToken<List<GetPostsItem>>() {}.type
//                        )
//                        FeedDetailScreen(
//                            postId = entry.postId,
//                            mediaList = mediaList,
//                            startIndex = entry.StartIndex,
//                            animatedContentScope = LocalNavAnimatedContentScope.current,
//                            sharedTransitionScope = sharedTransitionScopeInstance,
//                            onBack = { TopLevelBackStack.removeLast() }
//                        )
//                    }
//
//                    entry<CreatePost>(
//                        metadata = NavDisplay.transitionSpec {
//                            slideInVertically(
//                                initialOffsetY = { it },
//                                animationSpec = tween(200)
//                            ) togetherWith slideOutVertically { it }
//                        } + NavDisplay.popTransitionSpec {
//                            EnterTransition.None togetherWith
//                                    slideOutVertically(
//                                        targetOffsetY = { it },
//                                        animationSpec = tween(200)
//                                    )
//                        } + NavDisplay.predictivePopTransitionSpec {
//                            EnterTransition.None togetherWith
//                                    slideOutVertically(
//                                        targetOffsetY = { it },
//                                        animationSpec = tween(200)
//                                    )
//                        }
//                    ) {
//                        val postsViewModel: PostsViewModel = hiltViewModel()
//
//                        LaunchedEffect(Unit) {
//                            nav3viewModel.galleryResultFlow.collect { uris ->
//                                android.util.Log.d("CreatePostEntry", "Nhận kết quả từ gallery channel: $uris")
//                                postsViewModel.setGalleryResultInSavedState(uris)
//                            }
//                        }
//                        CreatePostScreen(
//                            viewModel = postsViewModel,
//                            onBack = { TopLevelBackStack.removeLast() },
//                            onNavigateCustomGallery = {TopLevelBackStack.add(CustomGallery)}
//
//                        )
//                    }
//                    entry<CustomGallery>(
//                        metadata = NavDisplay.transitionSpec {
//                            slideInVertically { it } togetherWith slideOutVertically { it }
//                        } + NavDisplay.popTransitionSpec {
//                            EnterTransition.None togetherWith slideOutVertically { it }
//                        } + NavDisplay.predictivePopTransitionSpec {
//                            EnterTransition.None togetherWith slideOutVertically { it }
//                        }
//                    ) {
//                        CustomGallery(
//                            onBack = { TopLevelBackStack.removeLast()},
//                            onDone = { selectedUris ->
//                                nav3viewModel.submitGalleryResultFromCustomGallery(selectedUris)
//                                Log.d("Nav3_CustomGallery", "onDone called with URIs: $selectedUris. TODO: Set result in CreatePost's SavedStateHandle.")
//                                TopLevelBackStack.removeLast()
//
//                            }
//                        )
//                    }
//
//                    entry<ProfileScreen>(
//                        metadata = NavDisplay.transitionSpec {
//                            EnterTransition.None togetherWith ExitTransition.None
//                        } + NavDisplay.popTransitionSpec {
//                            EnterTransition.None togetherWith ExitTransition.None
//                        } + NavDisplay.predictivePopTransitionSpec {
//                            EnterTransition.None togetherWith ExitTransition.None
//                        }
//                    ) {
//                        ProfileScreen(
//                            onBack = { TopLevelBackStack.removeLast() }
//                        )
//                    }
//                }
//            )
//        }
//    }
//}
//
//
//
//class BottomBarBackStack<T: Any>(startKey: T) {
//    private var topLevelStacks: LinkedHashMap<T, SnapshotStateList<T>> = linkedMapOf(
//        startKey to mutableStateListOf(startKey)
//    )
//
//    var topLevelKey by mutableStateOf(startKey)
//        private set
//
//    val backStack = mutableStateListOf<T>().apply {
//        addAll(topLevelStacks[startKey]!!)
//    }
//
//    private fun updateBackStack() {
//        val curentTopStack = topLevelStacks[topLevelKey]
//        if(curentTopStack == null) {
//            Log.e("BottomBarBackStack", "updateBackStack: $curentTopStack")
//            backStack.clear()
//            return
//        }
//
//        if(backStack.toList() != curentTopStack.toList()) {
//            backStack.clear()
//            backStack.addAll(curentTopStack)
//            Log.e("BottomBarBackStack", "updateBackStack: $backStack")
//        }else {
//            Log.e("BottomBarBackStack", "updateBackStack: $backStack")
//        }
//    }
//
//
//    fun addTopLevel(key: T) {
//        if(key == topLevelKey) {
//            topLevelStacks[key]?.let { stack ->
//                if(stack.size > 1) {
//                    val root = stack.first()
//                    stack.clear()
//                    stack.add(root)
//
//                }
//            }
//            updateBackStack()
//            return
//        }
//        if (topLevelStacks[key] == null) {
//            topLevelStacks.put(key, mutableStateListOf(key))
//        }
//        topLevelKey = key
//        updateBackStack()
//
//    }
//
//    fun add(key: T) {
//        val currentStack = topLevelStacks[topLevelKey]
//        if (currentStack == null) {
//            topLevelStacks[topLevelKey] = mutableStateListOf(topLevelKey, key)
//        } else {
//            currentStack.add(key)
//        }
//        updateBackStack()
//
//    }
//
//    fun removeLast() {
//        val removedLastKey = topLevelStacks[topLevelKey]
//         if(removedLastKey != null && removedLastKey.size >1) {
//            removedLastKey.removeLast()
//            updateBackStack()
//
//        } else {
//            Log.d("BottomBarBackStack", "removeLast: Cannot remove last from $topLevelKey (stack size <= 1 or null).")
//        }
//    }
//}
