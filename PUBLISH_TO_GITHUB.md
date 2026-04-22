# Publishing JellyWave to GitHub

Your local git repository is ready! Follow these steps to publish to GitHub:

## Step 1: Create GitHub Repository

1. Go to [github.com/new](https://github.com/new)
2. Fill in repository details:
   - **Repository name:** `jellywave` or `jellywave-android`
   - **Description:** "Production-grade Jellyfin Android music player with Material You 3.5, offline downloads, Rockbox/DAP support, and dual-mode recommendations"
   - **Visibility:** Public
   - **Initialize with:** Nothing (we already have files)
   - **License:** MIT (already included)

3. Click **Create repository**

## Step 2: Connect Local Repository to GitHub

```bash
# Add remote (replace USERNAME with your GitHub username)
cd /home/meliko/jellyfinfrontendseerr
git remote add origin https://github.com/USERNAME/jellywave.git

# Verify remote
git remote -v
# Should output:
# origin  https://github.com/USERNAME/jellywave.git (fetch)
# origin  https://github.com/USERNAME/jellywave.git (push)
```

## Step 3: Push Code to GitHub

```bash
# Rename master to main (recommended)
git branch -M main

# Push to GitHub
git push -u origin main

# This will prompt for authentication:
# - Use Personal Access Token (GitHub -> Settings -> Developer settings -> Personal access tokens)
# - Or use SSH key if configured
```

## Step 4: Verify on GitHub

1. Visit `https://github.com/USERNAME/jellywave`
2. Confirm you see:
   - ✅ All code files
   - ✅ README.md displayed
   - ✅ LICENSE file
   - ✅ CONTRIBUTING.md
   - ✅ Debugging guides

## Step 5: Create Release (Optional but Recommended)

```bash
# Create an annotated tag
git tag -a v0.1.0-alpha -m "Initial alpha release - Jellyfin SDK integration pending"

# Push tag to GitHub
git push origin v0.1.0-alpha
```

Then on GitHub:
1. Go to Releases tab
2. Click "Draft a new release"
3. Select tag `v0.1.0-alpha`
4. Add release notes:

```
## JellyWave v0.1.0-alpha

Initial release of JellyWave - a modern Jellyfin music player for Android.

### Features
- Material You 3.5 Expressive design
- ExoPlayer integration with codec detection
- Offline download support
- Rockbox/DAP compatibility
- Dual-mode recommendations

### Known Issues
- Jellyfin SDK (0.9.0) unavailable in Maven repos
- Music loading features stubbed pending SDK availability
- See README.md for full status

### Artifacts
- Universal APK: Download from Actions or build locally
- F-Droid: Coming soon

### Installation
See [BUILD.md](BUILD.md) for detailed build instructions.

Thanks to all contributors!
```

5. Upload APK files:
   - `app/build/outputs/apk/libre/debug/app-libre-universal-debug.apk`

6. Check **Pre-release** checkbox
7. Click **Publish release**

## Step 6: Configure Repository Settings (Optional)

On GitHub repository page:

1. **Settings → General:**
   - ✅ Require pull request reviews before merging
   - ✅ Dismiss stale pull request approvals
   - ✅ Enable auto-delete head branches

2. **Settings → Branches:**
   - Set `main` as default branch
   - Add branch protection rule:
     - Branch name pattern: `main`
     - ✅ Require pull request reviews
     - ✅ Require status checks to pass

3. **Settings → Actions:**
   - Allow all actions and reusable workflows

## Step 7: GitHub Actions (Optional CI/CD)

Create `.github/workflows/build.yml`:

```yaml
name: Android Build

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  build:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v3
    
    - name: Set up JDK
      uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'temurin'
    
    - name: Make gradlew executable
      run: chmod +x ./gradlew
    
    - name: Run lint
      run: ./gradlew lint
    
    - name: Run tests
      run: ./gradlew test
    
    - name: Build APK
      run: ./gradlew assembleDebugLibre
    
    - name: Upload APK
      uses: actions/upload-artifact@v3
      with:
        name: debug-apk
        path: app/build/outputs/apk/libre/debug/
```

## Step 8: Add Topics (Optional but Helpful)

On GitHub repository page:
1. Click gear icon near "About"
2. Add topics:
   - `android`
   - `jellyfin`
   - `music-player`
   - `material-design`
   - `jetpack-compose`
   - `kotlin`
   - `exoplayer`

## Step 9: Share Your Project

- 📢 Post on Android communities
- 🐘 Share on Mastodon/Twitter
- 📝 Mention on Jellyfin forums
- 🔗 Add to Jellyfin third-party apps

## Authentication

### Using Personal Access Token

1. Go to GitHub Settings → Developer settings → Personal access tokens
2. Click "Generate new token (classic)"
3. Select scopes:
   - ✅ `repo` (full control)
   - ✅ `gist` (create gists)
4. Generate and copy token
5. When git prompts for password, paste the token

### Using SSH (Recommended)

```bash
# Generate SSH key (if you don't have one)
ssh-keygen -t ed25519 -C "your-email@example.com"

# Add to GitHub: Settings → SSH and GPG keys → New SSH key
# Paste public key from ~/.ssh/id_ed25519.pub

# Change remote to SSH
git remote set-url origin git@github.com:USERNAME/jellywave.git
```

## Verify Push Success

```bash
# Check remote is set
git remote -v

# Check branch is tracking
git status
# Should show: "On branch main, Your branch is up to date with 'origin/main'"

# View pushed commits on GitHub
# https://github.com/USERNAME/jellywave/commits/main
```

## What's Next?

After publishing:

1. **Announce the project** - Share with community
2. **Configure CI/CD** - Add GitHub Actions workflows
3. **Set up discussions** - Enable GitHub Discussions
4. **Create issue templates** - `.github/ISSUE_TEMPLATE/`
5. **Add project board** - For tracking features
6. **Submit to F-Droid** - For Libre flavor distribution
7. **Update documentation** - Based on user feedback

## Troubleshooting

**"fatal: could not read from remote repository"**
- Check remote URL: `git remote -v`
- Verify SSH key or PAT
- Try HTTPS if SSH fails

**"error: src refspec main does not match any"**
- Ensure you've committed: `git log`
- Rename branch: `git branch -M main`

**"The requested URL returned error: 403 Forbidden"**
- Check authentication (PAT, SSH key)
- Verify repository exists
- Check permissions on GitHub

---

Once pushed to GitHub, your project is live! Share the link: `https://github.com/USERNAME/jellywave`
