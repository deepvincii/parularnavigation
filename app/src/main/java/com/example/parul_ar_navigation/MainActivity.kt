package com.example.parul_ar_navigation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.parul_ar_navigation.ui.theme.ParularnavigationTheme
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.rememberCameraPositionState
import io.github.sceneview.ar.ARScene

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ParularnavigationTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    var selectedMap by rememberSaveable { mutableStateOf(MapOption.Map3D) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SearchBarSection()
            CameraSection(modifier = Modifier.weight(1.2f))
            MapSection(
                selectedMap = selectedMap,
                onMapSelected = { selectedMap = it },
                modifier = Modifier.weight(0.6f)
            )
        }
    }
}

@Composable
private fun SearchBarSection() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        tonalElevation = 4.dp,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { /* nav drawer */ }) {
                Icon(
                    imageVector = Icons.Filled.Menu,
                    contentDescription = "Open navigation"
                )
            }
            Text(
                text = "Search Locations",
                modifier = Modifier
                    .padding(start = 4.dp)
                    .weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            IconButton(onClick = { /* search */ }) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search"
                )
            }
            Spacer(modifier = Modifier.size(8.dp))
            ProfileAvatar()
        }
    }
}

@Composable
private fun ProfileAvatar() {
    Surface(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape),
        color = MaterialTheme.colorScheme.primaryContainer,
        tonalElevation = 2.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = "Profile",
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun CameraSection(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
    ) {
        ARScene(
            modifier = Modifier.fillMaxSize(),
            planeRenderer = true
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MapSection(
    selectedMap: MapOption,
    onMapSelected: (MapOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val campusLocation = LatLng(22.288736450873504, 73.36374457133475)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(campusLocation, 15f)
    }

    Box(modifier = modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(24.dp),
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    mapType = if (selectedMap == MapOption.Map3D) MapType.HYBRID else MapType.NORMAL
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    compassEnabled = false,
                    mapToolbarEnabled = false,
                    indoorLevelPickerEnabled = false,
                    rotationGesturesEnabled = true,
                    tiltGesturesEnabled = true
                )
            ) {
                Marker(
                    state = MarkerState(position = campusLocation),
                    title = "Destination",
                    snippet = "Parul University area"
                )
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            shape = RoundedCornerShape(20.dp),
        ) {
            SingleChoiceSegmentedButtonRow {
                MapOption.values().forEach { option ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = option.ordinal,
                            count = MapOption.values().size
                        ),
                        icon = {},
                        selected = selectedMap == option,
                        onClick = { onMapSelected(option) },
                        label = {
                            Text(
                                text = option.label,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    )
                }
            }
        }
    }
}

private enum class MapOption(val label: String) {
    Map3D("3d Map"),
    Map2D("2d Map")
}

@Preview(showBackground = true)
@Composable
private fun MainScreenPreview() {
    ParularnavigationTheme {
        MainScreen()
    }
}