package com.example.core.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/**
 * Safe wrappers for external Android Intents so devices without a dialer,
 * browser, or share handler never crash with ActivityNotFoundException.
 */
object SafeIntentLauncher {

    fun openDialer(context: Context, phoneNumber: String): Boolean {
        val clean = phoneNumber.filter { it.isDigit() || it == '+' }
        if (clean.isBlank()) {
            Toast.makeText(context, "Invalid phone number.", Toast.LENGTH_SHORT).show()
            return false
        }
        return try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            copyToClipboard(context, "Phone Number", clean)
            Toast.makeText(
                context,
                "No phone dialer found on this device. Number $clean copied.",
                Toast.LENGTH_LONG
            ).show()
            false
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open phone dialer.", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun openHttpsUrl(context: Context, url: String): Boolean {
        val trimmed = url.trim()
        if (!trimmed.startsWith("https://", ignoreCase = true)) {
            Toast.makeText(context, "Only verified HTTPS links can be opened.", Toast.LENGTH_SHORT).show()
            return false
        }
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            copyToClipboard(context, "Website URL", trimmed)
            Toast.makeText(
                context,
                "No browser app found. Link copied to clipboard.",
                Toast.LENGTH_LONG
            ).show()
            false
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open link.", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun sharePlainText(context: Context, title: String, text: String, mimeType: String = "text/plain"): Boolean {
        return try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, text)
            }
            val chooser = Intent.createChooser(sendIntent, title).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        } catch (_: ActivityNotFoundException) {
            copyToClipboard(context, title, text)
            Toast.makeText(context, "No sharing app found. Copied to clipboard.", Toast.LENGTH_LONG).show()
            false
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open share sheet.", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
