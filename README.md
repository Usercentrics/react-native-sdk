<img src="https://i.ibb.co/Pr2KmHg/uc-logo.png" height="110" alt="Usercentrics" />

# Usercentrics
[![CI/CD](https://github.com/Usercentrics/react-native-sdk/actions/workflows/ci.yml/badge.svg?branch=develop)](https://github.com/Usercentrics/react-native-sdk/actions/workflows/ci.yml) [![npm version](https://img.shields.io/npm/v/@usercentrics/react-native-sdk)](https://www.npmjs.com/package/@usercentrics/react-native-sdk) <a href="https://twitter.com/intent/follow?screen_name=usercentrics">
    <img src="https://img.shields.io/twitter/follow/usercentrics?style=social&logo=twitter"
            alt="follow on Twitter">
</a>

# Already a customer?

In case you wish to report an issue, we provide a [dedicated page](https://usercentricssupport.zendesk.com/hc/en-us/requests/new) specifically for this purpose. By accessing the provided link and submitting a ticket our team will address your concerns with the utmost efficiency, ensuring a prompt resolution.

# Welcome!

You are now one step closer to make **privacy** a core feature in your application. We are very happy that you decided to make this a priority. We are here to help you **build trust** with your users.

## The Usercentrics Apps SDK

The Usercentrics Apps SDK is a native Consent Management Platform solution for mobile apps, mobile games & TV applications, that enables the collection, documentation, and management of your user's privacy choices, in order to ensure legal compliance for legal regulations around the world.

<p align="center">
<img src="https://docs.usercentrics.com/cmp_in_app_sdk/latest/assets/media/predefinedUI.png" alt="Usercentrics UI" />
</p>

## 📋 Requirements

### Mobile Platforms
* **Android 7.0 (API 24)** or higher
* **iOS 11** or higher

### Development Environment
* **Node.js 18.0+** (LTS recommended)
* **npm 9.0+** or **Yarn 1.22+**
* **TypeScript 5.1+**
* **React 18.2+** (React 19 supported)
* **React Native 0.74.3+** (with Fabric support)

### Android Development
* **Java 17+** (OpenJDK or Oracle JDK)
* **Android SDK** with API 34+ platforms
* **Android NDK 25+**
* **Gradle 8.2+** (Gradle 8.13 used)
* **Kotlin 1.9.22+** (Kotlin 2.0.21 recommended)
* **Android Gradle Plugin 8.2+**

### iOS Development (macOS only)
* **Xcode 15.0+** with iOS SDK
* **CocoaPods 1.12+** (for the React Native pods; the native Usercentrics SDK is not a pod, see [iOS installation](#ios-installation-swift-package-manager))
* **React Native 0.75+** (the `spm_dependency` podspec helper that installs the native iOS SDK)
* **iOS Simulators** (recommended)

### Optional but Recommended
* **Watchman** (for better file watching)
* **Git** (for version control)
* **SDKMan** (for Java version management)

## Get started!

In order to use and test the SDK, you will need a Usercentrics Account. Get [started with a free trial](https://usercentrics.com/in-app-sdk/).

## Integration

Continue to our [documentation](https://usercentrics.com/docs/apps/intro/) for a step by step integration guide.

## iOS installation (Swift Package Manager)

From **2.37.0** the native iOS SDK reaches your app through **Swift Package Manager**, not CocoaPods. CocoaPods trunk has been read-only since 2026-12-02, so the `Usercentrics` and `UsercentricsUI` pods of 2.37.0 and newer are not published there, and the bridge does not support CocoaPods for the native iOS SDK any more. `react-native-usercentrics.podspec` adds the two Swift packages to the bridge pod with the React Native `spm_dependency` helper, pinned to the exact version of the bridge (`iosPackageVersion` in `package.json`):

| Product | Package |
|---|---|
| `Usercentrics` | `https://bitbucket.org/usercentricscode/usercentrics-spm-sdk` |
| `UsercentricsUI` | `https://bitbucket.org/usercentricscode/usercentrics-spm-ui` |

1. **Use React Native 0.75 or newer.** With an older React Native, `pod install` stops with an error that says so: upgrade React Native, or stay on `@usercentrics/react-native-sdk` 2.36.0 or older.
2. **Use dynamic frameworks and clean your Podfile.** Set `use_frameworks! :linkage => :dynamic` (or build with `USE_FRAMEWORKS=dynamic`) and remove any `pod 'Usercentrics'` or `pod 'UsercentricsUI'` line and any CocoaPods source line added for the native SDK. `pod install` adds the packages, and the first build downloads them from Bitbucket. Static frameworks (`use_frameworks! :linkage => :static`) are not supported, see "Static linking is not supported" below.
3. **Embed the frameworks in your app.** The frameworks of both packages are dynamic. `spm_dependency` links them to the bridge pod but nothing embeds them in the app, so an app without the step below builds and then crashes at launch with `dyld: Library not loaded: @rpath/Usercentrics.framework/Usercentrics`. Add a **Run Script** build phase to your app target, after `[CP] Embed Pods Frameworks`:

   ```sh
   set -e
   FRAMEWORKS_DIR="${TARGET_BUILD_DIR}/${FRAMEWORKS_FOLDER_PATH}"
   mkdir -p "${FRAMEWORKS_DIR}"
   for NAME in Usercentrics UsercentricsUI; do
     SOURCE="${BUILT_PRODUCTS_DIR}/${NAME}.framework"
     if [ ! -d "${SOURCE}" ]; then
       echo "error: ${SOURCE} does not exist: the Swift package ${NAME} was not built"
       exit 1
     fi
     rsync --archive --delete --filter "- Headers" --filter "- PrivateHeaders" --filter "- Modules" "${SOURCE}" "${FRAMEWORKS_DIR}/"
     if [ "${CODE_SIGNING_ALLOWED}" != "NO" ] && [ -n "${EXPANDED_CODE_SIGN_IDENTITY}" ]; then
       /usr/bin/codesign --force --sign "${EXPANDED_CODE_SIGN_IDENTITY}" ${OTHER_CODE_SIGN_FLAGS:-} --preserve-metadata=identifier,entitlements "${FRAMEWORKS_DIR}/${NAME}.framework"
     fi
   done
   ```

   This is the phase `Embed Usercentrics Swift package frameworks` of the `sample/` app. Do not add the two packages to your app target in Xcode as well: with statically linked pods the app then fails to link with `duplicate symbol ... UsercentricsUI_UsercentricsUI_SWIFTPM_MODULE_BUNDLE`.

**Static linking is not supported.** With `use_frameworks! :linkage => :static` `pod install` prints this message of React Native:

```
[SPM] WARNING!!! Pod react-native-usercentrics is using swift package(s) Usercentrics, UsercentricsUI with static linking, this might cause linker errors. Consider using USE_FRAMEWORKS=dynamic, see https://github.com/facebook/react-native/pull/44627#issuecomment-2123119711 for more information
```

The warning is right. On Xcode 16.4 (the CI of this repository, GitHub Actions) the sample fails to link with `ld: 3 duplicate symbols` (`UsercentricsUI_UsercentricsUI_SWIFTPM_MODULE_BUNDLE` and the Objective-C class and metaclass `UsercentricsUI_UsercentricsUI_SWIFTPM_MODULE_BUNDLER_FINDER`): the object of the `UsercentricsUI` package target is linked twice into the static archive of the bridge pod. Declaring only the `UsercentricsUI` product does not avoid it. The same sample links on Xcode 26.2, so the failure depends on the Xcode version. Use dynamic frameworks.

**What was verified, and what was not.** Verified on the `sample/` app with `use_frameworks! :linkage => :dynamic`, React Native 0.81.4 and the New Architecture on, Debug configuration: on GitHub Actions (Xcode 16.4, iOS Simulator) `test-rn`, `test-android` and `test-ios` pass (`sampleTests`: 122 tests, 0 failures); on Xcode 26.2 (CocoaPods 1.16.2, iOS 26.3 simulator) the app builds with and without the embed phase, crashes at launch without it, and starts with it. Not verified: the default linkage without `use_frameworks!` (the sample cannot test it: its `FirebaseAnalytics` pod needs frameworks and `pod install` stops with "Swift pods cannot yet be integrated as static libraries"), the legacy architecture, React Native 0.75 to 0.80, Release and device builds (the code signing part of the script), and Expo (the Run Script phase is a change of the Xcode project, which `expo prebuild` regenerates).

## Sample app

This repository includes a **`sample/`** app that demonstrates integrating the SDK. Use it as a reference and for local development.

## Quick Start

### 🚀 Automated Setup (Recommended)

The easiest way to get started is using our automated setup script:

```sh
# Check your development environment
npm run check-requirements

# Automatically install missing dependencies
npm run auto-setup

# Verify everything is ready
npm run check-requirements
```

### 📱 Running the Sample Project

### Option 1: Using Helper Scripts
```sh
# Install all dependencies
npm run install-dependencies

# Run Android app
npm run run-android

# Run iOS app (macOS only)
npm run ios
```

### Option 2: Manual Setup
* From root folder:
    ```sh
    npm install --legacy-peer-deps
    ``` 
* From `sample` folder:
    ```sh
    npm install --legacy-peer-deps
    ``` 

### iOS (macOS only)

From `sample` folder: 
```sh
npx pod-install
npx react-native run-ios
``` 

### Android

Make sure you have Android SDK configured, then from `sample` folder:
```sh
npx react-native run-android
```

## 🛠️ Development Scripts

| Script | Description |
|--------|-------------|
| `npm run auto-setup` | 🤖 Automatically install all required dependencies |
| `npm run check-requirements` | 🔍 Check development environment requirements |
| `npm run clean-all-caches` | 🧹 Clean all project and system caches |
| `npm run install-dependencies` | 📦 Install dependencies in root and `sample/` |
| `npm run run-android` | 🤖 Kill conflicting ports and run Android app |

### 🔧 Troubleshooting

If you encounter issues:

1. **Check Requirements**: `npm run check-requirements`
2. **Clean & Reinstall**: `npm run clean-all-caches && npm run install-dependencies`
3. **Auto Setup**: `npm run auto-setup` (installs missing tools)
4. **Manual Setup**: Follow the detailed error messages from check-requirements

### 📋 Environment Setup

The project includes intelligent scripts that will:
- ✅ Detect your operating system (macOS/Linux)
- ✅ Check for required tools and versions
- ✅ Install missing dependencies automatically
- ✅ Configure environment variables
- ✅ Apply necessary patches
- ✅ Verify the setup works correctly

## Consent Mediation

You can enable and run the Consent Mediation flow in the sample app by following the [documentation](https://usercentrics.com/docs/apps/features/consent-mediation/#enable-mediation).

## Maintainers
- [Usercentrics](https://github.com/Usercentrics)
