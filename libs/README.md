# CloudPOS SDK

Copy `cloudpossdkV1.6.3.1_Standard.aar` from your Android demo project `libs/` folder into this directory before building the Ionic app.

The demo references:

```gradle
implementation(name: 'cloudpossdkV1.6.3.1_Standard', ext: 'aar')
```

Without this AAR, the Cordova Android build will fail.
