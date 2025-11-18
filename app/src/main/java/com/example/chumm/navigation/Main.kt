package com.example.chumm.navigation

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.chumm.features.feed.FeedViewModel
import com.example.chumm.features.profile.ProfileViewModel
import com.example.chumm.navigation.ScreenTab.FeedTab
import com.example.chumm.navigation.ScreenTab.MailTab
import com.example.chumm.navigation.ScreenTab.ProfileTab
import com.example.chumm.navigation.ScreenTab.SearchTab
import com.example.chumm.R
import com.example.chumm.core.ui.UploadToast
import java.time.LocalTime


@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalAnimationApi::class)
@Composable
fun Main(
    navController : NavController,
    animatedContentScope : AnimatedContentScope,
    sharedViewModel: FeedViewModel,
    sharedIndexMyPostTabViewModel: ProfileViewModel,



) {

    val bottomNavController = rememberNavController()
    val feedNavController = rememberNavController()
    val searchNavController = rememberNavController()
    val createPostNavController = rememberNavController()
    val mailNavController = rememberNavController()
    val profileNavController = rememberNavController()

    var selected by rememberSaveable { mutableStateOf(BottomNavigationItem.Feed.route) }

    val isDay = LocalTime.now().hour in 6..17
    val backgroundColor = if(isDay) Color.White else Color.Black





    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                navController = navController,
                bottomController = bottomNavController,
                selected = when(selected) {
                    BottomNavigationItem.Feed.route -> BottomNavigationItem.Feed
                    BottomNavigationItem.Search.route -> BottomNavigationItem.Search
                    BottomNavigationItem.Mail.route -> BottomNavigationItem.Mail
                    BottomNavigationItem.Profile.route -> BottomNavigationItem.Profile
                    else -> BottomNavigationItem.Feed
                },
                onTabSelected = { selected = it.route },
                sharedIndexMyPostTabViewModel = sharedIndexMyPostTabViewModel,
                modifier = Modifier
            )
        },
        content = { innerPadding ->
            Box(
                modifier = Modifier
                    .background(backgroundColor)
            ) {
                Box(
                    modifier = Modifier
                        .then(
                            if(selected == BottomNavigationItem.Feed.route) Modifier
                            else Modifier.height(0.dp).width(0.dp)
                        )
                ) {
                    FeedTab(
                        navController = navController,
                        feedController = feedNavController,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedContentScope = animatedContentScope,
                        sharedViewModel = sharedViewModel,
                        isPostVisible = selected == BottomNavigationItem.Feed.route,
                        sharedIndexMyPostTabViewModel = sharedIndexMyPostTabViewModel
                    )
                }
                Box(
                    modifier = Modifier
                        .then(
                            if(selected == BottomNavigationItem.Search.route) Modifier
                            else Modifier.height(0.dp).width(0.dp)
                        )

                ) {
                    SearchTab(
                        navController = navController,
                        searchController = searchNavController,
                    )
                }
                Box(
                    modifier = Modifier
                        .then(
                            if(selected == BottomNavigationItem.Mail.route) Modifier
                            else Modifier.height(0.dp).width(0.dp)
                        )

                ) {
                    MailTab(
                    navController = navController,
                    mailController = mailNavController
                    )
                }
                Box(
                    modifier = Modifier
                        .then(
                            if(selected == BottomNavigationItem.Profile.route) Modifier
                            else Modifier.height(0.dp).width(0.dp)
                        )
                ) {
                    ProfileTab(
                    navController = navController,
                    profileController = profileNavController,
                    sharedTransitionScopeProfile = sharedTransitionScope,
                    animatedContenScopeProfile = animatedContentScope,
                    sharedIndexMyPostTabViewModel = sharedIndexMyPostTabViewModel,
                    )
                }
            }
            UploadToast()
        }
    )
}

sealed class BottomNavigationItem(
    var route:String,
    var icon: Int,
    var selectedIcon: Int
) {
    object Feed: BottomNavigationItem("feed_screen",  (R.drawable.home_1), R.drawable.home_2)
    object Search : BottomNavigationItem("search_screen", R.drawable.search, R.drawable.search)
    object CreatePost : BottomNavigationItem("create_post_screen", R.drawable.addblack, R.drawable.addblack)
    object Mail : BottomNavigationItem("mail_screen", R.drawable.mail_bold, R.drawable.mail_fill)
    object Profile : BottomNavigationItem("profile_screen", R.drawable.userbold, R.drawable.userfill)

}
