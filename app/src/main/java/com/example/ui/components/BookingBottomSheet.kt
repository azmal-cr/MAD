package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.ElectricIndigoDark
import com.example.ui.theme.ElectricIndigoLight
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate850
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.viewmodel.BookingFlowState
import com.example.ui.viewmodel.BookingStep
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingBottomSheet(
    state: BookingFlowState,
    onQuantityChange: (Int) -> Unit,
    onTierChange: (String) -> Unit,
    onUpiIdChange: (String) -> Unit,
    onProceedToPayment: () -> Unit,
    onBackToSeats: () -> Unit,
    onVerifyAndPay: () -> Unit,
    onDismiss: () -> Unit,
    onViewTicket: () -> Unit,
    sheetState: SheetState
) {
    val event = state.event ?: return

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Slate900,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Slate700)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.step == BookingStep.UPI_PAYMENT) {
                    IconButton(
                        onClick = onBackToSeats,
                        modifier = Modifier.testTag("btn_back_to_seats")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Slate200
                        )
                    }
                } else {
                    Box(modifier = Modifier.size(24.dp))
                }

                Text(
                    text = when (state.step) {
                        BookingStep.SELECT_SEATS -> "Select Tickets & Seats"
                        BookingStep.UPI_PAYMENT -> "Live UPI Payment"
                        BookingStep.PROCESSING -> "Processing Transaction"
                        BookingStep.SUCCESS_TICKET -> "Booking Confirmed!"
                    },
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("btn_close_booking_sheet")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Slate400
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Event Mini Header
            Surface(
                color = Slate950,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Slate800, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(ElectricIndigo.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ConfirmationNumber,
                            contentDescription = null,
                            tint = ElectricIndigoLight,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = event.title,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = Slate400,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = event.dateTime,
                                color = Slate400,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Step Content
            when (state.step) {
                BookingStep.SELECT_SEATS -> {
                    SeatSelectionContent(
                        eventPrice = event.price,
                        remainingCapacity = event.remainingCapacity,
                        quantity = state.quantity,
                        selectedTier = state.tier,
                        onQuantityChange = onQuantityChange,
                        onTierChange = onTierChange,
                        onProceed = onProceedToPayment
                    )
                }

                BookingStep.UPI_PAYMENT -> {
                    val unitMultiplier = when (state.tier) {
                        "VIP Backstage Pass" -> 1.5f
                        "Student Pass" -> 0.85f
                        else -> 1.0f
                    }
                    val totalAmount = (event.price * unitMultiplier * state.quantity).toInt()

                    UpiPaymentContent(
                        totalAmount = totalAmount,
                        quantity = state.quantity,
                        tier = state.tier,
                        upiId = state.upiId,
                        onUpiIdChange = onUpiIdChange,
                        onVerifyAndPay = onVerifyAndPay,
                        errorMessage = state.errorMessage
                    )
                }

                BookingStep.PROCESSING -> {
                    ProcessingPaymentContent()
                }

                BookingStep.SUCCESS_TICKET -> {
                    state.completedBooking?.let { booking ->
                        BookingSuccessContent(
                            booking = booking,
                            onViewTicket = onViewTicket
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SeatSelectionContent(
    eventPrice: Int,
    remainingCapacity: Int,
    quantity: Int,
    selectedTier: String,
    onQuantityChange: (Int) -> Unit,
    onTierChange: (String) -> Unit,
    onProceed: () -> Unit
) {
    Column {
        // Dynamic Live Capacity Tracker
        Surface(
            color = Slate850,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, EmeraldSuccess.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(EmeraldSuccess, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "LIVE CAPACITY TRACKER",
                        color = EmeraldLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }

                Text(
                    text = "$remainingCapacity tickets available",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "CHOOSE TIER",
            color = Slate400,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        val tiers = listOf(
            TierOption("Standard Pass", "Standard seating & festival entry", eventPrice),
            TierOption("VIP Backstage Pass", "Priority entry + artist lounge access", (eventPrice * 1.5).toInt()),
            TierOption("Student Pass", "Valid student ID required at gate", (eventPrice * 0.85).toInt())
        )

        tiers.forEach { tier ->
            val isSelected = selectedTier == tier.name
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isSelected) ElectricIndigo.copy(alpha = 0.15f) else Slate850)
                    .border(
                        1.5.dp,
                        if (isSelected) ElectricIndigo else Slate800,
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { onTierChange(tier.name) }
                    .padding(14.dp)
                    .testTag("tier_option_${tier.name.replace(" ", "_")}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tier.name,
                            color = if (isSelected) Color.White else Slate200,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tier.description,
                            color = Slate400,
                            fontSize = 11.sp
                        )
                    }

                    Text(
                        text = "₹${tier.price}",
                        color = if (isSelected) EmeraldLight else Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quantity Stepper
        Text(
            text = "NUMBER OF PASSES",
            color = Slate400,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Slate850)
                .border(1.dp, Slate800, RoundedCornerShape(14.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "$quantity ${if (quantity == 1) "Ticket" else "Tickets"}",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Max 10 per booking",
                    color = Slate400,
                    fontSize = 11.sp
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Minus Button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (quantity > 1) Slate700 else Slate800)
                        .clickable(enabled = quantity > 1) {
                            onQuantityChange(quantity - 1)
                        }
                        .testTag("btn_quantity_minus"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Decrease",
                        tint = if (quantity > 1) Color.White else Slate600,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = "$quantity",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                // Plus Button
                val canAdd = quantity < remainingCapacity && quantity < 10
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (canAdd) ElectricIndigo else Slate800)
                        .clickable(enabled = canAdd) {
                            onQuantityChange(quantity + 1)
                        }
                        .testTag("btn_quantity_plus"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Increase",
                        tint = if (canAdd) Color.White else Slate600,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Price Calculation Summary
        val selectedTierPrice = tiers.firstOrNull { it.name == selectedTier }?.price ?: eventPrice
        val total = selectedTierPrice * quantity

        Surface(
            color = Slate950,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Slate800, RoundedCornerShape(14.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Ticket Cost ($quantity × ₹$selectedTierPrice)", color = Slate400, fontSize = 13.sp)
                    Text("₹$total", color = Slate200, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Convenience Fee", color = Slate400, fontSize = 13.sp)
                    Text("FREE (₹0)", color = EmeraldLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Slate800))
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total Payable", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("₹$total", color = EmeraldLight, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onProceed,
            colors = ButtonDefaults.buttonColors(containerColor = ElectricIndigo),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("btn_proceed_to_upi")
        ) {
            Text(
                text = "Proceed to UPI Payment • ₹$total",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun UpiPaymentContent(
    totalAmount: Int,
    quantity: Int,
    tier: String,
    upiId: String,
    onUpiIdChange: (String) -> Unit,
    onVerifyAndPay: () -> Unit,
    errorMessage: String?
) {
    // 5-minute live countdown timer
    var timeLeftSeconds by remember { mutableIntStateOf(299) }
    LaunchedEffect(Unit) {
        while (timeLeftSeconds > 0) {
            delay(1000)
            timeLeftSeconds--
        }
    }
    val minutes = timeLeftSeconds / 60
    val seconds = timeLeftSeconds % 60
    val formattedTime = String.format("%02d:%02d", minutes, seconds)

    val dynamicUpiUrl = "upi://pay?pa=eventhub@okaxis&pn=EventHub&am=$totalAmount&cu=INR&tn=EventHubPass-$quantity"

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Countdown banner
        Surface(
            color = Slate850,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = EmeraldSuccess,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "NPCI 256-BIT ENCRYPTED UPI",
                        color = Slate200,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }

                Text(
                    text = "Expires: $formattedTime",
                    color = EmeraldLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // UPI QR Code Section
        Surface(
            color = Slate950,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Slate800, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Scan to Pay with Any UPI App",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "GPay • PhonePe • Paytm • CRED • BHIM",
                    color = Slate400,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // High-contrast QR Canvas
                QrCodeCanvas(
                    data = dynamicUpiUrl,
                    size = 170.dp,
                    moduleColor = Slate950,
                    backgroundColor = Color.White
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Slate850)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "UPI ID: ",
                        color = Slate400,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "eventhub@okaxis",
                        color = ElectricIndigoLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // OR Divider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f).height(1.dp).background(Slate800))
            Text(
                text = " OR ENTER UPI ID ",
                color = Slate400,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Box(modifier = Modifier.weight(1f).height(1.dp).background(Slate800))
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Manual UPI Input
        OutlinedTextField(
            value = upiId,
            onValueChange = onUpiIdChange,
            placeholder = { Text("e.g. mobile@upi or user@okaxis", color = Slate600, fontSize = 13.sp) },
            label = { Text("Your UPI Virtual ID", color = Slate400, fontSize = 12.sp) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = ElectricIndigo,
                    modifier = Modifier.size(18.dp)
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Slate950,
                unfocusedContainerColor = Slate950,
                focusedBorderColor = ElectricIndigo,
                unfocusedBorderColor = Slate700,
                focusedTextColor = Color.White,
                unfocusedTextColor = Slate200
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("input_upi_id"),
            singleLine = true
        )

        // Quick UPI chips
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("user@okaxis", "alex@okhdfcbank", "priya@ibl").forEach { preset ->
                Text(
                    text = preset,
                    color = Slate400,
                    fontSize = 10.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Slate850)
                        .clickable { onUpiIdChange(preset) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = errorMessage,
                color = Color(0xFFEF4444),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Verify & Pay Button
        Button(
            onClick = onVerifyAndPay,
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("btn_verify_and_pay_upi")
        ) {
            Text(
                text = "Verify & Pay ₹$totalAmount",
                color = Color.Black,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun ProcessingPaymentContent() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(
            color = EmeraldSuccess,
            strokeWidth = 3.dp,
            modifier = Modifier.size(54.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Connecting to UPI Gateway...",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Deducting capacity and generating verified digital pass",
            color = Slate400,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BookingSuccessContent(
    booking: com.example.data.model.BookingEntity,
    onViewTicket: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(EmeraldSuccess.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Success",
                tint = EmeraldSuccess,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Booking Confirmed!",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Your digital pass is ready for venue entry",
            color = Slate400,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Mini Pass Card
        Surface(
            color = Slate950,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, EmeraldSuccess.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PASS CODE",
                        color = Slate400,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = booking.bookingCode,
                        color = EmeraldLight,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                QrCodeCanvas(
                    data = booking.qrData,
                    size = 140.dp,
                    moduleColor = Slate950,
                    backgroundColor = Color.White
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "${booking.ticketQuantity} × ${booking.tier}",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Total Paid: ₹${booking.totalPaid}",
                    color = Slate400,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onViewTicket,
            colors = ButtonDefaults.buttonColors(containerColor = ElectricIndigo),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("btn_view_full_ticket")
        ) {
            Text(
                text = "View in My Bookings",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private data class TierOption(
    val name: String,
    val description: String,
    val price: Int
)
