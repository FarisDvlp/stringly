package com.stringly.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.stringly.app.ui.theme.PrimaryRed
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PedalGearItem(
    val name: String = "",
    val settings: String = ""
)

data class GearReply(
    val id: String = "",
    val author: String = "",
    val authorUid: String = "",
    val content: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val likedBy: List<String> = emptyList()
) {
    val formattedTime: String
        get() = formatGearTime(createdAt)
}

data class PedalSetupPost(
    val id: String = "",
    val author: String = "",
    val authorUid: String = "",
    val songTitle: String = "",
    val artist: String = "",
    val toneTag: String = "Overdrive",
    val guitarAndAmp: String = "",
    val pedals: List<PedalGearItem> = emptyList(),
    val imageUrl: String? = null,
    val notes: String = "",
    val likesCount: Int = 0,
    val likedBy: List<String> = emptyList(),
    val replyCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val formattedTime: String
        get() = formatGearTime(createdAt)

    fun isLikedBy(userUid: String?): Boolean {
        return userUid != null && likedBy.contains(userUid)
    }
}

private fun formatGearTime(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24

    return when {
        seconds < 60 -> "Just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedalboardScreen(
    onBack: () -> Unit = {}
) {
    val db = remember { FirebaseFirestore.getInstance() }
    val currentUser = remember { FirebaseAuth.getInstance().currentUser }
    val currentUid = currentUser?.uid ?: ""
    val currentUserName = remember(currentUser) {
        val name = currentUser?.displayName?.ifBlank { null }
        name?.trim() ?: currentUser?.email?.split("@")?.firstOrNull() ?: "Musician"
    }

    var setups by remember { mutableStateOf<List<PedalSetupPost>>(emptyList()) }
    var isLoadingSetups by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf("All") }
    var showShareSheet by remember { mutableStateOf(false) }
    var selectedSetupForReplies by remember { mutableStateOf<PedalSetupPost?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val tags = listOf("All", "Overdrive", "Fuzz", "Chorus", "Ambient", "Clean", "Metal")

    // Real-time Firestore Snapshot Listener for Gear Setups
    DisposableEffect(Unit) {
        val listener = db.collection("gear_setups")
            .addSnapshotListener { snapshot, error ->
                isLoadingSetups = false
                if (error != null || snapshot == null) return@addSnapshotListener

                val newSetups = snapshot.documents.mapNotNull { doc ->
                    try {
                        @Suppress("UNCHECKED_CAST")
                        val likedByList = (doc.get("likedBy") as? List<String>) ?: emptyList()
                        @Suppress("UNCHECKED_CAST")
                        val pedalsRaw = doc.get("pedals") as? List<Map<String, String>> ?: emptyList()
                        val pedalsList = pedalsRaw.map { map ->
                            PedalGearItem(
                                name = map["name"] ?: "",
                                settings = map["settings"] ?: ""
                            )
                        }

                        PedalSetupPost(
                            id = doc.id,
                            author = doc.getString("author") ?: "Anonymous",
                            authorUid = doc.getString("authorUid") ?: "",
                            songTitle = doc.getString("songTitle") ?: "",
                            artist = doc.getString("artist") ?: "",
                            toneTag = doc.getString("toneTag") ?: "Overdrive",
                            guitarAndAmp = doc.getString("guitarAndAmp") ?: "",
                            pedals = pedalsList,
                            imageUrl = doc.getString("imageUrl"),
                            notes = doc.getString("notes") ?: "",
                            likesCount = (doc.getLong("likesCount") ?: 0L).toInt(),
                            likedBy = likedByList,
                            replyCount = (doc.getLong("replyCount") ?: 0L).toInt(),
                            createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                        )
                    } catch (_: Exception) {
                        null
                    }
                }.sortedByDescending { it.createdAt }

                setups = newSetups
            }

        onDispose {
            listener.remove()
        }
    }

    val filteredSetups = remember(setups, selectedTag, searchQuery) {
        setups.filter { post ->
            val matchesTag = selectedTag == "All" || post.toneTag.equals(selectedTag, ignoreCase = true)
            val query = searchQuery.trim()
            val matchesQuery = query.isEmpty() ||
                    post.songTitle.contains(query, ignoreCase = true) ||
                    post.artist.contains(query, ignoreCase = true) ||
                    post.guitarAndAmp.contains(query, ignoreCase = true) ||
                    post.author.contains(query, ignoreCase = true) ||
                    post.pedals.any { it.name.contains(query, ignoreCase = true) }
            matchesTag && matchesQuery
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Gear & Pedalboard Forum",
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = { showShareSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Share Gear",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Share and discuss guitars, amps, pedal chains & knob settings with other players.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "Search song, artist, guitar, or pedal...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Tag Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tags.forEach { tag ->
                    FilterChip(
                        selected = selectedTag == tag,
                        onClick = { selectedTag = tag },
                        label = { Text(text = tag, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            // Setups List Feed
            if (isLoadingSetups) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (filteredSetups.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speaker,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = if (searchQuery.isBlank()) "No gear setups shared yet." else "No matching gear setups found",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Be the first to share your guitar & pedal setup with the community!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (searchQuery.isNotBlank() || selectedTag != "All") {
                            OutlinedButton(
                                onClick = {
                                    searchQuery = ""
                                    selectedTag = "All"
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Reset filters")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredSetups, key = { it.id }) { post ->
                        val isLikedByMe = post.isLikedBy(currentUid)

                        PedalSetupCard(
                            post = post,
                            currentUid = currentUid,
                            isLikedByMe = isLikedByMe,
                            onToggleLike = {
                                if (currentUid.isBlank()) return@PedalSetupCard
                                val gearRef = db.collection("gear_setups").document(post.id)
                                if (isLikedByMe) {
                                    gearRef.update(
                                        "likedBy", FieldValue.arrayRemove(currentUid),
                                        "likesCount", FieldValue.increment(-1)
                                    )
                                } else {
                                    gearRef.update(
                                        "likedBy", FieldValue.arrayUnion(currentUid),
                                        "likesCount", FieldValue.increment(1)
                                    )
                                }
                            },
                            onOpenReplies = {
                                selectedSetupForReplies = post
                            },
                            onShare = {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Gear setup '${post.songTitle}' link copied!")
                                }
                            },
                            onDeleteSetup = {
                                if (post.authorUid == currentUid) {
                                    db.collection("gear_setups").document(post.id).delete()
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Share Setup Bottom Sheet
    if (showShareSheet) {
        ShareSetupBottomSheet(
            onDismiss = { showShareSheet = false },
            onPublish = { song, artist, tone, guitarAmp, pedals, imageUrl, notes ->
                val newGearData = hashMapOf(
                    "songTitle" to song,
                    "artist" to artist,
                    "toneTag" to tone,
                    "guitarAndAmp" to guitarAmp,
                    "pedals" to pedals.map { hashMapOf("name" to it.name, "settings" to it.settings) },
                    "imageUrl" to imageUrl,
                    "notes" to notes,
                    "author" to currentUserName,
                    "authorUid" to currentUid,
                    "likesCount" to 0,
                    "likedBy" to emptyList<String>(),
                    "replyCount" to 0,
                    "createdAt" to System.currentTimeMillis()
                )

                db.collection("gear_setups").add(newGearData)
                    .addOnSuccessListener {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Gear setup shared successfully!")
                        }
                    }
                    .addOnFailureListener { e ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Failed to share gear: ${e.localizedMessage}")
                        }
                    }
                showShareSheet = false
            }
        )
    }

    // Replies & Comments Bottom Sheet
    selectedSetupForReplies?.let { activePost ->
        GearRepliesBottomSheet(
            post = activePost,
            currentUid = currentUid,
            currentUserName = currentUserName,
            db = db,
            onDismiss = { selectedSetupForReplies = null }
        )
    }
}

@Composable
private fun PedalSetupCard(
    post: PedalSetupPost,
    currentUid: String,
    isLikedByMe: Boolean,
    onToggleLike: () -> Unit,
    onOpenReplies: () -> Unit,
    onShare: () -> Unit,
    onDeleteSetup: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (post.artist.isNotBlank()) "${post.songTitle} — ${post.artist}" else post.songTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Shared by ${post.author} • ${post.formattedTime}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = post.toneTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    if (post.authorUid == currentUid && currentUid.isNotBlank()) {
                        IconButton(
                            onClick = onDeleteSetup,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete setup",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Guitar & Amp
            if (post.guitarAndAmp.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = post.guitarAndAmp,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Pedalboard Photo Attachment
            if (!post.imageUrl.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(post.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Pedalboard gear image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Pedal Chain & Knob Settings
            if (post.pedals.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    post.pedals.forEach { pedal ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = pedal.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = pedal.settings,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (post.notes.isNotBlank()) {
                Text(
                    text = post.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f))

            Spacer(modifier = Modifier.height(4.dp))

            // Action bar: Likes, Comments, Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Like Button
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onToggleLike() }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isLikedByMe) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like setup",
                            tint = if (isLikedByMe) PrimaryRed else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${post.likesCount}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isLikedByMe) FontWeight.Bold else FontWeight.Medium,
                            color = if (isLikedByMe) PrimaryRed else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Comments / Replies Button
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenReplies() }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = "Replies",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${post.replyCount} replies",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onShare,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share setup",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShareSetupBottomSheet(
    onDismiss: () -> Unit,
    onPublish: (song: String, artist: String, tone: String, guitarAmp: String, pedals: List<PedalGearItem>, imageUrl: String?, notes: String) -> Unit
) {
    var song by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var tone by remember { mutableStateOf("Overdrive") }
    var guitarAmp by remember { mutableStateOf("") }
    var rawPedalsText by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val toneTags = listOf("Overdrive", "Fuzz", "Chorus", "Ambient", "Clean", "Metal")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Share Gear & Pedalboard Setup",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = song,
                onValueChange = { song = it; errorText = null },
                label = { Text("Song Title / Rig Name *") },
                placeholder = { Text("e.g., Slow Dancing in a Burning Room") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = artist,
                onValueChange = { artist = it },
                label = { Text("Artist (Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Tone Tag Filter Chips
            Text(
                text = "Tone Style",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                toneTags.forEach { tag ->
                    FilterChip(
                        selected = tone == tag,
                        onClick = { tone = tag },
                        label = { Text(text = tag, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            OutlinedTextField(
                value = guitarAmp,
                onValueChange = { guitarAmp = it; errorText = null },
                label = { Text("Guitar & Amp *") },
                placeholder = { Text("e.g., Fender Strat -> Twin Reverb") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = rawPedalsText,
                onValueChange = { rawPedalsText = it },
                label = { Text("Pedal Chain & Settings (Pedal: Setting; ...)") },
                placeholder = { Text("Tube Screamer: Drive 3 · Tone 6; Bluesbreaker: Gain 4") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = imageUrl,
                onValueChange = { imageUrl = it },
                label = { Text("Pedalboard Photo URL (Optional)") },
                placeholder = { Text("https://example.com/gear.jpg") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Playing Notes / Tips") },
                placeholder = { Text("e.g. Roll guitar volume back for clean tone...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            if (errorText != null) {
                Text(
                    text = errorText!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (song.isBlank() || guitarAmp.isBlank()) {
                            errorText = "Please enter both the song title and your guitar/amp."
                        } else {
                            val parsedPedals = rawPedalsText.split(";")
                                .mapNotNull { entry ->
                                    val parts = entry.split(":", limit = 2)
                                    val name = parts.getOrNull(0)?.trim().orEmpty()
                                    if (name.isEmpty()) null
                                    else PedalGearItem(
                                        name = name,
                                        settings = parts.getOrNull(1)?.trim().orEmpty().ifEmpty { "Standard settings" }
                                    )
                                }

                            onPublish(
                                song.trim(),
                                artist.trim(),
                                tone,
                                guitarAmp.trim(),
                                parsedPedals,
                                imageUrl.trim().ifBlank { null },
                                notes.trim()
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Publish Setup")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GearRepliesBottomSheet(
    post: PedalSetupPost,
    currentUid: String,
    currentUserName: String,
    db: FirebaseFirestore,
    onDismiss: () -> Unit
) {
    var replies by remember { mutableStateOf<List<GearReply>>(emptyList()) }
    var isLoadingReplies by remember { mutableStateOf(true) }
    var replyInput by remember { mutableStateOf("") }
    var replyError by remember { mutableStateOf<String?>(null) }

    // Real-time listener for gear setup replies
    DisposableEffect(post.id) {
        val listener = db.collection("gear_setups")
            .document(post.id)
            .collection("replies")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                isLoadingReplies = false
                if (error != null || snapshot == null) return@addSnapshotListener

                val newReplies = snapshot.documents.mapNotNull { doc ->
                    try {
                        @Suppress("UNCHECKED_CAST")
                        val likedByList = (doc.get("likedBy") as? List<String>) ?: emptyList()
                        GearReply(
                            id = doc.id,
                            author = doc.getString("author") ?: "Anonymous",
                            authorUid = doc.getString("authorUid") ?: "",
                            content = doc.getString("content") ?: "",
                            createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                            likesCount = (doc.getLong("likesCount") ?: 0L).toInt(),
                            likedBy = likedByList
                        )
                    } catch (e: Exception) {
                        null
                    }
                }
                replies = newReplies
            }

        onDispose {
            listener.remove()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
        ) {
            Text(
                text = "Gear Discussion & Questions",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Summary of Original Gear Setup
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "${post.songTitle} (${post.guitarAndAmp})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Shared by ${post.author} • ${post.toneTag}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Replies List
            if (isLoadingReplies) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (replies.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No questions or comments yet. Ask about this rig!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(replies, key = { it.id }) { reply ->
                        val isReplyLikedByMe = currentUid.isNotBlank() && reply.likedBy.contains(currentUid)

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = reply.author.firstOrNull()?.uppercase() ?: "U",
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                        Text(
                                            text = reply.author,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Text(
                                        text = reply.formattedTime,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = reply.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable {
                                                if (currentUid.isBlank()) return@clickable
                                                val replyRef = db.collection("gear_setups")
                                                    .document(post.id)
                                                    .collection("replies")
                                                    .document(reply.id)

                                                if (isReplyLikedByMe) {
                                                    replyRef.update(
                                                        "likedBy", FieldValue.arrayRemove(currentUid),
                                                        "likesCount", FieldValue.increment(-1)
                                                    )
                                                } else {
                                                    replyRef.update(
                                                        "likedBy", FieldValue.arrayUnion(currentUid),
                                                        "likesCount", FieldValue.increment(1)
                                                    )
                                                }
                                            }
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isReplyLikedByMe) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Like reply",
                                            tint = if (isReplyLikedByMe) PrimaryRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "${reply.likesCount}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isReplyLikedByMe) PrimaryRed else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Reply input bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = replyInput,
                    onValueChange = { replyInput = it; replyError = null },
                    placeholder = { Text("Ask about guitar, amp, or pedal knob settings...") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send)
                )

                IconButton(
                    onClick = {
                        if (replyInput.isNotBlank()) {
                            val text = replyInput.trim()
                            replyInput = ""

                            val newReplyData = hashMapOf(
                                "author" to currentUserName,
                                "authorUid" to currentUid,
                                "content" to text,
                                "createdAt" to System.currentTimeMillis(),
                                "likesCount" to 0,
                                "likedBy" to emptyList<String>()
                            )

                            db.collection("gear_setups")
                                .document(post.id)
                                .collection("replies")
                                .add(newReplyData)

                            db.collection("gear_setups")
                                .document(post.id)
                                .update("replyCount", FieldValue.increment(1))
                        } else {
                            replyError = "Comment cannot be empty."
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send comment",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (replyError != null) {
                Text(
                    text = replyError!!,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                )
            }
        }
    }
}
