package com.alpha.mtgsketchpad

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import com.alpha.mtgsketchpad.model.Cards


val sampleCard = Cards(
    id = 0,
    name = "Test",
    castingCost = "Cost",
    cardType = "Type",
    rules = "rules",
    additonalRules = listOf("additionalRules"),
    power = "power",
    toughness = "toughness",
    category = "category"
)

val sampleCardLists = listOf(
    Cards(
        id = 1,
        name = "Sample Card",
        castingCost = "2G",
        cardType = "Creature",
        rules = "Sample rules",
        additonalRules = listOf("Extra rule 1", "Extra rule 2"),
        power = "3",
        toughness = "3",
        category = "Beast"
    ),
    Cards(
        id = 2,
        name = "Another Card",
        castingCost = "1R",
        cardType = "Spell",
        rules = "Another rules",
        additonalRules = emptyList(),
        power = "",
        toughness = "",
        category = "Sorcery"
    )
)


fun saveBitmapToPng(context: Context, bitmap: ImageBitmap, fileName: String): Uri? {
    val contentValues = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, "$fileName.png")
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        put(MediaStore.Images.Media.IS_PENDING, 1) // Mark file as pending
    }

    val resolver = context.contentResolver
    val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
    } else {
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI
    }

    val itemUri: Uri? = resolver.insert(collection, contentValues)

    itemUri?.let { uri ->
        resolver.openOutputStream(uri)?.use { outStream ->
            // Convert ImageBitmap to Bitmap and compress to PNG
            bitmap.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, outStream)
        }

        // Mark the file as no longer pending
        contentValues.clear()
        contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, contentValues, null, null)
    }

    return itemUri
}

