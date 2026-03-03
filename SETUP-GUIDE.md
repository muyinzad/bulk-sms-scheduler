# 📱 Bulk SMS Scheduler - Setup Guide

## Prerequisites

- Android Studio (for Android)
- Kotlin knowledge
- Basic understanding of Room database

## Setup

### 1. Create Project
```bash
# Clone or create new Android project
# Use Gradle with Kotlin DSL
```

### 2. Add Dependencies
```gradle
// build.gradle (app)
dependencies {
    // Room Database
    implementation "androidx.room:room-runtime:2.6.1"
    implementation "androidx.room:room-ktx:2.6.1"
    
    // Hilt DI
    implementation "com.google.dagger:hilt-android:2.48"
    kapt "com.google.dagger:hilt-compiler:2.48"
    
    // Coroutines
    implementation "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3"
    
    // POI for Excel (optional)
    implementation "org.apache.poi:poi:5.2.5"
}
```

### 3. Permissions
Add to AndroidManifest.xml:
```xml
<uses-permission android:name="android.permission.SEND_SMS" />
<uses-permission android:name="android.permission.READ_CONTACTS" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
```

### 4. Build & Run

```bash
# In Android Studio
# Build > Build APK
```

## Project Structure

```
app/src/main/java/com/smsempire/app/
├── data/
│   ├── local/     # Room database
│   └── model/       # Data models
├── domain/
│   └── service/     # Business logic
└── ui/             # UI layer
```

## Features

- ✅ Contact Management
- ✅ Campaign Creation
- ✅ SMS Scheduling
- ✅ CSV/Excel Import
- ✅ Device Contacts Import
- ✅ Template System
- ✅ SMS Logs

---

*Build your SMS app today! 📱*
