#!/bin/bash
# JellyWave - Complete Setup & Debug Assistant

set -e

ADB="/home/meliko/Android/Sdk/platform-tools/adb"
PROJECT_DIR="/home/meliko/jellyfinfrontendseerr"
APK_LIBRE="$PROJECT_DIR/app/build/outputs/apk/libre/debug/app-libre-universal-debug.apk"
APK_PROPRIETARY="$PROJECT_DIR/app/build/outputs/apk/proprietary/debug/app-proprietary-universal-debug.apk"
PACKAGE="com.jellywave"

# Color codes
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

clear
echo "╔════════════════════════════════════════════╗"
echo "║    JellyWave Android App - Setup Tool      ║"
echo "╚════════════════════════════════════════════╝"
echo ""

# Function to check device
check_device() {
    echo "Checking for connected devices..."
    DEVICE=$($ADB devices -l 2>/dev/null | grep -v "List of devices" | grep -v "^$" | awk '{print $1}' | head -1)
    
    if [ -z "$DEVICE" ]; then
        echo -e "${RED}✗ No device connected${NC}"
        return 1
    else
        echo -e "${GREEN}✓ Device found: $DEVICE${NC}"
        
        # Get device info
        MODEL=$($ADB -s "$DEVICE" shell getprop ro.product.model 2>/dev/null || echo "Unknown")
        API=$($ADB -s "$DEVICE" shell getprop ro.build.version.sdk 2>/dev/null || echo "Unknown")
        
        echo "  Model: $MODEL"
        echo "  API Level: $API"
        return 0
    fi
}

# Function to install APK
install_apk() {
    local flavor=$1
    local apk_path=$2
    
    if [ ! -f "$apk_path" ]; then
        echo -e "${RED}✗ APK not found: $apk_path${NC}"
        return 1
    fi
    
    echo ""
    echo "Installing APK: $(basename $apk_path)..."
    
    if $ADB install -r "$apk_path" > /dev/null 2>&1; then
        echo -e "${GREEN}✓ Installation successful${NC}"
        return 0
    else
        echo -e "${RED}✗ Installation failed${NC}"
        return 1
    fi
}

# Function to launch app
launch_app() {
    echo ""
    echo "Launching app..."
    
    if $ADB shell am start -n "$PACKAGE/.presentation.MainActivity" > /dev/null 2>&1; then
        echo -e "${GREEN}✓ App launched${NC}"
        sleep 2
        return 0
    else
        echo -e "${RED}✗ Failed to launch app${NC}"
        return 1
    fi
}

# Function to check installation
check_installation() {
    if ! $ADB shell pm list packages | grep -q "$PACKAGE"; then
        echo -e "${RED}✗ App not installed${NC}"
        return 1
    else
        echo -e "${GREEN}✓ App installed${NC}"
        
        if $ADB shell ps | grep -q "$PACKAGE"; then
            echo -e "${GREEN}✓ App is running${NC}"
        else
            echo -e "${YELLOW}⚠ App installed but not running${NC}"
        fi
        return 0
    fi
}

# Function to show logs
show_logs() {
    echo ""
    echo "Showing real-time logs (Press Ctrl+C to exit)..."
    echo "=================================================="
    echo ""
    
    $ADB logcat -s "$PACKAGE:V" --format=brief 2>/dev/null || $ADB logcat -s "$PACKAGE:V"
}

# Main menu
show_menu() {
    echo ""
    echo "What would you like to do?"
    echo "=========================="
    echo "1. Check device connection"
    echo "2. Install app (Libre - F-Droid)"
    echo "3. Install app (Proprietary - Chromecast)"
    echo "4. Launch app"
    echo "5. Check installation status"
    echo "6. View real-time logs"
    echo "7. Full setup (Check → Install → Launch → Logs)"
    echo "8. Run diagnostics (diagnose.sh)"
    echo "9. Exit"
    echo ""
    read -p "Enter choice (1-9): " choice
}

# Function for full setup
full_setup() {
    echo ""
    echo "Starting full setup..."
    echo "===================="
    echo ""
    
    # Check device
    if ! check_device; then
        echo ""
        echo -e "${YELLOW}Please connect a device and try again.${NC}"
        echo "Physical: Enable USB debug mode, connect via USB, approve prompt"
        echo "Emulator: Launch Android Studio → start AVD Manager emulator"
        return 1
    fi
    
    # Ask which flavor
    echo ""
    echo "Which flavor would you like to install?"
    echo "1. Libre (F-Droid version)"
    echo "2. Proprietary (Chromecast support)"
    read -p "Enter choice (1-2): " flavor_choice
    
    case $flavor_choice in
        1)
            if ! install_apk "Libre" "$APK_LIBRE"; then
                return 1
            fi
            ;;
        2)
            if ! install_apk "Proprietary" "$APK_PROPRIETARY"; then
                return 1
            fi
            ;;
        *)
            echo -e "${RED}Invalid choice${NC}"
            return 1
            ;;
    esac
    
    # Verify installation
    sleep 2
    if ! check_installation; then
        return 1
    fi
    
    # Launch app
    if ! launch_app; then
        return 1
    fi
    
    # Show logs
    echo ""
    echo "App is now running. Showing logs..."
    echo "===================================="
    sleep 2
    show_logs
}

# Main loop
while true; do
    show_menu
    
    case $choice in
        1)
            check_device
            ;;
        2)
            if check_device > /dev/null 2>&1; then
                install_apk "Libre" "$APK_LIBRE"
            else
                echo -e "${RED}Please connect a device first${NC}"
            fi
            ;;
        3)
            if check_device > /dev/null 2>&1; then
                install_apk "Proprietary" "$APK_PROPRIETARY"
            else
                echo -e "${RED}Please connect a device first${NC}"
            fi
            ;;
        4)
            launch_app
            ;;
        5)
            check_installation
            ;;
        6)
            if check_device > /dev/null 2>&1; then
                show_logs
            else
                echo -e "${RED}Please connect a device first${NC}"
            fi
            ;;
        7)
            full_setup
            ;;
        8)
            echo ""
            bash "$PROJECT_DIR/diagnose.sh"
            ;;
        9)
            echo ""
            echo -e "${GREEN}Goodbye!${NC}"
            exit 0
            ;;
        *)
            echo -e "${RED}Invalid choice${NC}"
            ;;
    esac
    
    read -p "Press Enter to continue..."
done
