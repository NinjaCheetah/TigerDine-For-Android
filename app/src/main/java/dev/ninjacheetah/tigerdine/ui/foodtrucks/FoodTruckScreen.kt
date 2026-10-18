package dev.ninjacheetah.tigerdine.ui.foodtrucks

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil3.compose.AsyncImage
import dev.ninjacheetah.tigerdine.R
import dev.ninjacheetah.tigerdine.data.state.DiningModel
import dev.ninjacheetah.tigerdine.data.state.LocalTopBarStateUpdater
import dev.ninjacheetah.tigerdine.data.state.TopBarState
import dev.ninjacheetah.tigerdine.ui.components.LoadingScreen
import dev.ninjacheetah.tigerdine.ui.navigation.Routes
import dev.ninjacheetah.tigerdine.util.formatTigerDine
import dev.ninjacheetah.tigerdine.util.formatVisitingChef
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@ExperimentalMaterial3Api
@ExperimentalMaterial3ExpressiveApi
@Composable
fun FoodTruckScreen(
    navController: NavHostController,
    viewModel: DiningModel
) {
    val uriHandler = LocalUriHandler.current
    val use24Hour = DateFormat.is24HourFormat(LocalContext.current)

    val updateTopBar = LocalTopBarStateUpdater.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val lifecycleState by navBackStackEntry?.lifecycle?.currentStateFlow?.collectAsStateWithLifecycle(Lifecycle.State.INITIALIZED)
        ?: remember { mutableStateOf(Lifecycle.State.INITIALIZED) }

    LaunchedEffect(navBackStackEntry, lifecycleState) {
        if (navBackStackEntry?.destination?.route == Routes.FOOD_TRUCKS && lifecycleState == Lifecycle.State.RESUMED) {
            updateTopBar(
                TopBarState(
                    title = "Weekend Food Trucks",
                    actions = {}
                )
            )
        }
    }

    LaunchedEffect(Unit) {
        viewModel.getFoodTrucks()
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceDim,
        modifier = Modifier.fillMaxSize()
    ) {
        if (!viewModel.foodTruckIsLoaded) {
            LoadingScreen(viewModel.loadFailed)
        } else {
            val datesWithTrucks = viewModel.getDatesWithTrucks()

            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                SegmentedListItem(
                    verticalAlignment = Alignment.CenterVertically,
                    shapes = ListItemDefaults.segmentedShapes(
                        index = 0,
                        count = 1
                    ),
                    content = {
                        Text(
                            "All Participating Food Trucks",
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    trailingContent = {
                        Icon(
                            painter = painterResource(R.drawable.chevron_right_24px),
                            contentDescription = "An icon of a chevron pointing to the right",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    onClick = {
                        if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
                            navController.navigate(Routes.ALL_FOOD_TRUCKS)
                        }
                    },
                    colors = ListItemDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                )

                if (datesWithTrucks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.local_shipping_24px),
                                contentDescription = "No food trucks",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(64.dp)
                            )
                            Text(
                                text = "No food trucks are scheduled right now! Check back later.",
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                for (date in datesWithTrucks) {
                    Text(
                        text = date.formatVisitingChef(),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 8.dp)
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                    ) {
                        val foodTrucksForDate = viewModel.getFoodTrucksForDate(date)
                        for (truck in foodTrucksForDate) {
                            val availability = truck.availability.first {
                                val timeZone = TimeZone.currentSystemDefault()
                                it.date.toLocalDateTime(timeZone).date == date.toLocalDateTime(
                                    timeZone
                                ).date
                            }

                            SegmentedListItem(
                                verticalAlignment = Alignment.CenterVertically,
                                shapes = ListItemDefaults.segmentedShapes(
                                    index = foodTrucksForDate.indexOf(truck),
                                    count = foodTrucksForDate.count()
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
                                            Text(
                                                text = "${availability.openTime.formatTigerDine(use24Hour)} - ${availability.closeTime.formatTigerDine(use24Hour)}"
                                            )
                                            Text(
                                                text = availability.locationName,
                                                color = Color.hsl(32f, 1.00f, 0.48f)
                                            )
                                            if (truck.description.isNotBlank()) {
                                                Text(
                                                    text = truck.description
                                                )
                                            }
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
        }
    }
}
