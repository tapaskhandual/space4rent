package com.example.space4rent.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Popup
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.space4rent.model.Space
import com.example.space4rent.model.SpaceType
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSpaceScreen(
    onSpaceAdded: (Space) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    
    val mapView = remember { MapView(context) }
    
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        Configuration.getInstance().load(context, context.getSharedPreferences("osm", Context.MODE_PRIVATE))
        Configuration.getInstance().userAgentValue = context.packageName
    }
    
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }
    
    var pricePerHour by remember { mutableStateOf("") }
    var pricePerDay by remember { mutableStateOf("") }
    var pricePerMonth by remember { mutableStateOf("") }
    
    var selectedType by remember { mutableStateOf(SpaceType.PARKING) }
    var expanded by remember { mutableStateOf(false) }
    
    val amenitiesList = listOf("CCTV", "Electricity", "Washroom", "Security", "WiFi", "Water")
    val selectedAmenities = remember { mutableStateListOf<String>() }

    var suggestions by remember { mutableStateOf<List<Address>>(emptyList()) }
    var searchJob by remember { mutableStateOf<Job?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            getCurrentLocation(context, fusedLocationClient) { lat, lon, addr ->
                latitude = lat
                longitude = lon
                address = addr
            }
        }
    }

    // Validation Check
    val isFormValid = title.isNotBlank() && address.isNotBlank() && 
            (pricePerHour.isNotBlank() || pricePerDay.isNotBlank() || pricePerMonth.isNotBlank())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Register Your Space", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 8.dp,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (!isFormValid) {
                        Text(
                            text = "Please fill Title, Address, and at least one Price",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(bottom = 8.dp).align(Alignment.CenterHorizontally)
                        )
                    }
                    Button(
                        onClick = {
                            val newSpace = Space(
                                id = UUID.randomUUID().toString(),
                                ownerId = "owner1",
                                title = title,
                                description = description,
                                address = address,
                                latitude = latitude,
                                longitude = longitude,
                                pricePerHour = pricePerHour.toDoubleOrNull(),
                                pricePerDay = pricePerDay.toDoubleOrNull(),
                                pricePerMonth = pricePerMonth.toDoubleOrNull(),
                                type = selectedType,
                                amenities = selectedAmenities.toList(),
                                isAvailable = true
                            )
                            onSpaceAdded(newSpace)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        enabled = isFormValid,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("List My Space", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("1. Basic Information", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title *") },
                placeholder = { Text("e.g. Safe Parking near Station") },
                modifier = Modifier.fillMaxWidth(),
                isError = title.isBlank()
            )
            
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = address,
                    onValueChange = { query ->
                        address = query
                        searchJob?.cancel()
                        if (query.length >= 3) {
                            searchJob = scope.launch {
                                delay(800)
                                suggestions = getSuggestionsFromQuery(context, query)
                            }
                        } else {
                            suggestions = emptyList()
                        }
                    },
                    label = { Text("Full Address *") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = address.isBlank(),
                    trailingIcon = {
                        IconButton(onClick = {
                            if (hasLocationPermission(context)) {
                                getCurrentLocation(context, fusedLocationClient) { lat, lon, addr ->
                                    latitude = lat
                                    longitude = lon
                                    address = addr
                                }
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        }) {
                            Icon(Icons.Default.LocationOn, contentDescription = "Get Current Location")
                        }
                    }
                )
                
                if (suggestions.isNotEmpty()) {
                    Popup(
                        alignment = Alignment.TopStart,
                        offset = androidx.compose.ui.unit.IntOffset(0, 180)
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            elevation = CardDefaults.cardElevation(8.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column {
                                suggestions.forEach { suggestion ->
                                    val fullAddr = suggestion.getAddressLine(0) ?: ""
                                    ListItem(
                                        headlineContent = { Text(fullAddr, style = MaterialTheme.typography.bodyMedium) },
                                        modifier = Modifier.clickable {
                                            address = fullAddr
                                            latitude = suggestion.latitude
                                            longitude = suggestion.longitude
                                            suggestions = emptyList()
                                        }
                                    )
                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider()
            Text("2. Pricing * (Set at least one)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = pricePerHour,
                    onValueChange = { pricePerHour = it },
                    label = { Text("Price/Hr ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = pricePerDay,
                    onValueChange = { pricePerDay = it },
                    label = { Text("Price/Day ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
            
            OutlinedTextField(
                value = pricePerMonth,
                onValueChange = { pricePerMonth = it },
                label = { Text("Price/Month ($)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider()
            Text("3. Location on Map (Tap to adjust)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.LightGray)
            ) {
                AndroidView(
                    factory = { _ ->
                        mapView.apply {
                            setTileSource(TileSourceFactory.MAPNIK)
                            setMultiTouchControls(true)
                            controller.setZoom(15.0)
                            
                            val mapEventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
                                override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                                    latitude = p.latitude
                                    longitude = p.longitude
                                    updateAddressFromCoords(context, p.latitude, p.longitude) { addr ->
                                        address = addr
                                    }
                                    return true
                                }
                                override fun longPressHelper(p: GeoPoint): Boolean = false
                            })
                            overlays.add(mapEventsOverlay)
                        }
                    },
                    update = { view ->
                        if (latitude != null && longitude != null) {
                            val point = GeoPoint(latitude!!, longitude!!)
                            view.controller.setCenter(point)
                            
                            view.overlays.filterIsInstance<Marker>().forEach { view.overlays.remove(it) }
                            val marker = Marker(view).apply {
                                position = point
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                title = "Space Location"
                            }
                            view.overlays.add(marker)
                        }
                    }
                )
            }

            HorizontalDivider()
            Text("4. Category & Amenities", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedType.name,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Space Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    SpaceType.entries.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type.name) },
                            onClick = {
                                selectedType = type
                                expanded = false
                            }
                        )
                    }
                }
            }
            
            Column {
                amenitiesList.chunked(2).forEach { chunk ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        chunk.forEach { amenity ->
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = selectedAmenities.contains(amenity),
                                    onCheckedChange = { 
                                        if (it) selectedAmenities.add(amenity) else selectedAmenities.remove(amenity)
                                    }
                                )
                                Text(amenity, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

private fun hasLocationPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
}

@SuppressLint("MissingPermission")
private fun getCurrentLocation(
    context: Context,
    fusedLocationClient: FusedLocationProviderClient,
    onLocationReceived: (Double, Double, String) -> Unit
) {
    fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
        location?.let {
            updateAddressFromCoords(context, it.latitude, it.longitude) { addr ->
                onLocationReceived(it.latitude, it.longitude, addr)
            }
        }
    }
}

private fun updateAddressFromCoords(context: Context, lat: Double, lon: Double, onResult: (String) -> Unit) {
    val geocoder = Geocoder(context, Locale.getDefault())
    try {
        @Suppress("DEPRECATION")
        val addresses: List<Address>? = geocoder.getFromLocation(lat, lon, 1)
        val addressLine = addresses?.getOrNull(0)?.getAddressLine(0) ?: "Unknown Location"
        onResult(addressLine)
    } catch (e: Exception) {
        onResult("Lat: $lat, Lon: $lon")
    }
}

private suspend fun getSuggestionsFromQuery(context: Context, query: String): List<Address> {
    return withContext(Dispatchers.IO) {
        val geocoder = Geocoder(context, Locale.getDefault())
        try {
            @Suppress("DEPRECATION")
            geocoder.getFromLocationName(query, 5) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
