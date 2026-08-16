package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EventEntity
import com.example.ui.theme.AmberVibe
import com.example.ui.theme.CrimsonSoldOut
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.ElectricIndigoLight
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate850
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import com.example.ui.theme.SurfaceBorder
import com.example.ui.viewmodel.CreateEventState
import com.example.ui.viewmodel.OrganizerAnalytics

val CATEGORIES_LIST = listOf(
    "Tech Symposium",
    "Live Concert",
    "Workshop & Hackathon",
    "Stand-up Comedy",
    "Theater & Arts",
    "Sports & Gaming"
)

val VIBE_OPTIONS = listOf(
    "🔥 High Energy",
    "💡 Tech & Innovation",
    "🎶 Acoustic Chill",
    "⚡ Fast Paced",
    "😂 Non-Stop Laughs",
    "🌟 Exclusive VIP"
)

val PRESET_IMAGES = listOf(
    PresetImage("Tech & AI", "https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=800&auto=format&fit=crop&q=80"),
    PresetImage("Concert", "https://images.unsplash.com/photo-1501386761578-eac5c94b800a?w=800&auto=format&fit=crop&q=80"),
    PresetImage("Hackathon", "https://images.unsplash.com/photo-1515187029135-18ee286d815b?w=800&auto=format&fit=crop&q=80"),
    PresetImage("Standup Comedy", "https://images.unsplash.com/photo-1585699324551-f6c309eedeca?w=800&auto=format&fit=crop&q=80"),
    PresetImage("Esports", "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=800&auto=format&fit=crop&q=80")
)

data class PresetImage(val title: String, val url: String)

@Composable
fun OrganizerDashboardScreen(
    analytics: OrganizerAnalytics,
    events: List<EventEntity>,
    createEventState: CreateEventState,
    onToggleForm: (Boolean) -> Unit,
    onUpdateField: (
        title: String?,
        category: String?,
        dateTime: String?,
        venue: String?,
        city: String?,
        totalCapacity: String?,
        price: String?,
        imageUrl: String?,
        vibe: String?,
        description: String?,
        matchScore: Int?
    ) -> Unit,
    onPublishEvent: () -> Unit,
    onDeleteEvent: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Slate950)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            // Dashboard Header Banner
            Surface(
                color = Slate900,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SurfaceBorder, RoundedCornerShape(20.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "ORGANIZER CONTROL CENTER",
                                color = ElectricIndigoLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Real-Time Event Operations",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElectricIndigo.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "LIVE SYNC ON",
                            color = EmeraldLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Live Analytics Grid
        item {
            Text(
                text = "LIVE ANALYTICS & REVENUE",
                color = Slate400,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnalyticsCard(
                        title = "Live Tickets Sold",
                        value = "${analytics.totalTicketsSold}",
                        subtext = "Across all active events",
                        icon = Icons.Default.ConfirmationNumber,
                        iconTint = ElectricIndigoLight,
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsCard(
                        title = "Remaining Capacity",
                        value = "${analytics.remainingCapacity}",
                        subtext = "Live available inventory",
                        icon = Icons.Default.EventSeat,
                        iconTint = EmeraldLight,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnalyticsCard(
                        title = "Total Revenue",
                        value = "₹${analytics.totalRevenue}",
                        subtext = "Gross ticket volume",
                        icon = Icons.Default.CurrencyRupee,
                        iconTint = EmeraldSuccess,
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsCard(
                        title = "Active Events",
                        value = "${analytics.activeEventsCount}",
                        subtext = "Published to User Feed",
                        icon = Icons.Default.Analytics,
                        iconTint = AmberVibe,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Event Creator Section
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Slate900),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, if (createEventState.isFormOpen) ElectricIndigo else SurfaceBorder, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleForm(!createEventState.isFormOpen) },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(ElectricIndigo, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (createEventState.isFormOpen) Icons.Default.Close else Icons.Default.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Create & Publish Live Event",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Instantly pushes to user discovery feed",
                                    color = Slate400,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Icon(
                            imageVector = if (createEventState.isFormOpen) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = Slate400
                        )
                    }

                    // Expandable Form
                    AnimatedVisibility(
                        visible = createEventState.isFormOpen,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Event Title
                            OutlinedTextField(
                                value = createEventState.title,
                                onValueChange = { onUpdateField(it, null, null, null, null, null, null, null, null, null, null) },
                                label = { Text("Event Title", color = Slate400) },
                                placeholder = { Text("e.g. NextGen AI & Cloud Symposium 2026", color = Slate600) },
                                colors = formTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("input_event_title"),
                                singleLine = true
                            )

                            // Category Selector
                            CategoryDropdown(
                                selectedCategory = createEventState.category,
                                onCategorySelected = { onUpdateField(null, it, null, null, null, null, null, null, null, null, null) }
                            )

                            // Date & Time
                            OutlinedTextField(
                                value = createEventState.dateTime,
                                onValueChange = { onUpdateField(null, null, it, null, null, null, null, null, null, null, null) },
                                label = { Text("Live Date & Time", color = Slate400) },
                                placeholder = { Text("e.g. Aug 28, 2026 • 06:30 PM", color = Slate600) },
                                leadingIcon = {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = ElectricIndigoLight, modifier = Modifier.size(18.dp))
                                },
                                colors = formTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("input_event_datetime"),
                                singleLine = true
                            )

                            // Venue & City
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = createEventState.venue,
                                    onValueChange = { onUpdateField(null, null, null, it, null, null, null, null, null, null, null) },
                                    label = { Text("Venue", color = Slate400) },
                                    placeholder = { Text("IIT Research Park", color = Slate600) },
                                    leadingIcon = {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = EmeraldLight, modifier = Modifier.size(18.dp))
                                    },
                                    colors = formTextFieldColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1.2f).testTag("input_event_venue"),
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = createEventState.city,
                                    onValueChange = { onUpdateField(null, null, null, null, it, null, null, null, null, null, null) },
                                    label = { Text("City, State", color = Slate400) },
                                    placeholder = { Text("Chennai, TN", color = Slate600) },
                                    colors = formTextFieldColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).testTag("input_event_city"),
                                    singleLine = true
                                )
                            }

                            // Capacity & Price
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = createEventState.totalCapacity,
                                    onValueChange = { onUpdateField(null, null, null, null, null, it, null, null, null, null, null) },
                                    label = { Text("Ticket Capacity", color = Slate400) },
                                    placeholder = { Text("150", color = Slate600) },
                                    leadingIcon = {
                                        Icon(Icons.Default.EventSeat, contentDescription = null, tint = AmberVibe, modifier = Modifier.size(18.dp))
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = formTextFieldColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).testTag("input_event_capacity"),
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = createEventState.price,
                                    onValueChange = { onUpdateField(null, null, null, null, null, null, it, null, null, null, null) },
                                    label = { Text("Price (₹)", color = Slate400) },
                                    placeholder = { Text("499", color = Slate600) },
                                    leadingIcon = {
                                        Icon(Icons.Default.CurrencyRupee, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = formTextFieldColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).testTag("input_event_price"),
                                    singleLine = true
                                )
                            }

                            // Vibe Selector Chips
                            Text(
                                text = "VIBE RADAR TAG",
                                color = Slate400,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(VIBE_OPTIONS) { vibe ->
                                    val isSelected = createEventState.vibe == vibe
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) AmberVibe.copy(alpha = 0.2f) else Slate850)
                                            .border(1.dp, if (isSelected) AmberVibe else Slate700, RoundedCornerShape(8.dp))
                                            .clickable { onUpdateField(null, null, null, null, null, null, null, null, vibe, null, null) }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = vibe,
                                            color = if (isSelected) AmberVibe else Slate200,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }

                            // Preset Image Banner Selector
                            Text(
                                text = "BANNER PRESETS (OR CUSTOM IMAGE URL)",
                                color = Slate400,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(PRESET_IMAGES) { preset ->
                                    val isSelected = createEventState.imageUrl == preset.url
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) ElectricIndigo.copy(alpha = 0.25f) else Slate850)
                                            .border(1.dp, if (isSelected) ElectricIndigo else Slate700, RoundedCornerShape(8.dp))
                                            .clickable { onUpdateField(null, null, null, null, null, null, null, preset.url, null, null, null) }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = preset.title,
                                            color = if (isSelected) ElectricIndigoLight else Slate200,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            // Description
                            OutlinedTextField(
                                value = createEventState.description,
                                onValueChange = { onUpdateField(null, null, null, null, null, null, null, null, null, it, null) },
                                label = { Text("Event Description", color = Slate400) },
                                placeholder = { Text("Provide details, guest speakers, performance lineup...", color = Slate600) },
                                colors = formTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("input_event_description"),
                                minLines = 2,
                                maxLines = 4
                            )

                            if (createEventState.formError != null) {
                                Text(
                                    text = createEventState.formError,
                                    color = CrimsonSoldOut,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            // Publish Button
                            Button(
                                onClick = onPublishEvent,
                                enabled = !createEventState.isSubmitting,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricIndigo),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("btn_publish_event")
                            ) {
                                if (createEventState.isSubmitting) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Publish,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Publish Event to Live Feed",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Organizer's Live Events Section
        item {
            Text(
                text = "YOUR PUBLISHED EVENTS (${events.size})",
                color = Slate400,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        if (events.isEmpty()) {
            item {
                Surface(
                    color = Slate900,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.EventSeat,
                            contentDescription = null,
                            tint = Slate600,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No events published yet",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Use the form above to launch your first real-time event!",
                            color = Slate400,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        } else {
            items(events, key = { it.id }) { event ->
                OrganizerEventCard(
                    event = event,
                    onDelete = { onDeleteEvent(event.id) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun OrganizerEventCard(
    event: EventEntity,
    onDelete: () -> Unit
) {
    Surface(
        color = Slate900,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SurfaceBorder, RoundedCornerShape(16.dp))
            .testTag("organizer_event_card_${event.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (event.isSoldOut) CrimsonSoldOut.copy(alpha = 0.2f)
                                else EmeraldSuccess.copy(alpha = 0.2f)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (event.isSoldOut) "SOLD OUT" else "🔴 LIVE NOW",
                            color = if (event.isSoldOut) CrimsonSoldOut else EmeraldLight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = event.category,
                        color = Slate400,
                        fontSize = 11.sp
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp).testTag("btn_delete_event_${event.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Event",
                        tint = CrimsonSoldOut,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = event.title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${event.dateTime} • ${event.venue}, ${event.city}",
                color = Slate400,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Capacity Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${event.soldCount} of ${event.totalCapacity} Sold (${(event.occupancyPercentage * 100).toInt()}%)",
                    color = Slate200,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Revenue: ₹${event.soldCount * event.price}",
                    color = EmeraldLight,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { event.occupancyPercentage },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (event.isSoldOut) CrimsonSoldOut else EmeraldSuccess,
                trackColor = Slate800
            )
        }
    }
}

@Composable
private fun AnalyticsCard(
    title: String,
    value: String,
    subtext: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Slate900,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .border(1.dp, SurfaceBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = Slate400,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(iconTint.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtext,
                color = Slate400,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun CategoryDropdown(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedCategory,
            onValueChange = {},
            readOnly = true,
            label = { Text("Event Category", color = Slate400) },
            leadingIcon = {
                Icon(Icons.Default.Category, contentDescription = null, tint = ElectricIndigo, modifier = Modifier.size(18.dp))
            },
            trailingIcon = {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Slate400)
                }
            },
            colors = formTextFieldColors(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Slate900).border(1.dp, Slate800)
        ) {
            CATEGORIES_LIST.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category, color = Slate200) },
                    onClick = {
                        onCategorySelected(category)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun formTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Slate950,
    unfocusedContainerColor = Slate950,
    focusedBorderColor = ElectricIndigo,
    unfocusedBorderColor = Slate700,
    focusedTextColor = Color.White,
    unfocusedTextColor = Slate200,
    cursorColor = ElectricIndigo
)
