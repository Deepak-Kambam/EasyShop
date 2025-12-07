package com.example.easyshop

import android.app.Activity
import android.content.Context
import android.util.Log
import android.widget.Toast
import com.example.easyshop.model.OrderModel
import com.example.easyshop.ui.theme.GlobalNavigation
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import com.razorpay.Checkout
import org.json.JSONObject
import java.util.UUID

object AppUtil {
    fun showToast(context: Context, message: String) {
        Toast.makeText(context,message, Toast.LENGTH_SHORT).show()
    }

    fun addToCart(context : Context, productId : String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid?:""
        val userDoc = Firebase.firestore.collection("users")
            .document(uid)

        userDoc.get().addOnCompleteListener {
            if(it.isSuccessful) {
                val currCart = it.result.get("cartItems") as? Map<String,Long> ?:emptyMap()
                val currQuantity = currCart[productId]?:0
                val updatedQuantity = currQuantity+1

                val updatedCart = mapOf("cartItems.$productId" to updatedQuantity)
                userDoc.update(updatedCart).addOnCompleteListener {
                    if(it.isSuccessful) {
                        showToast(context,"Item added to cart")
                    }else{
                        showToast(context,"Failed to add item to cart")
                    }
                }
            }
        }
    }

    fun addToFavourites(context: Context, productId: String, onResult: (Boolean) -> Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid.isNullOrEmpty()) {
            AppUtil.showToast(context, "User not logged in.")
            onResult(false)
            return
        }

        val userDoc = Firebase.firestore.collection("users").document(uid)

        Firebase.firestore.runTransaction { transaction ->
            val snapshot = transaction.get(userDoc)
            val currFav = snapshot.get("favourites") as? List<*> ?: emptyList<Any>()

            // Safely cast to List<String> if possible
            val currFavStrings = currFav.filterIsInstance<String>()
            val updatedFav: List<String>
            val added: Boolean

            if (currFavStrings.contains(productId)) {
                updatedFav = currFavStrings - productId
                added = false
            } else {
                updatedFav = currFavStrings + productId
                added = true
            }

            transaction.update(userDoc, "favourites", updatedFav)
            added
        }.addOnSuccessListener { added ->
            onResult(added)
        }.addOnFailureListener {
            AppUtil.showToast(context, "Failed to update favourites.")
            onResult(false)
        }
    }


    fun removeFromCart(context : Context, productId : String,removeAll : Boolean = false) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid?:""
        val userDoc = Firebase.firestore.collection("users")
            .document(uid)
        userDoc.get().addOnCompleteListener {
            if(it.isSuccessful) {
                val currCart = it.result.get("cartItems") as? Map<String,Long> ?:emptyMap()
                val currQuantity = currCart[productId]?:0
                val updatedQuantity = currQuantity-1
                val updatedCart =
                    if(updatedQuantity <= 0 || removeAll)
                        mapOf("cartItems.$productId" to FieldValue.delete())
                    else
                    mapOf("cartItems.$productId" to updatedQuantity)
                userDoc.update(updatedCart).addOnCompleteListener {
                    if (it.isSuccessful) {
                        showToast(context, "Item removed from cart")
                    } else {
                        showToast(context, "Failed to remove item from cart")
                    }
                }
            }
        }
    }

    fun disCount() : Float{
        return 10.0f
    }

    fun tax() : Float{
        return 13.0f
    }

    fun razorpayApiKey() : String {
        return "rzp_test_rpBDhVaRGMbwrz"
    }

    fun startPay(amount: Float) {
        val checkout = Checkout()
        checkout.setKeyID(razorpayApiKey())

        val options = JSONObject().apply {
            put("name", "Test Shop")
            put("description", "Demo Payment")
            put("currency", "INR")
            put("amount", (amount*100).toInt())  // ₹100.00
            put("prefill", JSONObject().apply {
                put("email", "test@razorpay.com")
                put("contact", "9876543210")
            })
        }

        val activity = GlobalNavigation.navController.context as? Activity
        if (activity != null) {
            checkout.open(activity, options)
        } else {
            Log.e("startPay", "Context is not an Activity")
        }
    }

    fun clearCartAndAddToOrders() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid?:""
        val userDoc = Firebase.firestore.collection("users")
            .document(uid)
        userDoc.get().addOnCompleteListener {
            if (it.isSuccessful) {
                val currCart = it.result.get("cartItems") as? Map<String, Long> ?: emptyMap()
                val order = OrderModel(
                    id = "ORD"+UUID.randomUUID().toString().replace("-","").take(10).uppercase(),
                    date = Timestamp.now(),
                    userId = FirebaseAuth.getInstance().currentUser?.uid!!,
                    items = currCart,
                    status = "Pending",
                    address = it.result.get("address").toString()
                )
                Firebase.firestore.collection("orders")
                    .document(order.id)
                    .set(order).addOnCompleteListener {
                        if (it.isSuccessful) {
                            userDoc.update("cartItems", FieldValue.delete())
                        }
                    }
            }
        }
    }
}