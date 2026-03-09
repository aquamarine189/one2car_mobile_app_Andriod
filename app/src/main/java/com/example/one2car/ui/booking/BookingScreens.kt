package com.example.one2car.ui.booking

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.one2car.data.model.DealerBooking
import com.example.one2car.data.model.UserBooking

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealerBookingScreen(
    viewModel: BookingViewModel,
    dealerId: Int,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {}
) {
    val bookings by viewModel.dealerBookings.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var bookingToCancel by remember { mutableStateOf<DealerBooking?>(null) }

    LaunchedEffect(dealerId) {
        viewModel.fetchDealerBookings(dealerId)
    }

    LaunchedEffect(message) {
        message?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearMessage()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "รายการจองที่เข้ามา",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8F9FA))
        ) {
            when {
                loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                bookings.isEmpty() -> {
                    Text(
                        text = "ไม่มีรายการจองในขณะนี้",
                        color = Color.Gray,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(bookings, key = { it.bookingId }) { booking ->
                            DealerBookingItem(
                                booking = booking,
                                onComplete = { viewModel.completeBooking(booking.bookingId, dealerId) },
                                onCancelClick = { bookingToCancel = booking },
                                onContact = {
                                    Toast.makeText(
                                        context,
                                        "เบอร์โทรศัพท์ลูกค้า: ${booking.customerPhone}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    bookingToCancel?.let { booking ->
        AlertDialog(
            onDismissRequest = { bookingToCancel = null },
            title = { Text("ยืนยันการยกเลิกการจอง") },
            text = {
                Text(
                    "คุณต้องการยกเลิกการจองรถ ${booking.brandName ?: ""} ${booking.model} ของคุณ ${booking.firstName} ใช่หรือไม่?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.cancelBooking(booking.bookingId, dealerId = dealerId)
                        bookingToCancel = null
                    }
                ) {
                    Text("ยืนยันการยกเลิก", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingToCancel = null }) {
                    Text("ย้อนกลับ")
                }
            }
        )
    }
}

@Composable
fun DealerBookingItem(
    booking: DealerBooking,
    onComplete: () -> Unit,
    onCancelClick: () -> Unit,
    onContact: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFEEEEEE))
            ) {
                if (!booking.thumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = booking.thumbnailUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("ไม่มีรูปภาพ", color = Color.Gray)
                    }
                }

                val badgeColor = when (booking.status.lowercase()) {
                    "pending" -> Color.Gray
                    "completed" -> Color(0xFF2E7D32)
                    "canceled", "cancelled" -> Color(0xFFC62828)
                    else -> Color.DarkGray
                }

                Surface(
                    modifier = Modifier.padding(8.dp),
                    color = badgeColor.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = booking.status.lowercase(),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // กล่องรายละเอียดรถแบบกดเพื่อขยาย
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFDDDDDD), RoundedCornerShape(4.dp))
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "รายละเอียดรถ",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.DarkGray,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = if (expanded) "▲" else "▼",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                AnimatedVisibility(visible = expanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text("ยี่ห้อ: ${booking.brandName ?: "-"}", fontSize = 13.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(4.dp))

                        Text("รุ่น: ${booking.model}", fontSize = 13.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(4.dp))

                        Text("ปี: ${booking.year ?: "-"}", fontSize = 13.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(4.dp))

                        Text("ราคา: ${booking.price ?: "-"} บาท", fontSize = 13.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(4.dp))

                        Text("เลขไมล์: ${booking.mileage ?: "-"}", fontSize = 13.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(4.dp))

                        Text("เกียร์: ${booking.transmission ?: "-"}", fontSize = 13.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(4.dp))

                        Text("เชื้อเพลิง: ${booking.fuelType ?: "-"}", fontSize = 13.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(4.dp))

                        Text("สี: ${booking.color ?: "-"}", fontSize = 13.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(4.dp))

                        Text("ความจุเครื่องยนต์: ${booking.engineCapacity ?: "-"}", fontSize = 13.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(4.dp))

                        Text("สถานะรถ: ${booking.carStatus ?: "-"}", fontSize = 13.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(4.dp))

                        Text("รายละเอียด: ${booking.description ?: "-"}", fontSize = 13.sp, color = Color.DarkGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFDDDDDD))
                    .padding(10.dp)
            ) {
                Text(
                    text = "ชื่อผู้ซื้อ: ${booking.firstName} ${booking.lastName} • วันที่จอง: ${booking.bookingDate}",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onComplete,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(0.dp),
                    enabled = booking.status.lowercase() == "pending"
                ) {
                    Text("completed", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onCancelClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(0.dp),
                    enabled = booking.status.lowercase() == "pending"
                ) {
                    Text("cancelled", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onContact,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBC02D)),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        "contact",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserBookingScreen(
    viewModel: BookingViewModel,
    userId: Int,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {}
) {
    val bookings by viewModel.userBookings.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(userId) {
        viewModel.fetchUserBookings(userId)
    }

    LaunchedEffect(message) {
        message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "ประวัติการจองของฉัน",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8F9FA))
        ) {
            when {
                loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                bookings.isEmpty() -> {
                    Text(
                        text = "ยังไม่มีประวัติการจอง",
                        color = Color.Gray,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(bookings, key = { it.bookingId }) { booking ->
                            UserBookingItem(
                                booking = booking,
                                onCancel = { viewModel.cancelBooking(booking.bookingId, userId = userId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UserBookingItem(
    booking: UserBooking,
    onCancel: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .height(IntrinsicSize.Min)
        ) {
            if (!booking.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = booking.thumbnailUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFEEEEEE)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("ไม่มีรูป", color = Color.Gray, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${booking.brandName} ${booking.model}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "ราคา: ${booking.price}",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Text(
                    text = "วันที่จอง: ${booking.bookingDate}",
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                val statusColor = when (booking.status.lowercase()) {
                    "pending" -> Color.Gray
                    "completed" -> Color(0xFF2E7D32)
                    "canceled", "cancelled" -> Color(0xFFC62828)
                    else -> Color.Black
                }

                Text(
                    text = "สถานะ: ${booking.status}",
                    color = statusColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            if (booking.status.lowercase() == "pending") {
                Box(
                    modifier = Modifier.fillMaxHeight(),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    TextButton(onClick = onCancel) {
                        Text("ยกเลิก", color = Color.Red)
                    }
                }
            }
        }
    }
}