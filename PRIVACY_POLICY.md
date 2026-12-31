# Privacy in this development build
Sessions, settings, recordings, imported copies, analyses, masters and edits stay in app-private local storage. Camera permission is requested explicitly for preview/recording and capability inspection. Recording is silent; microphone permission is not requested. No location, account, network access, advertising or analytics is used.

Imports and exports occur only after a user action through Android's document system. A selected external provider may have its own cloud/privacy behavior. The app does not automatically upload observations. Android device/app storage protections apply; files are not separately encrypted by LunarCaptures. Backup is disabled, though manufacturer transfer behavior may differ.

Clearing app data or uninstalling removes local recordings and results. Export anything you want to retain first. Processing preserves source recordings and stores new result versions separately. Failed exports may leave an incomplete copy at the selected destination, while the local master remains intact.

Users may swipe right to delete a session or app-private video after confirmation. Deleting a session keeps its videos. Deleting a video also removes its analysis/stack/edit files; the external original of an imported video is untouched. A local deletion marker (random clip ID and deletion time) prevents crash recovery from restoring deleted recordings. No marker is transmitted.
