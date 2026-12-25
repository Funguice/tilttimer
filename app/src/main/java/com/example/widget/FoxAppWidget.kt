package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import java.io.File

class FoxAppWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == AppWidgetManager.ACTION_APPWIDGET_UPDATE || 
            intent.action == "com.example.widget.FORCE_UPDATE") {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, FoxAppWidget::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
            onUpdate(context, appWidgetManager, appWidgetIds)
        }
    }

    companion object {
        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            try {
                val views = RemoteViews(context.packageName, R.layout.fox_widget_layout)

                // 1. Ensure Background & Sprite files exist
                val bgFile0 = File(context.filesDir, "fox_bg_0.png")
                val bgFile1 = File(context.filesDir, "fox_bg_1.png")
                val bgFile2 = File(context.filesDir, "fox_bg_2.png")
                val bgFile3 = File(context.filesDir, "fox_bg_3.png")
                val spriteFile0 = File(context.filesDir, "fox_sprite_0.png")
                val spriteFile1 = File(context.filesDir, "fox_sprite_1.png")

                if (!bgFile0.exists() || !bgFile1.exists() || !bgFile2.exists() || !bgFile3.exists() || !spriteFile0.exists() || !spriteFile1.exists()) {
                    try {
                        val shopManager = com.example.pet.PetShopManager(context)
                        FoxSnapshotHelper.updateSnapshot(context, shopManager)
                    } catch (e: Exception) { 
                        e.printStackTrace() 
                    }
                }

                // 2. Load Animated Background Frames (Frames 0, 1, 2, 3 for High-FPS smooth background animation)
                val bgFiles = listOf(
                    File(context.filesDir, "fox_bg_0.png"),
                    File(context.filesDir, "fox_bg_1.png"),
                    File(context.filesDir, "fox_bg_2.png"),
                    File(context.filesDir, "fox_bg_3.png")
                )
                val bgImageIds = listOf(
                    R.id.widget_bg_image_0,
                    R.id.widget_bg_image_1,
                    R.id.widget_bg_image_2,
                    R.id.widget_bg_image_3
                )

                for (i in 0..3) {
                    if (bgFiles[i].exists()) {
                        try {
                            val bitmap = BitmapFactory.decodeFile(bgFiles[i].absolutePath)
                            if (bitmap != null) {
                                views.setImageViewBitmap(bgImageIds[i], bitmap)
                            }
                        } catch (e: Exception) { e.printStackTrace() }
                    }
                }

                // 3. Load Animated Fox Sprites (Frames 0, 1, 2, 3 for High-FPS smooth animation)
                val spriteFiles = listOf(
                    File(context.filesDir, "fox_sprite_0.png"),
                    File(context.filesDir, "fox_sprite_1.png"),
                    File(context.filesDir, "fox_sprite_2.png"),
                    File(context.filesDir, "fox_sprite_3.png")
                )
                val imageIds = listOf(
                    R.id.fox_image_0,
                    R.id.fox_image_1,
                    R.id.fox_image_2,
                    R.id.fox_image_3
                )

                for (i in 0..3) {
                    if (spriteFiles[i].exists()) {
                        try {
                            val bitmap = BitmapFactory.decodeFile(spriteFiles[i].absolutePath)
                            if (bitmap != null) {
                                views.setImageViewBitmap(imageIds[i], bitmap)
                            }
                        } catch (e: Exception) { e.printStackTrace() }
                    }
                }

                // Click action to open App
                val intent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val pendingIntent = PendingIntent.getActivity(
                    context, 100, intent, 
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

                appWidgetManager.updateAppWidget(appWidgetId, views)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
