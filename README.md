# MedTag: Secure Phone-to-Phone NFC Authentication 📱💊

> **Event:** GLYTCH NATIONAL LEVEL HACKATHON

> **Core Tech:** Android Host Card Emulation (HCE) & ISO-DEP Reader


---

## 📖 The Problem
Counterfeit drugs are a massive issue, and traditional static QR codes are easily copied. We need a way to prove **physical possession** and **origin** that cannot be xeroxed like a sticker.

## 💡 The Solution: A "Digital Handshake"
MedTag replaces static verification with a secure, hardware-free **NFC Handshake** between two Android phones.

By leveraging **Host Card Emulation (HCE)**, we turn the Pharmacist's phone into a virtual smart card. The Consumer's phone acts as a reader. When tapped, they perform a secure data exchange offline, proving the drug's authenticity without needing expensive external hardware.

---

## 🌟 Key Features
* **📱 No External Hardware:** Uses the phone's own NFC chip to emulate a smart tag.
* **⚡ Phone-to-Phone Communication:** Direct ISO-DEP communication between two Android devices.
* **🔄 Dual Modes in One App:**
    * **Pharmacist Mode (Sender):** Broadcasts a unique, dynamic drug token using HCE.
    * **Consumer Mode (Reader):** Scans and verifies the token using Android Reader Mode.
* **🛡️ Secure APDU Protocol:** Implements custom APDU (Application Protocol Data Unit) commands to handle the handshake.

---

## 🛠️ Tech Stack

| Component | Technology | Usage |
| :--- | :--- | :--- |
| **Language** | **Kotlin** | Native Android Development |
| **Sender Protocol** | **HostApduService** | To emulate a smart card background service |
| **Reader Protocol** | **NfcAdapter & IsoDep** | To read the signal and send APDU commands |
| **Data Format** | **JSON / Bytes** | Payload transmission |

---

## 🚀 How to Run the Demo

### Prerequisites
* **2 Android Phones** with NFC support.
* **Developer Options** & **USB Debugging** enabled on both.
* **NFC** turned ON in settings.

### Installation
1.  **Clone the Repo:**
    ```bash
    git clone [https://github.com/YourUsername/MedTag.git](https://github.com/YourUsername/MedTag.git)
    ```
2.  **Open in Android Studio:**
    * Select the project folder.
    * Let Gradle sync.
3.  **Install on Phone A (The Sender):**
    * Connect Phone A -> Click Run -> Disconnect.
4.  **Install on Phone B (The Reader):**
    * Connect Phone B -> Click Run -> Disconnect.

### 🕹️ Steps to Test
1.  Open **MedTag** on **Phone A** and tap **"Pharmacist Mode"**.
    * *Status:* The phone is now acting as a hidden NFC Card.
2.  Open **MedTag** on **Phone B** and tap **"Consumer Mode"**.
    * *Status:* The phone is now actively listening for tags.
3.  **The Tap:**
    * Hold the **backs** of the phones together (find the sweet spot!).
    * Hold still for 1 second.
4.  **Success:**
    * Phone B will vibrate and display the received Data (`Drug ID`, `Batch No`) in the logs.

---

## 🚧 Challenges We Overcame
**The "Silent 6A82" Error:**
Our biggest hurdle was the ISO-7816 error `6A82` (File Not Found). The Reader phone could see the Sender phone but couldn't "talk" to it.
* **The Cause:** A mismatch between the AID (Application ID) registered in the XML configuration and the byte array sent by the reader.
* **The Fix:** We audited the hex codes (`F0010203040506`), ensured the HCE service was `exported="true"` in the Manifest, and cleared the Android NFC cache to establish a successful handshake.

---

> Built with ❤️ using Android & Kotlin.
