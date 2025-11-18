package com.example.chumm.features.posts.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import java.time.LocalTime
import com.example.chumm.R
import com.example.chumm.features.posts.CustomViewModel
import com.example.chumm.core.ui.loadItem
import com.example.chumm.core.utils.FormatDuration
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomGallery(
    navController: NavController,
    galleryViewModel: CustomViewModel = hiltViewModel(),
) {
    val isDay = LocalTime.now().hour in 6..17
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<Bitmap?>(null)}
    var selectedFilter by remember { mutableStateOf(0) }
    var hasPermisson by remember { mutableStateOf(false) }

    var selectedUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    val selectedGallery by galleryViewModel.selectedurisGallery.collectAsState()
    var selectedTabIndex by remember {
        mutableStateOf(0)
    }


    val pagerState = rememberPagerState(initialPage = 0 ,pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val fling = PagerDefaults.flingBehavior(
        state = pagerState,
        pagerSnapDistance = PagerSnapDistance.atMost(1)
    )



    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        hasPermisson = perms.values.all { it }
    }
    LaunchedEffect(Unit) {
        val neededPermisson = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
            )
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        val alreadyGranted = neededPermisson.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }

        if (alreadyGranted) {
            hasPermisson = true
        } else {
            launcher.launch(neededPermisson)
        }
    }

    LaunchedEffect(selectedUris) {
        Log.d("DEBUG_GALLERY", "SELECTED IN GALLERY = $selectedUris")
    }
    LaunchedEffect(pagerState.currentPage) {
        selectedTabIndex = pagerState.currentPage
    }

    if (hasPermisson) {
        val allMedia = remember { loadItem(context) }
        val images = remember { allMedia.filter { !it.isVideo } }
        val videos = remember { allMedia.filter { it.isVideo } }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isDay) Color.White else Color.Black)
                .padding(
                    WindowInsets.statusBars
                        .add(WindowInsets.navigationBars) // gộp cả status + nav bar
                        .asPaddingValues()
                )

        ) {
            Column {
                Column(
                    Modifier
                        .wrapContentHeight()
                        .fillMaxWidth()
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()

                            .padding(
                                start = 20.dp,

                                ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.close),
                            contentDescription = null,
                            modifier = Modifier
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) {
                                    navController.navigateUp()
                                }
                                .size(30.dp),
                            tint = if (isDay) Color.Black else Color.White
                        )
                        Text(
                            text = "Thêm",
                            color =
                                if (selectedGallery.isEmpty())
                                    Color.Gray
                                else
                                    if (isDay) Color.Black else Color.White,
                            fontSize = 20.sp,
                            modifier = Modifier
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) {
                                    if (selectedGallery.isNotEmpty()) {
                                        val uris = selectedGallery.map { it.toString() }
                                        navController.previousBackStackEntry?.savedStateHandle?.set(
                                            "gallery_selected_uris_result", uris
                                        )

                                    } else {
                                        navController.previousBackStackEntry?.savedStateHandle?.remove<List<String>>(
                                            "gallery_selected_uris_result"
                                        )
                                    }
                                    navController.navigateUp()
                                }
                                .padding(8.dp)
                        )
                    }

                    TabRow(
                        selectedTabIndex = selectedTabIndex,
                        modifier = Modifier
                            .fillMaxWidth(),
                        containerColor = Color.Transparent,
                    ) {
                        listOf("Tất cả", "Ảnh", "Video").forEachIndexed { index, title ->
                            FilterButton(
                                text = title,
                                selected = selectedTabIndex == index
                            ) {
                                scope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            }
                        }
                    }
                }
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxSize(),
                    beyondViewportPageCount = 1,
                    flingBehavior = fling

                ) { pager ->
                    val mediaList = when (pager) {
                        1 -> images
                        2 -> videos
                        else -> allMedia
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .fillMaxSize()

                    ) {
                        items(mediaList, key = { it.uri }) { item ->
                            val isSelected = selectedGallery.contains(item.uri)
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clickable(
                                        indication = null,
                                        interactionSource = remember { MutableInteractionSource() }
                                    ) {
                                        galleryViewModel.toggleUriSelectionGallery(item.uri)
                                    }
                                    .padding(1.dp)

                            ) {

                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(item.uri)
                                        .apply {
                                            if (item.isVideo) videoFrameMillis(1000)
                                        }
                                        .placeholder(R.drawable.ic_launcher_background) // << THÊM DÒNG NÀY
                                        .listener(onError = { _, result ->
                                            Log.e(
                                                "CustomGallery_Coil",
                                                "Lỗi tải media: ${item.uri}",
                                                result.throwable
                                            )
                                        })
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color.Blue),
                                    contentScale = ContentScale.Crop,
                                )
                                val number = selectedGallery.indexOf(item.uri) + 1
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .background(if (isSelected) Color.LightGray.copy(alpha = 0.5f) else Color.Transparent)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .align(Alignment.BottomEnd)
                                            .padding(
                                                bottom = 5.dp,
                                                end = 5.dp
                                            )
                                    ) {
                                        if (number > 0) {

                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(RoundedCornerShape(15.dp))
                                                    .background(
                                                        if (isSelected) Color.White.copy(
                                                            alpha = 0.7f
                                                        ) else Color.Transparent
                                                    )
                                                    .border(
                                                        width = 1.dp,
                                                        color = Color.White,
                                                        shape = RoundedCornerShape(15.dp),
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = number.toString(),
                                                    color = Color.Black,
                                                    fontSize = 18.sp
                                                )
                                            }
                                        } else if (item.isVideo) {
                                            Box(
                                                Modifier,
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = FormatDuration(item.duration),
                                                    color = if (isDay) Color.Black else Color.White,
                                                    fontSize = 20.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .align(Alignment.BottomCenter),
                contentAlignment = Alignment.CenterEnd
            ) {

            }
        }
    }
}

@Composable
fun FilterButton(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onClick()
            }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color =
                if(selected) {
                    if (LocalTime.now().hour in 6..17)
                        Color.Black
                    else
                        Color.White
                } else {

                    Color.Gray
                }
            ,
            fontSize = 20.sp
        )
    }
}