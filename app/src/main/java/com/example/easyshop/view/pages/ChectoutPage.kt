package com.example.easyshop.view.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easyshop.AppUtil
import com.example.easyshop.model.ProductModel
import com.example.easyshop.model.UserModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.firestore

@Composable
fun CheckoutPage(modifier: Modifier = Modifier) {
    var userModel = remember { mutableStateOf(UserModel()) }
    val productList = remember { mutableStateListOf<ProductModel>() }
    //val context = LocalContext.current
    val subTotal = remember { mutableStateOf(0f) }
    val discount = remember { mutableStateOf(0f) }
    val tax = remember { mutableStateOf(0f) }
    val total = remember { mutableStateOf(0f) }

    fun calculateAndAssign() {
        subTotal.value = 0f // reset
        productList.forEach {
            println("🧾 Calculating for: id=${it.id}, price=${it.actualPrice}, qty=${userModel.value.cartItems[it.id]}")
            val price = it.actualPrice?.toFloatOrNull()
            if (price != null && it.id.isNotEmpty()) {
                val qty = userModel.value.cartItems[it.id] ?: 0
                subTotal.value += price * qty
            }
        }

        discount.value = subTotal.value * (AppUtil.disCount() / 100f)
        tax.value = subTotal.value * (AppUtil.tax() / 100f)
        total.value = "%.2f".format(subTotal.value - discount.value + tax.value).toFloat()

        println("💸 Final subtotal: ${subTotal.value}, discount: ${discount.value}, tax: ${tax.value}, total: ${total.value}")
    }

    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            Firebase.firestore.collection("users").document(uid)
                .get()
                .addOnCompleteListener { userTask ->
                    if (userTask.isSuccessful) {
                        val result = userTask.result.toObject(UserModel::class.java)
                        if (result != null) {
                            userModel.value = result
                            println("✅ Loaded UserModel: ${userModel.value.cartItems}")

                            val cartIds = userModel.value.cartItems.keys.toList()
                            println("📦 Fetching products for IDs: $cartIds")

                            if (cartIds.isNotEmpty()) {
                                Firebase.firestore.collection("data").document("stock")
                                    .collection("products")
                                    .whereIn("id", cartIds)
                                    .get()
                                    .addOnCompleteListener { productTask ->
                                        if (productTask.isSuccessful) {
                                            val fetchedProducts = productTask.result.toObjects(ProductModel::class.java)
                                            productList.clear()
                                            productList.addAll(fetchedProducts)
                                            println("📦 Products fetched: ${productList.map { it.id to it.actualPrice }}")
                                            calculateAndAssign()
                                        } else {
                                            println("❌ Failed to fetch products: ${productTask.exception}")
                                        }
                                    }
                            }
                        } else {
                            println("❌ Failed to parse userModel")
                        }
                    } else {
                        println("❌ Failed to fetch user: ${userTask.exception}")
                    }
                }
        } else {
            println("❌ User not logged in")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(15.dp)
            .verticalScroll(rememberScrollState())

    ) {
        Text(text = "Checkout", fontSize = 28.sp, fontWeight = Bold, modifier = Modifier.padding(8.dp))
        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))
        CheckoutDetails(title = "Subtotal", value = subTotal.value.toString())
        Spacer(Modifier.height(6.dp))
        CheckoutDetails(title = "Discount", value = discount.value.toString())
        Spacer(Modifier.height(6.dp))
        CheckoutDetails(title = "Tax", value = tax.value.toString())
        Spacer(Modifier.height(6.dp))
        HorizontalDivider()
        CheckoutDetails(title = "Total", value = total.value.toString())
        HorizontalDivider()

        if(userModel.value.address.isNotEmpty()){
            Spacer(Modifier.height(26.dp))
            Text(text = "Delivery Address", fontSize = 23.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(8.dp))
            Spacer(Modifier.height(2.dp))
            Text(text = userModel.value.address, fontSize = 18.sp, color = Color.Gray, modifier = Modifier.padding(8.dp))
        }

        Spacer(Modifier.weight(1f))
        Button(onClick = {
            AppUtil.startPay(total.value)
        }
            , modifier = Modifier.fillMaxWidth().height(50.dp).padding(2.dp)
            , colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onBackground)) {
            Text(text = "Pay Now",
                fontSize = 17.sp,
                fontWeight = Bold)
        }
    }
}

@Composable
fun CheckoutDetails(title: String, value: String) {
    Row(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text(text = value, fontSize = 18.sp)
    }
}
