# FB Downloader (Android)

A small Android WebView wrapper for https://fdown.net/index.php. It can receive shared text links from other apps, paste a link, and open the FDown page.

## Build
Open this repository in Android Studio (Giraffe or newer), allow Gradle sync, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

Or use GitHub Actions: open **Actions**, select **Build Android APK**, and run the workflow. The APK is uploaded as the workflow artifact.

## Limitations
- This app is a WebView front end for a third-party website; it does not independently extract Facebook media.
- The third-party website may change, block requests, or stop accepting prefilled links.
- Some videos use protected, segmented, or browser blob downloads that Android DownloadManager cannot handle.
- Download only content you own or have permission to save, and follow Facebook and FDown terms.
