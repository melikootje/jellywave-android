# Contributing to JellyWave

Thank you for your interest in contributing to JellyWave! We welcome contributions from everyone.

## Code of Conduct

- Be respectful and inclusive
- Provide constructive feedback
- Focus on the code, not the person
- Help others learn and grow

## How to Contribute

### Reporting Bugs

1. **Check existing issues** - Avoid duplicates
2. **Provide details:**
   - Device and Android version
   - Steps to reproduce
   - Expected vs actual behavior
   - Logs from `bash diagnose.sh`
3. **Include attachments:**
   - Screenshot/video if UI-related
   - Log files
   - Device specs

### Suggesting Features

1. **Check existing issues** - Avoid duplicates
2. **Describe the feature:**
   - Use case and benefits
   - Proposed implementation (optional)
   - Related features
3. **Discuss:**
   - Wait for feedback before coding
   - Ensure alignment with project goals

### Code Contributions

#### Setup Development Environment

```bash
# Clone the repository
git clone https://github.com/yourusername/jellywave.git
cd jellywave

# Create a feature branch
git checkout -b feature/your-feature

# Set up build
export ANDROID_SDK_ROOT=/path/to/Android/Sdk
```

#### Development Workflow

```bash
# Build debug APK
./gradlew assembleDebugLibre

# Run tests
./gradlew test

# Run lint
./gradlew lint

# Format code
./gradlew ktlintFormat
```

#### Code Style

Follow Kotlin conventions:

```kotlin
// Good
fun getUserName(userId: Int): String {
    return repository.getUser(userId).name
}

// Avoid
fun GetUserName(user_id: Int) {
    return repo.get_user(user_id).getName()
}
```

- Use `suspend` for coroutines
- No star imports
- Max line length: 120 chars
- Descriptive variable names
- Single responsibility principle

#### Commit Messages

```
feat: Add wavy slider animation

- Implement spring physics for wave effect
- Support pause/play states
- Add touch feedback

Closes #42
```

Format:
- Type: `feat`, `fix`, `docs`, `style`, `refactor`, `test`, `chore`
- Scope (optional): `(component-name)`
- Description: imperative, lowercase, no period
- Body (optional): explain why, not what
- Footer: reference issues with `Closes #N`

#### Pull Request Process

1. **Before submitting:**
   ```bash
   ./gradlew clean build lint test ktlintFormat
   ```

2. **Push your branch:**
   ```bash
   git push origin feature/your-feature
   ```

3. **Open a PR with:**
   - Clear title and description
   - Reference related issues
   - Screenshots for UI changes
   - Testing notes

4. **Respond to review:**
   - Address feedback promptly
   - Don't force push after review starts
   - Mark conversations as resolved

5. **Merge:**
   - Squash or rebase as needed
   - Delete feature branch

### Documentation Contributions

- README updates for new features
- Inline code comments for complex logic
- Architecture documentation
- Debugging guides

## Development Guidelines

### Architecture

Follow Clean Architecture:

```
Presentation Layer (UI)
    ↓
Domain Layer (Business Logic)
    ↓
Data Layer (Repositories)
```

### Testing

```kotlin
// Unit test example
@Test
fun testUserRepository() {
    val user = repository.getUser(1)
    assertEquals(expectedUser, user)
}
```

- Aim for 70%+ code coverage
- Test public APIs
- Mock external dependencies
- Use descriptive test names

### Performance

- Avoid main thread work
- Use coroutines for async tasks
- Cache where appropriate
- Profile with Android Studio

### Security

- Never commit credentials
- Use `.gitignore` for secrets
- Validate user input
- Use HTTPS for APIs

## Getting Help

### Resources
- [Kotlin Docs](https://kotlinlang.org/docs/)
- [Android Docs](https://developer.android.com/docs)
- [Compose Docs](https://developer.android.com/jetpack/compose/documentation)
- [Hilt Docs](https://dagger.dev/hilt/)

### Discussions
- Open an issue with `question` label
- Join community discussions
- Ask in PR comments

## Recognition

Contributors will be:
- Added to CONTRIBUTORS.md
- Listed in release notes
- Thanked in commit messages

## License

By contributing, you agree your contributions are licensed under the MIT License.

---

Thank you for helping make JellyWave better! 🎵
