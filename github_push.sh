#!/bin/bash

# JellyWave GitHub Push Helper
# Guides you through publishing to GitHub

set -e

echo "╔════════════════════════════════════════════╗"
echo "║   JellyWave GitHub Repository Setup       ║"
echo "╚════════════════════════════════════════════╝"
echo ""

# Check if git is initialized
if [ ! -d ".git" ]; then
    echo "❌ Git repository not found!"
    echo "Run this script from the project root directory."
    exit 1
fi

# Get current remote status
REMOTE_URL=$(git config --get remote.origin.url 2>/dev/null || echo "")

if [ -z "$REMOTE_URL" ]; then
    echo "📋 Step 1: GitHub Repository Setup"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo ""
    echo "Before continuing, create a GitHub repository:"
    echo ""
    echo "1. Go to https://github.com/new"
    echo "2. Create repository:"
    echo "   - Name: jellywave (or jellywave-android)"
    echo "   - Visibility: Public"
    echo "   - Initialize with: Nothing"
    echo "3. Click 'Create repository'"
    echo ""
    read -p "Press Enter when ready..."
    echo ""
    
    echo "📝 Step 2: Enter GitHub Username"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    read -p "GitHub username: " USERNAME
    
    echo ""
    echo "🔐 Step 3: Choose Authentication Method"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo ""
    echo "1) HTTPS (Personal Access Token) - Easier setup"
    echo "2) SSH Key - More secure"
    echo ""
    read -p "Choose method (1 or 2): " AUTH_METHOD
    
    if [ "$AUTH_METHOD" = "1" ]; then
        echo ""
        echo "📋 Getting Personal Access Token:"
        echo "1. Go to https://github.com/settings/tokens?type=beta"
        echo "2. Click 'Generate new token'"
        echo "3. Select scopes: repo (all)"
        echo "4. Generate token and copy it"
        echo ""
        read -p "Personal Access Token: " TOKEN
        
        REMOTE_URL="https://${USERNAME}:${TOKEN}@github.com/${USERNAME}/jellywave.git"
        echo ""
        echo "✓ Using HTTPS with Personal Access Token"
        
    elif [ "$AUTH_METHOD" = "2" ]; then
        echo ""
        echo "🔑 Setting up SSH:"
        echo "1. Go to https://github.com/settings/ssh/new"
        echo "2. Copy your public key:"
        
        if [ -f ~/.ssh/id_ed25519.pub ]; then
            echo ""
            echo "---- BEGIN SSH KEY ----"
            cat ~/.ssh/id_ed25519.pub
            echo "---- END SSH KEY ----"
            echo ""
        elif [ -f ~/.ssh/id_rsa.pub ]; then
            echo ""
            echo "---- BEGIN SSH KEY ----"
            cat ~/.ssh/id_rsa.pub
            echo "---- END SSH KEY ----"
            echo ""
        else
            echo ""
            echo "⚠️  No SSH key found! Generate one:"
            echo "ssh-keygen -t ed25519 -C 'your-email@example.com'"
            exit 1
        fi
        
        echo "3. Paste it into 'Key' field on GitHub"
        echo "4. Click 'Add SSH key'"
        echo ""
        read -p "Press Enter when SSH key is added to GitHub..."
        
        REMOTE_URL="git@github.com:${USERNAME}/jellywave.git"
        echo ""
        echo "✓ Using SSH authentication"
        
    else
        echo "❌ Invalid choice"
        exit 1
    fi
    
    echo ""
    echo "🔗 Step 4: Connecting Remote"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    
    git remote add origin "$REMOTE_URL"
    echo "✓ Remote added: $(git remote -v | grep fetch)"
    
else
    echo "✓ Remote already configured:"
    git remote -v | grep fetch
    echo ""
fi

echo ""
echo "📤 Step 5: Prepare for Push"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# Check if on master or main
CURRENT_BRANCH=$(git rev-parse --abbrev-ref HEAD)

if [ "$CURRENT_BRANCH" != "main" ]; then
    echo "⚠️  Currently on branch: $CURRENT_BRANCH"
    read -p "Rename to 'main'? (y/n): " RENAME
    
    if [ "$RENAME" = "y" ]; then
        git branch -M main
        echo "✓ Branch renamed to 'main'"
    fi
else
    echo "✓ Already on 'main' branch"
fi

echo ""
echo "📊 Repository Status"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
git log --oneline -5
echo ""
echo "Remote: $(git remote -v | grep fetch)"
echo "Branch: $(git rev-parse --abbrev-ref HEAD)"
echo "Status: $(git status --short | wc -l) files"
echo ""

echo "🚀 Step 6: Push to GitHub"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "This will push all commits to GitHub."
echo ""

read -p "Ready to push? (y/n): " CONFIRM

if [ "$CONFIRM" != "y" ]; then
    echo "❌ Push cancelled"
    exit 0
fi

echo ""
echo "Pushing to GitHub..."

if git push -u origin main; then
    echo ""
    echo "╔════════════════════════════════════════════╗"
    echo "║         ✓ Push Successful!                ║"
    echo "╚════════════════════════════════════════════╝"
    echo ""
    echo "📦 Repository is now live!"
    echo ""
    
    USERNAME=$(git config --get remote.origin.url | grep -oP '(?<=/)(\w+)(?=/)')
    REPO=$(git config --get remote.origin.url | grep -oP '(?<=/)\w+(?=\.git)')
    
    if [ ! -z "$USERNAME" ] && [ ! -z "$REPO" ]; then
        echo "View on GitHub: https://github.com/$USERNAME/$REPO"
    fi
    
    echo ""
    echo "📋 Next Steps:"
    echo "1. Create a Release (optional):"
    echo "   git tag -a v0.1.0-alpha -m 'Initial release'"
    echo "   git push origin v0.1.0-alpha"
    echo ""
    echo "2. Share your project!"
    echo "3. Set up CI/CD (GitHub Actions)"
    echo "4. Enable Discussions"
    echo "5. Submit to F-Droid (Libre flavor)"
    echo ""
    echo "See PUBLISH_TO_GITHUB.md for more details."
    echo ""
else
    echo ""
    echo "❌ Push failed!"
    echo "Check your authentication and try again."
    exit 1
fi
