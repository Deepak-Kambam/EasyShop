package com.example.easyshop.view.pages.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.easyshop.view.pages.CartPage
import com.example.easyshop.view.pages.FavoritePage
import com.example.easyshop.view.pages.HomePage
import com.example.easyshop.view.pages.ProfilePage

@Composable
fun HomeScreen(modifier: Modifier) {

    val navItems = listOf(
        NavItem("Home",selectedIcon = Icons.Default.Home,unSelectedIcon = Icons.Outlined.Home),
        NavItem("Favourite",selectedIcon = Icons.Default.Favorite,unSelectedIcon = Icons.Outlined.FavoriteBorder),
        NavItem("Cart",selectedIcon = Icons.Default.ShoppingCart,unSelectedIcon = Icons.Outlined.ShoppingCart),
        NavItem("Profile",selectedIcon = Icons.Default.Person,unSelectedIcon = Icons.Outlined.Person)
    )
    var selectedIndex by rememberSaveable {
        mutableStateOf(0)
    }

    Scaffold (
        bottomBar = {
            NavigationBar(tonalElevation = NavigationBarDefaults.Elevation) {
                navItems.forEachIndexed { index,navItem ->
                    NavigationBarItem(selected =selectedIndex == index,
                        onClick = {
                            selectedIndex = index
                        },
                        icon = {
                            Icon(imageVector = if(selectedIndex == index) navItem.selectedIcon else navItem.unSelectedIcon, contentDescription = null)
                        },
                        label = {
                            Text(text = navItem.label)
                        },
                        alwaysShowLabel = if(navItems.size == index) true else false
                    )
                }
            }
        }
    ){
        ContentScreen(modifier = Modifier.padding(it),selectedIndex)
    }
}

@Composable
fun ContentScreen(modifier:Modifier = Modifier,selectedIdx : Int) {
    when(selectedIdx) {
        0 -> HomePage(modifier)
        1 -> FavoritePage(modifier)
        2 -> CartPage(modifier)
        3 -> ProfilePage(modifier)
    }
}

data class NavItem(
    val label : String,
    val selectedIcon : ImageVector,
    val unSelectedIcon : ImageVector
)