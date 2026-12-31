package com.example.otweak.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.otweak.ui.glass.GlassTheme

@Composable
fun LivePhoneMockup(
    styleIndex: Int,
    colorHex: String,
    subColorHex: String,
    alpha: Float,
    modifier: Modifier = Modifier
) {
    val primaryColor = try { Color(android.graphics.Color.parseColor(colorHex)) } catch (e: Exception) { Color.White }.copy(alpha = alpha)
    val secondaryColor = try { Color(android.graphics.Color.parseColor(subColorHex)) } catch (e: Exception) { Color.Gray }.copy(alpha = alpha)

    Box(
        modifier = modifier
            .width(180.dp)
            .height(360.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black)
            .border(4.dp, Color.DarkGray, RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.TopCenter
    ) {
        // Camera punch hole
        Box(
            modifier = Modifier
                .padding(top = 12.dp)
                .size(12.dp)
                .clip(CircleShape)
                .background(Color(0xFF111111))
        )

        // Clock styles
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 40.dp, start = 16.dp, end = 16.dp)
        ) {
            when (styleIndex) {
                0 -> {
                    // Style 1: Large vertical clock, Left aligned
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp, start = 8.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text("08/16\nSun", fontSize = 10.sp, color = primaryColor, fontWeight = FontWeight.SemiBold, lineHeight = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("00", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = primaryColor, lineHeight = 48.sp, modifier = Modifier.offset(y = 8.dp))
                        Text("35", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = secondaryColor, lineHeight = 48.sp)
                    }
                }
                1 -> {
                    // Style 2: Large vertical clock, Left aligned (slightly different font/date format if needed)
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp, start = 8.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text("Sun, Aug 16", fontSize = 10.sp, color = primaryColor, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("00", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = primaryColor, lineHeight = 48.sp, modifier = Modifier.offset(y = 8.dp))
                        Text("36", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = secondaryColor, lineHeight = 48.sp)
                    }
                }
                2 -> {
                    // Style 3: Huge Horizontal clock
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Sun, Aug 16", fontSize = 12.sp, color = primaryColor, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Text("00", fontSize = 40.sp, fontWeight = FontWeight.Normal, color = primaryColor)
                            Text(":", fontSize = 40.sp, fontWeight = FontWeight.Normal, color = primaryColor, modifier = Modifier.offset(y = (-4).dp))
                            Text("35", fontSize = 40.sp, fontWeight = FontWeight.Normal, color = secondaryColor)
                        }
                        
                        // Fake widgets
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.size(32.dp).clip(CircleShape).border(1.dp, Color.Gray, CircleShape), contentAlignment = Alignment.Center) {
                                Text("82%", fontSize = 8.sp, color = Color.Gray)
                            }
                            Box(modifier = Modifier.size(32.dp).clip(CircleShape).border(1.dp, Color.Gray, CircleShape), contentAlignment = Alignment.Center) {
                                Text("28°", fontSize = 8.sp, color = Color.Gray)
                            }
                        }
                    }
                }
                else -> {
                    // Fallback to Style 1
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp, start = 8.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text("08/16\nSun", fontSize = 10.sp, color = primaryColor, fontWeight = FontWeight.SemiBold, lineHeight = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("00", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = primaryColor, lineHeight = 48.sp, modifier = Modifier.offset(y = 8.dp))
                        Text("35", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = secondaryColor, lineHeight = 48.sp)
                    }
                }
            }
        }
    }
}
