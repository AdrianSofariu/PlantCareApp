# Plant Care App

A full-stack application designed to help you keep track of your plants, their locations, and care schedules. It features real-time synchronization using WebSockets, ensuring your plant data is always up-to-date across all clients.

## Features

- **Plant Management**: Add, update, view, and delete plants in your collection.
- **Detailed Tracking**: Keep track of plant names, types, locations, last watered dates, and specific care notes.
- **Real-Time Sync**: Uses WebSockets to instantly broadcast changes (creates, updates, and deletes) to all connected clients.
- **Native Android Client**: Built with Kotlin and Modern Android Development practices.
- **Express Backend**: Fast and lightweight Node.js/Express REST API backed by a PostgreSQL database.

## Project Structure

This repository is a monorepo containing both the server and the native Android application:

- `/server` - The Node.js and Express backend. Handles REST API requests, WebSocket connections, and PostgreSQL database queries.
- `/native/NativePlantApp` - The Kotlin-based Android application.

## Technologies Used

### Backend
- **Node.js** & **Express** - RESTful API and server environment.
- **PostgreSQL** (`pg`) - Relational database for robust plant data storage.
- **Socket.io** - Real-time bidirectional event-based communication.

### Frontend (Android)
- **Kotlin** - Native Android development.
- Android Architecture Components.
- Retrofit (for API calls) & OkHttp (for WebSockets).

## Getting Started

### Prerequisites
- Node.js installed
- PostgreSQL database
- Android Studio

### Running the Server
1. Navigate to the `/server` directory: `cd server`
2. Install dependencies: `npm install`
3. Set up your environment variables in a `.env` file (e.g., PostgreSQL credentials, PORT).
4. Start the server: `npm start` (or `node server.js` depending on your scripts)

### Running the Android App
1. Open the `/native/NativePlantApp` directory in Android Studio.
2. Sync Gradle files.
3. Update the server URL in your Android app to point to your locally running server instance.
4. Run the app on an emulator or a physical Android device.
