# DuyKhai Cover Launcher

An independent Android launcher project for Samsung Galaxy Z Flip 5 and Z Flip 6 cover screens.

## Project scope
- Show launchable apps installed on the phone in an app grid.
- Launch apps from the cover-screen launcher.
- Keep the project independent from all other Khaind2026 repositories.
- Target One UI 7 and One UI 8 first; One UI 9 compatibility is a later validation target.
- Root is not a requirement for the basic launcher.

## Important compatibility note
A normal Android app cannot guarantee that Samsung will allow every third-party activity to appear on the cover display. Cover-screen routing is controlled by Samsung framework settings and firmware policy. This first source milestone is a clean Android launcher foundation; actual Z Flip cover routing must be validated on physical Flip 5 and Flip 6 devices. Optional ADB/Shizuku setup may be added only where required and documented.

## Build
The repository includes a GitHub Actions workflow that builds a debug APK on each push. The artifact is named `DuyKhaiCoverLauncher-debug`.

## Upstream research and licensing
The feature research references [OpenCover](https://github.com/Shmubbier/OpenCover), a GPL-3.0 project for the Galaxy Z Flip 5 cover screen. This initial scaffold does not copy OpenCover source files. If GPL-licensed OpenCover code is incorporated in a later milestone, its license, copyright notices, source availability, and derivative-work obligations will be preserved.

## Current milestone
- [x] Independent repository initialized
- [x] Basic installed-app grid and launch action
- [x] CI debug build workflow
- [ ] Verify cover-screen launch routing on Galaxy Z Flip 5
- [ ] Verify cover-screen launch routing on Galaxy Z Flip 6
- [ ] Add cover-specific navigation and app pinning after device validation
