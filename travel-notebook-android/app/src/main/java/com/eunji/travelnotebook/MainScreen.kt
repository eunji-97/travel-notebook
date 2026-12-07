package com.eunji.travelnotebook

import android.icu.text.SymbolTable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Paper = Color(0xFFF8F8F3)
private val Ink = Color(0xFF26342D)
private val Leaf = Color(0xFF52745B)

@Composable
fun MainScreen(user: AuthenticatedUser) {
    var selectedTab by remember { mutableStateOf(MenuItem.MAP) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selectedTab) {
                MenuItem.MAP -> SimpleTabContent(
                    title = "나의 여행 지도",
                    description = "기록한 여행 장소를 지도에서 확인해요"
                )
                MenuItem.RECORDS -> SimpleTabContent(
                    title = "여행 기록",
                    description = "여행에서 만난 순간을 모아보세요"
                )
                MenuItem.SETTINGS -> SimpleTabContent(
                    title = "내 정보",
                    description = "${user.nickname}님의 여행수첩"
                )

                MenuItem.FRIENDS -> SimpleTabContent(
                    title = "친구",
                    description = "친구와 여행 기록을 나눠보세요"
                )
            }
        }

        Menu (
            selectedItem = selectedTab,
            onItemSelected = { selectedTab = it }
        )
    }
}

enum class MenuItem(val label: String, val iconRes: Int) {
    MAP("지도", R.drawable.ic_map),
    RECORDS("기록", R.drawable.ic_book),
    FRIENDS("친구", R.drawable.ic_users),
    SETTINGS("설정", R.drawable.ic_settings)
}

@Composable
private fun SimpleTabContent(title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(description, color = Color(0xFF788078), fontSize = 14.sp)
    }
}

@Composable
private fun HomeContent(user: AuthenticatedUser) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("HOME", color = Leaf, fontSize = 11.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(6.dp))
                Text("안녕하세요, ${user.nickname}님", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("나의 여행 지도", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("다녀온 곳을 한눈에 모아봐요", color = Color(0xFF788078), fontSize = 13.sp)
                    }
                    Text("0곳", color = Leaf, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(14.dp))
                Image(
                    painter = painterResource(R.drawable.map),
                    contentDescription = "여행 기록 지도",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            }
        }

        Spacer(Modifier.height(26.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("여행 기록", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text("전체 보기  ›", color = Leaf, fontSize = 13.sp)
        }

        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFFEFEFE7)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("✈", fontSize = 30.sp)
                Spacer(Modifier.height(10.dp))
                Text("첫 여행을 기록해 볼까요?", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(5.dp))
                Text("여행의 순간을 차곡차곡 모아보세요", color = Color(0xFF788078), fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Leaf)
        ) {
            Text("+  여행 기록 시작하기", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(20.dp))
    }
}
