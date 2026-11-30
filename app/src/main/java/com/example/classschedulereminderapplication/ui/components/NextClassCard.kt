package com.example.classschedulereminderapplication.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.model.ClassItem

/** Blue "Next class" countdown card at the top of Home. Tap it to open the class. */
@Composable
fun NextClassCard(
    item: ClassItem,
    minutesUntilStart: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val shape = RoundedCornerShape(16.dp)
    val colors = MaterialTheme.colorScheme
    val ink = colors.onPrimary // white in light mode, dark navy in dark mode

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, shape)
            .clip(shape)
            .background(colors.primary)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.home_next_class).uppercase(),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                ),
                color = ink.copy(alpha = 0.8f)
            )
            Text(
                text = stringResource(R.string.home_starts_in, minutesUntilStart),
                style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                color = ink,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(ink.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
        Text(
            text = item.name,
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp, lineHeight = 28.sp),
            color = ink
        )
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            DetailWithIcon(icon = AppIcons.Clock, text = item.time, ink = ink)
            DetailWithIcon(icon = AppIcons.MapPin, text = item.room, ink = ink)
        }
    }
}

@Composable
private fun DetailWithIcon(icon: ImageVector, text: String, ink: Color) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = ink
        )
        Text(
            text = text,
            style = TextStyle(fontSize = 13.sp),
            color = ink
        )
    }
}