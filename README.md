# Digital Bank Mobile

Expo SDK 57 React Native client for the USER role of the Digital Bank API.

## Run locally

```bash
npm install
npx expo start
```

Scan the QR code with Expo Go, or press `a`/`i` for an emulator. The app uses the deployed API at `https://banking-system-pt28.onrender.com`.

## Notes

- Authentication state is stored in AsyncStorage and JWTs are attached by the Axios interceptor in `services/api.js`.
- The transfer PIN is stored locally as a SHA-256 hash using `expo-crypto`; it is never sent to the backend.
- This app intentionally exposes only USER features. Non-USER roles are rejected at login.
