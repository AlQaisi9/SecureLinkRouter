# Secure Link Router

**Does your banking or government app only work inside Samsung Secure Folder?** If you use temporary root on a Galaxy phone, you may still find that tapping a link in a browser, email or message opens the copy in your main profile.

I built Secure Link Router because I ran into this problem on my own phone. It lets you choose the apps that need Secure Folder and open supported links directly in the working copy. You can also choose a profile each time you tap a link.

For example, select your banking app under **Destination apps** and choose **Prefer Secure Folder**. Supported links to that app will open in Secure Folder, while links to other apps follow your usual Android settings.

**The app must already work in Secure Folder.** Secure Link Router changes where a link opens. Each app still runs its own security checks, and some sign-in or payment flows may not work across profiles.

**[Download the v1.0 APK](https://github.com/AlQaisi9/SecureLinkRouter/releases/download/v1.0/SecureLinkRouter-v1.0.apk)** · [All releases](https://github.com/AlQaisi9/SecureLinkRouter/releases)

## Before you install

- You need a **rooted Samsung Galaxy** with Secure Folder already set up and working. This module cannot enable or repair Secure Folder.
- You need a working **Vector or compatible LSPosed framework** that supports legacy Xposed modules and System Framework hooks.
- Install the app you want to open in **both** your main profile and Secure Folder. Each copy must support the link.
- The APK requires Android 14 or newer. Testing focused on Samsung Android 16 with Vector 2.2. Other Android and One UI versions may behave differently.

This module runs inside Android’s system process. Only use it if you know how to disable a module through your framework should it cause problems.

## Set up in five steps

1. Download **SecureLinkRouter-v1.0.apk** above and install it in your main profile.
2. Open your module manager and enable **Secure Link Router**.
3. Select **System Framework** in the scope list. Individual apps and browsers do not need to be selected there.
4. Use your framework’s **soft restart** option to load the module. Save open work first. A full reboot can remove temporary root.
5. Open **Secure Link Router** and choose a mode. It starts **Off**.

| Mode | What happens when you tap a supported link |
| --- | --- |
| Prefer Secure Folder | The link opens in the Secure Folder copy of the app. |
| Ask every time | Choose **Main profile** or **Secure Folder** in a bottom sheet. Tap outside it or go back to dismiss. |
| Off | Android handles links normally. Your app list is saved. |

You can change the mode or app list without restarting once the module is loaded.

## Choose which apps are affected

Open **Destination apps**, turn on **Only selected apps**, select the apps you want, and tap **Save**. Search by name or package. Selected apps appear first.

Choose the app that **opens** the link. For an Amazon link sent in a chat or opened from a browser, select Amazon Shopping. Other apps will keep opening as usual in your main profile. Turning the filter off includes every eligible destination.

## When Secure Folder is locked

Samsung may ask you to unlock Secure Folder before continuing. The module does not collect your PIN or password. If you choose Secure Folder and then cancel authentication, the module does not retry the link in Main.

**This is a convenience feature, not a privacy lock.** If the profile is stopped, paused or unavailable, or the app cannot handle the link in both profiles, Android may open the link in your main profile.

## If a link opens in the wrong place

- Check that the module is enabled for **System Framework**, then open Secure Link Router again to sync the app list. After installing an update, soft restart the framework to load the new version.
- Confirm the receiving app is selected and both copies are enabled. Try a regular product or article link from another app.
- Check **Open supported links** in the receiving app’s Android settings. A page that stays inside a browser or an app’s built-in viewer may never trigger an Android app launch.
- Some links require information beyond the URL. Sign-in callbacks, file sharing, permission requests and links expecting a result may not work. Start with **Ask every time** to check your usual links.

To stop routing, choose **Off**. To remove the system hook, disable the module in your manager and soft restart the framework.

## Privacy and support

The app reads installed app names and icons for the picker. The system hook checks the destination and URL locally. The module does not log link URLs, request internet permission or include analytics. The chosen destination receives the URL and may connect to its own services.

[Report a problem](https://github.com/AlQaisi9/SecureLinkRouter/issues) with your Android, One UI and framework versions, the app names and a public example link. Leave out account details, private links and authentication codes.

Independent community project. [MIT license](LICENSE) · [Build instructions](BUILDING.md)
