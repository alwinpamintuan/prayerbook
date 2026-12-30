# Prayerbook Studio

Open [PrayerbookStudio.cmd](PrayerbookStudio.cmd) on Windows. It uses `JAVA_HOME` or Android Studio’s bundled Java runtime. On a fresh checkout, the first build needs the Android SDK, Gradle dependencies and a network connection. Once built, the editor works offline.

Select **English** or **Filipino** on any editor page. This changes the Studio controls and the edition you are editing or previewing. Both editions stay together in the same draft.

## Update a starter collection

Choose **Starter collections** in the sidebar. Select one of the fourteen editable collections included on the phone and preview the prayers in English or Filipino. **Back to editor** returns to your current draft. If you switch to another album, Studio asks before discarding unsaved edits.

- **Use original text** creates a fresh draft from the bundled prayers. The draft retains the collection and item IDs. Its revision starts one higher than either the original or your latest local publication, whichever is newer.
- **Edit published** continues from the latest version on this computer, including your recordings, timing marks, text changes and artwork. This option appears after you publish locally.

**Upgrading a family Litany from 0.2?** The new built-in Litanies and your family edition may both be revision 2. Choose **Edit published** or **Open file** for your saved family archive. Studio keeps your text, credits and recordings and starts at revision 3, or higher if you have a newer publication. **Use original text** starts from the new built-in prayers. Studio keeps the two editions separate and does not merge them.

Edit the items, check both languages under **Preview**, then publish or export. Leave the cover empty to use the phone’s built-in art. The new revision updates the existing collection. The bundled texts and earlier local publications remain available. If the phone has a newer revision from another computer or an exported file, increase **Revision** above that number before sharing.

## Make an album

1. Choose **New album** and enter its English or Filipino title. Each album gets a stable ID such as `family.evening`. Keep that ID for corrections.
2. Under **Items**, choose a language, then fill in the title and text or attach a local recording. Switch languages to add the other edition of the same item. Add a separate item with a title and a YouTube link for an online bookmark.
3. For a guided item, open **Timing marks** for each recording. Add phrase boundaries by hand or import a tab-separated [Audacity label file](https://manual.audacityteam.org/man/importing_and_exporting_labels.html). Attach optional accompaniment separately to keep its volume adjustable.
4. Use **Preview** to read each edition. **Open recording** uses the computer’s default media application. Under **Sources**, record the owner, attribution and use status for each text and file. Treat anything unreviewed as family-only.
5. **Export file** saves a standalone `.prayerbook` archive at the chosen location. **Publish locally** adds a revision to this computer’s shelf. Either action saves the current draft. Changes after saving advance the revision. Reopen a published album or a file to prepare its next revision.

Studio drafts reference the chosen source files until saved. Keep those files available and unchanged while editing. Check the final recording against its cues before sharing. Replacing a recording clears that language’s cues. The editor checks file references, lengths, integrity and cue order. Actual pronunciation, decodability, word alignment and music balance need a listening check.

### Phone presentation in Android 0.8.1

Choose **Phone presentation** in the reading settings to preview the pages that appear on Android. **Automatic** keeps the usual reader and built-in arrangements. The choices depend on the text structure.

| Presentation | Prepare the entry |
| --- | --- |
| Prayer page | One plain reading in each language. |
| Litany | Use responses. Write an invocation and its response on two lines. Separate pairs with a blank line. |
| Reflection | Use steps. Separate prompts with blank lines. Select private reading separately when appropriate. |
| Nine days | Add a nine-day series with plain text. Set the presentation on each day that needs the layout. |

Use matching bilingual steps and text-only entries. A selected presentation requires Prayerbook 0.8.1 and exports format 4. Select **Automatic** throughout the album for older phones. The presentation controls the reading layout. It does not change prayer wording, add audio or turn on history for private entries.

### Pray by Occasion and guided reading

Use Prayerbook for Android 0.5 or later for albums with guide settings. These tools work offline. An album needs no recording, cover image or server.

1. Under **Items**, enter both titles. Add the English and Filipino prayer texts. Select **Edit guide** or **Baguhin** below the prayer text. The language selected in the editor also changes the guide controls.
2. Under **Occasions and timing**, select the main intention first, then any others. Main intentions appear higher in the results. One item can appear under several occasions. Choose an optional schedule for suggestions on Today. Both languages share the same choices.
3. Under **Reading and series**, choose a reading style. **Simple text** supports optional recordings. **Step by step** uses a blank line between pages. **Leader and all** uses two lines per page, one for the leader and one for the response, with a blank line between pairs. Use the same number of pages in both languages, up to 500. The two structured styles use text only.
4. Choose **Private reading** to skip reading history on the phone for sensitive topics. Use bilingual text without media or day tracking. This setting does not hide the text from anyone with access to the album.
5. Choose **Apply** to update the draft. **Cancel** leaves the item unchanged. **Clear guide** followed by **Apply** removes guide settings, including any starter suggestions. Review both languages in **Preview**, then export or publish the album.

To create a multi-day prayer, add an item per day. In **Reading and series** turn on **Part of a series**. For the first item, enter a stable ID such as `family-gratitude`, names in both languages, the day number and a total of 2 to 200 days. On the next item, choose **Fill from existing series** to prefill the next available number. Check that each day appears exactly once and the titles and total agree before sharing. Keep the ID across revisions. The original Stations, Simbang Gabi and built-in novenas already have day or station tracking.

### Collection artwork

Studio automatically picks a symbol from the album ID. Open **Album → Choose symbol** to select a different one or restore **Automatic**. The preview updates immediately. Explicit choices from the original twelve require Prayerbook for Android 0.3 or later. Choosing Vigil light, Chalice, Dove, Basilica or Bouquet requires version 0.5 or later.

**Choose cover** adds a JPEG, PNG or WebP image that takes priority over the symbol. **Remove cover** restores the previous symbol and leaves the original image file on your computer.

### Timing format

Use UTF-8 text, one phrase per line. Separate fields with tabs. Start and end are seconds, with an optional decimal point. A point label has equal times and continues until the next phrase. Speaker and bead are optional. Use `Response` for the responding voice and keep the same bead number through a call and its response.

```text
0.000	2.400	First phrase	Lead	1
2.400	4.800	Next phrase	Response	1
```

## Deliver to a phone

**Manual import.** Transfer the exported file to the phone, then select it in Prayerbook and review the proposed change. Existing or older revisions are skipped. Only accept files from trusted people. The archive checks for damage and lacks a public publisher signature.

**Home Wi-Fi.** Put the phone and computer on the same private network. Open **Home Wi-Fi**, choose the computer’s address and start sharing. If Windows asks about the firewall, allow the private home network only. Transfer the private pairing file to the phone or paste the pairing code in Prayerbook. Keep Studio open with sharing on while the phone checks for updates. No router port forwarding is needed.

A paired phone can read all published albums. Keep the code and file private, and remove the transferred pairing file from shared locations once paired. **Stop sharing** ends the listener. **Unpair all phones** invalidates existing codes. Pair again if the computer’s address or identity changes. If the devices cannot reach each other, use manual import.

## Storage and integration

- Studio uses `%LOCALAPPDATA%\Prayerbook Studio\published` for published albums, `working` for extracted editing copies and `identity` for private pairing credentials. Keep the identity folder out of exported packs. Publishing and export never send data to an online service.
- A pack is a ZIP with `manifest.json` first. With automatic presentation, explicit guide settings or any of the five new symbol choices use format 3. Other exports retain format 1 for **Automatic** or format 2 for the original explicit symbols, even with a cover image. All formats include the publisher-qualified album ID, revision, ordered entries, per-language recording paths and cues, optional cover and accompaniment, source credits and a SHA-256 index for every asset. The digest identifies the exact recording. File paths are restricted to simple names or a single `assets/` directory.
- The limits are 200 entries per album, 1 GiB of media per album, 12 MiB per cover and 4 MiB of manifest data. Allow room for the incoming ZIP, extracted media and any old editions. Use common Android-compatible formats such as M4A, MP3 and MP4. Device decoder support varies.
- The shared installer validates the archive in a private staging directory before an atomic move to `root/publisher.album/revision`. `Packs.list(root)` selects the newest valid revision per ID. `Packs.read(directory)` reopens a specific edition for resume. Old editions are retained. Keep personal items and preferences outside this root.
- For manual import call `Packs.inspect(input)`, show the preview, reopen the file and pass that preview to `Packs.install(input, root, expected)`. For paired transfers call `StudioClient(code).sync(root)` on an I/O thread. Both paths use the same checks. Interrupted transfers leave previous editions usable.
- Sharing uses TCP port 45678 on one private IPv4 address, TLS 1.2 or later, a certificate pinned by the pairing code and a random credential. The phone requests missing or newer revisions. Studio receives no private recordings, bookmarks or listening history.

## Development checks

From the repository root, run the following in PowerShell with Android Studio installed.

```powershell
$env:JAVA_HOME = "$env:ProgramFiles\Android\Android Studio\jbr"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat :core:test :studio:test :studio:installDist
.\studio\PrayerbookStudio.cmd --check
```

Use `.\gradlew.bat :studio:run` for live development. The distribution stays under `studio/build/install/PrayerbookStudio`. Rebuild it after changing the code. Tests include local TLS loopback, credential rejection, revision handling, corrupted archives and off-screen Compose rendering. Check real Wi-Fi, firewall behavior and audio playback on the target devices separately.

The Studio tests generate text-only example files under `studio/build/reports/examples/`. Import `family.evening-2.prayerbook`, then `family.evening-3.prayerbook`. The same album should gain a second item. Its first prayer should appear in the family and thanksgiving occasions. Importing revision 2 again should leave revision 3 active.
