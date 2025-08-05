   1. Introduction

   1.1 Purpose
Define the requirements for an Android health-utility app that detects user blink rate using on-device ML and CameraX, issues smart break reminders, and syncs with wearables (Wear OS watches) to increase coverage of health metrics and nudging.

    1.2 Scope
- Platform: Native Android (minSdk 24+), Wear OS companion app.
- Key Users: Students, office workers, screen-heavy users, visually impaired users.
- No back-end/cloud dependency; all ML & analytics are local.
- Wearables integrate for increased measurement (e.g., heart rate, movement) and extra notification modalities.

    1.3 Definitions
-     Blink Rate:     Number of voluntary/involuntary eyelid closures per minute.
-     ML Kit:     On-device Google ML Kit for face/eye landmark detection.
-     Foreground Service:     Persistent background process for continuous monitoring.
-     Wearables:     Wear OS smartwatches paired via Bluetooth.

   2. Overall System Description

    2.1 Product Perspective
- Standalone mobile app with optional (but recommended) integration with Wear OS.
- Follows Google’s Material You guidelines; Jetpack Compose-based UI.
- Modular design: core Android logic, ML detection, Wear sync, notification builder.

    2.2 Product Functions
- Real-time blink rate detection via device front camera.
- Adaptive notifications for low blink rate (eye fatigue warning).
- Simple health analytics dashboard (trends/history).
- Syncs with Wear OS app to receive or share:
    - Heart rate during screen sessions (to detect stress/fatigue).
    - User activity (standing/sitting).
    - Ability to dismiss/postpone reminders via watch.
- All data stored securely on device; strict privacy.

    2.3 User Classes and Characteristics
-   Typical Adult User:   Installs, accepts permissions, runs in background.
-   Visually Impaired User:   Accessibility support (TalkBack, large fonts).
-   Health/Fitness User:   Enables additional metrics with smartwatch.

    2.4 Operating Environment
- Android phones/tablets (API 24+).
- Wear OS 3.0+ smartwatches.
- Device must have front camera for core features.

    2.5 Design/Implementation Constraints
- No cloud analytics, no camera/image data leaves device.
- Low-battery impact ( 90) triggers gentler reminders.
    - Detecting user is standing/walking disables break notification.
    - Extra info card: “Your blink rate + heart rate data shows you’re focused.”
- F5.3: Allow dismiss/postpone reminders from watch.
- F5.4: Display summary blink analytics on the watch (last hour/day).
- F5.5: Send gentle haptic feedback for reminders.

     3.1.6 Privacy/Security
- F6.1: Never store or transmit user images.
- F6.2: All health/usage data saved in encrypted Room database.
- F6.3: Explicit privacy policy, permission explanations, and toggles.

    3.2 Non-Functional Requirements

     3.2.1 Performance
- N1: Blink detection cycle completes within 50 ms/frame on midrange devices.
- N2: Foreground service uses <2% battery/hour during active monitoring.

     3.2.2 Usability
- N3: All features accessible within three taps from the main screen.
- N4: Minimal setup, auto-start on device boot (if allowed).

     3.2.3 Reliability
- N5: Service resumes if terminated by system (if permitted by OS).
- N6: Missing permissions handled gracefully (fallback: fixed timer reminders).

     3.2.4 Maintainability
- N7: Modular MVVM architecture.
- N8: All wearable integrations and ML logic are decoupled for future upgrades.

     3.2.5 Portability
- N9: App runs on all major Android OEMs and Wear OS partners.

     3.2.6 Compliance
- N10: Meets Google Play's privacy, accessibility, and data-minimization requirements.

   4. System Architecture (High-Level)

-     Android App    
    - CameraX + ML Kit logic
    - ForegroundService for monitoring
    - Room DB for storage
    - Jetpack Compose UI
    - Dagger/Hilt for DI
    - Health sync service for Wear OS
-     Wearable App    
    - MessageSync engine (Bluetooth LE)
    - Sensors API for HR/activity/ambient light
    - Tiny Compose-based UI
    - Haptic and notification actions

   5. User Interface Requirements

-     Main Screen:      
    - Current blink rate display, “Start/Pause” button, recent reminder history.
-     Trends/Analytics:      
    - Graphs of blink rate over time, reminder stats.
-     Reminders:      
    - Notification with action buttons (break taken, postpone, disable).
-     Settings:      
    - Permissions, baseline calibration, notification config, wearable linking.
-     Accessibility:      
    - Large font toggle, color scheme, voice support.

   6. External Interfaces

-     CameraX API     (front camera streaming)
-     ML Kit Face Detection     (on-device blink detection)
-     Bluetooth LE     (phone ↔️ Wear OS)
-     Wear OS Sensors API     (heart rate, activity, ambient light)
-     Notifications API     (high-priority breaks)
-     Android Accessibility API    

   7. Future Enhancements

- Custom model for squint detection.
- Integration with Google Fit/Health Connect for cross-app insight.
- Optional smartwatch-only operation (monitor blinks via external camera sensors if/when supported).

    This spec enables robust MVP implementation with extensibility for deeper health integration via wearables, while ensuring privacy and Play Store compliance from day one.    


