# Secure Link Router

**Secure Link Router opens supported deep links in Samsung Secure Folder.** A deep link takes you from one app straight into another, such as when you tap a link on a government website and it opens an identity app.

I built this LSPosed module because I use temporary root on my Galaxy. Some banking and government apps only work for me inside Secure Folder, but tapping a deep link in my browser kept opening the copy in my main profile.

Select the apps you want to open in Secure Folder. You can send their deep links there automatically or choose a profile each time. Links to unselected apps open as usual.

**The app must already work in Secure Folder.** Secure Link Router changes where a link opens. Each app still runs its own security checks, and some sign-in or payment flows may not work across profiles.

**[Download the v1.0.1 APK](https://github.com/AlQaisi9/SecureLinkRouter/releases/download/v1.0.1/SecureLinkRouter-v1.0.1.apk)** · [All releases](https://github.com/AlQaisi9/SecureLinkRouter/releases)

**Moving from v1.0?** The LSPosed listing uses a new app ID. Save a note of your selected apps, disable the old module and uninstall it before installing this version. Select your apps again after setup. Do not enable both copies.

## Before you install

- You need a **rooted Samsung Galaxy** with Secure Folder already set up and working. This module cannot enable or repair Secure Folder.
- You need a working **LSPosed installation or a compatible framework such as Vector** that supports legacy Xposed modules and System Framework hooks.
- Install the app you want to open in **both** your main profile and Secure Folder. Each copy must support the link.
- The APK requires Android 14 or newer. Testing focused on Samsung Android 16 with Vector 2.2. LSPosed itself has not been independently tested. Other Android and One UI versions may behave differently.

This module runs inside Android’s system process. Only use it if you know how to disable a module through your framework should it cause problems.

## Set up in five steps

1. Download **SecureLinkRouter-v1.0.1.apk** above and install it in your main profile.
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
