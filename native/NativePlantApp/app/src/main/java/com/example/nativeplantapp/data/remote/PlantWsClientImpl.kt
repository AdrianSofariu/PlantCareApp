package com.example.nativeplantapp.data.remote

import android.os.Handler
import android.os.Looper
import android.util.Log
import io.socket.client.IO
import io.socket.client.Socket
import io.socket.emitter.Emitter
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlantWsClientImpl @Inject constructor(
    private val okHttpClient: OkHttpClient
) : PlantWsClient {

    private val TAG = "PlantWsClient"

    private val SOCKET_IO_URL = "http://10.0.2.2:3000"

    private val RECONNECT_DELAY_MS = 10000L

    private var socket: Socket? = null // Use the Socket.IO Socket object
    private var updateCallback: ((String) -> Unit)? = null
    private var isListening = false

    companion object {
        // Status Messages that the Repository will parse
        private const val CONNECTION_SUCCESS_MESSAGE = "{\"event\": \"status:connected\", \"data\": \"ok\"}"
        private const val CONNECTION_DISCONNECT_MESSAGE = "{\"event\": \"status:disconnected\", \"data\": \"error\"}"
        private const val CONNECTION_FAILURE_MESSAGE = "{\"event\": \"status:failure\", \"data\": \"error\"}"
        private const val SOCKET_IO_CONNECT_EVENT = Socket.EVENT_CONNECT
    }

    private val onConnect = Emitter.Listener {
        Log.d(TAG, "Socket.IO: Connection established.")
        updateCallback?.invoke(CONNECTION_SUCCESS_MESSAGE)
    }

    private val onDisconnect = Emitter.Listener {
        Log.d(TAG, "Socket.IO: Disconnected.")
        // Send disconnect status
        updateCallback?.invoke(CONNECTION_DISCONNECT_MESSAGE)
    }

    private val onError = Emitter.Listener { args ->
        val error = if (args.isNotEmpty()) args[0].toString() else "Unknown Error"
        Log.e(TAG, "Socket.IO: Error: $error")
        // Send failure status
        updateCallback?.invoke(CONNECTION_FAILURE_MESSAGE)
    }

    // The Emitter for custom broadcasted events, e.g., 'plant:created'
    private val onCustomEvent = Emitter.Listener { args ->
        if (args.isNotEmpty() && args[0] is JSONObject) {
            // Convert the received JSONObject back to a string for the existing parser
            val jsonString = args[0].toString()
            Log.d(TAG, "Socket.IO: Received custom event: $jsonString. Triggering listener.")
            updateCallback?.invoke(jsonString)
        } else {
            Log.w(TAG, "Socket.IO: Received non-JSON or empty message.")
        }
    }


    override fun startListening(onMessageReceived: (String) -> Unit) {
        if (isListening && socket?.connected() == true) {
            Log.d(TAG, "Socket.IO: Already connected and listening.")
            return
        }

        this.updateCallback = onMessageReceived
        isListening = true
        Log.d(TAG, "Socket.IO: Starting initial connection attempt...")

        try {
            // Create the Socket.IO client instance
            val options = IO.Options.builder()
                .setForceNew(true)
                .setReconnection(true) // Enable auto-reconnection
                .setReconnectionDelay(RECONNECT_DELAY_MS)
                .build()

            socket = IO.socket(SOCKET_IO_URL, options)

            // Attach listeners
            socket?.on(SOCKET_IO_CONNECT_EVENT, onConnect)
            socket?.on(Socket.EVENT_DISCONNECT, onDisconnect)
            socket?.on(Socket.EVENT_CONNECT_ERROR, onError)

            // Listen for the custom event emitted by the Node server (e.g., 'plant:created')
            socket?.on("plant:created", onCustomEvent)
            socket?.on("plant:updated", onCustomEvent)
            socket?.on("plant:deleted", onCustomEvent)

            socket?.connect()

        } catch (e: Exception) {
            Log.e(TAG, "Socket.IO client initialization failed", e)
        }
    }

    override fun stopListening() {
        socket?.off() // Remove all listeners
        socket?.disconnect()
        socket = null
        isListening = false
        Log.d(TAG, "Socket.IO: Connection closed and listeners stopped.")
    }
}