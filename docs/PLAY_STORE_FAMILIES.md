# Google Play Families Program — Kids Worksheets

## Designed for Families

Kids Worksheets is designed for children ages **6–8** (NCERT Class 1) and targets the [Google Play Designed for Families](https://support.google.com/googleplay/android-developer/answer/9893335) program.

### Age-appropriate content

- All math lessons (number sense, addition, shapes, word problems) are curated in-app with bilingual English/Hindi hints and no user-generated content.
- VISUAL, PRACTICE, and CHALLENGE modes contain **no third-party advertising**.

### COPPA compliance

- No personal information is collected from children without verifiable parental consent.
- Analytics and ads are gated behind the consent/onboarding flow in the app shell.
- Learning screens (`GameScreen` / `MentalMathBoard`) do **not** display ads during active play.

### Advertising policy

- `AdBanner` may remain in the app shell (home, settings, post-level dialogs) for monetization of non-learning surfaces.
- **Recommendation:** Implement a **parent gate** before showing any interstitial or rewarded ad.
- Do not show ads on VISUAL / PRACTICE / CHALLENGE screens.

### Privacy

- See [PRIVACY_POLICY.md](PRIVACY_POLICY.md) for data handling details.
- Replace the stub `google-services.json` with your Firebase project before release.

### Store listing

- Set **Target audience** to ages 6–8 in Play Console.
- Enable **Designed for Families** and complete the Families Policy questionnaire.
- Declare ads and COPPA status accurately.
