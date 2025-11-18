package com.example.chumm.features.posts.ui

import android.net.Uri
import android.util.Log
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.chumm.features.posts.PostsViewModel
import java.time.LocalTime
import com.example.chumm.R
import com.example.chumm.features.profile.ProfileViewModel


@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(
    navController: NavController,
//    onBack: () -> Unit,
//    onNavigateCustomGallery: () -> Unit,
    viewModel: PostsViewModel = hiltViewModel(),
    sharedIndexMyPostTabViewModel: ProfileViewModel
) {
    val context = LocalContext.current
    val isDay = LocalTime.now().hour in 6..17
    val getUid by sharedIndexMyPostTabViewModel.uid.collectAsState()
    val getAvatar by sharedIndexMyPostTabViewModel.avatar.collectAsState()
    val getUser by sharedIndexMyPostTabViewModel.userProfile.collectAsState()
    val forcusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val keyboardeController = LocalSoftwareKeyboardController.current

    val currentSavedStateHand = navController.currentBackStackEntry?.savedStateHandle

    LaunchedEffect(currentSavedStateHand) {
        currentSavedStateHand?.getStateFlow<List<String>?>("gallery_selected_uris_result", null)
            ?.collect { urisString ->
                if(urisString != null) {
                    val uris =urisString.mapNotNull {
                        try {
                            Uri.parse(it)
                        } catch (e: Exception) {
                            null
                        }
                    }
                    Log.d("CreatePostScreen", "Đã nhận ${uris.size} URIs từ gallery qua NavController SSH: $uris")
                    if(uris.isNotEmpty()) {
                        viewModel.setGalleryResultInSavedState(uris)

                        viewModel.processIncomingUrisFromGallery()

                    }
                    currentSavedStateHand.remove<List<String>?>("gallery_selected_uris_result")

                }
            }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardeController?.show()
    }
    LaunchedEffect(Unit) {
        sharedIndexMyPostTabViewModel.getUserProfile()
    }


    val selectedImageUris by viewModel.urisForPost.collectAsState()

    val listState = rememberLazyListState()

    val captionText by viewModel.captiontext.collectAsState()
    val sheetState = rememberModalBottomSheetState ( skipPartiallyExpanded = true)
    var isOpenBottomSheet by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(selectedImageUris) {
        Log.d("DEBUG_GALLERY", "SELECTED IN GALLERY = $selectedImageUris")
    }
    val galleryUrisTrigger by viewModel.imCommingUrisFromGallery.collectAsState()
    LaunchedEffect(galleryUrisTrigger) {
        if(galleryUrisTrigger.isNotEmpty()) {
            viewModel.processIncomingUrisFromGallery()
        }
    }
    val bottomSheetColor =  if(isDay) Color(0xFFF5F5F5) else Color(0xFF262626)
    val backgroundColor = if(isDay) Color.White else Color.Black
    val itemColor = if(isDay) Color.Black else Color.White
    val avatar = getUser?.profileimage ?: getAvatar ?: ""
    val uid = getUser?.uid ?: getUid ?: ""


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                forcusManager.clearFocus()
            }
        ,
    ) {
        if(isOpenBottomSheet) {
            ModalBottomSheet(
                sheetState = sheetState,
                onDismissRequest = {
                    isOpenBottomSheet = false
                },
                containerColor = bottomSheetColor,
                windowInsets = WindowInsets(0, 0, 0, 0)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Lưu bài đăng",
                            fontSize = 30.sp,
                            fontWeight = FontWeight(800),
                            fontFamily = FontFamily(Font(R.font.nunito_bold)),
                            color = itemColor,
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            TopAppBar(
                title = {},
                navigationIcon = {
                    Text(
                        text = "Hủy",
                        fontSize = 18.sp,
                        color = itemColor,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        modifier = Modifier
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                forcusManager.clearFocus()

                                if (selectedImageUris.isNotEmpty() || captionText.isNotBlank()) {
                                    isOpenBottomSheet = true
                                } else {
                                    navController.navigateUp()
                                }
                            }
                            .padding(
                                start = 20.dp,

                                )
                    )
                },
                actions = {
                    Row(
                        Modifier
                            .padding(
                                end = 20.dp,
                            )

                    ) {
                        Box(
                            modifier = Modifier
                                .padding(
                                    end = 20.dp
                                )
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) {

                                }

                        ) {
                            Text(
                                text = "Nháp",
                                fontSize = 18.sp,
                                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                            )
                        }
                        Text(
                            text = "Đăng",
                            fontSize = 18.sp,
                            color =
                                if (selectedImageUris.isEmpty() && captionText.isBlank()) {
                                    Color.Gray
                                } else {
                                    itemColor
                                },
                            fontFamily = FontFamily(Font(R.font.nunito_bold)),
                            modifier = Modifier
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) {
                                    forcusManager.clearFocus()
                                    if (selectedImageUris.isNotEmpty() || captionText.isNotBlank()) {
                                        viewModel.createPost()
                                        navController.navigateUp()
                                    }
                                }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )



            Box(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 10.dp
                        ),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.Red)
                    ) {
                        AsyncImage(
                            model = avatar,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                        )
                    }
                    Column(
                        Modifier
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.Center

                    ) {
                        Text(
                            text = uid,
                            fontSize = 20.sp,
                            color = itemColor,
                            fontWeight = FontWeight(600)

                        )
                        TextField(
                            value = captionText,
                            onValueChange = {
                                viewModel.updateCaption(it)
                            },
                            modifier = Modifier
                                .focusRequester(focusRequester),
                            colors = TextFieldDefaults.textFieldColors(
                                containerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = Color.Blue.copy(alpha = 0.7f),
                            ),
                            placeholder = {
                                Text(
                                    text = "Có gì mới!",
                                    fontSize = 15.sp,
                                    color = Color.Gray
                                )
                            },
                            textStyle = TextStyle(
                                fontSize = 18.sp,
                                color = itemColor
                            )
                        )
                    }
                }
            }


            Box(
            ) {
                LazyRow(
                    modifier = Modifier,
                    contentPadding = PaddingValues(start = 50.dp, end = 50.dp),
                    state = listState,
                    userScrollEnabled = selectedImageUris.size > 1
                ) {
                    itemsIndexed(selectedImageUris, key = { _, uri -> uri }) { index, uri ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .wrapContentHeight()
                                .aspectRatio(4f / 5f)
                                .padding(5.dp)
                                .animateContentSize(),
                        ) {
                            AsyncImage(
                                model = uri,
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop,

                                )
                            Box(
                                modifier = Modifier
                                    .padding(
                                        top = 10.dp,
                                        start = 10.dp
                                    )
                                    .clickable(
                                        indication = null,
                                        interactionSource = remember { MutableInteractionSource() }
                                    ) {
                                        viewModel.removeUri(uri)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.close),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color.Black.copy(alpha = 0.5f))
                                        .padding(5.dp),
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color.Blue)
                .imePadding()
            ,
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                Modifier
                    .padding(top=10.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.image_combiner),
                    contentDescription = null,
                    modifier = Modifier
                        .size(30.dp)
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            forcusManager.clearFocus()
                            navController.navigate("custom_gallery") {
                                launchSingleTop = true
                            }
                        },
                    tint = itemColor
                )
            }
        }
    }
}