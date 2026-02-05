package net.reacollege.reacheckin.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import net.reacollege.reacheckin.R

/**
 * BackgroundImage displays a full-screen background image for the app.
 * The image is cropped to fill the entire available space while maintaining aspect ratio.
 *
 * This composable wraps the background image in a Box to allow for layering content on top.
 * Uses `R.drawable.background` as the image source and sets `contentDescription` to null
 * since the image is purely decorative.
 *
 * @param modifier Modifier to be applied to the outermost Box container
 */
@Composable
fun BackgroundImage(modifier: Modifier = Modifier) {

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.background),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}
