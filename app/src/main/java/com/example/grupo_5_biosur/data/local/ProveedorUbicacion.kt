package com.example.grupo_5_biosur.data.local

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.example.grupo_5_biosur.data.model.Ubicacion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Obtiene la ubicación real del dispositivo usando GPS o red.
 * No depende de Google Play Services: usa [LocationManager].
 */
class ProveedorUbicacion(private val contexto: Context) {

    /** Indica si la app ya tiene algún permiso de ubicación concedido. */
    fun tienePermiso(): Boolean =
        ContextCompat.checkSelfPermission(
            contexto,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                contexto,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

    /** Devuelve coordenadas y una descripción legible de la posición actual. */
    suspend fun obtenerUbicacion(): Result<Ubicacion> = withContext(Dispatchers.IO) {
        if (!tienePermiso()) {
            return@withContext Result.failure(
                SecurityException("Se necesita el permiso de ubicación")
            )
        }

        val gestor = contexto.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return@withContext Result.failure(
                IllegalStateException("No se pudo acceder al GPS")
            )

        val proveedor = when {
            gestor.isProviderEnabled(LocationManager.GPS_PROVIDER) ->
                LocationManager.GPS_PROVIDER

            gestor.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ->
                LocationManager.NETWORK_PROVIDER

            else -> return@withContext Result.failure(
                IllegalStateException("Activa la ubicación del dispositivo")
            )
        }

        val actual = withTimeoutOrNull(15_000) {
            leerUbicacionActual(gestor, proveedor)
        }
        val ubicacion = actual
            ?: ultimaUbicacionConocida(gestor, proveedor)
            ?: return@withContext Result.failure(
                IllegalStateException(
                    "No se pudo obtener la ubicación. Intenta al aire libre."
                )
            )

        Result.success(
            Ubicacion(
                latitud = ubicacion.latitude,
                longitud = ubicacion.longitude,
                descripcion = describir(ubicacion.latitude, ubicacion.longitude)
            )
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun leerUbicacionActual(
        gestor: LocationManager,
        proveedor: String
    ): Location? = suspendCancellableCoroutine { continuacion ->
        val cancelacion = CancellationSignal()
        continuacion.invokeOnCancellation { cancelacion.cancel() }

        LocationManagerCompat.getCurrentLocation(
            gestor,
            proveedor,
            cancelacion,
            ContextCompat.getMainExecutor(contexto)
        ) { ubicacion ->
            if (continuacion.isActive) continuacion.resume(ubicacion)
        }
    }

    @SuppressLint("MissingPermission")
    private fun ultimaUbicacionConocida(
        gestor: LocationManager,
        proveedor: String
    ): Location? = runCatching { gestor.getLastKnownLocation(proveedor) }.getOrNull()

    /** Convierte las coordenadas en una dirección aproximada si el dispositivo lo permite. */
    @Suppress("DEPRECATION")
    private fun describir(latitud: Double, longitud: Double): String? {
        if (!Geocoder.isPresent()) return null

        return runCatching {
            Geocoder(contexto, Locale.getDefault())
                .getFromLocation(latitud, longitud, 1)
                ?.firstOrNull()
                ?.let { direccion ->
                    listOfNotNull(
                        direccion.thoroughfare,
                        direccion.subThoroughfare,
                        direccion.locality,
                        direccion.adminArea
                    )
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .distinct()
                        .joinToString(", ")
                }
                ?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }
}
