package com.example.easyshop.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.text.font.FontWeight.Companion.SemiBold
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.easyshop.AppUtil
import com.example.easyshop.model.ProductModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.firestore
import com.tbuonomo.viewpagerdotsindicator.compose.DotsIndicator
import com.tbuonomo.viewpagerdotsindicator.compose.model.DotGraphic
import com.tbuonomo.viewpagerdotsindicator.compose.type.ShiftIndicatorType

@Composable
fun ProductsDetailsPage(modifier: Modifier = Modifier, productId: String) {
    var product by remember {
        mutableStateOf(ProductModel())
    }
    val pagerState = rememberPagerState(0) {
        product.images.size
    }
    val context = LocalContext.current
    var isSelected by remember {
        mutableStateOf(false)
    }
    val uid = FirebaseAuth.getInstance().currentUser?.uid

    // Load initial favourite state from Firestore
    LaunchedEffect(productId) {
        if (uid != null) {
            Firebase.firestore.collection("users").document(uid).get()
                .addOnSuccessListener {
                    val favs = it.get("favourites") as? List<String> ?: emptyList()
                    isSelected = favs.contains(productId)
                }
        }
    }


    LaunchedEffect(Unit) {
        Firebase.firestore.collection("data").document("stock")
            .collection("products").document(productId).get()
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    var result = it.result.toObject(ProductModel :: class.java)
                    if (result != null) {
                        product = result
                    }
                }
            }
    }

    Column (
        modifier = modifier
            .padding(16.dp).fillMaxSize().verticalScroll(rememberScrollState())
    ){
        Text(
            text = product.title,
            fontWeight = Bold,
            fontSize = 28.sp,
            modifier = Modifier.padding(8.dp)
        )

        Spacer(Modifier.height(13.dp))

        HorizontalPager(state = pagerState, pageSpacing = 33.dp)
        {
            AsyncImage(model = product.images.get(it)
            , contentDescription = null
            , modifier = Modifier.height(350.dp).fillMaxWidth()
            .clip(RoundedCornerShape(9.dp)))
        }

        Spacer(Modifier.height(7.dp))

        DotsIndicator(
            dotCount = product.images.size,
            type = ShiftIndicatorType(DotGraphic(
                color = MaterialTheme.colorScheme.primary,
                size = 7.dp,
                )),
                pagerState = pagerState
        )

        Spacer(Modifier.height(29.dp))

        Row (
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            Column {
                Text(text ="Rs."+ product.price,
                    fontSize = 19.sp,
                    textDecoration = TextDecoration.LineThrough,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(color = Color.Red)
                )

                Text(text ="Rs."+ product.actualPrice,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(onClick = {
                AppUtil.addToFavourites(context,productId) {added ->
                    isSelected = added
                    if (!added)
                        AppUtil.showToast(context,"Removed from favourites")
                    else
                        AppUtil.showToast(context,"Added to favourites")
                }
            })
            {
                Icon(imageVector = if (isSelected) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,contentDescription = null)

            }

        }

        Spacer(Modifier.height(24.dp))

        Button(onClick = {
            AppUtil.addToCart(context,productId)
        }
            , modifier = Modifier.fillMaxWidth().height(50.dp).padding(2.dp)
        , colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onBackground)) {
            Text(text = "Add Cart",
                fontSize = 17.sp,
                fontWeight = Bold)
        }
        Spacer(Modifier.height(9.dp))
        Button(onClick = {
            AppUtil.startPay(product.actualPrice.toFloat())
        }
            , modifier = Modifier.fillMaxWidth().height(50.dp).padding(2.dp)
        , colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onBackground)) {
            Text(text = "Buy Now",
                fontSize = 17.sp,
                fontWeight = Bold)
        }
        Spacer(Modifier.height(49.dp))
        Column(
            modifier = Modifier.padding(1.dp)
                .fillMaxWidth(.95f)
        ) {
            Text(
                text="Description",
                fontWeight = Bold,
                fontSize = 28.sp
            )

            Spacer(Modifier.height(9.dp))

            Text(
                text=product.description,
                fontSize = 15.sp,
                color = Color.Gray,
                fontWeight = SemiBold
            )
        }
        Spacer(Modifier.height(19.dp))
        if(product.otherDetails.isNotEmpty()) {
            Text(
                text = "Other Details",
                fontWeight = Bold,
                fontSize = 28.sp
            )
            Spacer(Modifier.height(13.dp))
            product.otherDetails.forEach { (key,value) ->
                Row (
                    modifier = Modifier.fillMaxWidth(),
                ){
                    Text(
                        text = "$key : ",
                        fontWeight = SemiBold,
                        fontSize = 18.sp
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text="$value",
                        fontSize = 15.sp,
                        color = Color.Gray,
                        fontWeight = SemiBold
                    )
                    Spacer(Modifier.height(27.dp))
                }
            }
        }
    }
}