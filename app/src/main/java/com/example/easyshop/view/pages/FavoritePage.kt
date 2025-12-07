package com.example.easyshop.view.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easyshop.components.FavouriteItemView
import com.example.easyshop.model.UserModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.firestore

@Composable
fun FavoritePage(modifier : Modifier = Modifier) {
    val userModel = remember {
        mutableStateOf(UserModel())
    }

    DisposableEffect(Unit){
        var listner = Firebase.firestore.collection("users").document(FirebaseAuth.getInstance().currentUser?.uid!!)
            .addSnapshotListener {it,_ ->
                if (it!=null) {
                    val result = it.toObject(UserModel :: class.java)
                    if (result != null) {
                        userModel.value = result
                    }
                }
            }
        onDispose {
            listner.remove()
        }
    }
    Column (
        modifier = modifier
            .fillMaxSize()
            .padding(15.dp)
    ) {
        Text(
            text = "Favourite Items",
            fontWeight = Bold,
            fontSize = 28.sp,
            modifier = Modifier.padding(8.dp)
        )

        Spacer(Modifier.height(13.dp))

        val favourites = userModel.value.favourites.orEmpty()

        if (favourites.isEmpty()) {
            Column (
                modifier = Modifier
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ){
                Text("No favourite items yet", fontSize = 23.sp , color = Color.Gray, fontWeight = FontWeight.SemiBold)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f)
            ){
                items(favourites, key = { it }) { productId ->
                    FavouriteItemView(modifier, productId)
                }
            }
        }
    }
}