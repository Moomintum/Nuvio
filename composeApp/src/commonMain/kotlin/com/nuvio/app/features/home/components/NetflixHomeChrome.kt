package com.nuvio.app.features.home.components

import androidx.compose.foundation.background
import com.nuvio.app.core.ui.PlatformBackHandler
import androidx.compose.material.icons.rounded.Close
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.nuvio.app.features.library.LibraryClock
import com.nuvio.app.features.library.LibraryRepository
import com.nuvio.app.features.library.toLibraryItem
import com.nuvio.app.features.home.MetaPreview
import kotlinx.coroutines.launch

/**
 * Design constants for the Netflix-style Home. Kept in one place so the look can be tuned
 * without touching playback, add-on or data code.
 */
internal object NetflixStyle {
    val ScreenPadding = 16.dp
    val HeroCardRadius = 24.dp
    val ButtonRadius = 6.dp
    val AvatarRadius = 6.dp
    val ChipBorder = Color.White.copy(alpha = 0.55f)
    val ChipHeight = 34.dp
    val HeroBorder = Color.White.copy(alpha = 0.18f)
    val SecondaryButton = Color(0xFF3A3A3C).copy(alpha = 0.75f)
}

/** "For <name>" title, search icon and square profile avatar. */
@Composable
internal fun NetflixHomeHeader(
    profileName: String,
    avatarUrl: String?,
    avatarColor: Color,
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = NetflixStyle.ScreenPadding, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (profileName.isBlank()) "For You" else "For $profileName",
            modifier = Modifier.weight(1f),
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = "Search",
            tint = Color.White,
            modifier = Modifier
                .size(32.dp)
                .clickable(onClick = onSearchClick),
        )
        Spacer(Modifier.width(18.dp))
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(NetflixStyle.AvatarRadius))
                .background(avatarColor)
                .clickable(onClick = onProfileClick),
        ) {
            if (!avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = profileName,
                    modifier = Modifier.size(36.dp),
                )
            } else {
                Text(
                    text = profileName.trim().take(1).uppercase().ifBlank { "?" },
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/** Home filter chosen with the chips or the Categories overlay. */
internal sealed interface NetflixHomeFilter {
    data object All : NetflixHomeFilter
    data object Series : NetflixHomeFilter
    data object Movies : NetflixHomeFilter
    data class Genre(val name: String) : NetflixHomeFilter
}

internal fun NetflixHomeFilter.matches(item: MetaPreview): Boolean = when (this) {
    NetflixHomeFilter.All -> true
    NetflixHomeFilter.Series -> item.type.equals("series", ignoreCase = true)
    NetflixHomeFilter.Movies -> item.type.equals("movie", ignoreCase = true)
    is NetflixHomeFilter.Genre -> item.genres.any { it.trim().equals(name, ignoreCase = true) }
}

/**
 * Netflix-style filter chips. Nothing selected: [Series] [Movies] [Categories v].
 * A filter selected: [x] [Selected] [Categories v]. A genre selected: [x] [Genre v].
 */
@Composable
internal fun NetflixFilterChips(
    filter: NetflixHomeFilter,
    onFilterChange: (NetflixHomeFilter) -> Unit,
    onCategoriesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = NetflixStyle.ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (filter != NetflixHomeFilter.All) {
            NetflixCloseChip(onClick = { onFilterChange(NetflixHomeFilter.All) })
        }
        when (filter) {
            NetflixHomeFilter.All -> {
                NetflixChip("Series", onClick = { onFilterChange(NetflixHomeFilter.Series) })
                NetflixChip("Movies", onClick = { onFilterChange(NetflixHomeFilter.Movies) })
                NetflixChip("Categories", onClick = onCategoriesClick, trailingArrow = true)
            }
            NetflixHomeFilter.Series -> {
                NetflixChip("Series", onClick = { onFilterChange(NetflixHomeFilter.All) }, selected = true)
                NetflixChip("Categories", onClick = onCategoriesClick, trailingArrow = true)
            }
            NetflixHomeFilter.Movies -> {
                NetflixChip("Movies", onClick = { onFilterChange(NetflixHomeFilter.All) }, selected = true)
                NetflixChip("Categories", onClick = onCategoriesClick, trailingArrow = true)
            }
            is NetflixHomeFilter.Genre -> {
                NetflixChip(filter.name, onClick = onCategoriesClick, selected = true, trailingArrow = true)
            }
        }
    }
}

@Composable
private fun NetflixChip(
    label: String,
    onClick: () -> Unit,
    selected: Boolean = false,
    trailingArrow: Boolean = false,
) {
    val shape = RoundedCornerShape(percent = 50)
    val textColor = if (selected) Color.Black else Color.White
    Row(
        modifier = Modifier
            .height(NetflixStyle.ChipHeight)
            .clip(shape)
            .then(
                if (selected) Modifier.background(Color.White)
                else Modifier.border(1.dp, NetflixStyle.ChipBorder, shape),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 14.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
        )
        if (trailingArrow) {
            Spacer(Modifier.width(2.dp))
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun NetflixCloseChip(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(NetflixStyle.ChipHeight)
            .clip(CircleShape)
            .border(1.dp, NetflixStyle.ChipBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Clear filter",
            tint = Color.White,
            modifier = Modifier.size(18.dp),
        )
    }
}

/**
 * Full-screen dark genre list (Netflix "Categories"): centred names, current choice bold,
 * "Home" clears the filter, round close button at the bottom.
 */
@Composable
internal fun NetflixCategoriesOverlay(
    genres: List<String>,
    selected: NetflixHomeFilter,
    onSelect: (NetflixHomeFilter) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PlatformBackHandler(enabled = true, onBack = onDismiss)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.92f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(top = 72.dp, bottom = 190.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item(key = "netflix_cat_home") {
                NetflixCategoryRow("Home", selected == NetflixHomeFilter.All) {
                    onSelect(NetflixHomeFilter.All)
                }
            }
            items(genres, key = { "netflix_cat_$it" }) { genre ->
                NetflixCategoryRow(
                    label = genre,
                    isSelected = (selected as? NetflixHomeFilter.Genre)?.name.equals(genre, ignoreCase = true),
                ) { onSelect(NetflixHomeFilter.Genre(genre)) }
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 112.dp)
                .size(56.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.Black, modifier = Modifier.size(28.dp))
        }
    }
}

@Composable
private fun NetflixCategoryRow(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Text(
        text = label,
        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.62f),
        fontSize = if (isSelected) 24.sp else 20.sp,
        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 24.dp, vertical = 2.dp),
    )
}

/** White "Play" button and translucent "My List" button shown at the bottom of the hero card. */
@Composable
internal fun NetflixHeroActions(
    inMyList: Boolean,
    onPlay: () -> Unit,
    onMyList: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        NetflixHeroButton(
            label = "Play",
            container = Color.White,
            content = Color.Black,
            modifier = Modifier.weight(1f),
            onClick = onPlay,
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(28.dp))
        }
        NetflixHeroButton(
            label = "My List",
            container = NetflixStyle.SecondaryButton,
            content = Color.White,
            modifier = Modifier.weight(1f),
            onClick = onMyList,
        ) {
            Icon(
                imageVector = if (inMyList) Icons.Rounded.Check else Icons.Rounded.Add,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

@Composable
private fun NetflixHeroButton(
    label: String,
    container: Color,
    content: Color,
    modifier: Modifier,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    Row(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(NetflixStyle.ButtonRadius))
            .background(container)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        Spacer(Modifier.width(8.dp))
        Text(text = label, color = content, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Play + My List bound to the app's existing library; Play just forwards to [onPlay]. */
@Composable
internal fun NetflixHeroActionsFor(
    item: MetaPreview,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var version by remember { mutableStateOf(0) }
    val inList = remember(item.id, item.type, version) { LibraryRepository.isSaved(item.id, item.type) }
    NetflixHeroActions(
        inMyList = inList,
        onPlay = onPlay,
        onMyList = {
            scope.launch {
                LibraryRepository.toggleSaved(item.toLibraryItem(LibraryClock.nowEpochMs()))
                version++
            }
        },
        modifier = modifier,
    )
}

/** Average colour of a loaded hero image, darkened so the Home backdrop stays Netflix-moody. */
internal fun averageTint(image: coil3.Image): Color? {
    val sample = com.nuvio.app.core.ui.sampleBackdropPixels(image, 16) ?: return null
    if (sample.pixels.isEmpty()) return null
    var r = 0L; var g = 0L; var b = 0L
    for (p in sample.pixels) {
        r += (p shr 16) and 0xFF
        g += (p shr 8) and 0xFF
        b += p and 0xFF
    }
    val n = sample.pixels.size
    val scale = 0.62f / 255f
    return Color(
        red = (r / n) * scale,
        green = (g / n) * scale,
        blue = (b / n) * scale,
    )
}
