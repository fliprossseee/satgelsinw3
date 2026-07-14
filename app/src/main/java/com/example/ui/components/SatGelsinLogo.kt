package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.R

@Composable
fun SatGelsinMark(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    isDarkMode: Boolean = false
) {
    Image(
        painter = painterResource(id = R.drawable.splash),
        contentDescription = "Sat Gelsin Logo Mark",
        modifier = modifier.size(size),
        contentScale = ContentScale.Fit,
        alignment = Alignment.Center
    )
}

@Composable
fun SatGelsinFullLogo(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    isDarkMode: Boolean = false,
    fontSize: Float = 18f,
    logoUrl: String? = null
) {
    val imageModifier = modifier
        .height(size)
        .wrapContentWidth()

    if (!logoUrl.isNullOrEmpty()) {
        SubcomposeAsyncImage(
            model = logoUrl,
            contentDescription = "Sat Gelsin Logo",
            modifier = imageModifier,
            contentScale = ContentScale.Fit,
            alignment = Alignment.Center,
            loading = {
                Image(
                    painter = painterResource(id = R.drawable.splash),
                    contentDescription = "Sat Gelsin Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.Center
                )
            },
            error = {
                Image(
                    painter = painterResource(id = R.drawable.splash),
                    contentDescription = "Sat Gelsin Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.Center
                )
            }
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.splash),
            contentDescription = "Sat Gelsin Logo",
            modifier = imageModifier,
            contentScale = ContentScale.Fit,
            alignment = Alignment.Center
        )
    }
}
