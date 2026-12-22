# Android network timeline

![Checks](https://github.com/RanaNadeemAslam/android-network-timeline/actions/workflows/checks.yml/badge.svg)

When the default route changes, how long does Android take to report a validated network? This API 26+ library records selections, loss and validation on a monotonic clock. The demo keeps the last 100 events in memory and starts a fresh session on return.

<img src="monitor-demo/demo.png" width="310" alt="Emulator timeline with Wi-Fi, cellular and Wi-Fi again">

## Build and test

Use JDK 17 and Android SDK 36. Set ANDROID_HOME or configure the SDK in Android Studio.

```sh
./gradlew :handoff:testDebugUnitTest :monitor-demo:assembleDebug
./gradlew :monitor-demo:installDebug
```

The install task needs a connected test device or emulator. The [library](handoff/src/main/kotlin/Observe.kt) and [three callback ordering tests](handoff/src/test/kotlin/TimelineTest.kt) are separate from the sample app.

## Try the handoff

Run the monitor-demo app. With both connections available, disable Wi-Fi, wait for cellular validation and re-enable Wi-Fi. Read newest events first. In the captured Android 13 emulator run, validation arrived 376 ms after loss, then 15 ms after Wi-Fi selection. Those are example callback intervals on one emulator. They cannot establish VPN tunnel recovery, internet speed or a user-visible outage.

## Integrate

Add the handoff library module as a dependency. The manifest contributes ACCESS_NETWORK_STATE. The observer does not request traffic, read network names or save addresses. The main-thread callback needs a short handler.

```kotlin
private var observation: java.io.Closeable? = null

override fun onStart() {
    super.onStart()
    observation = getSystemService(android.net.ConnectivityManager::class.java)
        .observeDefault { entry -> render(entry) }
}

override fun onStop() {
    observation?.close()
    super.onStop()
}
```

Import dev.nadeemaslam.handoff.observeDefault and supply render. A late event for the previous network is ignored. Missing callbacks leave the display waiting. A handoff without a reported gap starts the clock at selection. Validation loss on the same network starts a new interval.

Run `./gradlew :handoff:testDebugUnitTest`. See [Android network callbacks](https://developer.android.com/develop/connectivity/network-ops/reading-network-state) and the [battery testing guide](https://nadeemaslam.dev/blog/vpn-battery-testing).

## Walkthrough

[Walk through a recorded network change and download the test sheet](https://nadeemaslam.dev/blog/android-vpn-network-switch?utm_source=github&utm_medium=referral&utm_campaign=mobile_reliability&utm_content=network_readme).

## License

[MIT](LICENSE) for the original project code. The Gradle wrapper is distributed under [Apache 2.0](https://github.com/gradle/gradle/blob/v8.13.0/LICENSE).
