package com.example.easyshop.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.tbuonomo.viewpagerdotsindicator.compose.DotsIndicator
import com.tbuonomo.viewpagerdotsindicator.compose.model.DotGraphic
import com.tbuonomo.viewpagerdotsindicator.compose.type.BalloonIndicatorType

@Composable
fun BannerView(modifier : Modifier = Modifier) {

    var bannerList by remember { mutableStateOf<List<String>>(emptyList())}
    val pagerState = rememberPagerState(0) {
        bannerList.size
    }

    LaunchedEffect(Unit) {
        Firebase.firestore.collection("data")
            .document("banners").get()
            .addOnCompleteListener(){
                bannerList = it.result?.get("urls") as List<String>
            }
    }

    HorizontalPager(state = pagerState, pageSpacing = 33.dp)
    {
        AsyncImage(model = bannerList[it]
            , contentDescription = null
        , modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(9.dp)))
    }

    Spacer(Modifier.height(9.dp))

    DotsIndicator(
        dotCount = bannerList.size,
        type = BalloonIndicatorType(DotGraphic(
            color = MaterialTheme.colorScheme.primary,
            size = 7.dp,
        )),
        pagerState = pagerState
    )
}