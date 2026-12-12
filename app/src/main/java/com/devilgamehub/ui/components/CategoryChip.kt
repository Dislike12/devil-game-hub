package com.devilgamehub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devilgamehub.data.model.Category
import com.devilgamehub.ui.theme.*

@Composable
fun CategoryChip(
    category: Category,
    isSelected: Boolean,
    onSelect: (Category) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) {
                    Brush.horizontalGradient(listOf(NeonCyan, NeonBlue))
                } else {
                    Brush.horizontalGradient(listOf(SurfaceDark, SurfaceLightDark))
                }
            )
            .border(
                width = 1.dp,
                color = if (isSelected) NeonCyan else SurfaceBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onSelect(category) }
            .padding(horizontal = 18.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = category.name,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
            color = if (isSelected) VoidBlack else TextPrimary
        )
    }
}
