package ua.edu.mobile.smartlife.ui.location

import android.Manifest
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.events.MapEventsReceiver
import ua.edu.mobile.smartlife.data.model.HealthRecord
import ua.edu.mobile.smartlife.data.model.RecordType
import ua.edu.mobile.smartlife.ui.components.PermissionCard
import ua.edu.mobile.smartlife.ui.components.rememberPermissionsState
import java.util.Locale

@Composable
fun MapScreen(
    onBack: () -> Unit,
    viewModel: MapViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val permissions = rememberPermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    var mapView by remember { mutableStateOf<MapView?>(null) }
    var selectedRecord by remember {
        mutableStateOf<HealthRecord?>(null)
    }

    val records = state.records

    val points = remember(records) {
        records.mapNotNull { record ->
            val latitude = record.latitude
            val longitude = record.longitude

            if (latitude != null && longitude != null) {
                GeoPoint(latitude, longitude)
            } else {
                null
            }
        }
    }

    val currentLocation = state.currentLocation?.let {
        GeoPoint(it.latitude, it.longitude)
    }

    val selectedPoint = state.selectedPoint

    val selectedPointDistance = selectedPoint?.let {
        viewModel.calculateDistance(
            it.latitude,
            it.longitude
        )
    }

    LaunchedEffect(permissions.allGranted) {
        if (permissions.allGranted) {
            viewModel.getCurrentLocation()
        }
    }

    fun showAllPoints() {
        val map = mapView ?: return

        viewModel.clearSelectedPoint()
        selectedRecord = null

        when {
            points.size > 1 -> {
                map.zoomToBoundingBox(
                    BoundingBox(
                        points.maxOf { it.latitude },
                        points.maxOf { it.longitude },
                        points.minOf { it.latitude },
                        points.minOf { it.longitude }
                    ),
                    true,
                    100
                )
            }

            points.size == 1 -> {
                map.controller.animateTo(points.first())
                map.controller.setZoom(16.0)
            }

            currentLocation != null -> {
                map.controller.animateTo(currentLocation)
                map.controller.setZoom(15.0)
            }
        }
    }

    fun showMyLocation() {
        val location = currentLocation ?: return

        mapView?.controller?.animateTo(location)
        mapView?.controller?.setZoom(16.0)
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        // Заголовок карти
        Text(
            text = "Карта записів (${records.size})",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 12.dp
            )
        )

        // Карта та елементи поверх неї
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {

            AndroidView(
                modifier = Modifier.fillMaxSize(),

                factory = { ctx ->
                    Configuration.getInstance().userAgentValue =
                        ctx.packageName

                    MapView(ctx).apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        setBuiltInZoomControls(false)

                        controller.setZoom(12.0)

                        controller.setCenter(
                            currentLocation
                                ?: points.firstOrNull()
                                ?: GeoPoint(46.4825, 30.7233)
                        )

                        mapView = this
                    }
                },

                update = { map ->
                    map.overlays.clear()

                    // 1. Маркери всіх записів
                    records.forEach { record ->

                        val latitude = record.latitude ?: return@forEach
                        val longitude = record.longitude ?: return@forEach

                        val marker = Marker(map).apply {
                            position = GeoPoint(latitude, longitude)

                            title = when (record.type) {
                                RecordType.WATER ->
                                    "Вода: ${record.value} л"

                                RecordType.PULSE ->
                                    "Пульс: ${record.value.toInt()} уд/хв"

                                RecordType.SLEEP ->
                                    "Сон: ${record.value} год"

                                RecordType.WEIGHT ->
                                    "Вага: ${record.value} кг"

                                RecordType.MOOD ->
                                    "Настрій"
                            }

                            snippet = record.dateTime

                            icon = TeardropMarkerDrawable(
                                AndroidColor.rgb(0, 115, 105),
                                context
                            )

                            setAnchor(
                                Marker.ANCHOR_CENTER,
                                Marker.ANCHOR_BOTTOM
                            )

                            setOnMarkerClickListener {
                                    clickedMarker, _ ->

                                selectedRecord = record
                                viewModel.clearSelectedPoint()

                                clickedMarker.showInfoWindow()
                                true
                            }
                        }

                        map.overlays.add(marker)

                        if (selectedRecord?.id == record.id) {
                            marker.showInfoWindow()
                        }
                    }

                    // 2. Поточне місцезнаходження
                    currentLocation?.let { location ->

                        map.overlays.add(
                            Marker(map).apply {
                                position = location
                                title = "Ви тут"
                                snippet = "Поточне місцезнаходження"

                                icon = createCurrentLocationIcon(context)

                                setAnchor(
                                    Marker.ANCHOR_CENTER,
                                    Marker.ANCHOR_CENTER
                                )
                            }
                        )
                    }

                    // 3. Обрана користувачем точка
                    selectedPoint?.let { point ->

                        map.overlays.add(
                            Marker(map).apply {
                                position = point
                                title = "Обрана точка"

                                snippet = String.format(
                                    Locale.US,
                                    "%.5f, %.5f",
                                    point.latitude,
                                    point.longitude
                                )

                                icon = TeardropMarkerDrawable(
                                    AndroidColor.rgb(190, 55, 55),
                                    context
                                )

                                setAnchor(
                                    Marker.ANCHOR_CENTER,
                                    Marker.ANCHOR_BOTTOM
                                )
                            }
                        )
                    }

                    // 4. Обробка дотику до карти
                    val receiver = object : MapEventsReceiver {

                        override fun singleTapConfirmedHelper(
                            point: GeoPoint
                        ): Boolean {
                            selectedRecord = null
                            viewModel.selectPoint(point)

                            return true
                        }

                        override fun longPressHelper(
                            point: GeoPoint
                        ): Boolean {
                            return false
                        }
                    }

                    map.overlays.add(
                        0,
                        MapEventsOverlay(receiver)
                    )

                    map.invalidate()
                }
            )

            // Картка вибраної точки поверх карти
            selectedPoint?.let { point ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 12.dp,
                            vertical = 12.dp
                        ),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF7FC),
                        contentColor = Color(0xFF29232D)
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 5.dp
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = 16.dp,
                                end = 8.dp,
                                top = 12.dp,
                                bottom = 12.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Обрана точка",
                                color = Color(0xFF29232D),
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = String.format(
                                    Locale.US,
                                    "%.5f, %.5f",
                                    point.latitude,
                                    point.longitude
                                ),
                                color = Color(0xFF29232D),
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Text(
                                text = selectedPointDistance?.let {
                                    "Відстань від вас: ${
                                        String.format(
                                            Locale.getDefault(),
                                            "%.0f",
                                            it
                                        )
                                    } м"
                                } ?: "Місцезнаходження користувача недоступне",
                                color = Color(0xFF29232D),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        TextButton(
                            onClick = {
                                viewModel.clearSelectedPoint()
                            }
                        ) {
                            Text(
                                text = "×",
                                color = Color(0xFF29232D),
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                    }
                }
            }

            // Повідомлення про помилку
            state.error?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 100.dp)
                )
            }

            // Дозвіл на геолокацію
            if (!permissions.allGranted) {
                PermissionCard(
                    title = "Доступ до геолокації",
                    description = "Надайте доступ до геолокації, щоб бачити своє поточне місцезнаходження та відстань до вибраної точки.",
                    onRequestPermission = permissions.requestPermissions
                )
            }

            // Кнопки керування картою
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MapControlButton("+") {
                    mapView?.controller?.zoomIn()
                }

                MapControlButton("−") {
                    mapView?.controller?.zoomOut()
                }

                MapControlButton("⊡") {
                    showAllPoints()
                }

                MapControlButton("◎") {
                    showMyLocation()
                }
            }
        }
    }

    // Життєвий цикл карти
    DisposableEffect(lifecycleOwner, mapView) {
        val map = mapView

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> map?.onResume()
                Lifecycle.Event.ON_PAUSE -> map?.onPause()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            map?.onPause()
        }
    }
}

// Кнопка керування картою
@Composable
private fun MapControlButton(
    symbol: String,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(0.dp),
        colors = androidx.compose.material3.ButtonDefaults
            .filledTonalButtonColors(
                containerColor = Color(0xFF80DEEA),
                contentColor = Color(0xFF263238)
            )
    ) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.titleLarge
        )
    }
}

// Синя позначка поточного місцезнаходження
private fun createCurrentLocationIcon(
    context: Context
): GradientDrawable {
    val density = context.resources.displayMetrics.density

    return GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(AndroidColor.rgb(55, 145, 245))
        setStroke(
            (3 * density).toInt(),
            AndroidColor.WHITE
        )
        setSize(
            (17 * density).toInt(),
            (17 * density).toInt()
        )
    }
}

// Краплеподібний маркер
private class TeardropMarkerDrawable(
    private val markerColor: Int,
    context: Context
) : Drawable() {

    private val density =
        context.resources.displayMetrics.density

    private val width = (36 * density).toInt()
    private val height = (46 * density).toInt()

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun getIntrinsicWidth(): Int = width

    override fun getIntrinsicHeight(): Int = height

    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    override fun draw(canvas: Canvas) {
        val bounds = bounds

        val left = bounds.left.toFloat()
        val top = bounds.top.toFloat()

        val w = bounds.width().toFloat()
        val h = bounds.height().toFloat()

        val centerX = left + w / 2f

        val path = Path().apply {
            moveTo(centerX, top + h)

            cubicTo(
                left + w * 0.38f,
                top + h * 0.78f,
                left,
                top + h * 0.48f,
                left,
                top + h * 0.32f
            )

            cubicTo(
                left,
                top + h * 0.12f,
                left + w * 0.18f,
                top,
                centerX,
                top
            )

            cubicTo(
                left + w * 0.82f,
                top,
                left + w,
                top + h * 0.12f,
                left + w,
                top + h * 0.32f
            )

            cubicTo(
                left + w,
                top + h * 0.48f,
                left + w * 0.62f,
                top + h * 0.78f,
                centerX,
                top + h
            )

            close()
        }

        paint.color = markerColor
        paint.style = Paint.Style.FILL
        canvas.drawPath(path, paint)

        paint.color = AndroidColor.WHITE
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f * density
        canvas.drawPath(path, paint)

        paint.style = Paint.Style.FILL

        paint.color = AndroidColor.WHITE
        canvas.drawCircle(
            centerX,
            top + h * 0.30f,
            w * 0.11f,
            paint
        )
    }

    override fun setAlpha(alpha: Int) {
        paint.alpha = alpha
    }

    override fun setColorFilter(
        colorFilter: android.graphics.ColorFilter?
    ) {
        paint.colorFilter = colorFilter
    }
}