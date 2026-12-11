package com.example.yozstudy.util

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AlertDialog

object util {
    fun openActivity(context: Context, destinationClass: Class<*>) {
        val intent = Intent(context, destinationClass)
        context.startActivity(intent)
    }

    fun showDialogCondition(
        context: Context,
        title: String,
        message: String,
        onConfirm: () -> Unit
    ) {
        AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Sí") { _, _ -> onConfirm() }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}