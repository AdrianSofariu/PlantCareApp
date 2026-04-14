package com.example.nativeplantapp.domain.model
enum class SyncStatus {
    SYNCED,
    DIRTY_CREATE, // Created offline (needs POST)
    DIRTY_UPDATE, // Updated offline (needs PUT)
    DIRTY_DELETE  // Deleted offline (needs DELETE)
}