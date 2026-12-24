# Contact App (Android — Kotlin, RecyclerView, Room, Implicit Intents)

A Material 3 personal contacts manager built in Kotlin featuring **Room SQLite**, **RecyclerView (`ListAdapter` + `DiffUtil`)**, **real-time search & group filtering**, and **Implicit Intents for Dialing & Messaging**.

## Features Implemented
- **Full CRUD Management** (`MainActivity`, `ContactDetailActivity`, `AddEditContactActivity`, swipe-to-delete with Undo Snackbar)
- **Real-Time Search & Group Filters** (Search by name, phone, email, or company; filter by `All`, `Favorites`, `Family`, `Work`, `Friends`)
- **Implicit Intents for Dialing & Messaging**
  - `Intent.ACTION_DIAL` with `tel:` URI
  - `Intent.ACTION_SENDTO` with `smsto:` URI and `sms_body`
  - `Intent.ACTION_SENDTO` with `mailto:` URI + `Intent.ACTION_SEND` contact sharing
  - `<queries>` visibility rules in `AndroidManifest.xml` + `ActivityNotFoundException` safe handling

## Running the App
Open `contact-app` in **Android Studio** (or run `./gradlew assembleDebug` with an Android SDK configured).
