// SPDX-License-Identifier: MIT
// Copyright (c) 2027 Riasad Alvi

package si.jakobkreft.aftergleam.ui

import java.io.File
import si.jakobkreft.aftergleam.data.Figures
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.produceState
import androidx.compose.runtime.getValue
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import si.jakobkreft.aftergleam.R
import si.jakobkreft.aftergleam.data.Glance
import si.jakobkreft.aftergleam.data.Paper
import si.jakobkreft.aftergleam.data.Reaction

/** One paper filling the screen. Tap for its page, double tap to like it. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReelCard(
    state: FeedState,
    paper: Paper,
    reason: String?,
    index: Int,
    count: Int,
    onSteer: (String, Boolean?) -> Unit,
    onSave: (String) -> Unit,
    onOpen: (Paper) -> Unit,
    onRead: (Paper) -> Unit,
) {
    val liked = state.likedFlag(paper.id) == true
    val saved = (state.reactions[paper.id] ?: Reaction.NONE).saved
    val glance = remember(paper) { Glance.of(paper.displayAbstract) }

    Surface(
        Modifier.fillMaxSize().combinedClickable(
            onClick = { onOpen(paper) },
            onDoubleClick = { onSteer(paper.id, true) },
        ),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            // The card fits the screen and never scrolls, so a swipe always turns to the next
            // paper. The text is cut to a few lines; a tap shows all of it.
            Column(Modifier.weight(1f).fillMaxWidth()) {
                Text(
                    listOfNotNull("${index + 1} of $count", reason?.ifBlank { null }).joinToString("  ·  "),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    paper.displayTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    listOfNotNull(paper.shortAuthors.ifBlank { null }, paper.primaryCategory.ifBlank { null })
                        .joinToString(" · "),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                ReelBody(paper, glance, Modifier.weight(1f).fillMaxWidth())
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row {
                    IconButton(onClick = { onSteer(paper.id, if (liked) null else true) }) {
                        Icon(
                            if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (liked) "Unlike" else "Like",
                            tint = if (liked) Color(0xFFE0245E) else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { onSave(paper.id) }) {
                        Icon(
                            painterResource(R.drawable.ic_bookmark),
                            contentDescription = if (saved) "Remove from saved" else "Save",
                            tint = if (saved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        )
                    }
                }
                Button(onClick = { onRead(paper) }) { Text("Read PDF") }
            }
        }
    }
}

/**
 * The figure and the summary. The figure's room is held while it is on its way, so nothing
 * moves when it arrives; a paper that turns out to have none gives the room to the words.
 */
@Composable
private fun ReelBody(paper: Paper, glance: List<Glance.Line>, modifier: Modifier) {
    val context = LocalContext.current
    val figure by produceState(Figures.cached(paper.id)?.asImageBitmap() to false, paper.id) {
        val loaded = Figures.cached(paper.id) ?: Figures.load(File(context.cacheDir, "figures"), paper)
        value = loaded?.asImageBitmap() to true
    }
    val (image, done) = figure
    val none = done && image == null
    Column(modifier) {
        if (!none) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (image == null) {
                    CircularProgressIndicator()
                } else {
                    Image(
                        image,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)).background(Color.White),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        if (glance.isEmpty()) {
            Text(
                paper.displayAbstract,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = if (none) 18 else 7,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            glance.forEach {
                Text(it.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(
                    it.text,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = if (none) 7 else 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
