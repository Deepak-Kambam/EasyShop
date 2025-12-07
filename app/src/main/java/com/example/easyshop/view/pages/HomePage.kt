package com.example.easyshop.view.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easyshop.components.BannerView
import com.example.easyshop.components.CategoryView
import com.example.easyshop.components.HeaderView

@Composable
fun HomePage(modifier : Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize()
            .padding(15.dp)
    ) {
        HeaderView(modifier)
        Spacer(Modifier.height(19.dp))
        BannerView(modifier)
        Spacer(Modifier.height(19.dp))
        Text(text = "Categories"
            , fontWeight = FontWeight.Bold
            , fontSize = 18.sp)
        Spacer(Modifier.height(15.dp))
        CategoryView(modifier)
        Spacer(Modifier.height(19.dp))
    }
}