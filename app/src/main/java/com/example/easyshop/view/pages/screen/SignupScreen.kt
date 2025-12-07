package com.example.easyshop.view.pages.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.easyshop.AppUtil
import com.example.easyshop.R
import com.example.easyshop.viewmodel.AuthViewModel

@Composable
fun SignupScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    authViewModel: AuthViewModel = AuthViewModel()
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current
    var isloading by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
            .verticalScroll(rememberScrollState())
        ,verticalArrangement = Arrangement.Center
        ,horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Sign Up", fontSize = 47.sp, fontWeight = FontWeight.Bold
            ,modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(29.dp))

        Image(painter = painterResource(R.drawable.signup), contentDescription = null
            ,modifier = Modifier.size(220.dp))

        Spacer(modifier = Modifier.height(17.dp))

        TextField(value = name, onValueChange = {name = it},
            modifier = Modifier.fillMaxWidth(),
            label = {Text("Name")},
            placeholder = {Text("Enter your name")},
            singleLine = true,
            shape = RoundedCornerShape(21.dp),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            ))

        Spacer(modifier = Modifier.height(14.dp))

        TextField(value = email, onValueChange = {email = it.trim()},
            modifier = Modifier.fillMaxWidth(),
            label = {Text("Email")},
            placeholder = {Text("Enter your Email")},
            singleLine = true,
            shape = RoundedCornerShape(21.dp),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            ))

        Spacer(modifier = Modifier.height(14.dp))

        TextField(value = password, onValueChange = {password = it.trim()},
            modifier = Modifier.fillMaxWidth(),
            label = {Text("Password")},
            placeholder = {Text("Enter your Password")},
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(21.dp),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            )
        )

        Spacer(modifier = Modifier.height(34.dp))

        Button(onClick = {
            isloading = true
            if(name.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {
                authViewModel.signup(name,email,password) {
                        success, message ->
                    if (success) {
                        isloading = false
                        navController.navigate("home") {
                            popUpTo("auth") {
                                inclusive = true
                            }
                        }
                    }else {
                        isloading = false
                        AppUtil.showToast(context = context,message = message?:"Something went Wrong!!!")
                    }
                }
            }else{
                isloading = false
                AppUtil.showToast(context,"Please fill all the fields")
            }
        },
            modifier = Modifier.fillMaxWidth().height(60.dp)) {
            if(isloading)
                CircularProgressIndicator(trackColor = MaterialTheme.colorScheme.onBackground)
            else
                Text(text = "Sign Up", fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
    }
}