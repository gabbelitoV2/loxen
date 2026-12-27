package com.moblin.android.view.controlbar.quickbutton

import android.app.DatePickerDialog
import android.location.Geocoder
import android.location.Location
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moblin.android.common.various.noValue
import com.moblin.android.localized
import com.moblin.android.platform.SystemImage
import com.moblin.android.platform.mapkit.Map
import com.moblin.android.platform.mapkit.MapCameraPosition
import com.moblin.android.platform.swiftui.AssetImage
import com.moblin.android.platform.swiftui.Button
import com.moblin.android.platform.swiftui.ForEach
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.FormRow
import com.moblin.android.platform.swiftui.HorizontalEdge
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.NavigationStack
import com.moblin.android.platform.swiftui.NavigationTitle
import com.moblin.android.platform.swiftui.NavigationToolbar
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Sheet
import com.moblin.android.platform.swiftui.SwipeActions
import com.moblin.android.platform.swiftui.SwiftUIFonts
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.platform.swiftui.binding
import com.moblin.android.platform.swiftui.formBodyStyle
import com.moblin.android.platform.swiftui.formFootnoteStyle
import com.moblin.android.platform.swiftui.formPalette
import com.moblin.android.platform.swiftui.rememberDismiss
import com.moblin.android.remotecontrol.RemoteControlPlace
import com.moblin.android.view.utils.CloseToolbar
import com.moblin.android.view.utils.ContextMenuDeleteButton
import com.moblin.android.view.utils.CreateButtonView
import com.moblin.android.view.utils.HCenter
import com.moblin.android.view.utils.SwipeLeftToDeleteButtonView
import com.moblin.android.view.utils.SwipeLeftToDeleteHelpView
import com.moblin.android.view.utils.TextButtonView
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.MoblinCloudCheckIn
import com.moblin.android.various.model.MoblinCloudPlaces
import com.moblin.android.various.model.*
import com.moblin.android.various.settings.SettingsLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import com.moblin.android.LocalModel
import com.moblin.android.platform.mapkit.coordinate
import com.moblin.android.various.utils.CLLocationCoordinate2D
import com.moblin.android.various.utils.MKCoordinateRegion
import com.moblin.android.various.utils.MKCoordinateSpan
import com.moblin.android.view.utils.TextItemLocalizedView

private fun parseDay(day: String): Instant? {
    return runCatching {
        LocalDate.parse(day, DateTimeFormatter.ISO_LOCAL_DATE)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
    }.getOrNull()
}

private fun formatDays(place: RemoteControlPlace): String? {
    val day = place.date ?: return null
    val date = parseDay(day) ?: return day
    val endDay = place.endDate
    if (endDay != null && endDay > day) {
        val endDate = parseDay(endDay)
        if (endDate != null) {
            val zone = ZoneId.systemDefault()
            val locale = Locale.getDefault()
            val start = date.atZone(zone)
            val end = endDate.atZone(zone)
            val startMonth = start.month.getDisplayName(java.time.format.TextStyle.SHORT, locale)
            val endMonth = end.month.getDisplayName(java.time.format.TextStyle.SHORT, locale)
            return when {
                start.year == end.year && start.month == end.month ->
                    "$startMonth ${start.dayOfMonth} – ${end.dayOfMonth}, ${end.year}"
                start.year == end.year ->
                    "$startMonth ${start.dayOfMonth} – $endMonth ${end.dayOfMonth}, ${end.year}"
                else ->
                    "$startMonth ${start.dayOfMonth}, ${start.year} – $endMonth ${end.dayOfMonth}, ${end.year}"
            }
        }
    }
    val formatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())
    return formatter.format(date.atZone(ZoneId.systemDefault()))
}

@Composable
private fun PlaceMapView(region: androidx.compose.runtime.MutableState<MKCoordinateRegion>, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Map(
            position = MapCameraPosition.region(region.value),
            onPositionChange = { newPosition ->
                if (newPosition is MapCameraPosition.region) {
                    region.value = newPosition.region
                }
            },
            modifier = Modifier.matchParentSize(),
        )
        AssetImage(
            name = "MapDot",
            modifier = Modifier
                .align(Alignment.Center)
                .size(24.dp)
                .shadow(2.dp),
            contentScale = ContentScale.Fit,
        )
    }
}

private val unknownPlaceRegion = MKCoordinateRegion(
    center = CLLocationCoordinate2D(latitude = 20.0, longitude = 0.0),
    span = MKCoordinateSpan(latitudeDelta = 120.0, longitudeDelta = 180.0),
)

private val placeSpan = MKCoordinateSpan(latitudeDelta = 0.25, longitudeDelta = 0.25)

@Composable
private fun IosDatePicker(
    title: String,
    selection: Instant,
    minDate: Instant? = null,
    onSelectionChange: (Instant) -> Unit,
) {
    val context = LocalContext.current
    val zone = ZoneId.systemDefault()
    val formatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())
    val selectedLocalDate = selection.atZone(zone).toLocalDate()
    val text = formatter.format(selectedLocalDate)
    FormRow(onClick = {
        val dialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val picked = LocalDate.of(year, month + 1, dayOfMonth)
                onSelectionChange(picked.atStartOfDay(zone).toInstant())
            },
            selectedLocalDate.year,
            selectedLocalDate.monthValue - 1,
            selectedLocalDate.dayOfMonth,
        )
        minDate?.let { dialog.datePicker.minDate = it.toEpochMilli() }
        dialog.show()
    }) {
        Text(localized(title), style = formBodyStyle, color = formPalette().label)
        Spacer(Modifier.weight(1f))
        Text(text, style = formBodyStyle, color = formPalette().secondaryLabel)
    }
}

@Composable
private fun PlaceFormView(
    model: Model = LocalModel.current,
    place: RemoteControlPlace?,
    name: String,
    region: MKCoordinateRegion,
    hasDate: Boolean,
    date: Instant,
    endDate: Instant,
    published: Boolean,
) {
    var nameState by remember { mutableStateOf(name) }
    var regionState by remember { mutableStateOf(region) }
    var hasDateState by remember { mutableStateOf(hasDate) }
    var dateState by remember { mutableStateOf(date) }
    var endDateState by remember { mutableStateOf(endDate) }
    var publishedState by remember { mutableStateOf(published) }
    val dismiss = rememberDismiss()
    var suggestedName by remember { mutableStateOf("") }
    var countryCode by remember { mutableStateOf<String?>(null) }
    val zone = remember { ZoneId.systemDefault() }
    val context = LocalContext.current

    fun location(): Location = Location("").apply {
        latitude = regionState.center.latitude
        longitude = regionState.center.longitude
    }

    fun isMoved(): Boolean {
        val currentPlace = place ?: return true
        return Location("").apply {
            latitude = currentPlace.latitude
            longitude = currentPlace.longitude
        }.distanceTo(location()) > 10.0f
    }

    fun isPicked(): Boolean {
        return place != null ||
            abs(regionState.center.latitude - unknownPlaceRegion.center.latitude) > 0.5 ||
            abs(regionState.center.longitude - unknownPlaceRegion.center.longitude) > 0.5
    }

    fun isInPrivacyRegion(): Boolean {
        return isMoved() && model.isLocationInPrivacyRegion(location = location())
    }

    fun mapHelp(): String {
        return if (!isPicked()) {
            localized("Move the map to where the place is.")
        } else if (isInPrivacyRegion()) {
            localized("The place is in a privacy region, so it can't be put there.")
        } else {
            localized("Move the map to put the place somewhere else.")
        }
    }

    fun isAvailable(): Boolean {
        return isPicked() &&
            !isInPrivacyRegion() &&
            nameState.trim().isNotEmpty() &&
            (hasDateState || !publishedState)
    }

    fun locate(): Boolean {
        if (isPicked()) {
            return true
        }
        val location = model.moblinCloudNewPlaceLocation() ?: return false
        regionState = MKCoordinateRegion(center = location.coordinate, span = placeSpan)
        return true
    }

    suspend fun lookUp() {
        val placemark = runCatching {
            withContext(Dispatchers.IO) {
                Geocoder(context).getFromLocation(
                    regionState.center.latitude,
                    regionState.center.longitude,
                    1,
                )?.firstOrNull()
            }
        }.getOrNull() ?: return
        countryCode = placemark.countryCode
        if (nameState == suggestedName) {
            val city = placemark.locality ?: placemark.adminArea
            if (city != null) {
                nameState = city
                suggestedName = city
            }
        }
    }

    fun coordinate(): String {
        return String.format(
            Locale.US,
            "%.4f, %.4f",
            regionState.center.latitude,
            regionState.center.longitude,
        )
    }

    fun edited(): RemoteControlPlace {
        var coordinate = regionState.center
        val currentPlace = place
        if (currentPlace != null && !isMoved()) {
            coordinate = CLLocationCoordinate2D(
                latitude = currentPlace.latitude,
                longitude = currentPlace.longitude,
            )
        }
        val day = moblinCloudPlaceDay(date = dateState, timeZone = zone)
        val endDay = moblinCloudPlaceDay(date = endDateState, timeZone = zone)
        return RemoteControlPlace(
            id = place?.id ?: "",
            name = nameState.trim(),
            latitude = coordinate.latitude,
            longitude = coordinate.longitude,
            date = if (hasDateState) day else null,
            endDate = if (hasDateState && endDay > day) endDay else null,
            `public` = publishedState,
        )
    }

    fun save() {
        if (!isAvailable()) {
            return
        }
        if (place != null) {
            model.moblinCloudUpdatePlace(place = edited())
        } else {
            model.moblinCloudCreatePlace(place = edited(), countryCode = countryCode)
        }
        dismiss()
    }

    val coordinateKey = coordinate()
    var previousDate by remember { mutableStateOf(dateState) }
    LaunchedEffect(dateState) {
        if (previousDate != dateState) {
            val oldDate = previousDate
            previousDate = dateState
            val sameDay = oldDate.atZone(zone).toLocalDate() == endDateState.atZone(zone).toLocalDate()
            if (sameDay) {
                endDateState = dateState
            } else {
                endDateState = maxOf(dateState, endDateState)
            }
        }
    }
    LaunchedEffect(Unit) {
        while (!locate()) {
            delay(1000)
        }
    }
    LaunchedEffect(coordinateKey) {
        if (place != null || !isPicked()) {
            return@LaunchedEffect
        }
        delay(1000)
        lookUp()
    }

    Form {
        Section {
            FormRow {
                BasicTextField(
                    value = nameState,
                    onValueChange = { nameState = it },
                    textStyle = formBodyStyle.copy(color = formPalette().label),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { innerTextField ->
                        Box {
                            if (nameState.isEmpty()) {
                                Text(
                                    localized("Name"),
                                    style = formBodyStyle,
                                    color = formPalette().secondaryLabel,
                                )
                            }
                            innerTextField()
                        }
                    },
                )
            }
        }
        Section(footerContent = { Text(mapHelp()) }) {
            PlaceMapView(
                region = binding({ regionState }, { regionState = it }),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
            )
        }
        Section {
            if (hasDateState) {
                IosDatePicker(
                    title = "Starts",
                    selection = dateState,
                    onSelectionChange = { dateState = it },
                )
                IosDatePicker(
                    title = "Ends",
                    selection = endDateState,
                    minDate = dateState,
                    onSelectionChange = { endDateState = it },
                )
                if (!publishedState) {
                    TextButtonView(title = "Remove dates") {
                        hasDateState = false
                    }
                }
            } else {
                TextButtonView(title = "Add dates") {
                    hasDateState = true
                }
            }
        }
        Section(
            footerContent = {
                if (publishedState && !hasDateState) {
                    Text(localized("A published place needs a date."))
                } else {
                    Text(localized("Published places are on your public map."))
                }
            },
        ) {
            Toggle(title = "Published", isOn = publishedState) {
                publishedState = it
            }
        }
        Section {
            Box(Modifier.alpha(if (isAvailable()) 1f else 0.4f)) {
                TextButtonView(title = if (place == null) "Create" else "Save") {
                    save()
                }
            }
        }
    }
}

@Composable
private fun PlaceEditView(
    model: Model = LocalModel.current,
    title: String,
    place: RemoteControlPlace?,
) {
    fun region(): MKCoordinateRegion {
        val currentPlace = place ?: return unknownPlaceRegion
        return MKCoordinateRegion(
            center = CLLocationCoordinate2D(
                latitude = currentPlace.latitude,
                longitude = currentPlace.longitude,
            ),
            span = placeSpan,
        )
    }

    fun date(): Instant? {
        return place?.date?.let { parseDay(it) }
    }

    fun endDate(): Instant? {
        return place?.endDate?.let { parseDay(it) }
    }

    PlaceFormView(
        model = model,
        place = place,
        name = place?.name ?: "",
        region = region(),
        hasDate = place == null || date() != null,
        date = date() ?: Instant.now(),
        endDate = endDate() ?: date() ?: Instant.now(),
        published = place?.`public` ?: true,
    )
    NavigationTitle(title)
}

@Composable
private fun CurrentPlaceLabelView() {
    val palette = formPalette()
    Text(
        text = localized("Current").uppercase(Locale.getDefault()),
        style = SwiftUIFonts.system(size = 11f, weight = FontWeight.Bold),
        color = palette.green,
        softWrap = false,
        modifier = Modifier
            .wrapContentSize(unbounded = true)
            .border(1.dp, palette.green, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@Composable
private fun PlaceView(
    place: RemoteControlPlace,
    current: Boolean,
    today: String,
) {
    val palette = formPalette()

    fun notes(): String {
        val notes = mutableListOf<String>()
        formatDays(place)?.let { notes.add(it) }
        val date = place.date
        if (date != null && date > today) {
            notes.add(localized("Planned"))
        }
        return notes.joinToString(" · ")
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = place.name,
                    style = formBodyStyle,
                    color = palette.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (current) {
                    CurrentPlaceLabelView()
                }
            }
            val notesText = notes()
            if (notesText.isNotEmpty()) {
                Text(
                    text = notesText,
                    style = formFootnoteStyle,
                    color = palette.gray,
                )
            }
        }
        if (!place.`public`) {
            SystemImage(
                name = "lock",
                fontSize = 17.sp,
                tint = palette.gray,
            )
        }
    }
}

@Composable
private fun PlaceRowView(
    model: Model = LocalModel.current,
    place: RemoteControlPlace,
    current: Boolean,
) {
    fun delete() {
        model.moblinCloudDeletePlace(id = place.id)
    }

    ContextMenuDeleteButton(disabled = false, action = { delete() }) {
        SwipeActions(
            edge = HorizontalEdge.trailing,
            allowsFullSwipe = false,
            actions = {
                SwipeLeftToDeleteButtonView {
                    delete()
                }
            },
        ) {
            NavigationLink(
                destination = {
                    PlaceEditView(
                        model = model,
                        title = "Place",
                        place = place,
                    )
                },
            ) {
                PlaceView(
                    place = place,
                    current = current,
                    today = model.moblinCloudPlaceToday(),
                )
            }
        }
    }
}

@Composable
fun MoblinCloudPlaceLocationView(
    model: Model = LocalModel.current,
    location: SettingsLocation,
    text: String,
    ownSection: Boolean = false,
) {
    val enabled = location.enabled
    var previousEnabled by remember { mutableStateOf(enabled) }
    LaunchedEffect(enabled) {
        if (enabled != previousEnabled) {
            previousEnabled = enabled
            model.reloadLocation()
        }
    }
    if (!enabled) {
        if (ownSection) {
            Section {
                MoblinCloudPlaceLocationRows(
                    location = location,
                    text = text,
                )
            }
        } else {
            MoblinCloudPlaceLocationRows(
                location = location,
                text = text,
            )
        }
    }
}

@Composable
private fun MoblinCloudPlaceLocationRows(
    location: SettingsLocation,
    text: String,
) {
    Text(localized(text))
    Toggle(title = "Location", isOn = location.enabled) {
        location.enabled = it
    }
}

private data class PlaceCheckInSituation(
    val locationEnabled: Boolean,
    val current: RemoteControlPlace?,
)

@Composable
private fun PlaceCheckInView(
    model: Model = LocalModel.current,
    places: MoblinCloudPlaces,
    location: SettingsLocation,
    presentingCreate: MutableState<Boolean>,
) {
    val current by places.current.collectAsState()
    val loading by places.loading.collectAsState()
    var here by remember { mutableStateOf<Location?>(null) }
    var plan by remember { mutableStateOf<MoblinCloudCheckIn?>(null) }
    var plannedCurrent by remember { mutableStateOf<RemoteControlPlace?>(null) }
    var sending by remember { mutableStateOf(false) }
    val palette = formPalette()

    fun help(): String {
        if (here == null) {
            return localized("Opens the form to pick the spot.")
        }
        return when (val p = plan) {
            is MoblinCloudCheckIn.Create -> localized("Adds ${p.place.name}, dated today.")
            is MoblinCloudCheckIn.Extend -> localized("Extends ${p.place.name} to today.")
            is MoblinCloudCheckIn.Stay -> localized("Still in ${p.place.name}.")
            null -> localized("Looking up where you are…")
        }
    }

    fun isAvailable(): Boolean {
        if (sending) {
            return false
        }
        return when (plan) {
            is MoblinCloudCheckIn.Create, is MoblinCloudCheckIn.Extend -> plannedCurrent == current
            is MoblinCloudCheckIn.Stay -> false
            null -> here == null
        }
    }

    fun checkIn() {
        val p = plan
        if (p != null) {
            sending = true
            model.moblinCloudPerformCheckIn(plan = p) { ok ->
                if (!ok || !places.loading.value) {
                    sending = false
                }
            }
        } else {
            presentingCreate.value = true
        }
    }

    fun isMoved(location: Location?): Boolean {
        return location?.latitude != here?.latitude ||
            location?.longitude != here?.longitude
    }

    suspend fun follow() {
        here = null
        plan = null
        sending = false
        while (true) {
            val location = model.moblinCloudCheckInLocation()
            if (isMoved(location)) {
                here = location
                plan = null
                if (location != null) {
                    val currentPlace = places.current.value
                    val planned = model.moblinCloudPlanCheckIn(
                        location = location,
                        current = currentPlace,
                    )
                    if (!currentCoroutineContext().isActive) {
                        return
                    }
                    plannedCurrent = currentPlace
                    plan = planned
                }
            }
            delay(5000)
        }
    }

    var previousLoading by remember { mutableStateOf(loading) }
    LaunchedEffect(loading) {
        if (loading != previousLoading) {
            previousLoading = loading
            if (!loading) {
                sending = false
            }
        }
    }

    val situation = PlaceCheckInSituation(
        locationEnabled = location.enabled,
        current = current,
    )
    LaunchedEffect(situation) {
        follow()
    }

    Button(
        action = { checkIn() },
        enabled = isAvailable(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("")
            Spacer(Modifier.weight(1f))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(localized("I'm here"))
                Text(
                    text = help(),
                    style = formFootnoteStyle,
                    color = palette.gray,
                )
            }
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun PlacesView(
    model: Model = LocalModel.current,
    places: MoblinCloudPlaces,
) {
    val loaded by places.loaded.collectAsState()
    val connected by places.connected.collectAsState()
    val placeList by places.places.collectAsState()
    val more by places.more.collectAsState()
    val loading by places.loading.collectAsState()
    val currentPlace by places.current.collectAsState()
    var presentingCreate by remember { mutableStateOf(false) }
    var previousConnected by remember { mutableStateOf(connected) }

    LaunchedEffect(connected) {
        if (connected != previousConnected) {
            previousConnected = connected
            if (connected) {
                model.moblinCloudLoadPlaces()
            }
        }
    }

    Form {
        if (loaded) {
            MoblinCloudPlaceLocationView(
                model = model,
                location = model.database.location,
                text = "⚠️ Enable Location to add the place you are at.",
                ownSection = true,
            )
            Section {
                PlaceCheckInView(
                    model = model,
                    places = places,
                    location = model.database.location,
                    presentingCreate = binding({ presentingCreate }, { presentingCreate = it }),
                )
                CreateButtonView {
                    presentingCreate = true
                }
                Sheet(
                    isPresented = presentingCreate,
                    onDismissRequest = { presentingCreate = false },
                ) {
                    NavigationStack {
                        PlaceEditView(
                            model = model,
                            title = "Create place",
                            place = null,
                        )
                        NavigationToolbar {
                            CloseToolbar(
                                presenting = presentingCreate,
                                onPresentingChange = { presentingCreate = it },
                            )
                        }
                    }
                }
            }
            Section(
                footerContent = {
                    Column(
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(localized("The published place you are at today is current, by its dates."))
                        Text("")
                        Text(
                            localized(
                                "I'm here publishes the place you are at, dated today, or keeps your current place when it is within 25 km.",
                            ),
                        )
                        Text("")
                        SwipeLeftToDeleteHelpView(kind = localized("a place"))
                        Text("")
                        Text(
                            localized(
                                "Add texts, pictures, links and tags to your places at [cloud.moblin.app](https://cloud.moblin.app/#travels).",
                            ),
                        )
                    }
                },
            ) {
                ForEach(placeList, id = { it.id }) { place ->
                    PlaceRowView(
                        model = model,
                        place = place,
                        current = place.id == currentPlace?.id,
                    )
                }
                if (more) {
                    key(loading) {
                        HCenter {
                            CircularProgressIndicator(color = formPalette().accent)
                        }
                    }
                    LaunchedEffect(loading) {
                        model.moblinCloudLoadMorePlaces()
                    }
                }
            }
        } else if (!connected) {
            FormRow {
                Text(
                    localized("Not connected to Moblin Cloud."),
                    style = formBodyStyle,
                )
            }
        }
    }
    NavigationTitle("Places")
}

@Composable
fun QuickButtonLivePlaceView(
    model: Model = LocalModel.current,
    places: MoblinCloudPlaces,
) {
    val loaded by places.loaded.collectAsState()
    val currentPlace by places.current.collectAsState()
    val connected by places.connected.collectAsState()
    var previousConnected by remember { mutableStateOf(connected) }

    fun current(): String {
        if (!loaded) {
            return noValue
        }
        return currentPlace?.name ?: localized("-- None --")
    }

    LaunchedEffect(connected) {
        if (connected != previousConnected) {
            previousConnected = connected
            if (connected) {
                model.moblinCloudLoadPlaces()
            }
        }
    }

    NavigationLink(
        destination = {
            PlacesView(model = model, places = places)
        },
    ) {
        TextItemLocalizedView(
            name = "Place",
            value = current(),
        )
    }
}
