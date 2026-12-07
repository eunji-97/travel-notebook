package com.eunji.travelnotebook

import androidx.compose.foundation.Image
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size

/** 앱 하단의 메인 메뉴를 표시하는 재사용 가능한 컴포넌트입니다. */
@Composable
fun Menu(
    selectedItem: MenuItem,
    onItemSelected: (MenuItem) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        contentColor = Color(0xFF52745B),
        tonalElevation = 4.dp
    ) {
        MenuItem.entries.forEach { item ->
            NavigationBarItem(
                selected = selectedItem == item,
                onClick = { onItemSelected(item) },
                icon = {
                    Image(
                        painter = painterResource(item.iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                },
                label = { Text(item.label) }
            )
        }
    }
}
