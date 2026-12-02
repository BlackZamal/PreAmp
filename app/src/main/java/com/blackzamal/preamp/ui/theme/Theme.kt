package com.blackzamal.preamp.ui.theme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
@Composable fun PreAmpTheme(content: @Composable () -> Unit){ MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFFFF7A1A),background=Color(0xFF090A0D),surface=Color(0xFF17191F),onPrimary=Color.Black),content=content) }
