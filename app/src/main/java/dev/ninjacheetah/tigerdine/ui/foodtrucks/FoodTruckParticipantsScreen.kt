package dev.ninjacheetah.tigerdine.ui.foodtrucks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil3.compose.AsyncImage
import dev.ninjacheetah.tigerdine.data.state.DiningModel
import dev.ninjacheetah.tigerdine.data.state.LocalTopBarStateUpdater
import dev.ninjacheetah.tigerdine.data.state.TopBarState
import dev.ninjacheetah.tigerdine.ui.navigation.Routes

@ExperimentalMaterial3Api
@ExperimentalMaterial3ExpressiveApi
@Composable
fun FoodTruckParticipantsScreen(
    navController: NavHostController,
    viewModel: DiningModel
) {
    val uriHandler = LocalUriHandler.current

    val updateTopBar = LocalTopBarStateUpdater.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val lifecycleState by navBackStackEntry?.lifecycle?.currentStateFlow?.collectAsStateWithLifecycle(Lifecycle.State.INITIALIZED)
        ?: remember { mutableStateOf(Lifecycle.State.INITIALIZED) }

    LaunchedEffect(navBackStackEntry, lifecycleState) {
        if (navBackStackEntry?.destination?.route == Routes.ALL_FOOD_TRUCKS && lifecycleState == Lifecycle.State.RESUMED) {
            updateTopBar(
                TopBarState(
                    title = "All Food Trucks",
                    actions = {}
                )
            )
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceDim,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            for (truck in viewModel.foodTrucks) {
                SegmentedListItem(
                    verticalAlignment = Alignment.CenterVertically,
                    shapes = ListItemDefaults.segmentedShapes(
                        index = viewModel.foodTrucks.indexOf(truck),
                        count = viewModel.foodTrucks.count()
                    ),
                    content = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = truck.imageUrl,
                                contentDescription = truck.imageAltTag,
                                modifier = Modifier.padding(end = 10.dp)
                            )
                            Column(
                                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                            ) {
                                Text(
                                    text = truck.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (truck.description.isNotBlank()) {
                                    Text(
                                        text = truck.description
                                    )
                                }
                                Text(
                                    text = "View Website",
                                    color = Color.hsl(32f, 1.00f, 0.48f)
                                )
                            }
                        }
                    },
                    onClick = {
                        uriHandler.openUri(truck.url)
                    },
                    colors = ListItemDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                )
            }
        }
    }
}
