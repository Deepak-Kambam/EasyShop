package com.example.easyshop.view.pages

import com.example.easyshop.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.text.font.FontWeight.Companion.SemiBold
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easyshop.model.UserModel
import com.example.easyshop.ui.theme.GlobalNavigation
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

@Composable
fun ProfilePage(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        val userModel = remember { mutableStateOf(UserModel()) }
        var addressInput by remember { mutableStateOf(userModel.value.address ?: "") }
        var nameInput by remember { mutableStateOf(userModel.value.name ?: "") }
        var emailInput by remember { mutableStateOf(userModel.value.email ?: "") }

        LaunchedEffect(Unit) {
            Firebase.firestore.collection("users")
                .document(FirebaseAuth.getInstance().currentUser?.uid!!)
                .get().addOnCompleteListener {
                    if (it.isSuccessful) {
                        val result = it.result.toObject(UserModel::class.java)
                        if (result != null) {
                            userModel.value = result
                            addressInput = result.address
                            nameInput = result.name
                            emailInput = result.email
                        }
                    }
                }
        }

        Text(
            text = "Your Profile",
            fontWeight = Bold,
            fontSize = 28.sp,
            modifier = Modifier.padding(8.dp)
        )
        Spacer(Modifier.height(11.dp))
        Image(
            painter = painterResource(R.drawable.img_1),
            contentDescription = null,
            modifier = Modifier
                .height(200.dp)
                .fillMaxWidth()
        )
        Spacer(Modifier.height(9.dp))
        Text(
            text = "${userModel.value.name.split(" ").getOrNull(0)}",
            fontSize = 23.sp,
            fontWeight = SemiBold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(17.dp))
        TextField(
            value = nameInput, onValueChange = { nameInput = it },
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            label = { Text("Full Name") },
            singleLine = true,
            shape = RoundedCornerShape(21.dp),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            ),
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.Done,
                    contentDescription = null,
                    tint = if (nameInput.isNotEmpty())Color.Green else Color.Gray,
                    modifier = Modifier.clickable(
                        enabled = if (nameInput.isNotEmpty()) true else false,
                        onClick = {
                            Firebase.firestore.collection("users").document(FirebaseAuth.getInstance().currentUser?.uid!!)
                                .update("name", nameInput)
                        }
                    )
                )
            }
        )
        Spacer(Modifier.height(7.dp))
        TextField(
            value = emailInput, onValueChange = { emailInput = it },
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            label = { Text("E-Mail") },
            singleLine = true,
            shape = RoundedCornerShape(21.dp),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            ),
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.Done,
                    contentDescription = null,
                    tint = if (emailInput.isNotEmpty())Color.Green else Color.Gray,
                    modifier = Modifier.clickable(
                        enabled = if (emailInput.isNotEmpty()) true else false,
                        onClick = {
                            Firebase.firestore.collection("users").document(FirebaseAuth.getInstance().currentUser?.uid!!)
                                .update("email", emailInput)
                        }
                    )
                )
            }
        )
        Spacer(Modifier.height(7.dp))
        TextField(
            value = addressInput, onValueChange = { addressInput = it },
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            label = { Text("Address") },
            shape = RoundedCornerShape(21.dp),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            ),
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.Done,
                    contentDescription = null,
                    tint = if (addressInput.isNotEmpty())Color.Green else Color.Gray,
                    modifier = Modifier.clickable(
                        enabled = if (addressInput.isNotEmpty()) true else false,
                        onClick = {
                            Firebase.firestore.collection("users").document(FirebaseAuth.getInstance().currentUser?.uid!!)
                                .update("address", addressInput)
                        }
                    )
                )
            }
        )
        Spacer(Modifier.height(17.dp))
        Button(
            onClick = {
                Firebase.auth.signOut()
                GlobalNavigation.navController.navigate("auth")
            },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
        ) {
            Text(text = "Sign Out",
                fontSize = 17.sp,
                fontWeight = Bold)
        }
    }
}