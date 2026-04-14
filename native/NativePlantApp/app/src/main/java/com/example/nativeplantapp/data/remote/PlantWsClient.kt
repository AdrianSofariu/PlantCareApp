package com.example.nativeplantapp.data.remote

interface PlantWsClient {

    /**
     * Starts the persistent connection.
     * @param onMessageReceived A lambda that is executed when a message is received,
     * passing the raw JSON message string.
     */
    fun startListening(onMessageReceived: (String) -> Unit)

    /**
     * Closes the Websocket connection.
     */
    fun stopListening()
}