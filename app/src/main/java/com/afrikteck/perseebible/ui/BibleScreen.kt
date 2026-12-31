package com.afrikteck.perseebible.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.afrikteck.perseebible.BibleUiState
import com.afrikteck.perseebible.BibleViewModel
import com.afrikteck.perseebible.data.Book
import com.afrikteck.perseebible.data.FavoriteVerse
import com.afrikteck.perseebible.data.Note
import com.afrikteck.perseebible.data.SearchResult
import com.afrikteck.perseebible.data.Verse
import com.afrikteck.perseebible.ui.theme.Danger
import com.afrikteck.perseebible.ui.theme.SoftWhite
import com.afrikteck.perseebible.ui.theme.ForestDeep
import com.afrikteck.perseebible.ui.theme.ForestEmerald
import com.afrikteck.perseebible.ui.theme.ForestNight
import com.afrikteck.perseebible.ui.theme.ForestOutline
import com.afrikteck.perseebible.ui.theme.ForestSurface
import com.afrikteck.perseebible.ui.theme.Gold
import com.afrikteck.perseebible.ui.theme.GoldLight
import com.afrikteck.perseebible.ui.theme.LeafGreen
import com.afrikteck.perseebible.ui.theme.MutedSage
import java.text.Normalizer
import kotlinx.coroutines.delay

private val BackgroundBrush = Brush.verticalGradient(listOf(ForestDeep, ForestNight, ForestDeep))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleApp(viewModel: BibleViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()

    if (state.readingMode) {
        ReadingModeScreen(state, viewModel)
        return
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBrush),
        containerColor = Color.Transparent,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 4.dp, bottom = 4.dp),
            ) {
                BrandHeader()
            }
        },
        bottomBar = {
            BottomTabBar(selectedTab = state.tab, onSelect = viewModel::selectTab)
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                state.loading -> LoadingState()
                state.tab == 0 -> ReadTab(state, viewModel)
                state.tab == 1 -> BooksTab(state, viewModel)
                state.tab == 2 -> SearchTab(state, viewModel)
                else -> FavoritesTab(state, viewModel)
            }
        }
    }
}

@Composable
private fun BrandHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(ForestEmerald, ForestSurface)))
                .border(1.dp, Gold.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "P",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = Gold,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = "PerséeBible",
                style = MaterialTheme.typography.titleLarge,
                color = Gold,
            )
            Text(
                text = "La Bible, hors ligne",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.35.sp),
                color = MutedSage,
            )
        }
    }
}

@Composable
private fun LoadingState() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                color = Gold,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(34.dp),
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Ouverture de la Bible…",
                style = MaterialTheme.typography.bodySmall,
                color = MutedSage,
            )
        }
    }
}

@Composable
private fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    trailing: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(12.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Gold.copy(alpha = 0.85f)),
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.8.sp),
            color = MutedSage,
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelSmall,
                color = MutedSage.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun EmptyStateMedallion(icon: ImageVector, size: Int = 68) {
    val shape = RoundedCornerShape((size * 0.32f).dp)
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(ForestEmerald.copy(alpha = 0.42f), ForestSurface),
                ),
            )
            .border(1.dp, Gold.copy(alpha = 0.28f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Gold,
            modifier = Modifier.size((size * 0.44f).dp),
        )
    }
}

@Composable
private fun BottomTabBar(selectedTab: Int, onSelect: (Int) -> Unit) {
    val tabs = listOf(
        Triple("Lire", Icons.AutoMirrored.Filled.MenuBook) { onSelect(0) },
        Triple("Livres", Icons.AutoMirrored.Filled.LibraryBooks) { onSelect(1) },
        Triple("Recherche", Icons.Default.Search) { onSelect(2) },
        Triple("Favoris", Icons.Default.Bookmarks) { onSelect(3) },
    )
    Surface(color = ForestSurface, tonalElevation = 0.dp) {
        Column {
            HorizontalDivider(color = ForestOutline.copy(alpha = 0.55f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                tabs.forEachIndexed { index, (label, icon, onClick) ->
                    val selected = selectedTab == index
                    val background by animateColorAsState(
                        targetValue = if (selected) ForestEmerald.copy(alpha = 0.78f) else Color.Transparent,
                        animationSpec = tween(200),
                        label = "tab_bg",
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) Gold else MutedSage.copy(alpha = 0.9f),
                        animationSpec = tween(200),
                        label = "tab_fg",
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.06f else 1f,
                        animationSpec = tween(200),
                        label = "tab_scale",
                    )
                    Surface(
                        onClick = onClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = background,
                        border = if (selected) BorderStroke(1.dp, Gold.copy(alpha = 0.28f)) else null,
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = contentColor,
                                modifier = Modifier
                                    .size(20.dp)
                                    .scale(iconScale),
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = contentColor,
                                maxLines = 1,
                                letterSpacing = 0.2.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TranslationBar(
    state: BibleUiState,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val selected = state.selectedTranslation

    Column(modifier.padding(horizontal = 16.dp)) {
        SectionLabel(text = "TRADUCTION")
        Spacer(Modifier.height(6.dp))
        Surface(
            onClick = { showPicker = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = ForestSurface.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, ForestOutline.copy(alpha = 0.85f)),
        ) {
            Row(
                modifier = Modifier.padding(start = 14.dp, end = 12.dp, top = 9.dp, bottom = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ForestEmerald.copy(alpha = 0.30f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Translate,
                        contentDescription = null,
                        tint = Gold,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = selected?.shortName ?: "Choisir une traduction",
                        style = MaterialTheme.typography.titleMedium,
                        color = Gold,
                    )
                    Text(
                        text = selected?.name ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSage,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = "Changer de traduction",
                    tint = Gold.copy(alpha = 0.9f),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }

    if (showPicker) {
        TranslationPickerSheet(
            state = state,
            onSelect = { id ->
                showPicker = false
                onSelect(id)
            },
            onDismiss = { showPicker = false },
        )
    }
}

@Composable
private fun PerseeSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onClear: (() -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSage.copy(alpha = 0.9f),
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = Gold.copy(alpha = 0.9f),
                modifier = Modifier.size(20.dp),
            )
        },
        trailingIcon = {
            if (value.isNotEmpty() && onClear != null) {
                IconButton(onClick = onClear, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Effacer",
                        tint = MutedSage,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = SoftWhite),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Gold.copy(alpha = 0.85f),
            unfocusedBorderColor = ForestOutline.copy(alpha = 0.80f),
            focusedContainerColor = ForestSurface,
            unfocusedContainerColor = ForestSurface.copy(alpha = 0.86f),
            cursorColor = Gold,
            focusedPlaceholderColor = MutedSage,
            unfocusedPlaceholderColor = MutedSage,
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TranslationPickerSheet(
    state: BibleUiState,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ForestSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Choisir une traduction",
                        style = MaterialTheme.typography.titleLarge,
                        color = Gold,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "${state.translations.size} versions disponibles hors ligne",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSage,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
            ) {
                items(state.translations, key = { it.id }) { tr ->
                    val selected = tr.id == state.selectedTranslationId
                    Surface(
                        onClick = { onSelect(tr.id) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) ForestEmerald.copy(alpha = 0.55f) else ForestNight.copy(alpha = 0.72f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) Gold.copy(alpha = 0.72f) else ForestOutline.copy(alpha = 0.58f),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = tr.shortName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) Gold else SoftWhite,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = tr.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (selected) SoftWhite.copy(alpha = 0.78f) else MutedSage,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(Gold.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Sélectionnée",
                                        tint = Gold,
                                        modifier = Modifier.size(16.dp),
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

@Composable
private fun ReadTab(state: BibleUiState, viewModel: BibleViewModel) {
    val book = state.selectedBook
    val translationId = state.selectedTranslationId ?: 0
    val listState = rememberLazyListState()
    val layoutInfo = listState.layoutInfo
    val firstFullyVisible = layoutInfo.visibleItemsInfo
        .firstOrNull { it.offset >= layoutInfo.viewportStartOffset }
        ?.index
        ?: listState.firstVisibleItemIndex
    val currentVerse = state.verses.getOrNull(firstFullyVisible)?.verse
        ?: state.verses.firstOrNull()?.verse
        ?: state.readingVerse
    var scrollRestored by remember(
        state.selectedTranslationId,
        state.selectedBookId,
        state.selectedChapter,
        state.highlightedVerse,
    ) { mutableStateOf(false) }

    LaunchedEffect(
        state.selectedTranslationId,
        state.selectedBookId,
        state.selectedChapter,
        state.highlightedVerse,
        state.verses,
    ) {
        if (state.verses.isNotEmpty()) {
            val wanted = state.highlightedVerse ?: state.readingVerse
            val target = state.verses.indexOfFirst { it.verse == wanted }.coerceAtLeast(0)
            listState.scrollToItem(target)
            scrollRestored = true
        }
    }
    LaunchedEffect(
        currentVerse,
        scrollRestored,
        state.selectedTranslationId,
        state.selectedBookId,
        state.selectedChapter,
    ) {
        if (scrollRestored && state.verses.isNotEmpty()) {
            viewModel.onReadingVerseChanged(currentVerse)
        }
    }
    // Les options (traduction, livre, chapitre) sont en haut et s'effacent
    // quand on descend dans le texte ; elles reviennent dès qu'on remonte.
    val controlsVisible = rememberAutoHideOnScroll(
        listState = listState,
        resetKey = Triple(
            state.selectedTranslationId,
            state.selectedBookId,
            state.selectedChapter,
        ),
    )

    Column(Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = controlsVisible,
            enter = expandVertically(
                expandFrom = Alignment.Top,
                animationSpec = tween(220),
            ) + fadeIn(tween(180)),
            exit = shrinkVertically(
                shrinkTowards = Alignment.Top,
                animationSpec = tween(200),
            ) + fadeOut(tween(120)),
        ) {
            Column {
                TranslationBar(
                    state = state,
                    onSelect = viewModel::selectTranslation,
                    modifier = Modifier.padding(top = 2.dp, bottom = 4.dp),
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 8.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = ForestSurface.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, ForestOutline.copy(alpha = 0.85f)),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = viewModel::previousChapter,
                            enabled = state.selectedChapter > 1,
                            modifier = Modifier.size(42.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "Chapitre précédent",
                                tint = if (state.selectedChapter > 1) Gold else MutedSage.copy(alpha = 0.30f),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(26.dp)
                                .background(ForestOutline.copy(alpha = 0.55f)),
                        )
                        Surface(
                            onClick = viewModel::openPicker,
                            modifier = Modifier.weight(1f),
                            color = Color.Transparent,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = "${book?.nameFr ?: "Choisir un livre"} ${state.selectedChapter}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SoftWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Verset $currentVerse sur ${state.chapterCount}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSage,
                                        maxLines = 1,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.ExpandMore,
                                    contentDescription = "Choisir un passage",
                                    tint = MutedSage.copy(alpha = 0.9f),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(26.dp)
                                .background(ForestOutline.copy(alpha = 0.55f)),
                        )
                        IconButton(
                            onClick = viewModel::nextChapter,
                            enabled = state.selectedChapter < state.chapterCount,
                            modifier = Modifier.size(42.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Chapitre suivant",
                                tint = if (state.selectedChapter < state.chapterCount) Gold else MutedSage.copy(alpha = 0.30f),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }

        if (state.verses.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text("Chargement du chapitre…", color = MutedSage)
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 10.dp,
                    bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.verses, key = { it.id }) { verse ->
                    val favKey = "$translationId:${verse.bookId}:${verse.chapter}:${verse.verse}"
                    VerseCard(
                        verse = verse,
                        highlighted = state.highlightedVerse == verse.verse,
                        reading = verse.verse == currentVerse,
                        favorite = favKey in state.favoriteKeys,
                        onClick = { viewModel.enterReadingMode(verse.verse) },
                        onFavorite = { viewModel.toggleFavorite(verse) },
                    )
                }
            }
        }
    }

    if (state.pickerOpen) {
        PassagePickerDialog(state, viewModel)
    }
}

@Composable
private fun VerseCard(
    verse: Verse,
    highlighted: Boolean,
    reading: Boolean,
    favorite: Boolean,
    onClick: () -> Unit,
    onFavorite: () -> Unit,
) {
    val background = if (highlighted) Gold.copy(alpha = 0.12f) else ForestSurface.copy(alpha = 0.78f)
    val borderColor = when {
        highlighted -> Gold.copy(alpha = 0.65f)
        reading -> Color.White.copy(alpha = 0.32f)
        else -> ForestOutline.copy(alpha = 0.52f)
    }
    val heartTint by animateColorAsState(
        targetValue = if (favorite) Gold else MutedSage.copy(alpha = 0.9f),
        animationSpec = tween(180),
        label = "favorite_tint",
    )
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = background,
        border = BorderStroke(width = 1.dp, color = borderColor),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 2.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = "${verse.verse}",
                color = Gold.copy(alpha = 0.92f),
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier
                    .width(30.dp)
                    .padding(top = 4.dp),
            )
            Text(
                text = verse.text,
                style = MaterialTheme.typography.bodyLarge,
                color = SoftWhite,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onFavorite, modifier = Modifier.size(38.dp)) {
                Icon(
                    imageVector = if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = if (favorite) "Retirer des favoris" else "Ajouter aux favoris",
                    tint = heartTint,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun BooksTab(state: BibleUiState, viewModel: BibleViewModel) {
    var testament by rememberSaveable {
        mutableStateOf(state.selectedBook?.testament ?: "AT")
    }
    var query by rememberSaveable { mutableStateOf("") }
    val availableBooks = remember(state.books, state.availableBookIds) {
        state.books.filter { it.id in state.availableBookIds }
    }
    val hasDC = availableBooks.any { it.testament == "DC" }
    val effectiveTestament = if (testament == "DC" && !hasDC) "AT" else testament
    val normalizedQuery = remember(query) { normalizeBookSearch(query) }
    val searching = normalizedQuery.isNotEmpty()
    val visibleBooks = if (searching) {
        availableBooks.filter { book ->
            normalizeBookSearch(book.nameFr).contains(normalizedQuery) ||
                book.code.lowercase().contains(normalizedQuery)
        }
    } else {
        availableBooks.filter { it.testament == effectiveTestament }
    }

    Column(Modifier.fillMaxSize()) {
        TranslationBar(
            state = state,
            onSelect = viewModel::selectTranslation,
            modifier = Modifier.padding(top = 4.dp, bottom = 6.dp),
        )
        PerseeSearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = "Rechercher un livre…",
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            onClear = { query = "" },
        )
        Spacer(Modifier.height(14.dp))
        if (!searching) {
            SectionLabel(
                text = "TESTAMENT",
                trailing = bookCountLabel(visibleBooks.size),
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(Modifier.height(8.dp))
            val sections = if (hasDC) {
                listOf("AT" to "AT", "NT" to "NT", "DC" to "Deutéroc.")
            } else {
                listOf("AT" to "Ancien Testament", "NT" to "Nouveau Testament")
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                color = ForestNight.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, ForestOutline.copy(alpha = 0.65f)),
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    sections.forEach { (key, label) ->
                        val selected = effectiveTestament == key
                        Surface(
                            onClick = { testament = key },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) ForestEmerald else Color.Transparent,
                            border = if (selected) {
                                BorderStroke(1.dp, Gold.copy(alpha = 0.38f))
                            } else null,
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) SoftWhite else MutedSage,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        } else {
            SectionLabel(
                text = "RÉSULTATS",
                trailing = bookCountLabel(visibleBooks.size),
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(Modifier.height(8.dp))
        }
        if (visibleBooks.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    EmptyStateMedallion(Icons.Default.SearchOff, size = 62)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Aucun livre trouvé",
                        style = MaterialTheme.typography.titleMedium,
                        color = SoftWhite,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Essaie un autre nom ou une abréviation, par exemple « GEN ».",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSage,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 2.dp,
                    bottom = 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(visibleBooks, key = { it.id }) { book ->
                    BookRow(book = book, selected = book.id == state.selectedBookId) {
                        viewModel.selectBook(book.id)
                    }
                }
            }
        }
    }
}

private fun normalizeBookSearch(value: String): String {
    val decomposed = Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
    return decomposed.replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "").lowercase()
}

private fun bookCountLabel(count: Int): String =
    "$count livre${if (count > 1) "s" else ""}"

@Composable
private fun BookRow(book: Book, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) ForestEmerald.copy(alpha = 0.42f) else ForestSurface.copy(alpha = 0.78f),
        border = BorderStroke(
            1.dp,
            if (selected) Gold.copy(alpha = 0.60f) else ForestOutline.copy(alpha = 0.48f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = book.nameFr,
                style = MaterialTheme.typography.titleMedium,
                color = SoftWhite,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Surface(
                shape = RoundedCornerShape(7.dp),
                color = if (selected) Gold.copy(alpha = 0.16f) else ForestNight.copy(alpha = 0.72f),
                border = BorderStroke(
                    1.dp,
                    if (selected) Gold.copy(alpha = 0.38f) else ForestOutline.copy(alpha = 0.45f),
                ),
            ) {
                Text(
                    text = book.code,
                    color = if (selected) Gold else MutedSage,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                )
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = if (selected) Gold.copy(alpha = 0.8f) else MutedSage.copy(alpha = 0.75f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun SearchTab(state: BibleUiState, viewModel: BibleViewModel) {
    val trimmedQuery = state.searchQuery.trim()
    val translationName = state.selectedTranslation?.name ?: "la Bible"
    val translationShort = state.selectedTranslation?.shortName ?: "la Bible"

    Column(Modifier.fillMaxSize()) {
        TranslationBar(
            state = state,
            onSelect = viewModel::selectTranslation,
            modifier = Modifier.padding(top = 4.dp, bottom = 6.dp),
        )
        PerseeSearchField(
            value = state.searchQuery,
            onValueChange = viewModel::onSearchQueryChange,
            placeholder = "Rechercher un mot, une phrase…",
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            onClear = { viewModel.onSearchQueryChange("") },
        )
        Spacer(Modifier.height(10.dp))
        when {
            trimmedQuery.length < 2 -> Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    EmptyStateMedallion(Icons.Default.Search, size = 72)
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = "Rechercher dans la Bible",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                        color = SoftWhite,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Saisis au moins 2 lettres pour parcourir $translationName.",
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                        color = MutedSage,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(22.dp))
                    Text(
                        text = "SUGGESTIONS",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = MutedSage.copy(alpha = 0.75f),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("amour", "lumière", "paix").forEach { word ->
                            Surface(
                                onClick = { viewModel.onSearchQueryChange(word) },
                                shape = RoundedCornerShape(50),
                                color = ForestSurface.copy(alpha = 0.82f),
                                border = BorderStroke(1.dp, ForestOutline.copy(alpha = 0.75f)),
                            ) {
                                Text(
                                    text = word,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftWhite.copy(alpha = 0.90f),
                                )
                            }
                        }
                    }
                }
            }
            state.searching -> Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = Gold,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(32.dp),
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Recherche dans $translationShort…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSage,
                    )
                }
            }
            state.searchResults.isEmpty() -> Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    EmptyStateMedallion(Icons.Default.SearchOff, size = 62)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Aucun verset trouvé",
                        style = MaterialTheme.typography.titleMedium,
                        color = SoftWhite,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Aucun résultat pour « $trimmedQuery » dans $translationShort. Essaie un autre mot ou une autre traduction.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSage,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            else -> LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 2.dp,
                    bottom = 20.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    SectionLabel(
                        text = "RÉSULTATS",
                        trailing = "${state.searchResults.size} verset${if (state.searchResults.size > 1) "s" else ""}",
                    )
                }
                items(
                    state.searchResults,
                    key = { "${it.translationId}:${it.bookId}:${it.chapter}:${it.verse}" },
                ) { result ->
                    SearchResultCard(
                        result = result,
                        query = trimmedQuery,
                    ) { viewModel.openSearchResult(result) }
                }
            }
        }
    }
}

@Composable
private fun SearchResultCard(result: SearchResult, query: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ForestSurface.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, ForestOutline.copy(alpha = 0.48f)),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${result.bookNameFr} ${result.chapter}:${result.verse}",
                    color = Gold,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = result.translationShort,
                    color = MutedSage,
                    style = MaterialTheme.typography.labelSmall,
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MutedSage.copy(alpha = 0.7f),
                    modifier = Modifier.size(17.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = highlightMatches(result.text, query),
                color = SoftWhite.copy(alpha = 0.93f),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 17.sp,
                    lineHeight = 26.sp,
                ),
                maxLines = 5,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun highlightMatches(text: String, query: String): AnnotatedString {
    if (query.isBlank()) return AnnotatedString(text)
    val regex = Regex(Regex.escape(query), RegexOption.IGNORE_CASE)
    return buildAnnotatedString {
        var last = 0
        regex.findAll(text).forEach { match ->
            if (match.range.first > last) append(text.substring(last, match.range.first))
            withStyle(SpanStyle(color = Gold, fontWeight = FontWeight.SemiBold)) {
                append(match.value)
            }
            last = match.range.last + 1
        }
        if (last < text.length) append(text.substring(last))
    }
}

@Composable
private fun FavoritesTab(state: BibleUiState, viewModel: BibleViewModel) {
    var showNewNote by rememberSaveable { mutableStateOf(false) }
    var editingNoteId by rememberSaveable { mutableStateOf<Long?>(null) }
    val editingNote = state.notes.firstOrNull { it.id == editingNoteId }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 10.dp,
            bottom = 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            NotesSection(
                state = state,
                onNewNote = { showNewNote = true },
                onOpenNote = { editingNoteId = it },
            )
        }
        item {
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = ForestOutline.copy(alpha = 0.45f))
            Spacer(Modifier.height(12.dp))
        }
        item {
            SectionLabel(
                text = "VERSETS FAVORIS",
                trailing = if (state.favorites.isNotEmpty()) "${state.favorites.size}" else null,
            )
            Spacer(Modifier.height(4.dp))
        }
        if (state.favorites.isEmpty()) {
            item { EmptyFavoritesCard() }
        } else {
            items(state.favorites, key = { it.key }) { fav ->
                FavoriteCard(fav) { viewModel.openFavorite(fav) }
            }
        }
    }

    if (showNewNote) {
        NoteEditorDialog(
            note = null,
            onSave = { title, content ->
                viewModel.addNote(title, content)
                showNewNote = false
            },
            onDelete = null,
            onDismiss = { showNewNote = false },
        )
    }
    editingNote?.let { note ->
        NoteEditorDialog(
            note = note,
            onSave = { title, content ->
                viewModel.updateNote(note.id, title, content)
                editingNoteId = null
            },
            onDelete = {
                viewModel.deleteNote(note.id)
                editingNoteId = null
            },
            onDismiss = { editingNoteId = null },
        )
    }
}

@Composable
private fun NotesSection(
    state: BibleUiState,
    onNewNote: () -> Unit,
    onOpenNote: (Long) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        SectionLabel(
            text = "MES NOTES",
            trailing = "${state.notes.size} / ${BibleViewModel.MAX_NOTES}",
        )
        Spacer(Modifier.height(10.dp))
        if (state.notes.size < BibleViewModel.MAX_NOTES) {
            Button(
                onClick = onNewNote,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold,
                    contentColor = ForestDeep,
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                ),
                contentPadding = PaddingValues(horizontal = 16.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "Nouvelle note",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        } else {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ForestEmerald.copy(alpha = 0.20f),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.25f)),
            ) {
                Text(
                    text = "Limite de ${BibleViewModel.MAX_NOTES} notes atteinte — modifie ou supprime une note ci-dessous.",
                    modifier = Modifier.padding(12.dp),
                    color = SoftWhite,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        if (state.notes.isEmpty()) {
            Spacer(Modifier.height(10.dp))
            NotesEmptyCard()
        } else {
            Spacer(Modifier.height(10.dp))
            state.notes.forEach { note ->
                NoteCard(note = note, onClick = { onOpenNote(note.id) })
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun NotesEmptyCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ForestSurface.copy(alpha = 0.44f),
        border = BorderStroke(1.dp, ForestOutline.copy(alpha = 0.44f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ForestEmerald.copy(alpha = 0.25f))
                    .border(1.dp, Gold.copy(alpha = 0.18f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = Gold,
                    modifier = Modifier.size(19.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "Aucune note pour l'instant",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = SoftWhite,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Crée ta première note pour garder une pensée, une prière ou une étude.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSage,
                )
            }
        }
    }
}

@Composable
private fun EmptyFavoritesCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = ForestSurface.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, ForestOutline.copy(alpha = 0.42f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            EmptyStateMedallion(Icons.Default.Bookmarks, size = 56)
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Aucun verset favori",
                style = MaterialTheme.typography.titleMedium,
                color = SoftWhite,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Touche le cœur d'un verset pendant la lecture pour le retrouver ici.",
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                color = MutedSage,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun NoteCard(note: Note, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ForestSurface.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, ForestOutline.copy(alpha = 0.50f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(30.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Gold.copy(alpha = 0.68f)),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = Gold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Ouvrir la note",
                        tint = MutedSage.copy(alpha = 0.75f),
                        modifier = Modifier.size(18.dp),
                    )
                }
                if (note.content.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = note.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftWhite.copy(alpha = 0.86f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun NoteEditorDialog(
    note: Note?,
    onSave: (String, String) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    var title by remember(note?.id) { mutableStateOf(note?.title ?: "") }
    var content by remember(note?.id) { mutableStateOf(note?.content ?: "") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = ForestDeep,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundBrush)
                    .systemBarsPadding()
                    .imePadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 10.dp, top = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Retour",
                            tint = Gold,
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "MES NOTES",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                            color = MutedSage,
                        )
                        Text(
                            text = if (note == null) "Nouvelle note" else "Modifier la note",
                            style = MaterialTheme.typography.titleLarge,
                            color = Gold,
                        )
                    }
                    if (onDelete != null) {
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Supprimer la note",
                                tint = Danger,
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 6.dp, bottom = 12.dp),
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Titre") },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleMedium.copy(color = SoftWhite),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Gold,
                            unfocusedBorderColor = ForestOutline.copy(alpha = 0.80f),
                            focusedLabelColor = Gold,
                            unfocusedLabelColor = MutedSage,
                            focusedContainerColor = ForestSurface,
                            unfocusedContainerColor = ForestSurface.copy(alpha = 0.86f),
                            focusedTextColor = SoftWhite,
                            unfocusedTextColor = SoftWhite,
                            cursorColor = Gold,
                        ),
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        label = { Text("Contenu") },
                        placeholder = { Text("Écris ton texte ici…", color = MutedSage) },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = SoftWhite),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Gold,
                            unfocusedBorderColor = ForestOutline.copy(alpha = 0.80f),
                            focusedLabelColor = Gold,
                            unfocusedLabelColor = MutedSage,
                            focusedContainerColor = ForestSurface,
                            unfocusedContainerColor = ForestSurface.copy(alpha = 0.86f),
                            focusedTextColor = SoftWhite,
                            unfocusedTextColor = SoftWhite,
                            cursorColor = Gold,
                        ),
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onSave(title, content) },
                        enabled = title.isNotBlank() || content.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = ForestDeep,
                            disabledContainerColor = ForestSurface,
                            disabledContentColor = MutedSage,
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Enregistrer", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteCard(fav: FavoriteVerse, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ForestSurface.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, ForestOutline.copy(alpha = 0.48f)),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${fav.bookNameFr} ${fav.chapter}:${fav.verse}",
                    color = Gold,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = fav.translationShort,
                    color = MutedSage,
                    style = MaterialTheme.typography.labelSmall,
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MutedSage.copy(alpha = 0.7f),
                    modifier = Modifier.size(17.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = fav.text,
                color = SoftWhite.copy(alpha = 0.93f),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 17.sp,
                    lineHeight = 26.sp,
                ),
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun rememberAutoHideOnScroll(
    listState: LazyListState,
    resetKey: Any?,
): Boolean {
    var visible by remember(resetKey) { mutableStateOf(true) }
    LaunchedEffect(listState, resetKey) {
        var last = listState.firstVisibleItemIndex * 100_000 + listState.firstVisibleItemScrollOffset
        var accumulator = 0
        snapshotFlow {
            (listState.firstVisibleItemIndex * 100_000 + listState.firstVisibleItemScrollOffset) to
                listState.isScrollInProgress
        }.collect { (pos, scrolling) ->
            if (!scrolling) {
                last = pos
                accumulator = 0
                return@collect
            }
            val delta = pos - last
            last = pos
            if ((delta > 0 && accumulator < 0) || (delta < 0 && accumulator > 0)) {
                accumulator = 0
            }
            accumulator += delta
            if (accumulator > 64) visible = false
            else if (accumulator < -48) visible = true
        }
    }
    return visible
}

@Composable
private fun ReadingModeScreen(state: BibleUiState, viewModel: BibleViewModel) {
    BackHandler { viewModel.exitReadingMode() }

    val listState = rememberLazyListState()
    val layoutInfo = listState.layoutInfo
    val firstFullyVisible = layoutInfo.visibleItemsInfo
        .firstOrNull { it.offset >= layoutInfo.viewportStartOffset }
        ?.index
        ?: listState.firstVisibleItemIndex
    val currentVerse = state.verses.getOrNull(firstFullyVisible)?.verse
        ?: state.verses.firstOrNull()?.verse
        ?: state.readingVerse
    var restored by remember(
        state.selectedTranslationId,
        state.selectedBookId,
        state.selectedChapter,
        state.verses,
    ) { mutableStateOf(false) }
    val chromeVisible = rememberAutoHideOnScroll(
        listState = listState,
        resetKey = Triple(
            state.selectedTranslationId,
            state.selectedBookId,
            state.selectedChapter,
        ),
    )
    var showExitHint by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(2800)
        showExitHint = false
    }

    LaunchedEffect(state.verses) {
        if (state.verses.isNotEmpty()) {
            val target = state.verses
                .indexOfFirst { it.verse == state.readingVerse }
                .coerceAtLeast(0)
            listState.scrollToItem(target)
            restored = true
        }
    }
    LaunchedEffect(currentVerse, restored) {
        if (restored && state.verses.isNotEmpty()) {
            viewModel.onReadingVerseChanged(currentVerse)
        }
    }

    val topPadding by animateDpAsState(
        targetValue = if (chromeVisible) 62.dp else 20.dp,
        animationSpec = tween(durationMillis = 180),
        label = "reading_top_padding",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBrush)
            .systemBarsPadding()
            .pointerInput(Unit) {
                // Double-tap n'importe où dans le texte : retour à l'interface complète,
                // comme le bouton retour.
                detectTapGestures(onDoubleTap = { viewModel.exitReadingMode() })
            },
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 24.dp,
                end = 24.dp,
                top = topPadding,
                bottom = 48.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            items(state.verses, key = { it.id }) { verse ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = "${verse.verse}",
                        color = Gold.copy(alpha = 0.85f),
                        fontFamily = FontFamily.Serif,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .width(26.dp)
                            .padding(top = 8.dp),
                    )
                    Text(
                        text = verse.text,
                        color = SoftWhite,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 20.sp,
                            lineHeight = 32.sp,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = chromeVisible,
            modifier = Modifier.align(Alignment.TopCenter),
            enter = fadeIn(tween(180)) + slideInVertically(tween(180)) { -it },
            exit = fadeOut(tween(140)) + slideOutVertically(tween(140)) { -it },
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = ForestDeep,
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, end = 16.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = viewModel::exitReadingMode) {
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "Quitter le mode lecture",
                                tint = Gold,
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "${state.selectedBook?.nameFr ?: ""} ${state.selectedChapter}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Gold,
                            )
                            Text(
                                text = "Verset $currentVerse · ${state.selectedTranslation?.shortName ?: ""}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedSage,
                            )
                        }
                    }
                    HorizontalDivider(color = Gold.copy(alpha = 0.28f))
                }
            }
        }

        AnimatedVisibility(
            visible = showExitHint,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp),
            enter = fadeIn(tween(260)),
            exit = fadeOut(tween(500)),
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = ForestSurface,
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.28f)),
            ) {
                Text(
                    text = "Double-tap pour quitter la lecture",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MutedSage,
                )
            }
        }
    }
}

@Composable
private fun PassagePickerDialog(state: BibleUiState, viewModel: BibleViewModel) {
    var filter by rememberSaveable { mutableStateOf("TOUT") }
    val availableBooks = remember(state.books, state.availableBookIds) {
        state.books.filter { it.id in state.availableBookIds }
    }
    val hasDC = availableBooks.any { it.testament == "DC" }
    val filters = buildList {
        add("TOUT" to "Tout")
        add("AT" to "AT")
        add("NT" to "NT")
        if (hasDC) add("DC" to "DC")
    }
    val filteredBooks = remember(availableBooks, filter) {
        availableBooks.filter { filter == "TOUT" || it.testament == filter }
    }
    val selectedBook = availableBooks.firstOrNull { it.id == state.pickerBookId }
    val bookListState = rememberLazyListState()
    val chapterListState = rememberLazyListState()
    val verseListState = rememberLazyListState()

    // On ne fait défiler que lors de l'ouverture ou du changement de filtre :
    // cliquer un livre ne déplace pas la liste, seule la bande de sélection bouge.
    LaunchedEffect(filter) {
        val idx = filteredBooks.indexOfFirst { it.id == state.pickerBookId }
        if (idx >= 0) bookListState.scrollToItem((idx - 2).coerceAtLeast(0))
    }
    LaunchedEffect(state.pickerBookId, state.pickerChapterCount) {
        val idx = (state.pickerChapter - 1).coerceIn(0, (state.pickerChapterCount - 1).coerceAtLeast(0))
        chapterListState.scrollToItem(idx)
    }
    LaunchedEffect(state.pickerBookId, state.pickerChapter, state.pickerVerseNumbers) {
        val idx = state.pickerVerseNumbers.indexOf(state.pickerVerse)
        if (idx >= 0) verseListState.scrollToItem((idx - 2).coerceAtLeast(0))
    }

    Dialog(
        onDismissRequest = viewModel::closePicker,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = ForestDeep,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundBrush),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = viewModel::closePicker) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Fermer",
                            tint = Gold,
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Choisir un passage",
                            style = MaterialTheme.typography.titleLarge,
                            color = Gold,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${selectedBook?.nameFr ?: ""} ${state.pickerChapter}:${state.pickerVerse} · ${state.selectedTranslation?.shortName ?: ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSage,
                        )
                    }
                }

                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    filters.forEach { (key, label) ->
                        val selected = filter == key
                        Surface(
                            onClick = {
                                filter = key
                                val first = availableBooks.firstOrNull { key == "TOUT" || it.testament == key }
                                val current = availableBooks.firstOrNull { it.id == state.pickerBookId }
                                if (first != null && (key != "TOUT" && current?.testament != key)) {
                                    viewModel.pickerSelectBook(first.id)
                                }
                            },
                            shape = RoundedCornerShape(50),
                            color = if (selected) ForestEmerald else ForestSurface.copy(alpha = 0.82f),
                            border = BorderStroke(
                                1.dp,
                                if (selected) Gold.copy(alpha = 0.55f) else ForestOutline.copy(alpha = 0.65f),
                            ),
                        ) {
                            Text(
                                text = label,
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp),
                                color = if (selected) SoftWhite else MutedSage,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                    Text(
                        text = "Livre · Chap. · Vers.",
                        color = MutedSage.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .align(Alignment.CenterVertically),
                        textAlign = TextAlign.End,
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "LIVRE",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSage,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp),
                    )
                    Text(
                        text = "CHAP.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSage,
                        modifier = Modifier
                            .width(68.dp)
                            .padding(bottom = 6.dp),
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "VERS.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSage,
                        modifier = Modifier
                            .width(62.dp)
                            .padding(bottom = 6.dp),
                        textAlign = TextAlign.Center,
                    )
                }
                HorizontalDivider(color = ForestOutline.copy(alpha = 0.6f))

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                ) {
                    LazyColumn(
                        state = bookListState,
                        modifier = Modifier.weight(1f),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 6.dp),
                    ) {
                        items(filteredBooks, key = { it.id }) { book ->
                            SelectorRow(
                                text = book.nameFr,
                                selected = book.id == state.pickerBookId,
                                onClick = { viewModel.pickerSelectBook(book.id) },
                            )
                        }
                    }
                    LazyColumn(
                        state = chapterListState,
                        modifier = Modifier.width(68.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 6.dp),
                    ) {
                        items((1..state.pickerChapterCount).toList()) { chapter ->
                            SelectorRow(
                                text = "$chapter",
                                selected = chapter == state.pickerChapter,
                                center = true,
                                onClick = { viewModel.pickerSelectChapter(chapter) },
                            )
                        }
                    }
                    LazyColumn(
                        state = verseListState,
                        modifier = Modifier.width(62.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 6.dp),
                    ) {
                        items(state.pickerVerseNumbers) { verse ->
                            SelectorRow(
                                text = "$verse",
                                selected = verse == state.pickerVerse,
                                center = true,
                                onClick = { viewModel.pickerSelectVerse(verse) },
                            )
                        }
                    }
                }

                Surface(color = ForestSurface, shadowElevation = 0.dp) {
                    Column {
                        HorizontalDivider(color = Gold.copy(alpha = 0.35f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = viewModel::closePicker,
                                modifier = Modifier.height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ForestOutline.copy(alpha = 0.85f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Gold),
                            ) {
                                Text("Annuler", fontWeight = FontWeight.Medium)
                            }
                            Button(
                                onClick = viewModel::confirmPicker,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Gold,
                                    contentColor = ForestDeep,
                                ),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = 0.dp,
                                    pressedElevation = 0.dp,
                                ),
                            ) {
                                Text(
                                    text = "Ouvrir ${selectedBook?.nameFr ?: ""} ${state.pickerChapter}:${state.pickerVerse}",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectorRow(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    center: Boolean = false,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) ForestEmerald.copy(alpha = 0.90f) else Color.Transparent,
        animationSpec = tween(durationMillis = 120),
        label = "selector_bg",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) GoldLight else SoftWhite.copy(alpha = 0.92f),
        animationSpec = tween(durationMillis = 120),
        label = "selector_text",
    )
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
    ) {
        Text(
            text = text,
            color = textColor,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            fontSize = if (center) 17.sp else 15.sp,
            textAlign = if (center) TextAlign.Center else TextAlign.Start,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (center) 4.dp else 8.dp, vertical = 10.dp),
        )
    }
}
