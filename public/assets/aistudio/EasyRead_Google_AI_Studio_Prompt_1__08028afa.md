# EasyRead -- Android App Implementation Prompt

Copy the prompt below into **Google AI Studio** to generate the Android
application.

------------------------------------------------------------------------

## Prompt for Google AI Studio

Act as a senior Android application developer, mobile UX designer, and
computer-vision engineer. Build a complete, functional Android
application named **EasyRead -- Smart Label Reader**.

The app is intended to help parents and older adults who have difficulty
reading small printed text on food packets, grocery products, medicine
labels, and everyday printed materials. The primary goal is
accessibility: users should be able to point their phone camera at text,
capture it, see it in large letters, and listen to it being read aloud.

Do not create only a visual mock-up. Implement a working Android
application with a clean architecture, real camera capture, OCR,
text-to-speech, and clear error handling.

### 1. Platform and technology

Use the following technology choices unless a strong technical reason
requires an alternative:

-   **Platform:** Native Android application.
-   **Language:** Kotlin.
-   **UI:** Jetpack Compose with Material 3.
-   **Minimum Android version:** Android 8.0 (API 26), where supported
    by the selected libraries.
-   **Camera:** CameraX.
-   **OCR:** Google ML Kit Text Recognition. Prefer on-device processing
    so captured label images can be processed without uploading them.
-   **Text-to-speech:** Android `TextToSpeech` engine.
-   **Architecture:** MVVM, with separate UI, ViewModel, and
    service/repository layers.
-   **Dependency management:** Gradle Kotlin DSL and version catalog
    where practical.

Do not require a paid API or cloud backend for the core scanning, OCR,
large-text display, or speech features. The basic app should work
offline after installation, subject to availability of the required
on-device OCR model and installed TTS language voice.

### 2. Main user experience

Design for people who may not be comfortable with smartphones. Keep the
app extremely simple:

-   Large buttons and large readable text.
-   High contrast, clear labels, and familiar icons.
-   Minimal screens and minimal steps.
-   Avoid tiny text, crowded layouts, complicated menus, and unnecessary
    animations.
-   Provide visible touch feedback and accessible content descriptions.
-   Support portrait orientation.
-   Use plain, friendly language.
-   Make the main actions easy to reach with one hand.

The home screen should show:

1.  App name: **EasyRead**
2.  Short description: "Point, scan, and listen."
3.  A prominent **Scan Text** button.
4.  A **Choose Photo** button to select an existing image.
5.  A **Language** control.
6.  A short instruction explaining how to hold the camera steady and
    ensure good lighting.

### 3. Camera scanning and image selection

Implement a working camera scanning flow using CameraX:

-   Request camera permission at the point it is needed.
-   Explain why camera permission is required.
-   Show a camera preview with a clear capture button.
-   Allow users to capture a photo of a packet, label, medicine box,
    document, or other printed material.
-   Allow users to retake the photo or continue with it.
-   Include an option to choose an existing image from the device
    gallery using the Android photo picker.
-   Handle denied permissions, unavailable cameras, invalid images, and
    capture failures gracefully.
-   Do not upload images to a server.

Where practical, provide a simple guide frame to help users position the
label. Do not imply that the guide frame guarantees accurate
recognition.

### 4. OCR text recognition

Use Google ML Kit Text Recognition to extract text from the captured or
selected image.

Requirements:

-   Process the image on-device.
-   Show a loading indicator while recognition is running.
-   Extract recognized text and preserve sensible paragraph and line
    breaks.
-   Display a useful message if no text is detected.
-   Handle blurred, rotated, dark, reflective, curved, or low-resolution
    images with helpful suggestions.
-   Let the user retake or select another image.
-   Do not silently invent missing words or correct uncertain text
    without indicating that it may be wrong.
-   Keep OCR processing separate from UI code.

If the selected ML Kit recognizer supports only certain scripts, clearly
explain the supported scripts. Do not claim reliable Malayalam OCR
unless the chosen model actually supports it. If Malayalam OCR is
unavailable in the selected implementation, explain the limitation and
keep English OCR working rather than pretending Malayalam text was
recognized.

### 5. Large-text reading screen

After OCR completes, navigate to a result screen.

The screen must include:

-   Recognized text in a large, high-contrast text area.
-   Font-size controls: **A−** and **A+**.
-   A **Read Aloud** button.
-   **Pause**, **Resume**, and **Stop** controls while speech is
    playing.
-   A **Scan Again** button.
-   A **Copy Text** action.
-   A **Share Text** action using Android's share sheet.
-   A clear empty/error state if no text was detected.

Use a sensible default font size and allow the user to enlarge it
substantially. Preserve line breaks so labels are easier to understand.

### 6. Text-to-speech and language support

Use Android `TextToSpeech` to read recognized text aloud.

Provide language choices for at least:

-   English
-   Malayalam, when a compatible TTS voice is installed on the device

Requirements:

-   Check whether the selected language is supported by the installed
    TTS engine.
-   If a voice is unavailable, explain how the user can install or
    select a supported voice in Android settings.
-   Never claim that speech is in Malayalam if the engine is speaking
    another language.
-   Provide speech rate controls such as Slow, Normal, and Fast.
-   Stop speech when the user leaves the result screen or starts another
    scan.
-   Release TTS resources appropriately.
-   Handle initialization and speech errors.

Language selection for speech is separate from OCR script support. Do
not assume that selecting Malayalam automatically enables Malayalam OCR
or translation.

### 7. Product information helper

Add an optional **Important Details** section that can help users locate
information in recognized text.

Attempt to identify and display likely matches for:

-   MRP / price
-   Manufacturing date
-   Expiry date / Use by / Best before
-   Ingredients
-   Allergen statements
-   Net quantity

Implementation requirements:

-   Use transparent, rule-based extraction for common label patterns
    where possible.
-   Display the original recognized text alongside any extracted fields.
-   Mark extracted values as **Possible match -- please verify**.
-   If a field is not found, display **Not detected** rather than
    guessing.
-   Do not calculate an expiry date or infer safety from incomplete
    text.
-   Do not provide medical advice or declare a medicine safe based on
    OCR.
-   For medicine labels, clearly tell users to verify the name,
    strength, dosage, and expiry with the original packaging or a
    pharmacist.

### 8. Translation (optional, clearly separated)

If translation is implemented, make it an optional feature and keep the
original OCR text visible.

-   Allow translation between English and Malayalam only when a suitable
    translation model or service is actually available.
-   Prefer on-device translation where feasible.
-   Clearly label translated text as a translation, not the original
    packaging text.
-   Do not send personal or sensitive label images or text to external
    services without explicit user consent.
-   If translation is not configured, leave the feature out or show a
    clear explanation. Do not simulate translation.

### 9. Screens to implement

Create these screens:

1.  **Home Screen**
    -   EasyRead branding
    -   Scan Text
    -   Choose Photo
    -   Language and accessibility settings
2.  **Camera Screen**
    -   Camera preview
    -   Capture button
    -   Back and retake actions
    -   Simple positioning guidance
3.  **Processing Screen**
    -   Progress indicator
    -   Message such as "Reading the text..."
4.  **Reading Results Screen**
    -   Large OCR text
    -   Font-size controls
    -   Read Aloud, Pause, Resume, Stop
    -   Scan Again, Copy, Share
    -   Optional Important Details section
5.  **Settings Screen**
    -   Preferred speech language
    -   Speech speed
    -   Default text size
    -   High-contrast option
    -   Short privacy explanation

### 10. Visual design

Use a calm, uncluttered, accessible design.

Suggested style:

-   App name: EasyRead
-   Primary colour: deep blue
-   Background: white or very light neutral
-   Text: near-black with strong contrast
-   Buttons: large, rounded, clearly labelled
-   Icons: simple and paired with text labels
-   Font: a highly readable Android sans-serif font

Avoid tiny captions and low-contrast grey text. Do not rely on colour
alone to communicate status.

### 11. Privacy and safety

-   Perform OCR locally on the device.
-   Do not store captured images or extracted text permanently by
    default.
-   Do not transmit scans to a server.
-   Explain camera and photo access clearly.
-   Do not request unrelated permissions such as contacts, location, or
    microphone.
-   Do not make medical, food-safety, or product-authenticity
    guarantees.
-   Warn that OCR may misread important numbers, dates, ingredients, and
    medicine details.
-   Always encourage users to check critical information against the
    original package or ask a pharmacist when appropriate.

### 12. Code quality and project structure

Generate a complete Android Studio project, not isolated snippets.

Use a maintainable structure similar to:

``` text
app/
  src/main/
    java/.../easyread/
      MainActivity.kt
      navigation/
      ui/
        screens/
        components/
        theme/
      viewmodel/
      data/
      ocr/
      camera/
      speech/
      utils/
    res/
      values/
      drawable/
    AndroidManifest.xml
```

You may adjust the package structure if needed, but keep
responsibilities separated.

Requirements:

-   Include all required Gradle dependencies and plugin configuration.
-   Include AndroidManifest permissions and declarations.
-   Implement runtime permission handling.
-   Use lifecycle-aware components.
-   Avoid deprecated APIs where practical.
-   Include meaningful comments for non-obvious logic.
-   Handle errors without crashing.
-   Do not leave TODOs, placeholder buttons, fake OCR output, or
    unimplemented core features.
-   Ensure all navigation destinations work.
-   Ensure TTS and camera resources are cleaned up correctly.

### 13. Testing and acceptance criteria

The implementation is complete only when these flows work:

1.  Launch the app and see the home screen.
2.  Tap **Scan Text**, grant camera permission, and capture a printed
    label.
3.  See a processing indicator while ML Kit recognizes the image.
4.  View the recognized text in large letters.
5.  Increase and decrease the font size.
6.  Tap **Read Aloud** and hear the recognized text.
7.  Pause, resume, and stop speech.
8.  Scan another image.
9.  Choose an image from the gallery and run OCR on it.
10. Copy and share recognized text.
11. Change speech language when a compatible voice is installed.
12. Use the app without an internet connection for its core on-device
    functions, after required models and voices are available.
13. Handle unreadable images, missing text, denied permissions, and
    unsupported TTS languages gracefully.

### 14. How to deliver the implementation

Work in a practical sequence:

**Step 1:** Inspect the project environment and state the Android Studio
/ Gradle assumptions.

**Step 2:** Create the project structure, Gradle configuration, theme,
and navigation.

**Step 3:** Implement the home screen and accessibility settings.

**Step 4:** Implement CameraX capture and gallery image selection.

**Step 5:** Integrate ML Kit OCR and show recognized text.

**Step 6:** Implement large-text controls and Android TextToSpeech.

**Step 7:** Add optional product-detail extraction with explicit
uncertainty labels.

**Step 8:** Test the complete application and fix compilation or runtime
errors.

For every step, provide the exact file path and complete file contents
for files that must be created or changed. Do not give partial snippets
when a complete file is required. Keep the project compiling after each
major step.

Before finishing, provide:

-   The final project file structure.
-   All Gradle dependencies used.
-   Android permissions required and why.
-   Exact steps to build and run the app on a physical Android phone.
-   Any limitations, especially OCR script support and installed TTS
    language requirements.
-   A short manual test checklist.

**Important:** Prioritize a reliable, simple scanning-and-reading app
over adding many advanced features. The first working version must
successfully capture an image, recognize text on-device, display it in
large letters, and read it aloud.

------------------------------------------------------------------------

## Recommended way to use this prompt

1.  Open Google AI Studio.
2.  Start a new app-building session or coding workspace.
3.  Paste the complete prompt above.
4.  Ask it to implement the app in stages rather than generating the
    entire project in one response.
5.  Create or download the generated project and open it in Android
    Studio.
6.  Run it on a physical Android phone and test it using real food
    packets and labels.

**Development tip:** Build and test the core flow (camera → OCR → large
text → speech) first. Add translation and product-detail extraction only
after that flow works reliably.
