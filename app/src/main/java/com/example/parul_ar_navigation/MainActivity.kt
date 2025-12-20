package com.example.parul_ar_navigation

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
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
import kotlin.math.acos
import kotlin.math.sqrt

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
    val tiltMode = rememberTiltMode()
    var showSearchResults by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val targetCamera = if (tiltMode == TiltMode.Flat) 0f else 1.2f
    val targetMap = if (tiltMode == TiltMode.Flat) 1f else 0.6f

    val cameraWeight by animateFloatAsState(
        targetValue = targetCamera,
        animationSpec = tween(durationMillis = 450),
        label = "cameraWeight"
    )
    val mapWeight by animateFloatAsState(
        targetValue = targetMap,
        animationSpec = tween(durationMillis = 450),
        label = "mapWeight"
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent(
                onSelect = { option ->
                    // Placeholder action for drawer options; close drawer after selection
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Scaffold { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    SearchBarSection(
                        query = searchQuery,
                        showResults = showSearchResults,
                        onQueryChange = {
                            searchQuery = it
                            showSearchResults = true
                        },
                        onFocus = { showSearchResults = true },
                        onToggleResults = { showSearchResults = !showSearchResults },
                        onSearchAction = { showSearchResults = true },
                        onMenuClick = { scope.launch { drawerState.open() } }
                    )
                    if (showSearchResults) {
                        SearchResults(
                            options = listOf("Main Building", "Library"),
                            onSelect = {
                                searchQuery = it
                                showSearchResults = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 68.dp)
                                .zIndex(1f)
                        )
                    }
                }
                if (cameraWeight > 0.05f) {
                    CameraSection(modifier = Modifier.weight(cameraWeight))
                }
                MapSection(
                    selectedMap = selectedMap,
                    onMapSelected = { selectedMap = it },
                    modifier = Modifier.weight(mapWeight)
                )
            }
        }
    }
}

@Composable
private fun SearchBarSection(
    query: String,
    showResults: Boolean,
    onQueryChange: (String) -> Unit,
    onFocus: () -> Unit,
    onToggleResults: () -> Unit,
    onSearchAction: () -> Unit,
    onMenuClick: () -> Unit
) {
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
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Filled.Menu,
                    contentDescription = "Open navigation"
                )
            }
            TextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .weight(1f)
                    .onFocusChanged { focusState ->
                        if (focusState.isFocused) onFocus()
                    },
                placeholder = { Text(text = "Search locations") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search"
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = {
                            onQueryChange("")
                            onToggleResults()
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    cursorColor = MaterialTheme.colorScheme.primary
                ),
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearchAction() })
            )
            Spacer(modifier = Modifier.size(8.dp))
            ProfileAvatar()
        }
    }
}

@Composable
private fun SearchResults(
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(option) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (index < options.lastIndex) {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .size(1.dp)
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerContent(
    onSelect: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(0.70f)
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 24.dp, horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Menu",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        DrawerItem(label = "Interior 360", onClick = { onSelect("Interior 360") })
        DrawerItem(label = "Outdoor Navigation", onClick = { onSelect("Outdoor Navigation") })
    }
}

@Composable
private fun DrawerItem(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun rememberTiltMode(): TiltMode {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    // initial load in flat mode
    val modeState = remember { mutableStateOf(TiltMode.Flat) }

    DisposableEffect(sensorManager) {
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (accelerometer == null) {
            modeState.value = TiltMode.Upright
            onDispose { }
        } else {
            val listener = object : SensorEventListener {
                private var lastMode = modeState.value
                override fun onSensorChanged(event: SensorEvent) {
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]
                    val magnitude = sqrt(x * x + y * y + z * z)
                    if (magnitude == 0f) return

                    // Angle between gravity vector and device Z axis
                    val tiltDeg = Math.toDegrees(acos((z / magnitude).toDouble())).toFloat()
                    val newMode = when {
                        tiltDeg < 35f -> TiltMode.Flat
                        tiltDeg > 55f -> TiltMode.Upright
                        else -> lastMode // hysteresis to reduce flicker
                    }
                    if (newMode != lastMode) {
                        lastMode = newMode
                        modeState.value = newMode
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            sensorManager.registerListener(
                listener,
                accelerometer,
                SensorManager.SENSOR_DELAY_UI
            )
            onDispose { sensorManager.unregisterListener(listener) }
        }
    }
    return modeState.value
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

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 5.dp, vertical = 8.dp)
        ) {
            MapOption.values().forEach { option ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(
                        index = option.ordinal,
                        count = MapOption.values().size
                    ),
                    icon = {},
                    colors = SegmentedButtonDefaults.colors(
                        activeBorderColor = Color.Transparent,
                        inactiveBorderColor = Color.Transparent
                    ),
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

private enum class TiltMode { Upright, Flat }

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