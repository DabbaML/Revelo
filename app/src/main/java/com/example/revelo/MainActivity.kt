package com.example.revelo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.revelo.data.repository.RedditRepository
import com.example.revelo.data.repository.SavedUserRepository
import com.example.revelo.ui.screens.SavedScreen
import com.example.revelo.ui.screens.SearchScreen
import com.example.revelo.ui.theme.ReveloTheme
import com.example.revelo.ui.viewmodels.SavedScreenViewModel
import com.example.revelo.ui.viewmodels.SavedScreenViewModelFactory
import com.example.revelo.ui.viewmodels.SearchScreenViewModel
import com.example.revelo.ui.viewmodels.SearchScreenViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ReveloTheme {
                    BottomNavBar()
                }
            }
        }
    }


@Composable
fun BottomNavBar() {
    val items = listOf("Search", "Saved")
    val unselectedIcons = listOf(Icons.Outlined.Search, Icons.Outlined.BookmarkBorder)
    val selectedIcons = listOf(Icons.Filled.Search, Icons.Filled.Bookmark)
    val destination = listOf("Search", "Saved")

    var selectedItem by remember { mutableStateOf(0) }
    val coroutineScope = rememberCoroutineScope()

    val navController = rememberNavController()
    val redditRepository = remember { RedditRepository() }

    val context = LocalContext.current
    val savedUserRepository = remember { SavedUserRepository(context) }

    val savedScreenViewModel: SavedScreenViewModel = viewModel(
        factory = SavedScreenViewModelFactory(savedUserRepository)
    )

    val searchScreenViewModel: SearchScreenViewModel = viewModel(
        factory = SearchScreenViewModelFactory(redditRepository)
    )

    val savedUsers by savedScreenViewModel.savedUsers.collectAsState()

    val bottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                modifier = Modifier.height(64.dp + bottomPadding),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = selectedItem == index
                    NavigationBarItem(
                        icon = { Icon(
                            imageVector = if (isSelected) selectedIcons[index] else unselectedIcons[index],
                            contentDescription = item,
                            modifier = Modifier.size(24.dp)) },
                        selected = isSelected,
                        label = { Text(item) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.outline,
                            unselectedTextColor = MaterialTheme.colorScheme.outline
                        ),
                        onClick = {
                            navController.navigate(route = destination[index])
                            selectedItem = index

                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "Search",
            modifier = Modifier.padding(innerPadding)
        ) {

            composable(route = "Search") {
                SearchScreen(
                    viewModel = searchScreenViewModel,
                    savedUsers = savedUsers,
                    onSaveUser = { user ->
                        coroutineScope.launch {
                            savedUserRepository.toggleSaveUser(user)
                        }
                    }
                )
            }

            composable(route = "Saved") {
                SavedScreen(
                    viewModel = savedScreenViewModel,
                    onLoadUser = { username ->
                        searchScreenViewModel.fetchUser(username)
                        navController.navigate("Search") {
                            popUpTo("Search") { inclusive = true}
                        }
                        selectedItem = 0
                    }
                )
            }

        }
    }
}
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ReveloTheme {
        Greeting("Android")
    }
}