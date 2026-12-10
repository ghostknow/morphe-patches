# myTV SUPER ATV patches for Morphe

Unofficial patch bundle for the **myTV SUPER Android TV** (`com.tvb.mytvsuper.atv`) app,
built on the [Morphe](https://morphe.software) patcher. Not affiliated with Morphe or with TVB.

## ❓ About

One patch: remove all client-side ads by reporting the account as a subscriber.

### How to use these patches

Add this repo URL to Morphe Manager:
`https://github.com/ghostknow/morphe-mytvsuper-atv-patches`

<a href="https://morphe.software/add-source?github=ghostknow/morphe-mytvsuper-atv-patches&name=myTV%20SUPER%20ATV%20patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

<!-- PATCHES_START EXPANDED -->
> **[v1.0.1-dev.1](https://github.com/ghostknow/morphe-mytvsuper-atv-patches/releases/tag/v1.0.1-dev.1)**&nbsp;&nbsp;•&nbsp;&nbsp;`dev`&nbsp;&nbsp;•&nbsp;&nbsp;1 patches total
<details open>
<summary>📺 myTV SUPER (Android TV) (Android TV)&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**Package name:** `com.tvb.mytvsuper.atv`

**🎯 Supported versions:**

| 4.3.6 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable ads](#disable-ads) | Removes all client-side ads by reporting the account as a subscriber everywhere the app checks. |  |

</details>

<!-- PATCHES_END -->

## 📝 Notes

- Target: `com.tvb.mytvsuper.atv`, tested against **4.3.6** (versionCode 521, minSdk 24).
  Ships as a split APK archive (`.apks`).
- The app gates every ad decision through `RemoteConfigAdManager.Companion.isAdFreeUser()`,
  a nullable Boolean companion field set from the Boss API (`BossUserAccount.adFree`).
  Forcing it to `Boolean.TRUE` routes all `needCallAd()` calls to the subscriber path,
  skipping: preroll, midroll, postroll, VOD instream, liveroll, L-shape, GIS, keyup, offroll.
- **Build note:** the apktool rebuild must use `--no-res` to preserve the original resource
  table. Full resource re-encoding corrupts ExoPlayer drawable references
  (`exo_controls_repeat_off`) and causes a crash on the player screen.
- **Paid content (channels, VOD) requires a valid subscription token.** This patch removes ads only.

## 🛠 Files

```
patches/src/main/kotlin/app/ghostknow/patches/
  shared/Constants.kt                      Compatibility + app targets for com.tvb.mytvsuper.atv
  mytvsuper_atv/DisableAdsPatch.kt         patches isAdFreeUser() to return Boolean.TRUE
  mytvsuper_atv/Fingerprints.kt            fingerprint for RemoteConfigAdManager.isAdFreeUser
```

## 📄 License

GPLv3, with the additional conditions in [NOTICE](NOTICE).
