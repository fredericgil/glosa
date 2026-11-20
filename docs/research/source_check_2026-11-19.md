# Source check — the Brief's external claims against primary sources

> **Origin:** general-purpose agent launched by the producer, 2026-11-19, under `CLAUDE.md` — External citation verification (decisions.md 2026-11-19 — Publication readiness, point 5). Supporting material, not a spec document. Condensed by the producer from the agent's report.\
> **Verification status:** every row was checked against a primary source: the F-Droid index (index-v2, 5,002 packages), the apps' own source code (at the F-Droid build commit where it mattered), official documentation and the GitLab API. The agent installed and ran nothing. The producer re-checked the main finding (claim 1, Readwide and LxReader) in the agent's source clones.\
> **Untrusted sources:** listings, READMEs and third-party repositories were read as data only.

## Results

| # | Brief claim | Verdict | What the primary source says |
|---|---|---|---|
| 1 | §1: "No Markdown reader or editor on F-Droid lets the user comment on passages; 9 were checked" | **Wrong** | Of the 9, 7 have no passage comments or highlights (Markor, PilcrowMD, MarkReader, Markleaf, Fossify Documents, RZR, Book's Story): none were found in their listings, string resources or source. Two do. **Readwide** (`com.readwide.manager`, 1.0.22) has had notes and highlights since 1.0.17 (2026-08-14). Its changelog says: "Selected TXT or Markdown text can now be saved as a note or persistent highlight without changing the original document". Each note stores the source line number, the selected text and the text around it, in an app-private file; it leaves the app only inside the full JSON backup. **LxReader** (`io.gitlab.coolreader_ng.lxreader.fdroid`, 0.8.6) opens `.md`; selecting text creates a comment bookmark, exported as a percentage position, the selected text and the comment. A scan of every F-Droid listing found one more candidate, **Brevier** (`io.github.gurov.brevier`, on F-Droid since October 2026). Its listing says notes "go out as Markdown", but it could not be confirmed that notes work on a local `.md` file. |
| 2 | §1: e-book readers that annotate `.md` "either do not render it properly or export rendered text and pages instead of source lines" | Holds, with corrections | **KOReader:** the user guide says a `.md` opened directly "doesn't provide formatting", and converting it creates a new HTML file. The converter outputs no tables or task lists. **Episteme:** at the F-Droid build commit it does export annotations (Markdown, TXT, JSON, CSV), located by chapter and page. The alternatives report's "no readable export found" is out of date. **Readest:** highlights and notes on MD; the export gives a page number. Not on F-Droid. **LxReader:** exports a percentage. |
| 3 | §1: "Plannotator runs on the PC and reaches the phone over Tailscale" | Holds, with corrections | Its docs say to run it on the agent host. It reaches a phone over Tailscale Serve, or over a trusted Wi-Fi, LAN or private VPN using plain HTTP, and it "does not add a login screen or per-request authentication". It also offers encrypted share links that expire after 7 days. Licence: Apache-2.0. |
| 4 | §1: the agent provider's cloud documents with comments are "cloud-hosted and not free software" | Holds; the licence is not stated in the source | The provider's help article says a doc is "saved to your Claude account", and that opening a shared doc "requires a Claude account". You can select text and leave a comment, and mention the agent in it. Export to .docx, .pdf, .md and Google Docs. The Android app views and edits docs; the article does not say whether you can comment there. Nothing on licensing. |
| 5 | R8: "the last 100 new apps took a median of 43 days" | Holds, with corrections | Re-measured from the GitLab API: of the last 100 merged "New App" requests (merged 2026-11-02 to 2026-11-18), the open-to-merge median is 44.7 days (IQR 24.8–69.7, max 251.2). There were 497 open "New App" requests on 2026-11-19. The release report gives the window as 2026-06-06 to 2026-11-18, which cannot be right: about 300 such requests were merged between 2026-10-17 and 2026-11-19. Counting only merged requests leaves out the open ones, so the real wait is probably longer. |
| 6 | Privacy: a file opened through "Open with" grants no lasting access | Verified | developer.android.com says temporary URI permissions "last until the activity that receives them is finished". The ContentResolver reference says "only URI permissions granted with Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION can be persisted". Android's Files app (AOSP DocumentsUI) never sets that flag on "Open with". |

## Sources

- F-Droid index: https://f-droid.org/repo/index-v2.json
- Readwide: changelog and annotation code at the F-Droid build commit `ce8c96e`
- LxReader: tag 0.8.6, `ReaderView.kt`, `BookmarksPopup.kt`
- Brevier: https://f-droid.org/packages/io.github.gurov.brevier/
- KOReader user guide; Episteme at commit `e3008fd`; Readest README and export template
- Plannotator: https://docs.plannotator.ai/open-source/tailscale, https://docs.plannotator.ai/open-source/remote-access, https://github.com/backnotprop/plannotator
- Cloud documents: https://support.claude.com/en/articles/16923645-get-started-with-claude-docs
- GitLab API: `https://gitlab.com/api/v4/projects/fdroid%2Ffdroiddata/merge_requests?state=merged&labels=New%20App&order_by=merged_at&sort=desc`
- Android: developer.android.com content-provider basics; `ContentResolver.takePersistableUriPermission`; `Intent.ACTION_OPEN_DOCUMENT`; AOSP DocumentsUI `buildViewIntent`
