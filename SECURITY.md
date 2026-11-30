# Security policy

## Reporting a vulnerability

Please do not open a public issue for a security problem. Report it privately through GitHub instead, with the form [Report a vulnerability](https://github.com/fredericgil/glosa/security/advisories/new), also in the repository's **Security** tab.

Describe the problem: what you did, what happened, and the Glosa version (shown in About). If a document triggers it, attach a made-up one, never a real document with personal data.

Only you and the maintainer see the report. You need a GitHub account.

## What to expect

Glosa is maintained by one person in spare time, so there is no fixed response time. Reports are read in batches. A confirmed problem is fixed in a new release, and the report is published as a security advisory once the fix is out. You are credited in the advisory unless you ask not to be. There is no bug bounty.

## Supported versions

Only the latest release gets security fixes. It runs on Android 8.0 or later, and a problem in Glosa counts on any of those versions, even one that no longer gets security updates.

## What counts as a security problem

Glosa reads Markdown files and keeps the reviewer's comments on the phone. It has no internet permission, never writes to the original file, and asks before opening a link in another app. A security problem is anything that breaks those promises, for example:

- a document or another app makes Glosa send data off the phone, or lets another app read the comments or stored copies;
- Glosa changes the original file;
- a link opens without the confirmation, or the confirmation shows a different target from the one that opens;
- a document makes the export or the annotated copy show comments the reviewer did not write;
- a document within the size and display limits freezes or closes the app.

## Out of scope

- A phone that is rooted or already compromised.
- What Android itself lets other software see, such as accessibility services, the keyboard or screenshots.
- A flaw in Android itself, on any version, that Glosa cannot avoid with a change of its own. Please report it to the Android project.
- A bug in a library Glosa uses, with no effect on Glosa. Please report it to the library's own project.
- Advisories in the build tools, which never run on the phone. The build uses a fixed version wherever one exists. [The v0.2.0 security audit](docs/verification/v0.2_security_audit.md) lists the ones accepted for v0.2.0, all fixed on 2026-11-30.
